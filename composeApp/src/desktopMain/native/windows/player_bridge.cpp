#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#pragma comment(lib, "Advapi32.lib")
#include <windowsx.h>
#include <d3d11.h>
#include <dwmapi.h>
#include <shlobj.h>
#include <wrl.h>
#include <WebView2.h>
#include <wincodec.h>
#pragma comment(lib, "windowscodecs.lib")
#pragma comment(lib, "uuid.lib")
#include <jni.h>

#include <algorithm>
#include <atomic>
#include <chrono>
#include <clocale>
#include <cmath>
#include <condition_variable>
#include <cctype>
#include <cstdint>
#include <cstdio>
#include <cstring>
#include <cwctype>
#include <deque>
#include <functional>
#include <memory>
#include <mutex>
#include <map>
#include <locale>
#include <sstream>
#include <stdexcept>
#include <string>
#include <string_view>
#include <thread>
#include <unordered_map>
#include <vector>
#include "playback_buffer.h"

using Microsoft::WRL::Callback;
using Microsoft::WRL::ComPtr;

extern "C" {
typedef struct mpv_handle mpv_handle;

typedef enum mpv_format {
    MPV_FORMAT_NONE = 0,
    MPV_FORMAT_STRING = 1,
    MPV_FORMAT_OSD_STRING = 2,
    MPV_FORMAT_FLAG = 3,
    MPV_FORMAT_INT64 = 4,
    MPV_FORMAT_DOUBLE = 5,
    MPV_FORMAT_NODE = 6,
    MPV_FORMAT_NODE_ARRAY = 7,
    MPV_FORMAT_NODE_MAP = 8,
    MPV_FORMAT_BYTE_ARRAY = 9,
} mpv_format;

typedef struct mpv_node_list mpv_node_list;
typedef struct mpv_byte_array {
    void *data;
    size_t size;
} mpv_byte_array;
typedef struct mpv_node {
    union {
        char *string;
        int flag;
        int64_t int64;
        double double_;
        mpv_node_list *list;
        mpv_byte_array *ba;
    } u;
    mpv_format format;
} mpv_node;

struct mpv_node_list {
    int num;
    mpv_node *values;
    char **keys;
};

typedef enum mpv_event_id {
    MPV_EVENT_NONE = 0,
    MPV_EVENT_SHUTDOWN = 1,
    MPV_EVENT_LOG_MESSAGE = 2,
    MPV_EVENT_START_FILE = 6,
    MPV_EVENT_END_FILE = 7,
    MPV_EVENT_FILE_LOADED = 8,
    MPV_EVENT_VIDEO_RECONFIG = 17,
    // mpv's documented "seek request is finished" notification. Values must
    // match libmpv's mpv_event_id exactly.
    MPV_EVENT_PLAYBACK_RESTART = 21,
    MPV_EVENT_PROPERTY_CHANGE = 22,
} mpv_event_id;

typedef struct mpv_event {
    mpv_event_id event_id;
    int error;
    uint64_t reply_userdata;
    void *data;
} mpv_event;

typedef struct mpv_event_log_message {
    const char *prefix;
    const char *level;
    const char *text;
    int log_level;
} mpv_event_log_message;

// Leading fields of libmpv's mpv_event_end_file; only these are read.
typedef struct mpv_event_end_file {
    int reason;
    int error;
} mpv_event_end_file;

constexpr int MPV_END_FILE_REASON_ERROR = 4;
}

namespace {

HMODULE gModule = nullptr;
constexpr UINT WM_NUVIO_TASK = WM_APP + 0x4E50;
constexpr UINT_PTR NUVIO_TIMER_ID = 0x4E50;
constexpr UINT_PTR NUVIO_SUBTITLE_TIMER_ID = 0x4E51;
constexpr char SECONDARY_SUBTITLE_OVERLAY_ID[] = "19";
constexpr int SECONDARY_SUBTITLE_MEASUREMENT_ID = 20;
// The overlay measures ASS bitmap bounds, while mpv's subtitle box uses line metrics.
// Offsets compensate for the bitmap's right/bottom padding and the line ascender.
constexpr double SECONDARY_SUBTITLE_BOX_LEFT = 4.0;
constexpr double SECONDARY_SUBTITLE_BOX_TOP = 9.0;
constexpr double SECONDARY_SUBTITLE_BOX_RIGHT = -4.0;
constexpr double SECONDARY_SUBTITLE_BOX_BOTTOM = 3.0;

struct SecondarySubtitleBounds {
    double left = 0;
    double top = 0;
    double right = 0;
    double bottom = 0;
};

// Caps on waiting for the player's own UI thread during teardown. Exceeding these means that
// thread is wedged; shutdown gives up rather than blocking the caller forever.
constexpr UINT kUiTaskTimeoutMs = 2000;
constexpr UINT kShutdownJoinTimeoutMs = 3000;
constexpr double kMaxVolumePercent = 200.0;
constexpr uint64_t kOsdDimensionsObserveId = 0x4E5A;

const wchar_t *kMessageWindowClass = L"NuvioPlayerBridgeMessageWindow";
const wchar_t *kContainerWindowClass = L"NuvioPlayerBridgeContainerWindow";
constexpr DWORD kDwmwaUseImmersiveDarkMode = 20;
constexpr DWORD kDwmwaUseImmersiveDarkModeLegacy = 19;
constexpr DWORD kDwmwaWindowCornerPreference = 33;
constexpr DWORD kDwmwaBorderColor = 34;
constexpr DWORD kDwmwaCaptionColor = 35;
constexpr DWORD kDwmwaTextColor = 36;
constexpr DWORD kDwmwcpRound = 2;

struct BorderlessFullscreenState {
    LONG_PTR style = 0;
    LONG_PTR exStyle = 0;
    WINDOWPLACEMENT placement = {};
};

std::mutex gBorderlessFullscreenMutex;
std::unordered_map<HWND, BorderlessFullscreenState> gBorderlessFullscreenStates;

// Remembered so the dark chrome can be restored after leaving borderless fullscreen:
// re-adding WS_CAPTION otherwise flashes a default white title bar.
struct DwmChromeColors {
    bool darkMode = false;
    COLORREF caption = 0;
    COLORREF border = 0;
    COLORREF text = 0;
};

std::mutex gDwmChromeMutex;
std::unordered_map<HWND, DwmChromeColors> gDwmChromeColors;

struct DisplaySleepInhibitRequest {
    std::mutex mutex;
    std::condition_variable condition;
    bool stop = false;
};

std::mutex gDisplaySleepInhibitMutex;
std::shared_ptr<DisplaySleepInhibitRequest> gDisplaySleepInhibitRequest;
std::thread *gDisplaySleepInhibitThread = nullptr;

void displaySleepInhibitThreadMain(std::shared_ptr<DisplaySleepInhibitRequest> request) {
    SetThreadExecutionState(ES_CONTINUOUS | ES_DISPLAY_REQUIRED | ES_SYSTEM_REQUIRED);

    std::unique_lock<std::mutex> lock(request->mutex);
    request->condition.wait(lock, [request] { return request->stop; });
    lock.unlock();

    SetThreadExecutionState(ES_CONTINUOUS);
}

bool setDisplaySleepInhibited(bool inhibited) {
    if (inhibited) {
        std::lock_guard<std::mutex> stateLock(gDisplaySleepInhibitMutex);
        if (gDisplaySleepInhibitThread != nullptr) return true;

        auto request = std::make_shared<DisplaySleepInhibitRequest>();
        try {
            gDisplaySleepInhibitThread = new std::thread(displaySleepInhibitThreadMain, request);
            gDisplaySleepInhibitRequest = request;
            return true;
        } catch (...) {
            gDisplaySleepInhibitRequest.reset();
            return false;
        }
    }

    std::shared_ptr<DisplaySleepInhibitRequest> request;
    std::thread *threadToJoin = nullptr;
    {
        std::lock_guard<std::mutex> stateLock(gDisplaySleepInhibitMutex);
        if (gDisplaySleepInhibitThread == nullptr) return true;

        request = gDisplaySleepInhibitRequest;
        threadToJoin = gDisplaySleepInhibitThread;
        gDisplaySleepInhibitThread = nullptr;
        gDisplaySleepInhibitRequest.reset();
    }

    if (request) {
        {
            std::lock_guard<std::mutex> requestLock(request->mutex);
            request->stop = true;
        }
        request->condition.notify_all();
    }
    if (threadToJoin != nullptr) {
        if (threadToJoin->joinable()) {
            threadToJoin->join();
        }
        delete threadToJoin;
    }
    return true;
}

std::wstring toWide(const std::string &value) {
    if (value.empty()) return std::wstring();
    int size = MultiByteToWideChar(CP_UTF8, 0, value.data(), (int)value.size(), nullptr, 0);
    if (size <= 0) return std::wstring();
    std::wstring result((size_t)size, L'\0');
    MultiByteToWideChar(CP_UTF8, 0, value.data(), (int)value.size(), result.data(), size);
    return result;
}

std::string toUtf8(const std::wstring &value) {
    if (value.empty()) return std::string();
    int size = WideCharToMultiByte(CP_UTF8, 0, value.data(), (int)value.size(), nullptr, 0, nullptr, nullptr);
    if (size <= 0) return std::string();
    std::string result((size_t)size, '\0');
    WideCharToMultiByte(CP_UTF8, 0, value.data(), (int)value.size(), result.data(), size, nullptr, nullptr);
    return result;
}

std::string jstringToUtf8(JNIEnv *env, jstring value) {
    if (!value) return std::string();
    jsize length = env->GetStringLength(value);
    const jchar *chars = env->GetStringChars(value, nullptr);
    if (!chars) return std::string();
    std::wstring wide(reinterpret_cast<const wchar_t *>(chars), (size_t)length);
    env->ReleaseStringChars(value, chars);
    return toUtf8(wide);
}

jstring newJavaStringUtf8(JNIEnv *env, const std::string &value) {
    std::wstring wide = toWide(value);
    return env->NewString(reinterpret_cast<const jchar *>(wide.data()), (jsize)wide.size());
}

// Debug logging (Settings > Debug logging): while on, mpv stays at "v" after startup and every
// log message is forwarded to NativePlayerLogSink.onMpvLog(level, prefix, text).
std::atomic<bool> gDebugLogEnabled{false};
std::atomic<jclass> gDebugLogClass{nullptr};
std::atomic<jmethodID> gDebugLogMethod{nullptr};

const char *mpvLogLevel(const char *requested) {
    return gDebugLogEnabled.load() ? "v" : requested;
}

std::vector<std::string> jstringArrayToVector(JNIEnv *env, jobjectArray values, bool preserveEmpty = false) {
    std::vector<std::string> result;
    if (!values) return result;
    jsize count = env->GetArrayLength(values);
    result.reserve((size_t)count);
    for (jsize index = 0; index < count; index++) {
        jstring item = (jstring)env->GetObjectArrayElement(values, index);
        std::string value = jstringToUtf8(env, item);
        if (preserveEmpty || !value.empty()) {
            result.push_back(value);
        }
        env->DeleteLocalRef(item);
    }
    return result;
}

void throwJavaError(JNIEnv *env, const std::string &message) {
    jclass exceptionClass = env->FindClass("java/lang/IllegalStateException");
    if (exceptionClass) {
        env->ThrowNew(exceptionClass, message.c_str());
    }
}

std::string trim(const std::string &value) {
    const char *spaces = " \t\r\n";
    size_t start = value.find_first_not_of(spaces);
    if (start == std::string::npos) return std::string();
    size_t end = value.find_last_not_of(spaces);
    return value.substr(start, end - start + 1);
}

std::string lowerCopy(std::string value) {
    std::transform(value.begin(), value.end(), value.begin(), [](unsigned char ch) {
        return (char)std::tolower(ch);
    });
    return value;
}

COLORREF rgbIntToColorRef(jint rgb) {
    BYTE red = (BYTE)((rgb >> 16) & 0xFF);
    BYTE green = (BYTE)((rgb >> 8) & 0xFF);
    BYTE blue = (BYTE)(rgb & 0xFF);
    return RGB(red, green, blue);
}

void setDwmWindowAttribute(HWND hwnd, DWORD attribute, const void *value, DWORD valueSize) {
    (void)DwmSetWindowAttribute(hwnd, attribute, value, valueSize);
}

bool getMonitorRect(HWND hwnd, bool workArea, RECT &rect) {
    HMONITOR monitor = MonitorFromWindow(hwnd, MONITOR_DEFAULTTONEAREST);
    if (!monitor) return false;

    MONITORINFO monitorInfo = {};
    monitorInfo.cbSize = sizeof(MONITORINFO);
    if (!GetMonitorInfoW(monitor, &monitorInfo)) return false;

    rect = workArea ? monitorInfo.rcWork : monitorInfo.rcMonitor;
    const LONG width = rect.right - rect.left;
    const LONG height = rect.bottom - rect.top;
    if (width <= 0 || height <= 0) return false;

    return true;
}

RECT resolveBorderlessFullscreenRect(HWND hwnd, int x, int y, int width, int height) {
    RECT rect = {};
    if (getMonitorRect(hwnd, false, rect)) return rect;

    rect.left = x;
    rect.top = y;
    rect.right = x + std::max(1, width);
    rect.bottom = y + std::max(1, height);
    return rect;
}

void applyDwmWindowChrome(HWND hwnd, bool darkMode, COLORREF captionColor, COLORREF borderColor, COLORREF textColor) {
    if (!hwnd || !IsWindow(hwnd)) return;

    BOOL enabled = darkMode ? TRUE : FALSE;
    HRESULT darkModeResult = DwmSetWindowAttribute(
        hwnd,
        kDwmwaUseImmersiveDarkMode,
        &enabled,
        sizeof(enabled)
    );
    if (FAILED(darkModeResult)) {
        setDwmWindowAttribute(hwnd, kDwmwaUseImmersiveDarkModeLegacy, &enabled, sizeof(enabled));
    }

    setDwmWindowAttribute(hwnd, kDwmwaCaptionColor, &captionColor, sizeof(captionColor));
    setDwmWindowAttribute(hwnd, kDwmwaBorderColor, &borderColor, sizeof(borderColor));
    setDwmWindowAttribute(hwnd, kDwmwaTextColor, &textColor, sizeof(textColor));

    {
        std::lock_guard<std::mutex> lock(gDwmChromeMutex);
        gDwmChromeColors[hwnd] = DwmChromeColors{darkMode, captionColor, borderColor, textColor};
    }
}

// Re-apply the previously stored dark chrome for a window (used after leaving fullscreen).
void reapplyDwmWindowChrome(HWND hwnd) {
    DwmChromeColors colors;
    {
        std::lock_guard<std::mutex> lock(gDwmChromeMutex);
        auto it = gDwmChromeColors.find(hwnd);
        if (it == gDwmChromeColors.end()) return;
        colors = it->second;
    }
    applyDwmWindowChrome(hwnd, colors.darkMode, colors.caption, colors.border, colors.text);
}

void setBorderlessFullscreen(HWND hwnd, bool fullscreen, int x, int y, int width, int height) {
    if (!hwnd || !IsWindow(hwnd)) return;

    if (fullscreen) {
        {
            std::lock_guard<std::mutex> lock(gBorderlessFullscreenMutex);
            if (gBorderlessFullscreenStates.find(hwnd) == gBorderlessFullscreenStates.end()) {
                BorderlessFullscreenState state;
                state.style = GetWindowLongPtrW(hwnd, GWL_STYLE);
                state.exStyle = GetWindowLongPtrW(hwnd, GWL_EXSTYLE);
                state.placement.length = sizeof(WINDOWPLACEMENT);
                GetWindowPlacement(hwnd, &state.placement);
                gBorderlessFullscreenStates.emplace(hwnd, state);
            }
        }

        RECT fullscreenRect = resolveBorderlessFullscreenRect(hwnd, x, y, width, height);
        if (IsIconic(hwnd) || IsZoomed(hwnd)) {
            ShowWindow(hwnd, SW_RESTORE);
        }

        // Every step below (frame change, then the inset nudge) would otherwise repaint the window
        // while Compose is still laid out at the old framed size, and those intermediate frames are
        // what shows as a flash on the way into fullscreen. Suppress painting for the whole
        // transition and draw exactly once at the end.
        SendMessageW(hwnd, WM_SETREDRAW, FALSE, 0);

        LONG_PTR style = GetWindowLongPtrW(hwnd, GWL_STYLE);
        LONG_PTR exStyle = GetWindowLongPtrW(hwnd, GWL_EXSTYLE);
        style &= ~(LONG_PTR)(WS_CAPTION | WS_THICKFRAME);
        exStyle &= ~(LONG_PTR)(WS_EX_DLGMODALFRAME | WS_EX_WINDOWEDGE | WS_EX_CLIENTEDGE | WS_EX_STATICEDGE);
        SetWindowLongPtrW(hwnd, GWL_STYLE, style);
        SetWindowLongPtrW(hwnd, GWL_EXSTYLE, exStyle);

        SetWindowPos(
            hwnd,
            HWND_TOP,
            fullscreenRect.left,
            fullscreenRect.top,
            fullscreenRect.right - fullscreenRect.left,
            fullscreenRect.bottom - fullscreenRect.top,
            SWP_FRAMECHANGED | SWP_NOOWNERZORDER | SWP_NOACTIVATE | SWP_NOREDRAW
        );

        // Removing the caption/frame changes the client insets but NOT the outer window rect when
        // the window was previously maximized (both are the full monitor). AWT only recomputes a
        // top-level window's insets on an actual size change, so without one it keeps laying Compose
        // out at the old, inset (framed) client size, leaving an unpainted strip on the right and
        // bottom (the "white border"). Nudge the size by 1px to force AWT to recompute insets to
        // zero and re-lay-out its children to fill the borderless client.
        const int fsWidth = fullscreenRect.right - fullscreenRect.left;
        const int fsHeight = fullscreenRect.bottom - fullscreenRect.top;
        SetWindowPos(hwnd, nullptr, 0, 0, fsWidth, fsHeight - 1,
            SWP_NOMOVE | SWP_NOZORDER | SWP_NOACTIVATE | SWP_NOOWNERZORDER | SWP_FRAMECHANGED | SWP_NOREDRAW);
        SetWindowPos(hwnd, nullptr, 0, 0, fsWidth, fsHeight,
            SWP_NOMOVE | SWP_NOZORDER | SWP_NOACTIVATE | SWP_NOOWNERZORDER | SWP_FRAMECHANGED | SWP_NOREDRAW);

        SendMessageW(hwnd, WM_SETREDRAW, TRUE, 0);
        reapplyDwmWindowChrome(hwnd);
        RedrawWindow(hwnd, nullptr, nullptr, RDW_FRAME | RDW_INVALIDATE | RDW_ERASE | RDW_UPDATENOW | RDW_ALLCHILDREN);
        return;
    }

    BorderlessFullscreenState state;
    bool hasState = false;
    {
        std::lock_guard<std::mutex> lock(gBorderlessFullscreenMutex);
        auto iterator = gBorderlessFullscreenStates.find(hwnd);
        if (iterator != gBorderlessFullscreenStates.end()) {
            state = iterator->second;
            gBorderlessFullscreenStates.erase(iterator);
            hasState = true;
        }
    }
    if (!hasState) return;

    SetWindowLongPtrW(hwnd, GWL_STYLE, state.style);
    SetWindowLongPtrW(hwnd, GWL_EXSTYLE, state.exStyle);
    SetWindowPos(
        hwnd,
        nullptr,
        0,
        0,
        0,
        0,
        SWP_FRAMECHANGED | SWP_NOMOVE | SWP_NOSIZE | SWP_NOZORDER | SWP_NOOWNERZORDER | SWP_NOACTIVATE
    );

    // Re-adding the caption re-exposes a default (white) title bar; restore the dark chrome and
    // force a non-client redraw before the placement change so it never flashes through.
    reapplyDwmWindowChrome(hwnd);
    RedrawWindow(hwnd, nullptr, nullptr, RDW_FRAME | RDW_INVALIDATE | RDW_UPDATENOW);

    state.placement.length = sizeof(WINDOWPLACEMENT);
    const bool restoreMaximized = state.placement.showCmd == SW_SHOWMAXIMIZED;
    if (restoreMaximized) {
        WINDOWPLACEMENT normalPlacement = state.placement;
        normalPlacement.showCmd = SW_SHOWNORMAL;
        SetWindowPlacement(hwnd, &normalPlacement);
        ShowWindow(hwnd, SW_MAXIMIZE);
        return;
    }

    SetWindowPlacement(hwnd, &state.placement);
}

bool containsCaseInsensitive(const std::string &haystack, const std::string &needle) {
    return lowerCopy(haystack).find(lowerCopy(needle)) != std::string::npos;
}

std::string jsonEscape(const std::string &value) {
    std::string result;
    result.reserve(value.size() + 8);
    for (unsigned char ch : value) {
        switch (ch) {
            case '\\': result += "\\\\"; break;
            case '"': result += "\\\""; break;
            case '\b': result += "\\b"; break;
            case '\f': result += "\\f"; break;
            case '\n': result += "\\n"; break;
            case '\r': result += "\\r"; break;
            case '\t': result += "\\t"; break;
            default:
                if (ch < 0x20) {
                    char buffer[8];
                    std::snprintf(buffer, sizeof(buffer), "\\u%04x", ch);
                    result += buffer;
                } else {
                    result.push_back((char)ch);
                }
        }
    }
    return result;
}

std::wstring javaScriptStringLiteral(const std::string &value) {
    std::string escaped;
    escaped.reserve(value.size() + 8);
    escaped.push_back('"');
    escaped += jsonEscape(value);
    escaped.push_back('"');
    return toWide(escaped);
}

std::wstring moduleDirectory() {
    wchar_t buffer[MAX_PATH] = {};
    DWORD length = GetModuleFileNameW(gModule, buffer, MAX_PATH);
    if (length == 0 || length >= MAX_PATH) return std::wstring();
    std::wstring path(buffer, buffer + length);
    size_t separator = path.find_last_of(L"\\/");
    if (separator == std::wstring::npos) return std::wstring();
    return path.substr(0, separator);
}

std::string hresultMessage(const char *operation, HRESULT hr) {
    std::ostringstream builder;
    builder << operation << " failed: 0x" << std::hex << (unsigned long)hr;
    return builder.str();
}

std::wstring localAppDataDirectory(const wchar_t *name) {
    PWSTR localAppData = nullptr;
    HRESULT result = SHGetKnownFolderPath(FOLDERID_LocalAppData, KF_FLAG_CREATE, nullptr, &localAppData);
    if (FAILED(result) || !localAppData) {
        if (localAppData) CoTaskMemFree(localAppData);
        throw std::runtime_error(hresultMessage("SHGetKnownFolderPath", result));
    }
    std::wstring directory(localAppData);
    CoTaskMemFree(localAppData);
    directory += L"\\NuvioCodeineXO\\";
    directory += name;
    int createResult = SHCreateDirectoryExW(nullptr, directory.c_str(), nullptr);
    if (createResult != ERROR_SUCCESS && createResult != ERROR_ALREADY_EXISTS && createResult != ERROR_FILE_EXISTS) {
        throw std::runtime_error("Failed to create NuvioCodeineXO local data directory");
    }
    return directory;
}

std::wstring webViewUserDataDirectory() {
    return localAppDataDirectory(L"WebView2");
}

std::string mpvShaderCacheDirectory() {
    try {
        return toUtf8(localAppDataDirectory(L"Cache\\mpv-shaders"));
    } catch (...) {
        return std::string();
    }
}

bool unifiedMemoryGpu() {
    static const bool unified = []() {
        ComPtr<ID3D11Device> device;
        if (FAILED(D3D11CreateDevice(nullptr, D3D_DRIVER_TYPE_HARDWARE, nullptr, 0, nullptr, 0, D3D11_SDK_VERSION, &device, nullptr, nullptr))) {
            return false;
        }
        D3D11_FEATURE_DATA_D3D11_OPTIONS2 options = {};
        return SUCCEEDED(device->CheckFeatureSupport(D3D11_FEATURE_D3D11_OPTIONS2, &options, sizeof(options))) &&
            options.UnifiedMemoryArchitecture;
    }();
    return unified;
}

struct MpvApi {
    using mpv_create_fn = mpv_handle *(*)();
    using mpv_initialize_fn = int (*)(mpv_handle *);
    using mpv_terminate_destroy_fn = void (*)(mpv_handle *);
    using mpv_set_option_fn = int (*)(mpv_handle *, const char *, mpv_format, void *);
    using mpv_set_option_string_fn = int (*)(mpv_handle *, const char *, const char *);
    using mpv_set_property_fn = int (*)(mpv_handle *, const char *, mpv_format, void *);
    using mpv_set_property_string_fn = int (*)(mpv_handle *, const char *, const char *);
    using mpv_get_property_fn = int (*)(mpv_handle *, const char *, mpv_format, void *);
    using mpv_command_fn = int (*)(mpv_handle *, const char **);
    using mpv_command_node_fn = int (*)(mpv_handle *, mpv_node *, mpv_node *);
    using mpv_free_node_contents_fn = void (*)(mpv_node *);
    using mpv_error_string_fn = const char *(*)(int);
    using mpv_free_fn = void (*)(void *);
    using mpv_wait_event_fn = mpv_event *(*)(mpv_handle *, double);
    using mpv_wakeup_fn = void (*)(mpv_handle *);
    using mpv_request_log_messages_fn = int (*)(mpv_handle *, const char *);
    using mpv_observe_property_fn = int (*)(mpv_handle *, uint64_t, const char *, mpv_format);

    HMODULE library = nullptr;
    std::once_flag loadOnce;
    std::string loadFailure;

    mpv_create_fn create = nullptr;
    mpv_initialize_fn initialize = nullptr;
    mpv_terminate_destroy_fn terminateDestroy = nullptr;
    mpv_set_option_fn setOption = nullptr;
    mpv_set_option_string_fn setOptionString = nullptr;
    mpv_set_property_fn setProperty = nullptr;
    mpv_set_property_string_fn setPropertyString = nullptr;
    mpv_get_property_fn getProperty = nullptr;
    mpv_command_fn command = nullptr;
    mpv_command_node_fn commandNode = nullptr;
    mpv_free_node_contents_fn freeNodeContents = nullptr;
    mpv_error_string_fn errorString = nullptr;
    mpv_free_fn freeValue = nullptr;
    mpv_wait_event_fn waitEvent = nullptr;
    mpv_wakeup_fn wakeup = nullptr;
    mpv_request_log_messages_fn requestLogMessages = nullptr;
    mpv_observe_property_fn observeProperty = nullptr;

    void ensureLoaded() {
        std::call_once(loadOnce, [this]() { load(); });
        if (!library) {
            throw std::runtime_error(loadFailure.empty() ? "Unable to load libmpv-2.dll." : loadFailure);
        }
    }

    std::string errorText(int error) {
        if (!errorString) return "unknown";
        const char *text = errorString(error);
        return text ? text : "unknown";
    }

    void load() {
        std::vector<std::wstring> candidates;

        wchar_t envPath[32768] = {};
        DWORD envCapacity = (DWORD)(sizeof(envPath) / sizeof(envPath[0]));
        DWORD envLength = GetEnvironmentVariableW(L"NUVIO_LIBMPV_PATH", envPath, envCapacity);
        if (envLength > 0 && envLength < envCapacity) {
            candidates.emplace_back(envPath, envPath + envLength);
        }

        std::wstring moduleDir = moduleDirectory();
        if (!moduleDir.empty()) {
            candidates.push_back(moduleDir + L"\\libmpv-2.dll");
        }
        candidates.push_back(L"libmpv-2.dll");
        candidates.push_back(L"C:\\Program Files (x86)\\NuvioCodeineXO\\app\\native\\libmpv-2.dll");
        candidates.push_back(L"C:\\msys64\\ucrt64\\bin\\libmpv-2.dll");

        for (const std::wstring &candidate : candidates) {
            if (candidate.find(L'\\') != std::wstring::npos || candidate.find(L'/') != std::wstring::npos) {
                library = LoadLibraryExW(candidate.c_str(), nullptr, LOAD_WITH_ALTERED_SEARCH_PATH);
            } else {
                library = LoadLibraryW(candidate.c_str());
            }
            if (library) break;
        }

        if (!library) {
            loadFailure = "Unable to load libmpv-2.dll. Bundle it under native/windows or set NUVIO_LIBMPV_PATH.";
            return;
        }

        create = loadSymbol<mpv_create_fn>("mpv_create");
        initialize = loadSymbol<mpv_initialize_fn>("mpv_initialize");
        terminateDestroy = loadSymbol<mpv_terminate_destroy_fn>("mpv_terminate_destroy");
        setOption = loadSymbol<mpv_set_option_fn>("mpv_set_option");
        setOptionString = loadSymbol<mpv_set_option_string_fn>("mpv_set_option_string");
        setProperty = loadSymbol<mpv_set_property_fn>("mpv_set_property");
        setPropertyString = loadSymbol<mpv_set_property_string_fn>("mpv_set_property_string");
        getProperty = loadSymbol<mpv_get_property_fn>("mpv_get_property");
        command = loadSymbol<mpv_command_fn>("mpv_command");
        commandNode = loadSymbol<mpv_command_node_fn>("mpv_command_node");
        freeNodeContents = loadSymbol<mpv_free_node_contents_fn>("mpv_free_node_contents");
        errorString = loadSymbol<mpv_error_string_fn>("mpv_error_string");
        freeValue = loadSymbol<mpv_free_fn>("mpv_free");
        waitEvent = loadSymbol<mpv_wait_event_fn>("mpv_wait_event");
        wakeup = loadSymbol<mpv_wakeup_fn>("mpv_wakeup");
        requestLogMessages = loadSymbol<mpv_request_log_messages_fn>("mpv_request_log_messages");
        observeProperty = loadSymbol<mpv_observe_property_fn>("mpv_observe_property");
    }

    template <typename T>
    T loadSymbol(const char *name) {
        FARPROC symbol = GetProcAddress(library, name);
        if (!symbol) {
            loadFailure = std::string("libmpv-2.dll is missing export ") + name + ".";
            FreeLibrary(library);
            library = nullptr;
            throw std::runtime_error(loadFailure);
        }
        return reinterpret_cast<T>(symbol);
    }
};

MpvApi &mpvApi() {
    static MpvApi api;
    api.ensureLoaded();
    return api;
}

static bool executeMpvCommandSeh(mpv_handle *mpv, const char **cmd) {
    if (!mpv || !cmd) return false;
    __try {
        int res = mpvApi().command(mpv, cmd);
        return res >= 0;
    } __except (EXCEPTION_EXECUTE_HANDLER) {
        return false;
    }
}

constexpr char kRtxFilterLabel[] = "nuvio-rtx";
constexpr char kRtxHdrFormatLabel[] = "nuvio-rtx-hdr";
constexpr char kNightFilterLabel[] = "nuvio-audio-night";

// Splits a command-line list action such as `glsl-shaders-append` into its
// option and action. Returns false for plain option names.
static bool splitMpvListAction(const std::string &name, std::string &base, std::string &action) {
    if (name == "glsl-shader") {
        base = "glsl-shaders";
        action = "append";
        return true;
    }
    for (const char *suffix : {"add", "append", "pre", "set", "remove", "clr", "toggle"}) {
        const size_t length = std::strlen(suffix) + 1;
        if (name.size() > length && name[name.size() - length] == '-' &&
            name.compare(name.size() - length + 1, std::string::npos, suffix) == 0) {
            base = name.substr(0, name.size() - length);
            action = suffix;
            return true;
        }
    }
    return false;
}

static std::string mpvOptionBaseName(const std::string &name) {
    std::string base, action;
    return splitMpvListAction(name, base, action) ? base : name;
}

static bool applyCustomMpvOptions(
    MpvApi &api, mpv_handle *handle, const std::vector<std::string> &options,
    std::vector<std::string> &errors, bool initialized
) {
    // The option setter accepts plain values. List actions need mpv commands,
    // which become available after initialization; filter chains and the
    // shader list are applied then too so they land after the app's own.
    bool success = true;
    for (size_t index = 0; index < options.size(); index += 2) {
        const auto &name = options[index];
        const auto *value = options[index + 1].c_str();
        std::string listBase, listAction;
        const bool isListAction = splitMpvListAction(name, listBase, listAction);
        const bool video = name == "vf" || name == "vf-add";
        const bool audio = name == "af" || name == "af-add";
        if (initialized != (video || audio || isListAction || name == "glsl-shaders")) continue;

        int result;
        if (video || audio) {
            const char *command[] = {video ? "vf" : "af", name.size() == 2 ? "set" : "add", value, nullptr};
            result = api.command(handle, command);
        } else if (isListAction) {
            const char *command[] = {"change-list", listBase.c_str(), listAction.c_str(), value, nullptr};
            result = api.command(handle, command);
        } else if (initialized) {
            result = api.setPropertyString(handle, "glsl-shaders", value);
        } else {
            result = api.setOptionString(handle, name.c_str(), value);
        }
        if (result < 0) {
            errors[index / 2] = api.errorText(result);
            success = false;
        }
    }
    return success;
}

static bool hasReservedFilterLabel(MpvApi &api, mpv_handle *handle, const char *property) {
    mpv_node filters{};
    if (api.getProperty(handle, property, MPV_FORMAT_NODE, &filters) < 0) {
        throw std::runtime_error("Unable to inspect mpv filter labels.");
    }
    bool reserved = false;
    if (filters.format == MPV_FORMAT_NODE_ARRAY) {
        for (int i = 0; i < filters.u.list->num && !reserved; ++i) {
            const auto &filter = filters.u.list->values[i];
            if (filter.format != MPV_FORMAT_NODE_MAP) continue;
            for (int j = 0; j < filter.u.list->num; ++j) {
                const auto &value = filter.u.list->values[j];
                if (std::strcmp(filter.u.list->keys[j], "label") == 0 &&
                    value.format == MPV_FORMAT_STRING && std::string_view(value.u.string).substr(0, 6) == "nuvio-") {
                    reserved = true;
                    break;
                }
            }
        }
    }
    api.freeNodeContents(&filters);
    return reserved;
}

static std::vector<std::string> readMpvShaderPaths(MpvApi &api, mpv_handle *handle) {
    mpv_node shaders{};
    if (api.getProperty(handle, "glsl-shaders", MPV_FORMAT_NODE, &shaders) < 0) {
        throw std::runtime_error("Unable to read mpv shader paths.");
    }
    std::vector<std::string> paths;
    if (shaders.format == MPV_FORMAT_NODE_ARRAY) {
        for (int i = 0; i < shaders.u.list->num; ++i) {
            const auto &path = shaders.u.list->values[i];
            if (path.format == MPV_FORMAT_STRING) paths.emplace_back(path.u.string);
        }
    }
    api.freeNodeContents(&shaders);
    return paths;
}

// Only the app's validated bundle may supply the Windows SVP runtime. Failures are retryable.
static std::mutex svpRuntimeMutex;
static std::wstring svpRuntimeDirectory;
static HMODULE svpScriptModule = nullptr;
static DLL_DIRECTORY_COOKIE svpDllDirectory = nullptr;

static bool ensureVapourSynthLoadedLocked() {
    if (svpScriptModule) return true;
    if (svpRuntimeDirectory.empty()) return false;
    const std::wstring scriptPath = svpRuntimeDirectory + L"\\VSScript.dll";
    SetEnvironmentVariableW(L"VSSCRIPT_PATH", scriptPath.c_str());
    // VSScript loads Python dynamically; Python extensions also need this search directory.
    if (!svpDllDirectory) svpDllDirectory = AddDllDirectory(svpRuntimeDirectory.c_str());
    SetDllDirectoryW(svpRuntimeDirectory.c_str());
    HMODULE module = LoadLibraryExW(scriptPath.c_str(), nullptr, LOAD_WITH_ALTERED_SEARCH_PATH);
    if (!module) return false;
    using getVSScriptAPI_fn = const void *(*)(int);
    auto getAPI = reinterpret_cast<getVSScriptAPI_fn>(GetProcAddress(module, "getVSScriptAPI"));
    if (!getAPI || !getAPI(4 << 16)) {
        FreeLibrary(module);
        return false;
    }
    svpScriptModule = module;
    return true;
}

static bool ensureVapourSynthLoaded() {
    std::lock_guard<std::mutex> lock(svpRuntimeMutex);
    return ensureVapourSynthLoadedLocked();
}

static void logSvpEvent(const char *msg) {
    wchar_t appPath[MAX_PATH] = {0};
    if (SUCCEEDED(SHGetFolderPathW(NULL, CSIDL_APPDATA, NULL, 0, appPath))) {
        std::wstring logFile = std::wstring(appPath) + L"\\NuvioCodeineXO\\svp.log";
        FILE *f = _wfopen(logFile.c_str(), L"a, ccs=UTF-8");
        if (f) {
            fwprintf(f, L"%S\n", msg);
            fclose(f);
        }
    }
}

// Bound mpv's read-ahead independently of the engine's disk cache.
// The resume window is a deliberately small cap used only while a
// mid-file resume has not yet completed its initial seek (see
// promoteResumeCache).

class WindowsMpvWebPlayer;
LRESULT CALLBACK messageWindowProc(HWND hwnd, UINT message, WPARAM wParam, LPARAM lParam);
LRESULT CALLBACK containerWindowProc(HWND hwnd, UINT message, WPARAM wParam, LPARAM lParam);

void registerWindowClasses() {
    static std::once_flag once;
    std::call_once(once, []() {
        WNDCLASSEXW messageClass = {};
        messageClass.cbSize = sizeof(messageClass);
        messageClass.lpfnWndProc = messageWindowProc;
        messageClass.hInstance = gModule;
        messageClass.lpszClassName = kMessageWindowClass;
        RegisterClassExW(&messageClass);

        WNDCLASSEXW containerClass = {};
        containerClass.cbSize = sizeof(containerClass);
        containerClass.style = CS_DBLCLKS;
        containerClass.lpfnWndProc = containerWindowProc;
        containerClass.hInstance = gModule;
        containerClass.hbrBackground = (HBRUSH)GetStockObject(BLACK_BRUSH);
        containerClass.lpszClassName = kContainerWindowClass;
        RegisterClassExW(&containerClass);
    });
}

std::mutex gWebView2WarmupMutex;
std::condition_variable gWebView2WarmupCv;
std::thread gWebView2WarmupThread;
DWORD gWebView2WarmupThreadId = 0;
bool gWebView2WarmupStarted = false;
bool gWebView2WarmupReady = false;
bool gWebView2WarmupSucceeded = false;

void notifyWebView2WarmupReady(bool succeeded) {
    {
        std::lock_guard<std::mutex> lock(gWebView2WarmupMutex);
        if (!gWebView2WarmupReady) {
            gWebView2WarmupReady = true;
            gWebView2WarmupSucceeded = succeeded;
        }
    }
    gWebView2WarmupCv.notify_all();
}

void runWebView2WarmupThread(std::string controlsUrl) {
    {
        std::lock_guard<std::mutex> lock(gWebView2WarmupMutex);
        gWebView2WarmupThreadId = GetCurrentThreadId();
    }
    gWebView2WarmupCv.notify_all();

    MSG queueProbe = {};
    PeekMessageW(&queueProbe, nullptr, WM_USER, WM_USER, PM_NOREMOVE);

    bool didOleInitialize = false;
    ComPtr<ICoreWebView2Environment> environment;
    ComPtr<ICoreWebView2Controller> controller;
    ComPtr<ICoreWebView2> webView;
    EventRegistrationToken messageToken = {};
    EventRegistrationToken navigationToken = {};

    HRESULT oleResult = OleInitialize(nullptr);
    didOleInitialize = SUCCEEDED(oleResult);
    if (FAILED(oleResult)) {
        notifyWebView2WarmupReady(false);
        return;
    }

    // An exception escaping this thread would terminate the process.
    std::wstring userDataDir;
    try {
        userDataDir = webViewUserDataDirectory();
    } catch (...) {
        notifyWebView2WarmupReady(false);
        OleUninitialize();
        return;
    }
    HRESULT envCallResult = CreateCoreWebView2EnvironmentWithOptions(
        nullptr,
        userDataDir.c_str(),
        nullptr,
        Callback<ICoreWebView2CreateCoreWebView2EnvironmentCompletedHandler>(
            [&](HRESULT envResult, ICoreWebView2Environment *createdEnvironment) -> HRESULT {
                if (FAILED(envResult) || !createdEnvironment) {
                    notifyWebView2WarmupReady(false);
                    PostQuitMessage(0);
                    return S_OK;
                }

                environment = createdEnvironment;
                HRESULT controllerCallResult = createdEnvironment->CreateCoreWebView2Controller(
                    HWND_MESSAGE,
                    Callback<ICoreWebView2CreateCoreWebView2ControllerCompletedHandler>(
                        [&](HRESULT controllerResult, ICoreWebView2Controller *createdController) -> HRESULT {
                            if (FAILED(controllerResult) || !createdController) {
                                notifyWebView2WarmupReady(false);
                                PostQuitMessage(0);
                                return S_OK;
                            }

                            controller = createdController;
                            controller->put_IsVisible(FALSE);
                            createdController->get_CoreWebView2(&webView);
                            if (!webView) {
                                notifyWebView2WarmupReady(false);
                                PostQuitMessage(0);
                                return S_OK;
                            }

                            webView->add_WebMessageReceived(
                                Callback<ICoreWebView2WebMessageReceivedEventHandler>(
                                    [&](ICoreWebView2 *, ICoreWebView2WebMessageReceivedEventArgs *args) -> HRESULT {
                                        if (!args) return S_OK;
                                        PWSTR messageJson = nullptr;
                                        if (SUCCEEDED(args->get_WebMessageAsJson(&messageJson)) && messageJson) {
                                            std::wstring message(messageJson);
                                            CoTaskMemFree(messageJson);
                                            if (message.find(L"controlsReady") != std::wstring::npos) {
                                                notifyWebView2WarmupReady(true);
                                            }
                                        }
                                        return S_OK;
                                    }
                                ).Get(),
                                &messageToken
                            );

                            webView->add_NavigationCompleted(
                                Callback<ICoreWebView2NavigationCompletedEventHandler>(
                                    [&](ICoreWebView2 *, ICoreWebView2NavigationCompletedEventArgs *args) -> HRESULT {
                                        BOOL navigationSucceeded = FALSE;
                                        if (args) {
                                            args->get_IsSuccess(&navigationSucceeded);
                                        }
                                        notifyWebView2WarmupReady(navigationSucceeded == TRUE);
                                        return S_OK;
                                    }
                                ).Get(),
                                &navigationToken
                            );

                            std::wstring url = toWide(controlsUrl);
                            HRESULT navigateResult = webView->Navigate(url.c_str());
                            if (FAILED(navigateResult)) {
                                notifyWebView2WarmupReady(false);
                                PostQuitMessage(0);
                            }
                            return S_OK;
                        }
                    ).Get()
                );
                if (FAILED(controllerCallResult)) {
                    notifyWebView2WarmupReady(false);
                    PostQuitMessage(0);
                }
                return S_OK;
            }
        ).Get()
    );
    if (FAILED(envCallResult)) {
        notifyWebView2WarmupReady(false);
    } else {
        MSG msg = {};
        while (GetMessageW(&msg, nullptr, 0, 0) > 0) {
            TranslateMessage(&msg);
            DispatchMessageW(&msg);
        }
    }

    if (webView && messageToken.value != 0) {
        webView->remove_WebMessageReceived(messageToken);
    }
    if (webView && navigationToken.value != 0) {
        webView->remove_NavigationCompleted(navigationToken);
    }
    if (controller) {
        controller->Close();
        controller.Reset();
    }
    webView.Reset();
    environment.Reset();
    if (didOleInitialize) {
        OleUninitialize();
    }
}

bool startWebView2Warmup(const std::string &controlsUrl) {
    {
        std::lock_guard<std::mutex> lock(gWebView2WarmupMutex);
        if (!gWebView2WarmupStarted) {
            gWebView2WarmupStarted = true;
            gWebView2WarmupReady = false;
            gWebView2WarmupSucceeded = false;
            gWebView2WarmupThread = std::thread(runWebView2WarmupThread, controlsUrl);
        }
    }

    std::unique_lock<std::mutex> waitLock(gWebView2WarmupMutex);
    bool completed = gWebView2WarmupCv.wait_for(
        waitLock,
        std::chrono::seconds(5),
        []() { return gWebView2WarmupReady; }
    );
    if (!completed) return false;
    return gWebView2WarmupSucceeded;
}

void stopWebView2Warmup() {
    std::thread threadToJoin;
    DWORD threadId = 0;
    {
        std::unique_lock<std::mutex> lock(gWebView2WarmupMutex);
        if (!gWebView2WarmupStarted) return;
        gWebView2WarmupCv.wait_for(
            lock,
            std::chrono::seconds(1),
            []() { return gWebView2WarmupThreadId != 0; }
        );
        threadId = gWebView2WarmupThreadId;
    }

    if (threadId != 0) {
        PostThreadMessageW(threadId, WM_QUIT, 0, 0);
    }

    {
        std::lock_guard<std::mutex> lock(gWebView2WarmupMutex);
        if (gWebView2WarmupThread.joinable()) {
            threadToJoin = std::move(gWebView2WarmupThread);
        }
    }
    if (threadToJoin.joinable()) {
        threadToJoin.join();
    }

    {
        std::lock_guard<std::mutex> lock(gWebView2WarmupMutex);
        gWebView2WarmupStarted = false;
        gWebView2WarmupReady = false;
        gWebView2WarmupSucceeded = false;
        gWebView2WarmupThreadId = 0;
    }
}

// Thumbfast-style seek previews (after po5/thumbfast): a second, headless libmpv instance opens the
// playing stream paused, with a tiny demuxer cache and no audio or subtitles, keyframe-seeks to each
// hovered time and hands back one small frame. Nothing is generated ahead of time; the controls prewarm the
// instance (open only, no frame) once playback is under way, so the first hover skips the stream open.
// Only the newest hovered time is kept, so fast scrubbing never queues.
class SeekThumbnailer : public std::enable_shared_from_this<SeekThumbnailer> {
public:
    struct Source {
        std::string url;
        std::string loadOptions;   // Per-file loadfile options (HLS), comma-joined.
        std::string headerFields;  // Escaped http-header-fields value, as the main player sets it.
        bool setUserAgent = false;
        bool hdr = false;          // The main player reports PQ or HLG; the instance also checks for itself.
    };
    // finalFrame: no exact pass will replace this frame for positionMs.
    using FrameCallback = std::function<void(long long positionMs, const std::string &jpegBase64, int width, int height,
        bool finalFrame)>;

    // Wide enough for the Large tile (280 layout px) on a 150% display without upscaling.
    static constexpr int kThumbWidth = 480;
    // Drops the video decoder (its full-size frame pool) after this long without a hover; the stream stays
    // open so the next hover needs no reconnect or probe.
    static constexpr auto kIdleReleaseDecoder = std::chrono::seconds(30);
    // Unloads the stream (closing its connection) after this long without a hover.
    static constexpr auto kIdleUnload = std::chrono::minutes(10);
    // A source that failed to open is tried again on a hover after this long.
    static constexpr auto kRetryAfterFailure = std::chrono::seconds(10);
    // A keyframe this close to the hovered time is shown as final (the controls round hovers to whole seconds).
    static constexpr double kExactSkipMs = 1000.0;

    explicit SeekThumbnailer(FrameCallback onFrame) : onFrame(std::move(onFrame)) {}

    void request(const Source &source, long long positionMs) {
        {
            std::lock_guard<std::mutex> lock(mutex);
            if (stopped) return;
            target = source;
            targetMs = std::max(0LL, positionMs);
            ++requestSerial;
            if (!worker.joinable()) {
                auto self = shared_from_this();
                worker = std::thread([self]() { self->run(); });
            }
        }
        wake();
    }

    // Opens the stream at positionMs without delivering a frame. Ignored once hovers target the same source.
    void prewarm(const Source &source, long long positionMs) {
        {
            std::lock_guard<std::mutex> lock(mutex);
            if (stopped) return;
            if (target.url == source.url) return;
            target = source;
            targetMs = -1;
            prewarmMs = std::max(0LL, positionMs);
            ++requestSerial;
            if (!worker.joinable()) {
                auto self = shared_from_this();
                worker = std::thread([self]() { self->run(); });
            }
        }
        wake();
    }

    // Bounded like the player's own shutdown: a decoder stuck on a dead connection is detached, and
    // the thread keeps this object alive through its own reference until it returns.
    void stop() {
        std::thread thread;
        {
            std::lock_guard<std::mutex> lock(mutex);
            if (stopped) return;
            stopped = true;
            thread = std::move(worker);
        }
        wake();
        if (!thread.joinable()) return;
        const auto deadline = std::chrono::steady_clock::now() + std::chrono::milliseconds(kShutdownJoinTimeoutMs);
        while (!workerDone.load() && std::chrono::steady_clock::now() < deadline) {
            std::this_thread::sleep_for(std::chrono::milliseconds(10));
        }
        if (workerDone.load()) thread.join();
        else thread.detach();
    }

private:
    FrameCallback onFrame;
    std::mutex mutex;
    bool stopped = false;
    Source target;
    long long targetMs = -1;
    long long prewarmMs = -1;
    unsigned long long requestSerial = 0;
    std::thread worker;
    std::atomic_bool workerDone = false;
    std::mutex handleMutex;
    mpv_handle *handle = nullptr;

    void wake() {
        std::lock_guard<std::mutex> lock(handleMutex);
        if (handle && mpvApi().wakeup) mpvApi().wakeup(handle);
    }

    bool isStopped() {
        std::lock_guard<std::mutex> lock(mutex);
        return stopped;
    }

    long long currentTargetMs() {
        std::lock_guard<std::mutex> lock(mutex);
        return targetMs;
    }

    static void setOption(MpvApi &api, mpv_handle *h, const char *name, const char *value) {
        api.setOptionString(h, name, value);
    }

    void run() {
        const HRESULT comResult = CoInitializeEx(nullptr, COINIT_MULTITHREADED);
        try {
            runLoop();
        } catch (...) {
        }
        if (SUCCEEDED(comResult)) CoUninitialize();
        workerDone.store(true);
    }

    void runLoop() {
        MpvApi &api = mpvApi();
        mpv_handle *h = api.create();
        if (!h) return;
        // Same option set thumbfast passes to its mpv subprocess, minus the encoder: frames are read
        // back with screenshot-raw instead of being written to a temp file.
        setOption(api, h, "config", "no");
        setOption(api, h, "load-scripts", "no");
        setOption(api, h, "osc", "no");
        setOption(api, h, "ytdl", "no");
        setOption(api, h, "terminal", "no");
        setOption(api, h, "msg-level", "all=no");
        setOption(api, h, "idle", "yes");
        setOption(api, h, "pause", "yes");
        setOption(api, h, "keep-open", "always");
        setOption(api, h, "vo", "null");
        setOption(api, h, "ao", "null");
        setOption(api, h, "audio", "no");
        setOption(api, h, "sub", "no");
        setOption(api, h, "hr-seek", "no");
        // Copy-back hardware decoding keeps 4K HEVC/AV1 hovers off the CPU (vo=null has no GPU interop);
        // mpv falls back to software for codecs the GPU cannot decode.
        setOption(api, h, "hwdec", "auto-copy");
        setOption(api, h, "vd-lavc-skiploopfilter", "all");
        setOption(api, h, "vd-lavc-fast", "yes");
        // Auto threads: an exact seek decodes every frame since the last keyframe, and 2 threads made that
        // ~2.3x slower on 4K HEVC. The decoder only runs while a hover is being answered.
        setOption(api, h, "vd-lavc-threads", "0");
        setOption(api, h, "sws-scaler", "fast-bilinear");
        setOption(api, h, "cache", "no");
        setOption(api, h, "demuxer-readahead-secs", "0");
        setOption(api, h, "demuxer-max-bytes", "1MiB");
        setOption(api, h, "demuxer-max-back-bytes", "0");
        setOption(api, h, "force-seekable", "yes");
        setOption(api, h, "network-timeout", "15");
        setOption(api, h, "stream-lavf-o",
            "reconnect=1,reconnect_streamed=1,reconnect_on_network_error=1,reconnect_delay_max=4,"
            // Keep-alive: each hover is a range request, and a new TLS connection per seek dominates on slow hosts.
            "multiple_requests=1");
        setOption(api, h, "media-controls", "no");
        if (api.initialize(h) < 0) {
            api.terminateDestroy(h);
            return;
        }
        {
            std::lock_guard<std::mutex> lock(handleMutex);
            handle = h;
        }

        std::string loadedUrl;
        std::string failedUrl;
        auto failedAt = std::chrono::steady_clock::now();
        unsigned long long failedSerial = 0;
        unsigned long long idleSerial = 0;
        unsigned long long releasedSerial = 0;
        unsigned long long seenSerial = 0;
        auto lastActivity = std::chrono::steady_clock::now();
        bool loaded = false;
        bool decoderReleased = false;
        bool toneMapped = false;
        bool hdrChecked = false;
        bool skipNextFrame = false;
        bool seeking = false;
        // Two stages, as in thumbfast: a keyframe seek answers fast, then an exact seek replaces it unless the
        // cursor has moved on. Sources with sparse keyframes would otherwise show a frame from seconds earlier.
        bool exactSeek = false;
        bool exactDone = false;
        long long lastMs = -1;
        auto seekStarted = std::chrono::steady_clock::now();
        const auto issueSeek = [&](long long ms, bool exact) {
            const std::string seconds = std::to_string((double)ms / 1000.0);
            const char *seekCommand[] = {"seek", seconds.c_str(), exact ? "absolute+exact" : "absolute+keyframes", nullptr};
            if (api.command(h, seekCommand) < 0) return;
            seeking = true;
            exactSeek = exact;
            exactDone = false;
            lastMs = ms;
            seekStarted = std::chrono::steady_clock::now();
        };

        bool shutdown = false;
        const auto handleEvent = [&](mpv_event *event) {
            if (event && event->event_id == MPV_EVENT_SHUTDOWN) {
                shutdown = true;
            } else if (event && event->event_id == MPV_EVENT_FILE_LOADED) {
                loaded = true;
            } else if (event && event->event_id == MPV_EVENT_VIDEO_RECONFIG) {
                // HDR is also detected here: the main player may not know it yet when the first hover opens
                // the stream. video-params are the decoder's, so tone mapping does not change them.
                // Checked once per open: changing vf reconfigures again, and a missing zimg must not loop.
                if (!hdrChecked) {
                    hdrChecked = true;
                    if (!toneMapped && isHdr(api, h)) {
                        toneMapped = setFilter(api, h, true);
                        // The frame now in flight was filtered without tone mapping; the exact seek replaces it.
                        skipNextFrame = toneMapped;
                    }
                }
            } else if (event && event->event_id == MPV_EVENT_PLAYBACK_RESTART) {
                if (seeking) {
                    seeking = false;
                    if (lastMs < 0) {
                        // Prewarm open or decoder reactivation: no hovered time to answer.
                        skipNextFrame = false;
                        exactDone = true;
                    } else if (skipNextFrame) {
                        skipNextFrame = false;
                        exactDone = false;
                    } else {
                        exactDone = exactSeek;
                        // A keyframe that landed close to the hovered time needs no exact pass: on sparse-keyframe
                        // sources that pass decodes for seconds and only swaps in a near-identical frame.
                        double landedSeconds = 0.0;
                        if (!exactSeek && lastMs == currentTargetMs() &&
                            api.getProperty(h, "time-pos", MPV_FORMAT_DOUBLE, &landedSeconds) >= 0 &&
                            std::isfinite(landedSeconds) &&
                            std::fabs(landedSeconds * 1000.0 - (double)lastMs) <= kExactSkipMs) {
                            exactDone = true;
                        }
                        // Delivered even when the cursor has moved on: while scrubbing it is the live preview,
                        // and the controls drop it once the cursor has come to rest elsewhere.
                        deliverFrame(api, h, lastMs, exactDone);
                    }
                }
            } else if (event && event->event_id == MPV_EVENT_END_FILE && event->data) {
                auto *endFile = static_cast<mpv_event_end_file *>(event->data);
                if (endFile->reason == MPV_END_FILE_REASON_ERROR && !loadedUrl.empty()) {
                    // Retried on a later hover once kRetryAfterFailure has passed, not in a loop.
                    failedUrl = loadedUrl;
                    failedAt = std::chrono::steady_clock::now();
                    failedSerial = seenSerial;
                    loadedUrl.clear();
                    loaded = false;
                    seeking = false;
                }
            }
        };

        while (!isStopped()) {
            handleEvent(api.waitEvent(h, 0.5));
            if (shutdown) break;

            Source source;
            long long wantedMs = -1;
            long long warmMs = -1;
            unsigned long long serial = 0;
            {
                std::lock_guard<std::mutex> lock(mutex);
                source = target;
                wantedMs = targetMs;
                warmMs = prewarmMs;
                serial = requestSerial;
            }
            const auto now = std::chrono::steady_clock::now();
            if (serial != seenSerial) {
                seenSerial = serial;
                lastActivity = now;
            }
            if (source.url.empty() || (wantedMs < 0 && warmMs < 0)) continue;

            if (!loadedUrl.empty() && !seeking && now - lastActivity > kIdleUnload) {
                // Long idle: drop the stream's connection too; the next hover reopens it.
                const char *stopCommand[] = {"stop", nullptr};
                api.command(h, stopCommand);
                loadedUrl.clear();
                loaded = false;
                decoderReleased = false;
                api.setPropertyString(h, "vid", "auto");
                idleSerial = seenSerial;
                continue;
            }
            if (loaded && !decoderReleased && !seeking && now - lastActivity > kIdleReleaseDecoder) {
                // Idle: free the decoder's frames but keep the stream open for the next hover.
                api.setPropertyString(h, "vid", "no");
                decoderReleased = true;
                releasedSerial = seenSerial;
                continue;
            }

            if (source.url != loadedUrl) {
                if (seenSerial == idleSerial) continue;
                if (source.url == failedUrl &&
                    (seenSerial == failedSerial || now - failedAt < kRetryAfterFailure)) continue;
                if (decoderReleased) {
                    api.setPropertyString(h, "vid", "auto");
                    decoderReleased = false;
                }
                // A prewarm opens at the playback position and answers no hover (lastMs -1).
                toneMapped = openSource(api, h, source, wantedMs >= 0 ? wantedMs : warmMs);
                hdrChecked = false;
                skipNextFrame = false;
                loadedUrl = source.url;
                loaded = false;
                seeking = true;
                exactSeek = false;
                exactDone = false;
                lastMs = wantedMs;
                seekStarted = now;
                continue;
            }
            if (wantedMs < 0) {
                if (seeking && now - seekStarted > std::chrono::seconds(15)) seeking = false;
                continue;
            }
            if (decoderReleased && loaded && !seeking) {
                // Only a hover made after the release brings the decoder back: the last hovered time stays in
                // wantedMs, and re-answering it would seek (a new range request) every time the idle check fires.
                if (seenSerial == releasedSerial) continue;
                // Re-enabling the track queues a refresh seek at the old position; the seek issued right after
                // (below, since lastMs differs or is reset) replaces it before it can land.
                api.setPropertyString(h, "vid", "auto");
                decoderReleased = false;
                lastMs = -1;
            }
            // A new hover supersedes a slow exact seek at once; mpv drops the older seek. Keyframe seeks are left
            // to land: cancelling them on every move starves a slow stream of frames until the cursor stops.
            // Restart events already queued belong to the old seek: take them first so one is not credited to
            // the new seek.
            if (seeking && exactSeek && loaded && wantedMs != lastMs) {
                for (mpv_event *pending = api.waitEvent(h, 0);
                     pending && pending->event_id != MPV_EVENT_NONE && !shutdown;
                     pending = api.waitEvent(h, 0)) {
                    handleEvent(pending);
                }
                if (shutdown) break;
                if (loaded) issueSeek(wantedMs, false);
                continue;
            }
            if (seeking) {
                // A seek that never lands (dead range request) must not block later hovers forever.
                if (now - seekStarted > std::chrono::seconds(15)) {
                    seeking = false;
                    exactDone = true;  // Do not retry a refinement that timed out; the next hover starts over.
                }
                continue;
            }
            if (!loaded) continue;
            if (wantedMs != lastMs) {
                issueSeek(wantedMs, false);
            } else if (!exactDone) {
                // No rest delay: a hover that moves on supersedes this exact seek at once (above).
                issueSeek(wantedMs, true);
            }
        }

        {
            std::lock_guard<std::mutex> lock(handleMutex);
            handle = nullptr;
        }
        api.terminateDestroy(h);
    }

    static bool isHdr(MpvApi &api, mpv_handle *h) {
        char *gamma = nullptr;
        if (api.getProperty(h, "video-params/gamma", MPV_FORMAT_STRING, &gamma) < 0 || !gamma) return false;
        const std::string value = gamma;
        api.freeValue(gamma);
        return value == "pq" || value == "hlg";
    }

    // Returns whether tone mapping is in place. Scaling comes first so the float conversion runs on a
    // thumbnail, not a 4K frame.
    static bool setFilter(MpvApi &api, mpv_handle *h, bool hdr) {
        const std::string scale = "scale=w=" + std::to_string(kThumbWidth) + ":h=-2";
        if (hdr) {
            const std::string toneMapped = scale +
                ",zscale=transfer=linear:npl=100,format=gbrpf32le,zscale=primaries=bt709,"
                "tonemap=tonemap=hable:desat=0,zscale=transfer=bt709:matrix=bt709:range=tv,format=yuv420p";
            // Fails up front when this libmpv's FFmpeg lacks zimg; plain scaling stays in place then.
            if (api.setPropertyString(h, "vf", toneMapped.c_str()) >= 0) return true;
        }
        api.setPropertyString(h, "vf", scale.c_str());
        return false;
    }

    // Returns whether tone mapping is in place.
    static bool openSource(MpvApi &api, mpv_handle *h, const Source &source, long long startMs) {
        api.setPropertyString(h, "http-header-fields", source.headerFields.c_str());
        if (source.setUserAgent) {
            api.setPropertyString(h, "user-agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36");
        }
        const bool toneMapped = setFilter(api, h, source.hdr);

        char start[64];
        std::snprintf(start, sizeof(start), "start=%.3f", (double)startMs / 1000.0);
        std::string options = start;
        if (!source.loadOptions.empty()) options += "," + source.loadOptions;
        const char *loadCommand[] = {"loadfile", source.url.c_str(), "replace", "-1", options.c_str(), nullptr};
        api.command(h, loadCommand);
        return toneMapped;
    }

    void deliverFrame(MpvApi &api, mpv_handle *h, long long positionMs, bool finalFrame) {
        mpv_node args[2]{};
        args[0].format = MPV_FORMAT_STRING;
        args[0].u.string = const_cast<char *>("screenshot-raw");
        args[1].format = MPV_FORMAT_STRING;
        args[1].u.string = const_cast<char *>("video");
        mpv_node_list list{2, args, nullptr};
        mpv_node command{};
        command.format = MPV_FORMAT_NODE_ARRAY;
        command.u.list = &list;
        mpv_node result{};
        if (api.commandNode(h, &command, &result) < 0) return;

        int64_t width = 0, height = 0, stride = 0;
        std::string format;
        mpv_byte_array *pixels = nullptr;
        if (result.format == MPV_FORMAT_NODE_MAP && result.u.list) {
            for (int i = 0; i < result.u.list->num; ++i) {
                const mpv_node &value = result.u.list->values[i];
                const std::string key = result.u.list->keys[i];
                if (key == "w" && value.format == MPV_FORMAT_INT64) width = value.u.int64;
                else if (key == "h" && value.format == MPV_FORMAT_INT64) height = value.u.int64;
                else if (key == "stride" && value.format == MPV_FORMAT_INT64) stride = value.u.int64;
                else if (key == "format" && value.format == MPV_FORMAT_STRING && value.u.string) format = value.u.string;
                else if (key == "data" && value.format == MPV_FORMAT_BYTE_ARRAY) pixels = value.u.ba;
            }
        }
        std::string jpeg;
        // screenshot-raw defaults to bgr0, which WIC reads as 32bppBGR.
        if (format == "bgr0" && pixels && pixels->data && width > 0 && height > 0 && stride >= width * 4 &&
            pixels->size >= (size_t)(stride * height)) {
            jpeg = encodeJpeg(static_cast<const BYTE *>(pixels->data), (UINT)width, (UINT)height, (UINT)stride);
        }
        api.freeNodeContents(&result);
        if (!jpeg.empty() && !isStopped()) onFrame(positionMs, base64(jpeg), (int)width, (int)height, finalFrame);
    }

    static std::string encodeJpeg(const BYTE *pixels, UINT width, UINT height, UINT stride) {
        ComPtr<IWICImagingFactory> factory;
        if (FAILED(CoCreateInstance(CLSID_WICImagingFactory, nullptr, CLSCTX_INPROC_SERVER, IID_PPV_ARGS(&factory)))) return {};
        ComPtr<IStream> stream;
        if (FAILED(CreateStreamOnHGlobal(nullptr, TRUE, &stream))) return {};
        ComPtr<IWICBitmapEncoder> encoder;
        if (FAILED(factory->CreateEncoder(GUID_ContainerFormatJpeg, nullptr, &encoder))) return {};
        if (FAILED(encoder->Initialize(stream.Get(), WICBitmapEncoderNoCache))) return {};
        ComPtr<IWICBitmapFrameEncode> frame;
        ComPtr<IPropertyBag2> properties;
        if (FAILED(encoder->CreateNewFrame(&frame, &properties))) return {};
        if (properties) {
            PROPBAG2 option{};
            option.pstrName = const_cast<LPOLESTR>(L"ImageQuality");
            VARIANT quality;
            std::memset(&quality, 0, sizeof(quality));
            quality.vt = VT_R4;
            quality.fltVal = 0.85f;
            properties->Write(1, &option, &quality);
        }
        if (FAILED(frame->Initialize(properties.Get())) || FAILED(frame->SetSize(width, height))) return {};
        WICPixelFormatGUID pixelFormat = GUID_WICPixelFormat24bppBGR;
        if (FAILED(frame->SetPixelFormat(&pixelFormat))) return {};
        ComPtr<IWICBitmap> bitmap;
        if (FAILED(factory->CreateBitmapFromMemory(width, height, GUID_WICPixelFormat32bppBGR, stride, stride * height,
                const_cast<BYTE *>(pixels), &bitmap))) return {};
        // WriteSource converts 32bppBGR to the encoder's 24bppBGR.
        if (FAILED(frame->WriteSource(bitmap.Get(), nullptr)) || FAILED(frame->Commit()) || FAILED(encoder->Commit())) return {};

        LARGE_INTEGER zero{};
        ULARGE_INTEGER size{};
        if (FAILED(stream->Seek(zero, STREAM_SEEK_CUR, &size))) return {};
        HGLOBAL memory = nullptr;
        if (FAILED(GetHGlobalFromStream(stream.Get(), &memory)) || !memory) return {};
        const void *bytes = GlobalLock(memory);
        if (!bytes) return {};
        std::string result(static_cast<const char *>(bytes), (size_t)size.QuadPart);
        GlobalUnlock(memory);
        return result;
    }

    static std::string base64(const std::string &bytes) {
        static const char table[] = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
        std::string out;
        out.reserve((bytes.size() + 2) / 3 * 4);
        size_t i = 0;
        for (; i + 2 < bytes.size(); i += 3) {
            const uint32_t n = ((uint8_t)bytes[i] << 16) | ((uint8_t)bytes[i + 1] << 8) | (uint8_t)bytes[i + 2];
            out.push_back(table[(n >> 18) & 63]);
            out.push_back(table[(n >> 12) & 63]);
            out.push_back(table[(n >> 6) & 63]);
            out.push_back(table[n & 63]);
        }
        if (i < bytes.size()) {
            uint32_t n = (uint8_t)bytes[i] << 16;
            if (i + 1 < bytes.size()) n |= (uint8_t)bytes[i + 1] << 8;
            out.push_back(table[(n >> 18) & 63]);
            out.push_back(table[(n >> 12) & 63]);
            out.push_back(i + 1 < bytes.size() ? table[(n >> 6) & 63] : '=');
            out.push_back('=');
        }
        return out;
    }
};

class WindowsMpvWebPlayer : public std::enable_shared_from_this<WindowsMpvWebPlayer> {
    struct InitializationState {
        std::mutex mutex;
        std::condition_variable cv;
        bool complete = false;
        std::string failure;
    };

public:
    // ClearKey keys for FFmpeg's DASH/MP4/HLS demuxers (see clearKeyLavfOptions), set before
    // initialize() starts the UI thread that reads it. Never logged.
    std::string lavfOptions;

    // For the Kotlin-side mpv property helper (WindowsMpvSubStyleHelper); replaces reading a fixed member offset.
    mpv_handle *mpvHandle() const { return mpv; }

    void initialize(
        HWND host,
        const std::string &sourceUrl,
        const std::string &audioUrl,
        const std::vector<std::string> &headerLines,
        bool playWhenReady,
        long long initialPositionMs,
        const std::string &controlsUrl,
        JavaVM *vm,
        int decoderPriority,
        bool nvidiaRtxSuperResolutionEnabled,
        bool nvidiaRtxHdrEnabled,
        std::vector<std::string> options,
        bool invalidConfig,
        jobject sink,
        jmethodID method,
        jmethodID logMethodId
    ) {
        if (!host || !IsWindow(host)) {
            throw std::runtime_error("Unable to resolve the AWT host HWND for native playback.");
        }

        javaVm = vm;
        eventSink = sink;
        eventMethod = method;
        logMethod = logMethodId;
        hostHwnd = host;
        customOptions = std::move(options);
        customConfigFallback = invalidConfig;

        auto initState = std::make_shared<InitializationState>();
        auto self = shared_from_this();
        uiThread = std::thread(
            [self, sourceUrl, audioUrl, headerLines, playWhenReady, initialPositionMs, controlsUrl, decoderPriority, nvidiaRtxSuperResolutionEnabled, nvidiaRtxHdrEnabled, initState]() {
                self->runNativeUiThread(sourceUrl, audioUrl, headerLines, playWhenReady, initialPositionMs, controlsUrl, decoderPriority, nvidiaRtxSuperResolutionEnabled, nvidiaRtxHdrEnabled, initState);
            }
        );

        std::unique_lock<std::mutex> lock(initState->mutex);
        initState->cv.wait(lock, [&]() { return initState->complete; });
        if (!initState->failure.empty()) {
            lock.unlock();
            if (uiThread.joinable()) {
                uiThread.join();
            }
            throw std::runtime_error(initState->failure);
        }
    }

    bool usedDefaultMpvConfig() const { return customConfigFallback; }

    std::string playbackStatsJson() {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv || stopping.load()) return {};
        auto &api = mpvApi();
        std::ostringstream out;
        out.imbue(std::locale::classic());
        out << '{';
        const auto quote = [&](const std::string &value) { out << '"' << jsonEscape(value) << '"'; };
        const auto stringProperty = [&](const char *name) {
            char *value = nullptr;
            if (api.getProperty(mpv, name, MPV_FORMAT_STRING, &value) < 0 || !value) return std::string{};
            std::string result(value);
            api.freeValue(value);
            return result;
        };
        const auto stringField = [&](const char *key, const std::string &value) {
            quote(key);
            out << ':';
            quote(value);
            out << ',';
        };
        const auto integer = [&](const char *name, int64_t fallback = 0) {
            int64_t value = 0;
            return api.getProperty(mpv, name, MPV_FORMAT_INT64, &value) >= 0 ? value : fallback;
        };
        const auto number = [&](const char *name) {
            double value = 0;
            return api.getProperty(mpv, name, MPV_FORMAT_DOUBLE, &value) >= 0 && std::isfinite(value) ? value : 0.0;
        };
        const auto dropCounter = [&](const char *key, const char *property, const char *legacy) {
            const auto value = integer(property, -1);
            const auto count = value >= 0 ? value : integer(legacy, -1);
            quote(key);
            out << ':';
            if (count >= 0) out << count;
            else out << "null";
            out << ',';
        };
        const auto member = [](const mpv_node &node, const char *key) -> const mpv_node * {
            if (node.format != MPV_FORMAT_NODE_MAP) return nullptr;
            for (int i = 0; i < node.u.list->num; ++i) {
                if (std::strcmp(node.u.list->keys[i], key) == 0) return &node.u.list->values[i];
            }
            return nullptr;
        };
        const auto filterChain = [&](const char *property) {
            quote(property);
            out << ':';
            mpv_node node{};
            if (api.getProperty(mpv, property, MPV_FORMAT_NODE, &node) < 0) {
                out << "null,";
                return;
            }
            out << '[';
            if (node.format == MPV_FORMAT_NODE_ARRAY) {
                for (int i = 0; i < node.u.list->num; ++i) {
                    const auto &filter = node.u.list->values[i];
                    const auto *name = member(filter, "name");
                    const auto *label = member(filter, "label");
                    const auto *enabled = member(filter, "enabled");
                    if (i) out << ',';
                    out << "{\"name\":";
                    quote(name && name->format == MPV_FORMAT_STRING ? name->u.string : "");
                    out << ",\"label\":";
                    quote(label && label->format == MPV_FORMAT_STRING ? label->u.string : "");
                    out << ",\"enabled\":" << (!enabled || enabled->format != MPV_FORMAT_FLAG || enabled->u.flag ? "true" : "false") << '}';
                }
            }
            out << "],";
            api.freeNodeContents(&node);
        };

        auto videoCodec = stringProperty("video-codec");
        if (videoCodec.empty()) videoCodec = stringProperty("video-format");
        stringField("videoCodec", videoCodec);
        stringField("videoDecoder", stringProperty("hwdec-current"));
        stringField("fileFormat", stringProperty("file-format"));
        const auto width = integer("video-params/w");
        const auto height = integer("video-params/h");
        stringField("videoResolution", width > 0 && height > 0 ? std::to_string(width) + "x" + std::to_string(height) : "");
        std::string color;
        for (const auto *property : {"video-params/pixelformat", "video-params/primaries", "video-params/gamma"}) {
            const auto value = stringProperty(property);
            if (value.empty()) continue;
            if (!color.empty()) color += " \xC2\xB7 ";
            color += value;
        }
        stringField("videoColor", color);
        stringField("videoGamma", stringProperty("video-params/gamma"));
        stringField("videoPrimaries", stringProperty("video-params/primaries"));
        // The rectangle mpv actually draws the video into: the OSD area minus its letterbox margins.
        const auto osdWidth = integer("osd-dimensions/w");
        const auto osdHeight = integer("osd-dimensions/h");
        const auto drawnWidth = osdWidth - integer("osd-dimensions/ml") - integer("osd-dimensions/mr");
        const auto drawnHeight = osdHeight - integer("osd-dimensions/mt") - integer("osd-dimensions/mb");
        stringField("outputResolution", drawnWidth > 0 && drawnHeight > 0 ? std::to_string(drawnWidth) + "x" + std::to_string(drawnHeight) : "");
        stringField("audioOutputDriver", stringProperty("current-ao"));
        stringField("audioOutputFormat", stringProperty("audio-out-params/format"));
        stringField("audioOutputChannels", stringProperty("audio-out-params/channels"));
        out << "\"dolbyVisionProfile\":" << integer("current-tracks/video/dolby-vision-profile")
            << ",\"fileSizeBytes\":" << integer("file-size") << ',';
        auto audioCodec = stringProperty("audio-codec-name");
        if (audioCodec.empty()) audioCodec = stringProperty("audio-codec");
        if (audioCodec.empty()) audioCodec = stringProperty("audio-format");
        stringField("audioCodec", audioCodec);
        stringField("audioChannels", stringProperty("audio-params/channels"));
        dropCounter("droppedFrames", "decoder-frame-drop-count", "drop-frame-count");
        dropCounter("voDroppedFrames", "frame-drop-count", "vo-drop-frame-count");
        const auto refresh = number("estimated-display-fps");
        out << "\"containerFps\":" << number("container-fps")
            << ",\"outputFps\":" << number("estimated-vf-fps")
            << ",\"displayFps\":" << (refresh > 0 ? refresh : number("display-fps"))
            << ",\"videoBitrateKbps\":" << integer("video-bitrate") / 1000
            << ",\"audioBitrateKbps\":" << integer("audio-bitrate") / 1000
            << ",\"audioSampleRateHz\":" << integer("audio-params/samplerate") << ',';
        int64_t cacheBytes = 0;
        int64_t cacheSpeed = 0;
        double cacheDuration = 0;
        mpv_node cache{};
        if (api.getProperty(mpv, "demuxer-cache-state", MPV_FORMAT_NODE, &cache) >= 0) {
            for (const auto *key : {"total-bytes", "fw-bytes", "file-cache-bytes"}) {
                const auto *value = member(cache, key);
                if (value && value->format == MPV_FORMAT_INT64 && value->u.int64 > 0) {
                    cacheBytes = value->u.int64;
                    break;
                }
            }
            const auto *rate = member(cache, "raw-input-rate");
            if (rate && rate->format == MPV_FORMAT_INT64) cacheSpeed = rate->u.int64;
            const auto *duration = member(cache, "cache-duration");
            if (duration && duration->format == MPV_FORMAT_DOUBLE && std::isfinite(duration->u.double_)) {
                cacheDuration = duration->u.double_;
            }
            api.freeNodeContents(&cache);
        }
        if (cacheDuration <= 0) cacheDuration = number("demuxer-cache-duration");
        if (cacheDuration <= 0) {
            const auto cacheTime = number("demuxer-cache-time");
            if (cacheTime > 0) cacheDuration = std::max(0.0, cacheTime - number("time-pos"));
        }
        if (cacheBytes <= 0) {
            const auto legacy = integer("cache-used");
            cacheBytes = legacy > 0 ? legacy * 1024 :
                static_cast<int64_t>(cacheDuration * static_cast<double>(integer("video-bitrate")) / 8.0);
        }
        if (cacheSpeed <= 0) cacheSpeed = integer("cache-speed");
        out << "\"cacheDurationSec\":" << cacheDuration
            << ",\"cacheUsedBytes\":" << cacheBytes << ",\"cacheSpeedBytes\":" << cacheSpeed << ',';

        out << "\"mpv\":{";
        for (const auto *option : {
            "scale", "cscale", "dscale", "tscale", "deband", "dither-depth", "tone-mapping",
            "linear-downscaling", "correct-downscaling", "sigmoid-upscaling",
            "hdr-compute-peak", "gamut-mapping-mode", "target-peak", "gpu-api",
        }) {
            stringField(option, stringProperty((std::string("options/") + option).c_str()));
        }
        stringField("currentVo", stringProperty("current-vo"));
        stringField("currentGpuContext", stringProperty("current-gpu-context"));
        out << "\"speedCorrection\":" << number("video-speed-correction") << ',';
        dropCounter("mistimedFrames", "mistimed-frame-count", "mistimed-frame-count");
        dropCounter("delayedFrames", "vo-delayed-frame-count", "vo-delayed-frame-count");
        out << "\"customOptions\":[";
        for (size_t i = 0; i < startupUserOptionNames.size(); ++i) {
            if (i) out << ',';
            quote(startupUserOptionNames[i]);
        }
        out << "],";
        filterChain("vf");
        filterChain("af");
        stringField("videoSync", stringProperty("options/video-sync"));
        stringField("interpolation", stringProperty("options/interpolation"));
        int displaySyncActive = 0;
        const int syncResult = api.getProperty(mpv, "display-sync-active", MPV_FORMAT_FLAG, &displaySyncActive);
        out << "\"displaySyncActive\":" << (syncResult < 0 ? "null" : displaySyncActive ? "true" : "false") << ',';
        stringField("svp", svpStatus);
        stringField("svpProfile", activeSvpScript.find("svp_anime.vpy") != std::string::npos ? "Anime" :
            activeSvpScript.find("svp_cinema.vpy") != std::string::npos ? "Cinema" : "");
        stringField("rtx", rtxStatus);
        stringField("nightMode", nightFilterStatus);
        std::string currentShaderError = shaderError;
        for (const auto &path : shaderReadFailures) {
            if (std::find(userShaderPaths.begin(), userShaderPaths.end(), path) != userShaderPaths.end() ||
                std::find(appliedBundledShaders.begin(), appliedBundledShaders.end(), path) != appliedBundledShaders.end()) {
                currentShaderError = "Could not read shader: " + path.substr(path.find_last_of("/\\") + 1);
                break;
            }
        }
        stringField("shaderError", currentShaderError);
        out << "\"shaders\":[";
        const auto paths = readMpvShaderPaths(api, mpv);
        for (size_t i = 0; i < paths.size(); ++i) {
            if (i) out << ',';
            quote(paths[i].substr(paths[i].find_last_of("/\\") + 1));
        }
        out << "]}}";
        return out.str();
    }

    // Waits a bounded time for a thread to finish, then gives up and detaches it. Shutdown must
    // always complete: a thread that never returns must not strand the player's windows alive.
    // Returns false when the thread was left running. The waiter takes ownership of the thread, so
    // the member is never left joinable: if the late thread drops the last reference to the player,
    // its destructor would otherwise destroy a joinable std::thread and call std::terminate.
    static bool joinOrDetach(std::thread &thread) {
        if (!thread.joinable()) return true;
        auto finished = std::make_shared<std::atomic_bool>(false);
        std::thread waiter([owned = std::move(thread), finished]() mutable {
            try {
                owned.join();
            } catch (...) {
                owned.detach();
            }
            finished->store(true);
        });
        const auto deadline = std::chrono::steady_clock::now() + std::chrono::milliseconds(kShutdownJoinTimeoutMs);
        while (!finished->load() && std::chrono::steady_clock::now() < deadline) {
            std::this_thread::sleep_for(std::chrono::milliseconds(10));
        }
        if (finished->load()) {
            waiter.join();
            return true;
        }
        waiter.detach();
        return false;
    }

    void shutdown() {
        if (shuttingDown.exchange(true)) {
            return;
        }

        // Hide the player's window immediately, asynchronously, before anything below can block.
        // If the UI thread has stopped pumping, the steps after this can stall and the window is
        // then never destroyed, leaving a zombie child sitting over the AWT host that swallows
        // every mouse and key event while video keeps playing. SWP_ASYNCWINDOWPOS posts rather
        // than sends, so it cannot block on the stalled thread.
        if (containerHwnd && IsWindow(containerHwnd)) {
            SetWindowPos(
                containerHwnd, nullptr, 0, 0, 0, 0,
                SWP_HIDEWINDOW | SWP_NOMOVE | SWP_NOSIZE | SWP_NOZORDER | SWP_NOACTIVATE | SWP_ASYNCWINDOWPOS
            );
        }

        sendUiTask([self = shared_from_this()]() {
            self->cleanupUiResources();
            // After a failed start the UI thread is gone and this runs inline on the caller's
            // thread; WM_QUIT belongs only in the player's own message loop.
            if (GetCurrentThreadId() == self->uiThreadId) PostQuitMessage(0);
        });

        std::shared_ptr<SeekThumbnailer> activeThumbnailer;
        {
            std::lock_guard<std::mutex> lock(thumbnailerMutex);
            activeThumbnailer = std::move(thumbnailer);
        }
        if (activeThumbnailer) activeThumbnailer->stop();

        stopping.store(true);
        {
            std::lock_guard<std::mutex> lock(mpvMutex);
            if (mpv) {
                if (!activeSvpLabel.empty()) {
                    changeFilterLocked("vf", "remove", "@" + activeSvpLabel);
                }
                if (mpvApi().wakeup) {
                    mpvApi().wakeup(mpv);
                }
            }
        }
        // Bounded: if a thread will not finish we detach rather than block dispose forever.
        const bool eventThreadDone = joinOrDetach(eventThread);
        {
            std::lock_guard<std::mutex> lock(mpvMutex);
            if (mpv) {
                mpvApi().terminateDestroy(mpv);
                mpv = nullptr;
            }
        }
        bool uiThreadDone = true;
        if (GetCurrentThreadId() != uiThreadId) {
            uiThreadDone = joinOrDetach(uiThread);
        } else if (uiThread.joinable()) {
            // Running on the UI thread itself: it exits once its loop sees WM_QUIT.
            uiThread.detach();
        }

        // A thread still running can yet send an event or log line; keep the JNI references valid
        // for it (one leaked global ref). The Kotlin side ignores events after release.
        if (!eventThreadDone || !uiThreadDone) return;

        if (eventSink) {
            bool didAttach = false;
            JNIEnv *env = jniEnvDidAttach(&didAttach);
            if (env) {
                env->DeleteGlobalRef(eventSink);
            }
            if (didAttach) {
                javaVm->DetachCurrentThread();
            }
            eventSink = nullptr;
        }
        eventMethod = nullptr;
        logMethod = nullptr;
        javaVm = nullptr;
    }

    void processUiTasks() {
        std::deque<std::function<void()>> tasks;
        {
            std::lock_guard<std::mutex> lock(uiTaskMutex);
            tasks.swap(uiTasks);
        }
        for (auto &task : tasks) {
            task();
        }
    }

    void onTimer() {
        if (shuttingDown.load()) return;
        recoverWebViewIfNeeded();
        layoutNativeSubviews();
        syncControlsIfDue();
        repeatControlsMemoryTrimIfDue();
    }

    // With the controls hidden nobody sees the seek bar or clock, so the page gets a tick every 2 s instead of
    // every 500 ms; a change in paused or loading (the buffering spinner) still goes out at once.
    void syncControlsIfDue() {
        if (!controlsHidden) {
            syncControls();
            return;
        }
        if (!webView || !controlsWebReady.load()) return;
        const bool stateChanged = isPaused() != lastSyncedPaused || isLoading() != lastSyncedLoading;
        if (stateChanged || GetTickCount64() - lastControlsSyncAt >= 2000) {
            syncControls();
        }
    }

    void updateControlsJson(const std::string &controlsJson) {
        if (controlsJson.empty()) return;
        {
            std::lock_guard<std::mutex> lock(controlsMutex);
            pendingControlsJson = controlsJson;
        }
        postUiTask([self = shared_from_this()]() {
            self->flushPendingControlsJsonIfReady();
        });
    }

    void requestFocus() {
        postUiTask([self = shared_from_this()]() {
            self->focusNativeControls();
        });
    }

    void beginWindowDrag() {
        if (!containerHwnd) return;
        HWND rootWindow = GetAncestor(containerHwnd, GA_ROOT);
        if (!rootWindow || !IsWindow(rootWindow)) return;
        ReleaseCapture();
        POINT pt;
        GetCursorPos(&pt);
        PostMessageW(rootWindow, WM_NCLBUTTONDOWN, HTCAPTION, MAKELPARAM(pt.x, pt.y));
    }

    void beginWindowResize(int hitTest) {
        if (!containerHwnd) return;
        HWND rootWindow = GetAncestor(containerHwnd, GA_ROOT);
        if (!rootWindow || !IsWindow(rootWindow)) return;
        ReleaseCapture();
        POINT pt;
        GetCursorPos(&pt);
        PostMessageW(rootWindow, WM_NCLBUTTONDOWN, hitTest, MAKELPARAM(pt.x, pt.y));
    }

    void notifyNativeResizeStarted() {
        postUiTask([self = shared_from_this()]() {
            if (self->shuttingDown.load() || !self->webView) return;
            self->webView->ExecuteScript(
                L"window.nuvioNativeViewportChanged ? window.nuvioNativeViewportChanged() : document.getElementById('playerRoot')?.classList.add('native-resizing');",
                nullptr
            );
        });
    }

    void notifyNativeResizeEnded() {
        postUiTask([self = shared_from_this()]() {
            if (self->shuttingDown.load() || !self->webView) return;
            self->webView->ExecuteScript(
                L"window.nuvioNativeResizeEnded ? window.nuvioNativeResizeEnded() : document.getElementById('playerRoot')?.classList.remove('native-resizing');",
                nullptr
            );
        });
    }

    void syncNativeBounds(int width, int height) {
        if (shuttingDown.load() || width <= 0 || height <= 0) return;
        if (hostHwnd && IsWindow(hostHwnd)) {
            SetWindowPos(hostHwnd, nullptr, 0, 0, width, height,
                         SWP_NOZORDER | SWP_NOACTIVATE | SWP_NOCOPYBITS);
        }
        if (containerHwnd && IsWindow(containerHwnd)) {
            SetWindowPos(containerHwnd, nullptr, 0, 0, width, height,
                         SWP_NOZORDER | SWP_NOACTIVATE | SWP_NOCOPYBITS);
        }
        layoutNativeSubviewsAsync();
    }

    void layoutNativeSubviewsAsync() {
        if (layoutSubviewsPending.exchange(true)) {
            return;
        }
        postUiTask([self = shared_from_this()]() {
            self->layoutSubviewsPending.store(false);
            if (self->shuttingDown.load()) return;
            self->layoutNativeSubviews();
        });
    }

    void reparentSurface(HWND newHost) {
        if (!newHost || !IsWindow(newHost)) return;
        sendUiTask([self = shared_from_this(), newHost]() {
            if (self->shuttingDown.load() || !IsWindow(newHost) || !self->containerHwnd) return;
            self->hostHwnd = newHost;
            LONG_PTR hostStyle = GetWindowLongPtrW(newHost, GWL_STYLE);
            hostStyle |= WS_CLIPCHILDREN;
            SetWindowLongPtrW(newHost, GWL_STYLE, hostStyle);
            SetParent(self->containerHwnd, newHost);
            LONG_PTR style = GetWindowLongPtrW(self->containerHwnd, GWL_STYLE);
            style |= WS_CHILD;
            style &= ~WS_POPUP;
            SetWindowLongPtrW(self->containerHwnd, GWL_STYLE, style);
            self->layoutNativeSubviews();
            ShowWindow(self->containerHwnd, SW_SHOW);
            self->focusNativeControls();
        });
    }

    void setPaused(bool paused) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        int flag = paused ? 1 : 0;
        mpvApi().setProperty(mpv, "pause", MPV_FORMAT_FLAG, &flag);
    }

    bool isPaused() {
        return flagProperty("pause", true);
    }

    void seekToMilliseconds(long long positionMs) {
        promoteResumeCache();
        long long durMs = durationMs();
        if (durMs > 2000) {
            positionMs = std::min(positionMs, durMs - 1500);
        }
        positionMs = std::max(0LL, positionMs);

        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        // Absolute seeks come from discrete targets (seek bar release, skip intro, resume), so land
        // on the requested frame; a keyframe seek snaps up to one GOP before it and desyncs seek previews.
        std::string seconds = std::to_string((double)positionMs / 1000.0);
        const char *command[] = {"seek", seconds.c_str(), "absolute+exact", nullptr};
        mpvApi().command(mpv, command);
    }

    void seekByMilliseconds(long long offsetMs) {
        promoteResumeCache();
        long long currentPosMs = (long long)std::llround(doubleProperty("time-pos", 0.0) * 1000.0);
        long long durMs = durationMs();
        long long targetMs = currentPosMs + offsetMs;
        if (durMs > 2000) {
            targetMs = std::min(targetMs, durMs - 1500);
        }
        targetMs = std::max(0LL, targetMs);
        long long effectiveOffsetMs = targetMs - currentPosMs;

        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        bool nearEnd = (durMs > 0 && targetMs >= durMs - 45000);
        const char *mode = (std::abs(effectiveOffsetMs) <= 30000 || nearEnd) ? "relative+exact" : "relative+keyframes";
        std::string seconds = std::to_string((double)effectiveOffsetMs / 1000.0);
        const char *command[] = {"seek", seconds.c_str(), mode, nullptr};
        mpvApi().command(mpv, command);
    }

    void setSpeed(double speed) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        double clamped = std::max(0.25, std::min(4.0, speed));
        mpvApi().setProperty(mpv, "speed", MPV_FORMAT_DOUBLE, &clamped);
    }

    double speed() {
        return doubleProperty("speed", 1.0);
    }

    bool runCommand(const std::vector<std::string> &args) {
        return command(args);
    }

    void adjustVolume(double delta) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        double current = 100.0;
        mpvApi().getProperty(mpv, "volume", MPV_FORMAT_DOUBLE, &current);
        double next = std::max(0.0, std::min(kMaxVolumePercent, current + delta));
        mpvApi().setProperty(mpv, "volume", MPV_FORMAT_DOUBLE, &next);
    }

    void setVolume(double level) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        double next = std::max(0.0, std::min(kMaxVolumePercent, level * 100.0));
        mpvApi().setProperty(mpv, "volume", MPV_FORMAT_DOUBLE, &next);
    }

    double volume() {
        return std::max(0.0, std::min(kMaxVolumePercent, doubleProperty("volume", 100.0))) / 100.0;
    }

    // Modes match NativePlayerController: 0 Fit, 1 Fill, 2 Crop, 3 Stretch, 4 Slight zoom,
    // 5 Cinema zoom, 6 Fit height, 7 Fit width (the Android TV aspect set).
    void setResizeMode(int mode) {
        // Serialized with refitAspectZoom so a re-fit for the old mode cannot land after a switch.
        std::lock_guard<std::mutex> aspectLock(aspectMutex);
        resizeMode.store(mode);
        const bool crop = mode == 1 || mode == 2;
        setStringProperty("keepaspect", mode == 3 ? "no" : "yes");
        setStringProperty("panscan", crop ? "1.0" : "0.0");
        setStringProperty("video-unscaled", "no");
        if (mode == 4) setDoubleProperty("video-zoom", std::log2(1.15));
        else if (mode == 5) setDoubleProperty("video-zoom", std::log2(1.33));
        else if (mode == 6 || mode == 7) setDoubleProperty("video-zoom", adaptiveAspectZoom(mode));
        // Modes without a zoom of their own leave a custom-config video-zoom in place.
        else setAppDoubleProperty("video-zoom", 0.0);
    }

    // Fit height fills the height of video wider than the window; Fit width fills the width
    // of video narrower than it. Either is plain Fit when the video already fills that side.
    double adaptiveAspectZoom(int mode) {
        const double videoAspect = doubleProperty("video-params/aspect", 0.0);
        const double osdWidth = doubleProperty("osd-dimensions/w", 0.0);
        const double osdHeight = doubleProperty("osd-dimensions/h", 0.0);
        if (!(videoAspect > 0.0) || !(osdWidth > 0.0) || !(osdHeight > 0.0)) return 0.0;
        const double viewAspect = osdWidth / osdHeight;
        const double scale = mode == 6 ? videoAspect / viewAspect : viewAspect / videoAspect;
        return scale > 1.0 ? std::log2(scale) : 0.0;
    }

    void refitAspectZoom() {
        std::lock_guard<std::mutex> aspectLock(aspectMutex);
        const int mode = resizeMode.load();
        if (mode != 6 && mode != 7) return;
        const double zoom = adaptiveAspectZoom(mode);
        if (std::abs(zoom - doubleProperty("video-zoom", 0.0)) > 1e-4) setDoubleProperty("video-zoom", zoom);
    }

    bool setDoubleProperty(const char *name, double value) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        return mpv && mpvApi().setProperty(mpv, name, MPV_FORMAT_DOUBLE, &value) >= 0;
    }

    bool setAppDoubleProperty(const char *name, double value) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        return mpv && !userOptionSetLocked(name) && mpvApi().setProperty(mpv, name, MPV_FORMAT_DOUBLE, &value) >= 0;
    }

    long long durationMs() {
        return (long long)std::llround(doubleProperty("duration", 0.0) * 1000.0);
    }

    long long positionMs() {
        return (long long)std::llround(doubleProperty("time-pos", 0.0) * 1000.0);
    }

    long long bufferedPositionMs() {
        double duration = doubleProperty("duration", 0.0);
        long long durationMsVal = (long long)std::llround(duration * 1000.0);
        if (duration > 0.0) {
            if (isEnded() || flagProperty("demuxer-cache-state/eof", false)) {
                return durationMsVal;
            }
        }
        double buffered = rawPositionSeconds() + cacheAheadSeconds();
        if (duration > 0.0 && buffered >= (duration - 2.0)) {
            return durationMsVal;
        }
        long long bufferedMs = (long long)std::llround(std::max(buffered, 0.0) * 1000.0);
        if (duration > 0.0) {
            bufferedMs = std::min(bufferedMs, durationMsVal);
        }
        return bufferedMs;
    }

    bool isLoading() {
        bool paused = isPaused();
        bool eofReached = isEnded();
        bool idle = flagProperty("core-idle", true);
        bool bufferingCache = flagProperty("paused-for-cache", false);
        bool fileReady = doubleProperty("duration", 0.0) > 0.0 || int64Property("track-list/count", 0) > 0;
        return !fileReady || (idle && !paused && !eofReached) || bufferingCache;
    }

    bool isOpeningSource() const {
        const auto stage = sourceOpenStage.load();
        return stage == SourceOpenStage::AwaitingStart || stage == SourceOpenStage::Opening;
    }

    bool isEnded() {
        if (!flagProperty("eof-reached", false)) return false;
        long long duration = durationMs();
        if (duration <= 0) return true;
        long long pos = positionMs();
        return pos >= std::max(0LL, duration - 3000LL);
    }

    std::string mpvStringProperty(const char *name) {
        return stringProperty(name, "");
    }

    std::string audioTracksJson() {
        return tracksJsonForType("audio");
    }

    std::string subtitleTracksJson() {
        return tracksJsonForType("sub");
    }

    void selectAudioTrackId(int trackId) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        if (trackId < 0) {
            mpvApi().setPropertyString(mpv, "aid", "no");
            return;
        }
        int64_t id = trackId;
        // Already playing this track (e.g. alang picked it at open): leave the decoder alone.
        int64_t current = -1;
        if (mpvApi().getProperty(mpv, "aid", MPV_FORMAT_INT64, &current) >= 0 && current == id) return;
        mpvApi().setProperty(mpv, "aid", MPV_FORMAT_INT64, &id);
    }

    /** Applied as alang before the first loadfile, so mpv opens the preferred track directly. */
    void setStartupAudioLanguages(std::string languages) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        startupAudioLanguages = std::move(languages);
    }

    void setAudioLanguages(const std::string &languages) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        if (userOptionSetLocked("alang")) return;
        // Re-selecting with unchanged languages would reopen the audio decoder and seek again.
        if (languages == appliedAudioLanguages) return;
        mpvApi().setPropertyString(mpv, "alang", languages.c_str());
        mpvApi().setPropertyString(mpv, "aid", "auto");
        appliedAudioLanguages = languages;
    }

    void selectSubtitleTrackId(int trackId) {
        std::lock_guard<std::mutex> secondaryLock(secondarySubtitleMutex);
        if (trackId >= 0 && int64Property("secondary-sid", -1) == trackId) {
            setStringProperty("secondary-sid", "no");
            secondarySubtitleEnabled = false;
            secondarySubtitleBitmap = false;
            updateSecondarySubtitleOverlay("");
        }
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        if (trackId < 0) {
            mpvApi().setPropertyString(mpv, "sid", "no");
            return;
        }
        int64_t id = trackId;
        mpvApi().setProperty(mpv, "sid", MPV_FORMAT_INT64, &id);
    }

    bool setGlslShaders(const std::vector<std::string> &shaders) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return false;
        if (shaders == appliedBundledShaders) return true;
        std::vector<mpv_node> nodes;
        const auto &base = userShaderPaths;
        for (const auto *paths : {&base, &shaders}) {
            for (const auto &path : *paths) {
                mpv_node node{};
                node.format = MPV_FORMAT_STRING;
                node.u.string = const_cast<char *>(path.c_str());
                nodes.push_back(node);
            }
        }
        mpv_node_list list{static_cast<int>(nodes.size()), nodes.data(), nullptr};
        mpv_node value{};
        value.format = MPV_FORMAT_NODE_ARRAY;
        value.u.list = &list;
        if (mpvApi().setProperty(mpv, "glsl-shaders", MPV_FORMAT_NODE, &value) < 0) return false;
        appliedBundledShaders = shaders;
        shaderError.clear();
        return true;
    }

    bool setAudioFilter(const std::string &filter) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return false;
        if (filter == activeAudioFilter) {
            if (filter.empty()) nightFilterStatus = "off";
            return true;
        }
        const std::string label = std::string("@") + kNightFilterLabel;
        // A level change swaps the whole chain: drop the old one before adding the new one.
        bool success = true;
        if (!activeAudioFilter.empty()) {
            success = changeFilterLocked("af", "remove", label);
            // Forget it either way: a filter mpv already dropped cannot be removed, and must not
            // block every later level change.
            activeAudioFilter.clear();
        }
        if (!filter.empty()) {
            success = changeFilterLocked("af", "add", label + ":" + filter);
            if (success) activeAudioFilter = filter;
        }
        nightFilterStatus = success ? (filter.empty() ? "off" : "attached") : "failed";
        return success;
    }

    void setPlaybackBufferPreset(int presetId) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        selectedCacheWindow = playbackBufferWindow(presetId);
        if (mpv) restoreStreamingCacheLocked();
    }

    bool setSvpFilter(bool enabled, const std::string &vpyPath) {
        const char *failureEvent = nullptr;
        {
            std::lock_guard<std::mutex> lock(mpvMutex);
            if (!mpv) return false;
            if (!enabled) {
                const bool restored = restoreWithoutSvpLocked();
                if (!restored) svpStatus = "failed";
                else if (svpStatus == "attached") svpStatus = "off";
                return restored;
            }
            if (activeSvpScript == vpyPath && !activeSvpLabel.empty()) return true;

            if (vpyPath.empty() || !ensureVapourSynthLoaded()) {
                svpStatus = "unavailable";
                failureEvent = "svp_unavailable";
            } else if (!enableSvpLocked(vpyPath)) {
                svpStatus = "failed";
                failureEvent = "svp_error";
            } else {
                svpStatus = "attached";
            }

            if (failureEvent) restoreWithoutSvpLocked();
        }
        if (failureEvent) {
            sendPlayerEvent(failureEvent, 0.0);
            return false;
        }
        return true;
    }

    bool enableSvpLocked(const std::string &path) {
        if (svpSettings.empty()) {
            std::vector<std::pair<std::string, std::string>> baseline;
            for (const auto &setting : svpOverrides) {
                char *value = nullptr;
                if (mpvApi().getProperty(mpv, setting.first, MPV_FORMAT_STRING, &value) < 0 || !value) {
                    return false;
                }
                baseline.emplace_back(setting.first, value);
                mpvApi().freeValue(value);
            }
            svpSettings = std::move(baseline);
        }
        if (!removeSvpLocked() || !setRtxFilterLocked(false)) return false;
        for (const auto &setting : svpOverrides) {
            if (mpvApi().setPropertyString(mpv, setting.first, setting.second) < 0) return false;
        }
        svpCacheOverride = true;
        restoreStreamingCacheLocked();

        const auto label = "nuvio-svp-" + std::to_string(++svpAttachment);
        const auto filter = "@" + label + ":vapoursynth=%" + std::to_string(path.size()) + "%" +
            path + ":buffered-frames=8:concurrent-frames=16";
        if (!changeFilterLocked("vf", "add", filter)) return false;
        activeSvpLabel = label;
        activeSvpScript = path;
        logSvpEvent("SVP FILTER ATTACHED to MPV pipeline");

        int isPaused = 0;
        mpvApi().getProperty(mpv, "pause", MPV_FORMAT_FLAG, &isPaused);
        if (!isPaused) {
            const char *resyncCmd[] = {"seek", "0", "relative+exact", nullptr};
            executeMpvCommandSeh(mpv, resyncCmd);
        }
        return true;
    }

    bool changeFilterLocked(const char *chain, const char *operation, const std::string &filter) {
        const char *command[] = {chain, operation, filter.c_str(), nullptr};
        return executeMpvCommandSeh(mpv, command);
    }

    bool setRtxFilterLocked(bool enabled) {
        // RTX Video HDR converts SDR to HDR, so it is skipped on PQ/HLG sources.
        const bool wantHdr = enabled && rtxHdrRequested && !rtxSourceIsHdr;
        const bool wantVpp = enabled && (rtxSuperResolutionRequested || wantHdr);
        if (rtxFilterAttached == enabled && rtxVppAttached == wantVpp && rtxHdrAttached == wantHdr) {
            rtxStatus = enabled ? "attached" : (rtxRequested ? "suspended" : "off");
            return true;
        }
        const std::string label = std::string("@") + kRtxFilterLabel;
        const std::string hdrLabel = std::string("@") + kRtxHdrFormatLabel;
        bool success = true;
        // d3d11vpp options change as a whole, so detach before attaching a new pass.
        if (rtxHdrAttached) {
            changeFilterLocked("vf", "remove", hdrLabel);
            rtxHdrAttached = false;
        }
        if (rtxVppAttached) {
            success = changeFilterLocked("vf", "remove", label);
            if (success) rtxVppAttached = false;
        }
        if (success && wantVpp) {
            // Super Resolution and RTX Video HDR share one d3d11vpp pass; HDR also needs
            // its 10-bit PQ/BT.2020 output tagged by a second, separately labelled filter.
            std::string vpp = "d3d11vpp=";
            if (rtxSuperResolutionRequested) vpp += "scale=2:scaling-mode=nvidia";
            if (wantHdr) {
                if (rtxSuperResolutionRequested) vpp += ":";
                vpp += "format=x2bgr10:nvidia-true-hdr";
            }
            success = changeFilterLocked("vf", "add", label + ":" + vpp);
            if (success) rtxVppAttached = true;
            if (success && wantHdr) {
                success = changeFilterLocked("vf", "add", hdrLabel + ":format=x2bgr10:transfer=pq:primaries=bt.2020");
                if (success) {
                    rtxHdrAttached = true;
                } else if (changeFilterLocked("vf", "remove", label)) {
                    rtxVppAttached = false;
                }
            }
        }
        if (success) rtxFilterAttached = enabled;
        rtxStatus = success ? (enabled ? "attached" : "suspended") : "failed";
        return success;
    }

    bool removeSvpLocked() {
        if (activeSvpLabel.empty()) return true;
        if (!changeFilterLocked("vf", "remove", "@" + activeSvpLabel)) return false;
        activeSvpLabel.clear();
        activeSvpScript.clear();
        logSvpEvent("SVP FILTER DETACHED from MPV pipeline");
        return true;
    }

    bool restoreWithoutSvpLocked() {
        if (!removeSvpLocked()) return false;
        bool restored = true;
        for (const auto &setting : svpSettings) {
            if (mpvApi().setPropertyString(mpv, setting.first.c_str(), setting.second.c_str()) < 0) {
                restored = false;
            }
        }
        if (restored) svpSettings.clear();
        if (svpCacheOverride) {
            svpCacheOverride = false;
            restoreStreamingCacheLocked();
        }
        return setRtxFilterLocked(rtxRequested) && restored;
    }

    bool selectSecondarySubtitle(int trackId, const std::string &path) {
        std::lock_guard<std::mutex> lock(secondarySubtitleMutex);
        const int previousExternalId = secondaryExternalId.load();
        int newExternalId = -1;
        std::string codec;
        if (!path.empty()) {
            const auto before = subtitleTrackIds();
            if (!command({"sub-add", path, "auto"})) return false;
            for (const auto &entry : subtitleTrackIds()) {
                if (before.count(entry.first) == 0) {
                    trackId = entry.first;
                    codec = entry.second;
                    newExternalId = trackId;
                    break;
                }
            }
            if (trackId < 0) return false;
        } else if (trackId >= 0) {
            const auto tracks = subtitleTrackIds();
            const auto found = tracks.find(trackId);
            if (found == tracks.end()) return false;
            codec = found->second;
        }

        const bool selected = trackId < 0
            ? setStringProperty("secondary-sid", "no")
            : int64Property("sid", -1) != trackId && setStringProperty("secondary-sid", std::to_string(trackId));
        if (!selected) {
            if (newExternalId >= 0) command({"sub-remove", std::to_string(newExternalId)});
            return false;
        }
        if (previousExternalId >= 0) command({"sub-remove", std::to_string(previousExternalId)});
        secondaryExternalId.store(newExternalId);

        const bool bitmap = codec == "hdmv_pgs_subtitle" || codec == "dvd_subtitle" ||
            codec == "dvb_subtitle" || codec == "dvb_teletext" || codec == "xsub";
        secondarySubtitleEnabled = trackId >= 0 && !bitmap;
        secondarySubtitleBitmap = bitmap;
        secondarySubtitleCueText.clear();
        updateSecondarySubtitleVisibility();
        if (!secondarySubtitleEnabled || secondaryUseLibass) updateSecondarySubtitleOverlay("");
        return true;
    }

    void setSecondarySubtitleStyle(
        const std::string &tags, const std::string &box, const std::string &fontsDir,
        int offset, int delayMs, bool useLibass
    ) {
        std::lock_guard<std::mutex> lock(secondarySubtitleMutex);
        if (secondaryUseLibass != useLibass) {
            secondaryUseLibass = useLibass;
            setStringProperty("secondary-sub-ass-override", useLibass ? "scale" : "strip");
            updateSecondarySubtitleVisibility();
            if (useLibass) updateSecondarySubtitleOverlay("");
        }
        if (fontsDir != secondarySubtitleFontsDir && setStringProperty("osd-fonts-dir", fontsDir)) {
            // The overlay's renderer reads this directory when it is created.
            updateSecondarySubtitleOverlay("");
            command({"osd-overlay", std::to_string(SECONDARY_SUBTITLE_MEASUREMENT_ID), "none", ""});
            secondarySubtitleFontsDir = fontsDir;
        }
        secondarySubtitleTags = tags;
        secondarySubtitleBox = box;
        secondarySubtitleOffset = offset;
        setStringProperty("secondary-sub-delay", std::to_string(delayMs / 1000.0));
    }

    void onSubtitleTimer() {
        if (shuttingDown.load()) return;
        std::unique_lock<std::mutex> lock(secondarySubtitleMutex, std::try_to_lock);
        if (!lock.owns_lock() || !secondarySubtitleEnabled || !subtitlesVisible) return;
        const std::string text = stringProperty("secondary-sub-text", "");
        if (text.empty()) {
            secondarySubtitleCueText.clear();
            updateSecondarySubtitleOverlay("");
            return;
        }

        const double cueStart = doubleProperty("secondary-sub-start", -1.0);
        if (text != secondarySubtitleCueText || cueStart != secondarySubtitleCueStart) {
            secondarySubtitleCueText = text;
            secondarySubtitleCueStart = cueStart;
            secondarySubtitleReservedPrimaryLines = 0;
        }

        const auto primaryText = stringProperty("sub-text", "");
        const int primaryLines = primaryText.empty()
            ? (int64Property("sid", -1) >= 0 ? 1 : 0)
            : 1 + static_cast<int>(std::count(primaryText.begin(), primaryText.end(), '\n'));
        // Keep the space reserved until the secondary cue ends, even if the primary cue ends first.
        secondarySubtitleReservedPrimaryLines = std::max(secondarySubtitleReservedPrimaryLines, primaryLines);
        const auto primaryPosition = doubleProperty("sub-pos", 100.0);
        const auto primarySize = doubleProperty("sub-font-size", 30.0);
        const auto primaryBottom = 24.0 + (100.0 - primaryPosition) * 7.2;
        const auto secondaryBottom = 24.0 + secondarySubtitleOffset * 3.6;
        const auto bottom = secondarySubtitleReservedPrimaryLines == 0 ? secondaryBottom :
            std::max(secondaryBottom, primaryBottom + secondarySubtitleReservedPrimaryLines * primarySize * 1.35);
        const int y = std::clamp(static_cast<int>(720.0 - bottom - 6.0), 80, 696);
        if (secondaryUseLibass) {
            const int position = y / 7.2;
            if (position != secondarySubtitlePosition &&
                setStringProperty("secondary-sub-pos", std::to_string(position))) {
                secondarySubtitlePosition = position;
            }
            return;
        }
        if (secondarySubtitleTags.empty()) return;

        const double width = doubleProperty("osd-width", 0.0);
        const double height = doubleProperty("osd-height", 0.0);
        if (width <= 0.0 || height <= 0.0) return;
        const int canvasWidth = static_cast<int>(720.0 * width / height);
        std::string ass = "{\\an2\\q0\\pos(" + std::to_string(canvasWidth / 2) + "," +
            std::to_string(y) + ")" + secondarySubtitleTags + "}";
        for (const char ch : text) {
            switch (ch) {
                case '\r': break;
                case '\n': ass += "\\N"; break;
                case '\\': ass += "\\\xEF\xBB\xBF"; break;
                case '{': ass += "\\{"; break;
                case '}': ass += "\\}"; break;
                default: ass += ch; break;
            }
        }
        updateSecondarySubtitleOverlay(ass, canvasWidth, height);
    }

    void addSubtitleUrl(const std::string &url) {
        if (url.empty()) return;
        std::lock_guard<std::mutex> lock(secondarySubtitleMutex);
        command({"sub-add", url, "select"});
    }

    void addAudioUrl(const std::string &url) {
        if (url.empty()) return;
        command({"audio-add", url, "select"});
    }

    std::string popLastImportedSubtitle() {
        std::lock_guard<std::mutex> lock(importedSubtitleMutex);
        std::string result = lastImportedSubtitleInfo;
        lastImportedSubtitleInfo.clear();
        return result;
    }

    void removeExternalSubtitles() {
        removeExternalSubtitleTracks();
        setStringProperty("sid", "no");
    }

    void removeExternalSubtitlesAndSelect(int trackId) {
        removeExternalSubtitleTracks();
        if (trackId >= 0) {
            selectSubtitleTrackId(trackId);
        } else {
            setStringProperty("sid", "no");
        }
    }

    void setSubtitleVisible(bool visible) {
        std::lock_guard<std::mutex> lock(secondarySubtitleMutex);
        subtitlesVisible = visible;
        setStringProperty("sub-visibility", visible ? "yes" : "no");
        updateSecondarySubtitleVisibility();
        if (!visible) updateSecondarySubtitleOverlay("");
    }

    void setSubtitleDelayMs(int delayMs) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        int clamped = std::max(-60000, std::min(60000, delayMs));
        double delaySeconds = (double)clamped / 1000.0;
        mpvApi().setProperty(mpv, "sub-delay", MPV_FORMAT_DOUBLE, &delaySeconds);
    }

    void applySubtitleAppearance(
        const std::string &font,
        const std::string &fontsDir,
        const std::string &shadowColor,
        double shadowOffset
    ) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        const bool userFont = userOptionSetLocked("sub-font") || userOptionSetLocked("sub-fonts-dir");
        const bool directoryOk = !userFont && mpvApi().setPropertyString(mpv, "sub-fonts-dir", fontsDir.c_str()) >= 0;
        const bool fontOk = !userFont && mpvApi().setPropertyString(mpv, "sub-font", font.c_str()) >= 0;
        const bool fontChanged = font != appliedSubtitleFont || fontsDir != appliedSubtitleFontsDir;
        // The directory contents are read when the subtitle decoder is created. A new
        // imported font can replace the file in the same directory, so compare family too.
        if (directoryOk && fontOk && fontChanged) {
            bool refreshed = true;
            if (!fontsDir.empty() || !appliedSubtitleFontsDir.empty()) {
                int64_t sid = 0;
                const int result = mpvApi().getProperty(mpv, "sid", MPV_FORMAT_INT64, &sid);
                if (result >= 0 && sid > 0) {
                    if (mpvApi().setPropertyString(mpv, "sid", "no") >= 0) {
                        refreshed = mpvApi().setProperty(mpv, "sid", MPV_FORMAT_INT64, &sid) >= 0;
                    } else {
                        refreshed = false;
                    }
                }
                // A disabled subtitle track needs no refresh; its next decoder sees the font.
            }
            if (refreshed) {
                appliedSubtitleFont = font;
                appliedSubtitleFontsDir = fontsDir;
            }
        }
        if (!userOptionSetLocked("sub-shadow-color")) mpvApi().setPropertyString(mpv, "sub-shadow-color", shadowColor.c_str());
        if (!userOptionSetLocked("sub-shadow-offset")) mpvApi().setProperty(mpv, "sub-shadow-offset", MPV_FORMAT_DOUBLE, &shadowOffset);
    }

    void applySubtitleStyle(
        const std::string &textColor,
        const std::string &backgroundColor,
        const std::string &outlineColor,
        double outlineSize,
        bool bold,
        double fontSize,
        int subPos,
        bool useLibass,
        bool stripSdh
    ) {
        double size = std::max(18.0, std::min(96.0, fontSize));
        int64_t position = std::max(0, std::min(150, subPos));
        double scale = useLibass ? size / 54.0 : 1.0;
        double outline = std::max(0.0, std::min(8.0, outlineSize));
        std::string resolvedTextColor = textColor.empty() ? "#FFFFFFFF" : textColor;
        std::string resolvedBackgroundColor = backgroundColor.empty() ? "#00000000" : backgroundColor;
        std::string resolvedOutlineColor = outlineColor.empty() ? "#FF000000" : outlineColor;

        bool modeChanged = !hasAppliedSubtitleStyle || appliedSubtitleUseLibass != useLibass;
        bool sizeChanged = !hasAppliedSubtitleStyle || appliedSubtitleFontSize != size;
        bool positionChanged = !hasAppliedSubtitleStyle || appliedSubtitlePosition != position;
        bool boldChanged = !hasAppliedSubtitleStyle || appliedSubtitleBold != bold;
        bool textColorChanged = !hasAppliedSubtitleStyle || appliedSubtitleTextColor != resolvedTextColor;
        bool backgroundColorChanged =
            !hasAppliedSubtitleStyle || appliedSubtitleBackgroundColor != resolvedBackgroundColor;
        bool outlineColorChanged =
            !hasAppliedSubtitleStyle || appliedSubtitleOutlineColor != resolvedOutlineColor;
        bool outlineSizeChanged = !hasAppliedSubtitleStyle || appliedSubtitleOutlineSize != outline;
        bool stripSdhChanged = !hasAppliedSubtitleStyle || appliedSubtitleStripSdh != stripSdh;

        if (modeChanged) {
            setAppStringProperty("sub-ass-override", useLibass ? "scale" : "force");
        }
        if (modeChanged || (!useLibass && boldChanged)) {
            std::lock_guard<std::mutex> lock(mpvMutex);
            if (!mpv) return;
            const char *styleOverridesCommand[] = {
                "change-list", "sub-ass-style-overrides",
                useLibass ? "clr" : "set",
                useLibass ? "" : (bold ? "Bold=1" : "Bold=0"), nullptr
            };
            if (!userOptionSetLocked("sub-ass-style-overrides")) mpvApi().command(mpv, styleOverridesCommand);
        }
        if (modeChanged || sizeChanged || positionChanged) {
            std::lock_guard<std::mutex> lock(mpvMutex);
            if (!mpv) return;
            if (modeChanged || sizeChanged) {
                if (!userOptionSetLocked("sub-scale")) mpvApi().setProperty(mpv, "sub-scale", MPV_FORMAT_DOUBLE, &scale);
                if (!userOptionSetLocked("sub-font-size")) mpvApi().setProperty(mpv, "sub-font-size", MPV_FORMAT_DOUBLE, &size);
            }
            if (modeChanged || positionChanged) {
                mpvApi().setProperty(mpv, "sub-pos", MPV_FORMAT_INT64, &position);
            }
        }

        {
            if (modeChanged || textColorChanged) {
                setAppStringProperty("sub-color", resolvedTextColor);
            }
            if (modeChanged || backgroundColorChanged) {
                setAppStringProperty("sub-back-color", resolvedBackgroundColor);
                setAppStringProperty(
                    "sub-border-style",
                    resolvedBackgroundColor.rfind("#00", 0) == 0 ? "outline-and-shadow" : "background-box"
                );
                setAppStringProperty(
                    "sub-shadow-offset",
                    resolvedBackgroundColor.rfind("#00", 0) == 0 ? "0" : "4"
                );
                setAppStringProperty(
                    "sub-blur",
                    "0"
                );
            }
            if (modeChanged || outlineColorChanged) {
                setAppStringProperty("sub-outline-color", resolvedOutlineColor);
            }
            if (modeChanged || boldChanged) {
                setAppStringProperty("sub-bold", bold ? "yes" : "no");
            }
            if (modeChanged || outlineSizeChanged) {
                std::lock_guard<std::mutex> lock(mpvMutex);
                if (!mpv) return;
                if (!userOptionSetLocked("sub-outline-size")) mpvApi().setProperty(mpv, "sub-outline-size", MPV_FORMAT_DOUBLE, &outline);
            }
        }
        if (stripSdhChanged) {
            setAppStringProperty("sub-filter-sdh", stripSdh ? "yes" : "no");
            setAppStringProperty("sub-filter-sdh-harder", stripSdh ? "yes" : "no");
        }

        hasAppliedSubtitleStyle = true;
        appliedSubtitleUseLibass = useLibass;
        appliedSubtitleTextColor = resolvedTextColor;
        appliedSubtitleBackgroundColor = resolvedBackgroundColor;
        appliedSubtitleOutlineColor = resolvedOutlineColor;
        appliedSubtitleOutlineSize = outline;
        appliedSubtitleBold = bold;
        appliedSubtitleFontSize = size;
        appliedSubtitlePosition = position;
        appliedSubtitleStripSdh = stripSdh;
    }

private:
    HWND hostHwnd = nullptr;
    HWND containerHwnd = nullptr;
    HWND messageHwnd = nullptr;
    DWORD uiThreadId = 0;
    bool didOleInitialize = false;
    std::thread uiThread;

    ComPtr<ICoreWebView2Environment> environment;
    ComPtr<ICoreWebView2Controller> controller;
    ComPtr<ICoreWebView2> webView;
    EventRegistrationToken messageToken = {};
    EventRegistrationToken acceleratorToken = {};

    std::mutex uiTaskMutex;
    std::deque<std::function<void()>> uiTasks;

    std::mutex mpvMutex;
    mpv_handle *mpv = nullptr;
    std::thread eventThread;
    std::atomic_bool stopping = false;
    std::atomic_bool shuttingDown = false;
    std::atomic_bool hwdecLogged = false;  // one-shot log for hwdec-current
    enum class SourceOpenStage { AwaitingStart, Opening, Opened, Ended };
    std::atomic<SourceOpenStage> sourceOpenStage = SourceOpenStage::AwaitingStart;
    static constexpr long long kStartupPhaseMaxMs = 90000;
    // Startup phase: from the first loadfile until the first playback restart (or failure).
    std::atomic_bool startupPhase = false;
    std::chrono::steady_clock::time_point startupBegan{};  // set before startupPhase
    std::vector<std::string> startupUserOptionNames;       // Guarded by mpvMutex.
    std::string startupAudioLanguages;                     // Guarded by mpvMutex.
    std::string appliedAudioLanguages;                     // Guarded by mpvMutex.
    long long startupInitialPositionMs = 0;                // Guarded by mpvMutex.
    std::atomic_bool initialStartPending = false;
    std::atomic_bool hlsDetectionSent = false;
    // Set once FFmpeg refuses an HLS playlist for its extension/MIME type; every later load
    // of this source then forces the hls demuxer.
    std::atomic_bool forceHlsDemuxer = false;
    std::string lastLoadedUrl;                             // Guarded by mpvMutex.
    std::string thumbnailHeaderFields;                     // Guarded by mpvMutex.
    bool thumbnailSetUserAgent = false;                    // Guarded by mpvMutex.
    std::mutex thumbnailerMutex;
    std::shared_ptr<SeekThumbnailer> thumbnailer;          // Guarded by thumbnailerMutex; started on prewarm or first hover.
    std::atomic_bool replacingSource = false;
    std::atomic_bool replacementStarting = false;
    // mpv messages of the file now opening or playing and the libmpv error it ended with, read by
    // the app to explain a failed load. Guarded by loadErrorMutex.
    std::mutex loadErrorMutex;
    std::vector<std::string> loadErrorLog;
    std::string loadErrorFile;
    bool rtxRequested = false;
    bool rtxSuperResolutionRequested = false;
    bool rtxHdrRequested = false;
    bool rtxFilterAttached = false;
    bool rtxVppAttached = false;
    bool rtxHdrAttached = false;
    bool rtxSourceIsHdr = false;  // Set from video-params/gamma on MPV_EVENT_VIDEO_RECONFIG.
    std::atomic<int> resizeMode{0};  // Aspect mode from setResizeMode; Fit height/width re-fit on resize.
    std::mutex aspectMutex;  // Taken before mpvMutex, never while holding it.

    bool hasAppliedSubtitleStyle = false;
    bool appliedSubtitleUseLibass = false;
    std::string appliedSubtitleTextColor;
    std::string appliedSubtitleBackgroundColor;
    std::string appliedSubtitleOutlineColor;
    double appliedSubtitleOutlineSize = 0.0;
    bool appliedSubtitleBold = false;
    double appliedSubtitleFontSize = 0.0;
    int64_t appliedSubtitlePosition = 0;
    bool appliedSubtitleStripSdh = false;

    std::mutex importedSubtitleMutex;
    std::string lastImportedSubtitleInfo;

    JavaVM *javaVm = nullptr;
    jobject eventSink = nullptr;
    jmethodID eventMethod = nullptr;
    jmethodID logMethod = nullptr;

    std::atomic_bool controlsWebReady = false;
    // Track lists last posted to the controls page; playback ticks omit them while unchanged.
    std::string lastPostedAudioTracksJson;
    std::string lastPostedSubtitleTracksJson;
    bool controlsMemoryTargetLow = false;
    ULONGLONG lastControlsMemoryTrimAt = 0;
    bool controlsHidden = false;
    bool lastSyncedPaused = false;
    bool lastSyncedLoading = false;
    ULONGLONG lastControlsSyncAt = 0;
    std::string cachedTrackListKey;
    std::string cachedAudioTracksJson;
    std::string cachedSubtitleTracksJson;
    int ticksSinceTrackListRefresh = 0;
    std::atomic_bool layoutSubviewsPending = false;
    std::mutex controlsMutex;
    std::string pendingControlsJson;
    double initialStartSeconds = 0.0;
    // Set while a resume is still seeking, so the event drain can widen the
    // demuxer cache back to the streaming window once the seek has landed.
    std::atomic_bool resumeCachePending = false;
    MpvCacheWindow selectedCacheWindow = kStreamingCacheWindow;
    bool svpCacheOverride = false; // Guarded by mpvMutex.

    // Keep new fields after the mpv fields: WindowsMpvSubStyleHelper reads their ABI offsets.
    std::string controlsPageUrl;
    uint64_t webViewGeneration = 0;
    ULONGLONG webViewAttemptStartedAt = 0;
    ULONGLONG webViewRetryAt = 0;
    unsigned webViewFailureCount = 0;
    bool webViewAttemptInFlight = false;
    EventRegistrationToken processFailedToken = {};
    EventRegistrationToken navigationToken = {};
    static constexpr unsigned kMaxWebViewFailures = 5;
    static constexpr ULONGLONG kWebViewStartupTimeoutMs = 15000;
    std::string activeSvpScript; // Guarded by mpvMutex.
    std::string activeSvpLabel;
    uint64_t svpAttachment = 0;
    const std::pair<const char *, const char *> svpOverrides[5] = {
        {"hwdec", "auto-copy"},
        {"hr-seek-framedrop", "no"},
        {"vd-queue-enable", "yes"},
        {"vd-queue-max-bytes", "1024MiB"},
        {"vd-queue-max-samples", "120"},
    };
    std::vector<std::pair<std::string, std::string>> svpSettings;
    std::string activeAudioFilter;
    std::string svpStatus = "off";
    std::string rtxStatus = "off";
    std::string nightFilterStatus = "off";
    std::string shaderError;
    std::vector<std::string> shaderReadFailures;
    std::vector<std::string> customOptions;
    bool customConfigFallback = false;
    std::vector<std::string> userShaderPaths;
    std::vector<std::string> appliedBundledShaders;
    std::string appliedSubtitleFont; // Guarded by mpvMutex; per player instance.
    std::string appliedSubtitleFontsDir;
    std::string initialAudioUrl;
    std::mutex secondarySubtitleMutex;
    std::atomic_int secondaryExternalId{-1};
    bool secondarySubtitleEnabled = false;
    bool secondarySubtitleBitmap = false;
    bool subtitlesVisible = true;
    bool secondaryUseLibass = false;
    int secondarySubtitlePosition = -1;
    std::string secondarySubtitleCueText;
    double secondarySubtitleCueStart = -1.0;
    int secondarySubtitleReservedPrimaryLines = 0;
    std::string secondarySubtitleTags;
    std::string secondarySubtitleBox;
    std::string secondarySubtitleAppliedBox;
    std::string secondarySubtitleFontsDir;
    int secondarySubtitleOffset = 10;
    std::string secondarySubtitleOverlay;
    int secondarySubtitleOverlayWidth = 0;
    double secondarySubtitleOverlayHeight = 0;

    friend LRESULT CALLBACK messageWindowProc(HWND hwnd, UINT message, WPARAM wParam, LPARAM lParam);
    friend LRESULT CALLBACK containerWindowProc(HWND hwnd, UINT message, WPARAM wParam, LPARAM lParam);

    void runNativeUiThread(
        std::string sourceUrl,
        std::string audioUrl,
        std::vector<std::string> headerLines,
        bool playWhenReady,
        long long initialPositionMs,
        std::string controlsUrl,
        int decoderPriority,
        bool nvidiaRtxSuperResolutionEnabled,
        bool nvidiaRtxHdrEnabled,
        std::shared_ptr<InitializationState> initState
    ) {
        std::string failure;
        try {
            initializeOnNativeUiThread(sourceUrl, audioUrl, headerLines, playWhenReady, initialPositionMs, controlsUrl, decoderPriority, nvidiaRtxSuperResolutionEnabled, nvidiaRtxHdrEnabled);
        } catch (const std::exception &error) {
            failure = error.what();
            cleanupUiResources();
        }

        {
            std::lock_guard<std::mutex> lock(initState->mutex);
            initState->failure = failure;
            initState->complete = true;
        }
        initState->cv.notify_one();

        if (!failure.empty()) {
            return;
        }

        MSG msg = {};
        while (GetMessageW(&msg, nullptr, 0, 0) > 0) {
            TranslateMessage(&msg);
            DispatchMessageW(&msg);
        }
    }

    void initializeOnNativeUiThread(
        const std::string &sourceUrl,
        const std::string &audioUrl,
        const std::vector<std::string> &headerLines,
        bool playWhenReady,
        long long initialPositionMs,
        const std::string &controlsUrl,
        int decoderPriority,
        bool nvidiaRtxSuperResolutionEnabled,
        bool nvidiaRtxHdrEnabled
    ) {
        registerWindowClasses();
        uiThreadId = GetCurrentThreadId();
        HRESULT oleResult = OleInitialize(nullptr);
        didOleInitialize = SUCCEEDED(oleResult);
        if (FAILED(oleResult)) {
            throw std::runtime_error(hresultMessage("OleInitialize", oleResult));
        }

        messageHwnd = CreateWindowExW(
            0,
            kMessageWindowClass,
            L"",
            0,
            0,
            0,
            0,
            0,
            HWND_MESSAGE,
            nullptr,
            gModule,
            this
        );
        if (!messageHwnd) {
            throw std::runtime_error("Unable to create Windows player message window.");
        }

        RECT bounds = {};
        GetClientRect(hostHwnd, &bounds);
        LONG width = std::max<LONG>(1, bounds.right - bounds.left);
        LONG height = std::max<LONG>(1, bounds.bottom - bounds.top);

        // The same goes for the AWT host's own black paint over the container, as reparentSurface already ensures.
        LONG_PTR hostStyle = GetWindowLongPtrW(hostHwnd, GWL_STYLE);
        if (!(hostStyle & WS_CLIPCHILDREN)) {
            SetWindowLongPtrW(hostHwnd, GWL_STYLE, hostStyle | WS_CLIPCHILDREN);
        }

        // WS_CLIPCHILDREN: when the parked player moves into view, the container's black erase must not paint over
        // the controls WebView and the mpv video window, which would show black until they repaint.
        containerHwnd = CreateWindowExW(
            0,
            kContainerWindowClass,
            L"",
            WS_CHILD | WS_VISIBLE | WS_CLIPSIBLINGS | WS_CLIPCHILDREN,
            0,
            0,
            width,
            height,
            hostHwnd,
            nullptr,
            gModule,
            this
        );
        if (!containerHwnd) {
            throw std::runtime_error("Unable to create native player container window.");
        }

        startWebView(controlsUrl);
        startMpv(sourceUrl, audioUrl, headerLines, playWhenReady, initialPositionMs, decoderPriority, nvidiaRtxSuperResolutionEnabled, nvidiaRtxHdrEnabled);
        layoutNativeSubviews();
        SetTimer(messageHwnd, NUVIO_SUBTITLE_TIMER_ID, 33, nullptr);
        if (!SetTimer(messageHwnd, NUVIO_TIMER_ID, 500, nullptr)) {
            throw std::runtime_error("Unable to start native player timer.");
        }
    }

    void cleanupUiResources() {
        if (messageHwnd) {
            KillTimer(messageHwnd, NUVIO_TIMER_ID);
            KillTimer(messageHwnd, NUVIO_SUBTITLE_TIMER_ID);
        }
        ++webViewGeneration;
        webViewRetryAt = 0;
        closeWebView();
        if (containerHwnd) {
            DestroyWindow(containerHwnd);
            containerHwnd = nullptr;
        }
        if (messageHwnd) {
            HWND hwnd = messageHwnd;
            messageHwnd = nullptr;
            DestroyWindow(hwnd);
        }
        if (didOleInitialize) {
            OleUninitialize();
            didOleInitialize = false;
        }
    }

    void closeWebView() {
        controlsWebReady.store(false);
        if (webView && messageToken.value != 0) {
            webView->remove_WebMessageReceived(messageToken);
            messageToken.value = 0;
        }
        if (webView && processFailedToken.value != 0) {
            webView->remove_ProcessFailed(processFailedToken);
            processFailedToken.value = 0;
        }
        if (webView && navigationToken.value != 0) {
            webView->remove_NavigationCompleted(navigationToken);
            navigationToken.value = 0;
        }
        if (controller && acceleratorToken.value != 0) {
            controller->remove_AcceleratorKeyPressed(acceleratorToken);
            acceleratorToken.value = 0;
        }
        if (controller) {
            controller->Close();
            controller.Reset();
        }
        webView.Reset();
        environment.Reset();
    }

    void postUiTask(std::function<void()> task) {
        if (shuttingDown.load()) return;
        {
            std::lock_guard<std::mutex> lock(uiTaskMutex);
            uiTasks.push_back(std::move(task));
        }
        HWND target = messageHwnd;
        if (target) {
            PostMessageW(target, WM_NUVIO_TASK, 0, 0);
        }
    }

    void sendUiTask(std::function<void()> task) {
        if (GetCurrentThreadId() == uiThreadId || !messageHwnd) {
            task();
            return;
        }

        auto done = std::make_shared<bool>(false);
        auto doneMutex = std::make_shared<std::mutex>();
        auto doneCv = std::make_shared<std::condition_variable>();
        {
            std::lock_guard<std::mutex> lock(uiTaskMutex);
            uiTasks.push_back([task = std::move(task), done, doneMutex, doneCv]() mutable {
                task();
                {
                    std::lock_guard<std::mutex> doneLock(*doneMutex);
                    *done = true;
                }
                doneCv->notify_one();
            });
        }
        // Both of these were unbounded, so a UI thread that had stopped pumping (already quit, or
        // stuck inside WebView2 teardown) blocked the caller forever. During shutdown that left the
        // player's windows alive on top of the AWT host, swallowing all input while video kept
        // playing. Bound both: a stalled UI thread now costs a short delay, not a permanent hang.
        DWORD_PTR sendResult = 0;
        SendMessageTimeoutW(
            messageHwnd, WM_NUVIO_TASK, 0, 0,
            SMTO_ABORTIFHUNG | SMTO_NORMAL, kUiTaskTimeoutMs, &sendResult
        );

        std::unique_lock<std::mutex> waitLock(*doneMutex);
        doneCv->wait_for(waitLock, std::chrono::milliseconds(kUiTaskTimeoutMs), [&]() { return *done; });
    }

    bool isCurrentWebView(uint64_t generation) const {
        return !shuttingDown.load() && generation == webViewGeneration;
    }

    void retryWebView(const char *operation, HRESULT result) {
        if (shuttingDown.load() || webViewRetryAt != 0) return;
        ++webViewGeneration; // Ignore callbacks from the failed/timed-out attempt.
        webViewAttemptInFlight = false;
        controlsWebReady.store(false);
        ++webViewFailureCount;
        const std::string diagnostic = hresultMessage(operation, result);
        OutputDebugStringA(("Nuvio player controls: " + diagnostic + "\n").c_str());
        wchar_t appPath[MAX_PATH] = {};
        if (SUCCEEDED(SHGetFolderPathW(nullptr, CSIDL_APPDATA, nullptr, 0, appPath))) {
            const std::wstring path = std::wstring(appPath) + L"\\NuvioCodeineXO\\player-controls.log";
            FILE *file = _wfopen(path.c_str(), L"a, ccs=UTF-8");
            if (file) {
                SYSTEMTIME time = {};
                GetLocalTime(&time);
                fwprintf(file, L"%04u-%02u-%02u %02u:%02u:%02u attempt=%u %S\n",
                    time.wYear, time.wMonth, time.wDay, time.wHour, time.wMinute,
                    time.wSecond, webViewFailureCount, diagnostic.c_str());
                fclose(file);
            }
        }
        // Close/recreate on a later message-loop turn, never inside a WebView callback.
        webViewRetryAt = GetTickCount64() + 500 * std::min(webViewFailureCount, 4u);
        if (webViewFailureCount >= kMaxWebViewFailures ||
            result == HRESULT_FROM_WIN32(ERROR_INVALID_STATE)) {
            webViewFailureCount = kMaxWebViewFailures;
            sendPlayerEvent("controlsUnavailable", static_cast<double>(result));
        }
    }

    void recoverWebViewIfNeeded() {
        const ULONGLONG now = GetTickCount64();
        if (webViewAttemptInFlight && now - webViewAttemptStartedAt >= kWebViewStartupTimeoutMs) {
            retryWebView("WebView controls startup timed out", HRESULT_FROM_WIN32(ERROR_TIMEOUT));
        }
        if (webViewRetryAt == 0 || now < webViewRetryAt) return;
        webViewRetryAt = 0;
        closeWebView();
        if (webViewFailureCount < kMaxWebViewFailures) {
            startWebView(controlsPageUrl);
        }
    }

    void startWebView(const std::string &controlsUrl) {
        controlsPageUrl = controlsUrl;
        const uint64_t generation = ++webViewGeneration;
        webViewAttemptInFlight = true;
        webViewAttemptStartedAt = GetTickCount64();
        // Also reached from the timer's retry path, where an exception would unwind through a window procedure.
        std::wstring userDataDir;
        try {
            userDataDir = webViewUserDataDirectory();
        } catch (...) {
            retryWebView("Resolve WebView2 user data directory", E_FAIL);
            return;
        }
        auto weakSelf = weak_from_this();
        HRESULT result = CreateCoreWebView2EnvironmentWithOptions(
            nullptr,
            userDataDir.c_str(),
            nullptr,
            Callback<ICoreWebView2CreateCoreWebView2EnvironmentCompletedHandler>(
                [weakSelf, controlsUrl, generation](HRESULT envResult, ICoreWebView2Environment *createdEnvironment) -> HRESULT {
                    auto self = weakSelf.lock();
                    if (!self || !self->isCurrentWebView(generation)) return S_OK;
                    if (FAILED(envResult) || !createdEnvironment) {
                        self->retryWebView("CreateCoreWebView2Environment completed", FAILED(envResult) ? envResult : E_POINTER);
                        return S_OK;
                    }
                    self->environment = createdEnvironment;
                    auto controllerWeakSelf = weakSelf;
                    HRESULT controllerResult = createdEnvironment->CreateCoreWebView2Controller(
                        self->containerHwnd,
                        Callback<ICoreWebView2CreateCoreWebView2ControllerCompletedHandler>(
                            [controllerWeakSelf, controlsUrl, generation](HRESULT controllerResult, ICoreWebView2Controller *createdController) -> HRESULT {
                                auto controllerSelf = controllerWeakSelf.lock();
                                if (!controllerSelf || !controllerSelf->isCurrentWebView(generation)) {
                                    if (createdController) createdController->Close();
                                    return S_OK;
                                }
                                if (FAILED(controllerResult) || !createdController) {
                                    controllerSelf->retryWebView("CreateCoreWebView2Controller completed", FAILED(controllerResult) ? controllerResult : E_POINTER);
                                    return S_OK;
                                }
                                controllerSelf->controller = createdController;
                                HRESULT viewResult = createdController->get_CoreWebView2(&controllerSelf->webView);
                                if (FAILED(viewResult) || !controllerSelf->webView) {
                                    controllerSelf->retryWebView("get_CoreWebView2", FAILED(viewResult) ? viewResult : E_POINTER);
                                    return S_OK;
                                }

                                ComPtr<ICoreWebView2Controller2> controller2;
                                if (SUCCEEDED(createdController->QueryInterface(IID_PPV_ARGS(&controller2))) && controller2) {
                                    COREWEBVIEW2_COLOR transparent = {0, 0, 0, 0};
                                    controller2->put_DefaultBackgroundColor(transparent);
                                }

                                ComPtr<ICoreWebView2Settings> settings;
                                if (controllerSelf->webView && SUCCEEDED(controllerSelf->webView->get_Settings(&settings)) && settings) {
                                    settings->put_AreDefaultContextMenusEnabled(FALSE);
                                    settings->put_IsStatusBarEnabled(FALSE);
                                }

                                if (controllerSelf->webView) {
                                    auto acceleratorWeakSelf = controllerWeakSelf;
                                    controllerSelf->controller->add_AcceleratorKeyPressed(
                                        Callback<ICoreWebView2AcceleratorKeyPressedEventHandler>(
                                            [acceleratorWeakSelf, generation](ICoreWebView2Controller *, ICoreWebView2AcceleratorKeyPressedEventArgs *args) -> HRESULT {
                                                auto acceleratorSelf = acceleratorWeakSelf.lock();
                                                if (!acceleratorSelf || !acceleratorSelf->isCurrentWebView(generation) || !args) return S_OK;

                                                COREWEBVIEW2_KEY_EVENT_KIND keyEventKind = COREWEBVIEW2_KEY_EVENT_KIND_KEY_DOWN;
                                                UINT virtualKey = 0;
                                                args->get_KeyEventKind(&keyEventKind);
                                                args->get_VirtualKey(&virtualKey);
                                                if (
                                                    virtualKey == VK_F11 &&
                                                    (
                                                        keyEventKind == COREWEBVIEW2_KEY_EVENT_KIND_KEY_DOWN ||
                                                        keyEventKind == COREWEBVIEW2_KEY_EVENT_KIND_SYSTEM_KEY_DOWN
                                                    )
                                                ) {
                                                    args->put_Handled(TRUE);
                                                    acceleratorSelf->sendPlayerEvent("toggleFullscreen", 0.0);
                                                }
                                                return S_OK;
                                            }
                                        ).Get(),
                                        &controllerSelf->acceleratorToken
                                    );

                                    auto messageWeakSelf = controllerWeakSelf;
                                    controllerSelf->webView->add_WebMessageReceived(
                                        Callback<ICoreWebView2WebMessageReceivedEventHandler>(
                                            [messageWeakSelf, generation](ICoreWebView2 *, ICoreWebView2WebMessageReceivedEventArgs *args) -> HRESULT {
                                                auto messageSelf = messageWeakSelf.lock();
                                                if (!messageSelf || !messageSelf->isCurrentWebView(generation) || !args) return S_OK;
                                                PWSTR messageJson = nullptr;
                                                if (SUCCEEDED(args->get_WebMessageAsJson(&messageJson)) && messageJson) {
                                                    messageSelf->handleWebMessage(std::wstring(messageJson));
                                                    CoTaskMemFree(messageJson);
                                                }
                                                return S_OK;
                                            }
                                        ).Get(),
                                        &controllerSelf->messageToken
                                    );
                                    controllerSelf->webView->add_ProcessFailed(
                                        Callback<ICoreWebView2ProcessFailedEventHandler>(
                                            [controllerWeakSelf, generation](ICoreWebView2 *, ICoreWebView2ProcessFailedEventArgs *args) -> HRESULT {
                                                auto self = controllerWeakSelf.lock();
                                                if (!self || !self->isCurrentWebView(generation) || !args) return S_OK;
                                                COREWEBVIEW2_PROCESS_FAILED_KIND kind;
                                                if (SUCCEEDED(args->get_ProcessFailedKind(&kind)) &&
                                                    (kind == COREWEBVIEW2_PROCESS_FAILED_KIND_BROWSER_PROCESS_EXITED ||
                                                     kind == COREWEBVIEW2_PROCESS_FAILED_KIND_RENDER_PROCESS_EXITED ||
                                                     kind == COREWEBVIEW2_PROCESS_FAILED_KIND_RENDER_PROCESS_UNRESPONSIVE)) {
                                                    self->retryWebView("WebView controls process failed", E_FAIL);
                                                }
                                                return S_OK;
                                            }
                                        ).Get(), &controllerSelf->processFailedToken
                                    );
                                    controllerSelf->webView->add_NavigationCompleted(
                                        Callback<ICoreWebView2NavigationCompletedEventHandler>(
                                            [controllerWeakSelf, generation](ICoreWebView2 *, ICoreWebView2NavigationCompletedEventArgs *args) -> HRESULT {
                                                auto self = controllerWeakSelf.lock();
                                                if (!self || !self->isCurrentWebView(generation) || !args) return S_OK;
                                                BOOL succeeded = FALSE;
                                                if (FAILED(args->get_IsSuccess(&succeeded)) || !succeeded) {
                                                    self->retryWebView("WebView controls navigation failed", E_FAIL);
                                                }
                                                return S_OK;
                                            }
                                        ).Get(), &controllerSelf->navigationToken
                                    );
                                    controllerSelf->layoutNativeSubviews();
                                    std::wstring url = toWide(controlsUrl);
                                    HRESULT navigateResult = controllerSelf->webView->Navigate(url.c_str());
                                    if (FAILED(navigateResult)) {
                                        controllerSelf->retryWebView("Navigate player controls", navigateResult);
                                        return S_OK;
                                    }
                                    createdController->MoveFocus(COREWEBVIEW2_MOVE_FOCUS_REASON_PROGRAMMATIC);
                                }
                                return S_OK;
                            }
                        ).Get()
                    );
                    if (FAILED(controllerResult)) {
                        self->retryWebView("CreateCoreWebView2Controller", controllerResult);
                    }
                    return S_OK;
                }
            ).Get()
        );
        if (FAILED(result)) {
            retryWebView("CreateCoreWebView2EnvironmentWithOptions", result);
        }
    }

    void startMpv(
        const std::string &sourceUrl,
        const std::string &audioUrl,
        const std::vector<std::string> &headerLines,
        bool playWhenReady,
        long long initialPositionMs,
        int decoderPriority,
        bool nvidiaRtxSuperResolutionEnabled,
        bool nvidiaRtxHdrEnabled
    ) {
        MpvApi &api = mpvApi();
        bool rtxVideoEnabled = nvidiaRtxSuperResolutionEnabled || nvidiaRtxHdrEnabled;
        bool fastProfile = !rtxVideoEnabled && unifiedMemoryGpu();
        {
            std::lock_guard<std::mutex> lock(mpvMutex);
            // libmpv requires LC_NUMERIC=C: non-"C" locales that use comma
            // decimals make mpv_create fail. The JVM formats numbers through
            // java.util.Locale, so this C-level change does not affect Java.
            if (setlocale(LC_NUMERIC, "C") == nullptr) {
                throw std::runtime_error("setlocale(LC_NUMERIC, \"C\") failed.");
            }
            appliedSubtitleFont.clear();
            appliedSubtitleFontsDir.clear();
            initialStartSeconds = initialPositionMs > 0 ? (double)initialPositionMs / 1000.0 : 0.0;
            rtxRequested = rtxVideoEnabled;
            rtxSuperResolutionRequested = nvidiaRtxSuperResolutionEnabled;
            rtxHdrRequested = nvidiaRtxHdrEnabled;
            if (!initializeMpvLocked(api, audioUrl, headerLines, initialPositionMs, decoderPriority, fastProfile, customOptions)) {
                api.terminateDestroy(mpv);
                mpv = nullptr;
                customOptions.clear();
                customConfigFallback = true;
                initializeMpvLocked(api, audioUrl, headerLines, initialPositionMs, decoderPriority, fastProfile, {});
            }
            startupUserOptionNames.clear();
            for (size_t i = 0; i + 1 < customOptions.size(); i += 2) {
                auto name = mpvOptionBaseName(customOptions[i]);
                if (std::find(startupUserOptionNames.begin(), startupUserOptionNames.end(), name) == startupUserOptionNames.end()) {
                    startupUserOptionNames.push_back(std::move(name));
                }
            }
            customOptions.clear();
            userShaderPaths = readMpvShaderPaths(api, mpv);
            startupInitialPositionMs = std::max(0LL, initialPositionMs);
            startupBegan = std::chrono::steady_clock::now();
            startupPhase.store(true);
            initialStartPending.store(initialPositionMs > 0);
            // Verbose until the source is open: the HLS content-type check reads FFmpeg's
            // verbose response lines.
            api.requestLogMessages(mpv, "v");
            // Window size changes re-fit the Fit height / Fit width aspect modes.
            api.observeProperty(mpv, kOsdDimensionsObserveId, "osd-dimensions", MPV_FORMAT_NONE);
            setRtxFilterLocked(rtxRequested);
            if (!startupAudioLanguages.empty() && !userOptionSetLocked("alang")) {
                api.setPropertyString(mpv, "alang", startupAudioLanguages.c_str());
                appliedAudioLanguages = startupAudioLanguages;
            }
            if (!lavfOptions.empty()) {
                setMpvOptionStringLocked("demuxer-lavf-o", lavfOptions.c_str());
            }

            int commandResult = loadSourceLocked(sourceUrl);
            if (commandResult < 0) {
                throw std::runtime_error(std::string("mpv loadfile failed: ") + api.errorText(commandResult));
            }
        }

        setPaused(!playWhenReady);
        auto self = shared_from_this();
        eventThread = std::thread([self]() { self->drainMpvEvents(); });
    }

    // Caller owns mpvMutex. Opens [url] at the startup resume position, replacing any file
    // that is still opening.
    int loadSourceLocked(const std::string &url) {
        std::string loadOptions;
        if (startupInitialPositionMs > 0) {
            char startBuffer[64];
            std::snprintf(startBuffer, sizeof(startBuffer), "start=%.3f", (double)startupInitialPositionMs / 1000.0);
            loadOptions = startBuffer;
        }
        const bool forceHls = forceHlsDemuxer.load();
        if (forceHls || isHlsSource(url)) {
            appendHlsFileOptions(loadOptions, startupUserOptionNames);
        }
        if (forceHls && std::find(startupUserOptionNames.begin(), startupUserOptionNames.end(),
                "demuxer-lavf-format") == startupUserOptionNames.end()) {
            if (!loadOptions.empty()) loadOptions.push_back(',');
            loadOptions += "demuxer-lavf-format=hls";
        }
        lastLoadedUrl = url;
        std::vector<const char *> loadCommand = {"loadfile", url.c_str()};
        if (!loadOptions.empty()) {
            loadCommand.push_back("replace");
            loadCommand.push_back("-1");
            loadCommand.push_back(loadOptions.c_str());
        }
        loadCommand.push_back(nullptr);
        return mpvApi().command(mpv, loadCommand.data());
    }

public:
    // Replaces a source that is still opening (e.g. an HLS master detected by content type)
    // with [url]. Refused once playback has started, so it never restarts a playing file.
    bool reloadStartupSource(const std::string &url) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv || stopping.load() || !startupPhase.load() || url.empty()) return false;
        replacingSource.store(true);
        int result = loadSourceLocked(url);
        if (result < 0) {
            replacingSource.store(false);
            return false;
        }
        sourceOpenStage.store(SourceOpenStage::AwaitingStart);
        return true;
    }

    // Swaps the playing file for [url] (e.g. another HLS quality) resuming at [positionMs].
    // Re-enters the startup phase so the old file's end is handled as a replacement, not as
    // playback ending, and the app re-adds its external tracks once the new file starts.
    bool replaceSource(const std::string &url, long long positionMs) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv || stopping.load() || url.empty()) return false;
        const long long startMs = std::max(0LL, positionMs);
        startupInitialPositionMs = startMs;
        initialStartSeconds = (double)startMs / 1000.0;
        initialStartPending.store(startMs > 0);
        hlsDetectionSent.store(true);
        startupBegan = std::chrono::steady_clock::now();
        startupPhase.store(true);
        replacingSource.store(true);
        int result = loadSourceLocked(url);
        if (result < 0) {
            replacingSource.store(false);
            startupPhase.store(false);
            initialStartPending.store(false);
            return false;
        }
        sourceOpenStage.store(SourceOpenStage::AwaitingStart);
        return true;
    }

private:

    bool initializeMpvLocked(
        MpvApi &api,
        const std::string &audioUrl,
        const std::vector<std::string> &headerLines,
        long long initialPositionMs,
        int decoderPriority,
        bool fastProfile,
        const std::vector<std::string> &options
    ) {
        mpv = api.create();
        if (!mpv) {
            throw std::runtime_error("mpv_create failed.");
        }

        setMpvOptionStringLocked("config", "no");
        setMpvOptionStringLocked("osc", "no");
        setMpvOptionStringLocked("input-default-bindings", "yes");
        setMpvOptionStringLocked("input-vo-keyboard", "no");
        setMpvOptionStringLocked("keep-open", "yes");
        // Keep the video playing when an audio track fails to initialize (e.g. audio-only DRM).
        setMpvOptionStringLocked("stop-playback-on-init-failure", "no");
        setMpvOptionStringLocked("volume-max", "200");
        setMpvOptionStringLocked("vo", "gpu-next,gpu,");
        if (rtxRequested) {
            setMpvOptionStringLocked("gpu-api", "d3d11");
            setMpvOptionStringLocked("hwdec", "d3d11va");
            setMpvOptionStringLocked("d3d11-adapter", "NVIDIA");
        } else {
            setMpvOptionStringLocked("gpu-api", "auto");
            setMpvOptionStringLocked("hwdec", "auto");
        }
        setMpvOptionStringLocked("hwdec-codecs", "all");

        setMpvOptionStringLocked("target-colorspace-hint", "yes");
        if (decoderPriority == 0) {
            setMpvOptionStringLocked("vd-lavc-software-fallback", "no");
        } else if (decoderPriority == 2) {
            setMpvOptionStringLocked("hwdec", "no");
            setMpvOptionStringLocked("vd-lavc-software-fallback", "yes");
        } else {
            setMpvOptionStringLocked("vd-lavc-software-fallback", "yes");
        }
        setMpvOptionStringLocked("vd-lavc-threads", "4");
        setMpvOptionStringLocked("tone-mapping", "bt.2390");
        setMpvOptionStringLocked("dither-depth", "auto");
        if (fastProfile) {
            setMpvOptionStringLocked("profile", "fast");
        } else {
            setMpvOptionStringLocked("deband", "yes");
            setMpvOptionStringLocked("scale", "spline36");
            setMpvOptionStringLocked("cscale", "spline36");
        }
        // Streams are often served through a localhost proxy, which mpv's
        // cache=auto heuristic may treat as a local file. Explicitly enable
        // the network cache so cache-secs and the seekbar's buffered range
        // work for both HTTP and torrent-backed streams.
        setMpvOptionStringLocked("cache", "yes");
        setMpvOptionStringLocked("demuxer-seekable-cache", "yes");
        setMpvOptionStringLocked("force-seekable", "yes");
        // Let FFmpeg close each HTTP response: persistent requests can stall
        // CNO HLS playlists at EOF and trigger an endless reconnect loop.
        // Length-quote the HTTP status list so mpv preserves its commas.
        setMpvOptionStringLocked(
            "stream-lavf-o",
            "reconnect=1,reconnect_streamed=1,reconnect_on_network_error=1,reconnect_on_http_error=%23%408,429,500,502,503,504,reconnect_delay_max=15"
        );
        setMpvOptionStringLocked("network-timeout", "30");
        setMpvOptionStringLocked("hr-seek", "default");
        setMpvOptionStringLocked("cache-pause-initial", "no");

        // Optimal demuxer and stream read chunk sizes for network streams:
        setMpvOptionStringLocked("demuxer-lavf-buffersize", "262144"); // 256 KiB (default: 32 KiB)
        setMpvOptionStringLocked("stream-buffer-size", "524288");       // 512 KiB (default: 128 KiB)
        setMpvOptionStringLocked("vd-queue-enable", "yes");
        setMpvOptionStringLocked("vd-queue-max-samples", "1");

        std::string shaderCacheDirectory = mpvShaderCacheDirectory();
        if (!shaderCacheDirectory.empty()) {
            setMpvOptionStringLocked("gpu-shader-cache-dir", shaderCacheDirectory.c_str());
        }

        if (initialPositionMs > 0) {
            // mpv starts prefetching into the demuxer cache from the start of
            // the file as soon as the file opens, but a `loadfile ... start=`
            // resume only issues its seek after that open. With the full
            // streaming window, the cache therefore races a large forward
            // read-ahead of the head of the file before playback resumes at
            // the saved position. Open with a window just large enough for the
            // container index and stream probing, and widen it once the initial
            // seek has landed (see promoteResumeCache).
            setCacheWindowLocked(kResumeCacheWindow);
            resumeCachePending.store(true);
        } else {
            setCacheWindowLocked(selectedCacheWindow);
        }

        int64_t wid = (int64_t)(intptr_t)containerHwnd;
        int widResult = api.setOption(mpv, "wid", MPV_FORMAT_INT64, &wid);
        if (widResult < 0) {
            throw std::runtime_error(std::string("mpv wid option failed: ") + api.errorText(widResult));
        }

        bool hasUserAgent = false;
        std::string headers;
        for (const std::string &line : headerLines) {
            if (!hasUserAgent && line.size() >= 11) {
                std::string prefix = line.substr(0, 11);
                std::transform(prefix.begin(), prefix.end(), prefix.begin(), [](unsigned char c) { return (char)std::tolower(c); });
                hasUserAgent = prefix == "user-agent:";
            }
            if (!headers.empty()) headers.push_back(',');
            // Escape backslashes and commas in header values
            for (char c : line) {
                if (c == '\\' || c == ',') headers.push_back('\\');
                headers.push_back(c);
            }
        }
        thumbnailHeaderFields = headers;
        thumbnailSetUserAgent = !hasUserAgent;
        initialAudioUrl = audioUrl;
        // Keep the addon User-Agent with its other headers. mpv's separate
        // option changes the outgoing header order and can trigger a CDN 403.
        if (!hasUserAgent) {
            setMpvOptionStringLocked(
                "user-agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
            );
        }
        if (!headers.empty()) {
            setMpvOptionStringLocked("http-header-fields", headers.c_str());
        }
        if (!audioUrl.empty()) {
            setMpvOptionStringLocked("audio-files", audioUrl.c_str());
            setMpvOptionStringLocked("aid", "auto");
        }

        // Custom options go last so they override the app defaults above.
        std::vector<std::string> errors(options.size() / 2);
        if (!applyCustomMpvOptions(api, mpv, options, errors, false)) return false;

        int initResult = api.initialize(mpv);
        if (initResult < 0) {
            if (!options.empty()) return false;
            throw std::runtime_error(std::string("mpv_initialize failed: ") + api.errorText(initResult));
        }
        return options.empty() ||
            (applyCustomMpvOptions(api, mpv, options, errors, true) &&
             !hasReservedFilterLabel(api, mpv, "vf") && !hasReservedFilterLabel(api, mpv, "af"));
    }

    void layoutNativeSubviews() {
        if (!hostHwnd || !IsWindow(hostHwnd)) {
            return;
        }
        RECT bounds = {};
        HWND rootWindow = GetAncestor(hostHwnd, GA_ROOT);
        if (rootWindow && IsWindow(rootWindow) && GetPropW(rootWindow, L"NuvioPipOldProc")) {
            GetClientRect(rootWindow, &bounds);
            LONG rw = std::max<LONG>(1, bounds.right - bounds.left);
            LONG rh = std::max<LONG>(1, bounds.bottom - bounds.top);
            SetWindowPos(hostHwnd, nullptr, 0, 0, rw, rh, SWP_NOZORDER | SWP_NOACTIVATE | SWP_NOCOPYBITS);
        } else {
            GetClientRect(hostHwnd, &bounds);
        }
        LONG width = std::max<LONG>(1, bounds.right - bounds.left);
        LONG height = std::max<LONG>(1, bounds.bottom - bounds.top);
        if (containerHwnd) {
            SetWindowPos(containerHwnd, HWND_TOP, 0, 0, width, height, SWP_SHOWWINDOW | SWP_NOACTIVATE | SWP_NOCOPYBITS);
        }
        if (controller) {
            RECT webBounds = {0, 0, width, height};
            controller->put_Bounds(webBounds);
            controller->put_IsVisible(TRUE);
            // A controls WebView recovered after playback starts can be inserted below mpv's
            // existing child HWND. Keyboard focus still works there, but video covers the UI
            // and receives its mouse input. Keep the video child behind the controls.
            HWND videoWindow = FindWindowExW(containerHwnd, nullptr, L"mpv", nullptr);
            if (videoWindow && GetWindow(videoWindow, GW_HWNDNEXT)) {
                SetWindowPos(videoWindow, HWND_BOTTOM, 0, 0, 0, 0,
                    SWP_NOMOVE | SWP_NOSIZE | SWP_NOACTIVATE);
            }
        }
    }

    void focusNativeControls() {
        if (containerHwnd && IsWindow(containerHwnd)) {
            SetFocus(containerHwnd);
        }
        if (controller) {
            controller->MoveFocus(COREWEBVIEW2_MOVE_FOCUS_REASON_PROGRAMMATIC);
        }
        if (webView && controlsWebReady.load()) {
            webView->ExecuteScript(
                L"(function(){var root=document.getElementById('playerRoot');"
                L"if(root){root.focus({preventScroll:true});}})()",
                nullptr
            );
        }
    }

    void flushPendingControlsJsonIfReady() {
        if (!webView || !controlsWebReady.load()) {
            return;
        }
        std::string controlsJson;
        {
            std::lock_guard<std::mutex> lock(controlsMutex);
            controlsJson = pendingControlsJson;
            // Replay the latest complete state if the controls WebView has to be recreated.
        }
        if (controlsJson.empty()) return;
        std::wstring script =
            L"(function(){if(!window.playerControls)return 'missing';window.playerControls(JSON.parse(" +
            javaScriptStringLiteral(controlsJson) +
            L"));return 'applied';})()";
        webView->ExecuteScript(script.c_str(), nullptr);
        const bool hidden = controlsJson.find("\"controlsVisible\":true") == std::string::npos;
        const bool shown = controlsHidden && !hidden;
        controlsHidden = hidden;
        applyControlsMemoryTarget(hidden);
        // Ticks were slowed while hidden: bring the seek bar up to date as the controls appear.
        if (shown) syncControls();
    }

    // While the controls are hidden the page only advances a hidden seek bar, yet Chromium lets its heap and
    // caches grow for the whole video. Ask it to trim to a low target then, and restore it when they show.
    void applyControlsMemoryTarget(bool low) {
        if (!webView || low == controlsMemoryTargetLow) return;
        ComPtr<ICoreWebView2_19> webView19;
        if (FAILED(webView.As(&webView19)) || !webView19) return;
        if (SUCCEEDED(webView19->put_MemoryUsageTargetLevel(low
                ? COREWEBVIEW2_MEMORY_USAGE_TARGET_LEVEL_LOW
                : COREWEBVIEW2_MEMORY_USAGE_TARGET_LEVEL_NORMAL))) {
            controlsMemoryTargetLow = low;
            lastControlsMemoryTrimAt = GetTickCount64();
        }
    }

    // The trim happens on the switch to Low only; while the controls stay hidden memory creeps back up, so
    // repeat the switch now and then.
    void repeatControlsMemoryTrimIfDue() {
        static constexpr ULONGLONG kTrimIntervalMs = 150000;
        if (!controlsMemoryTargetLow || !webView) return;
        if (GetTickCount64() - lastControlsMemoryTrimAt < kTrimIntervalMs) return;
        ComPtr<ICoreWebView2_19> webView19;
        if (FAILED(webView.As(&webView19)) || !webView19) return;
        lastControlsMemoryTrimAt = GetTickCount64();
        if (SUCCEEDED(webView19->put_MemoryUsageTargetLevel(COREWEBVIEW2_MEMORY_USAGE_TARGET_LEVEL_NORMAL))) {
            webView19->put_MemoryUsageTargetLevel(COREWEBVIEW2_MEMORY_USAGE_TARGET_LEVEL_LOW);
        }
    }

    void syncControls() {
        if (!webView || !controlsWebReady.load()) return;
        double duration = doubleProperty("duration", 0.0);
        double position = doubleProperty("time-pos", 0.0);
        long long bufferedMs = bufferedPositionMs();
        double volumeLevel = volume();
        bool paused = isPaused();
        bool loading = isLoading();
        lastSyncedPaused = paused;
        lastSyncedLoading = loading;
        lastControlsSyncAt = GetTickCount64();
        // Rebuilding the lists reads ~10 properties per track; do it only when the tracks or the selection change,
        // plus every few seconds for metadata mpv fills in later (decoder names, channel counts).
        const std::string trackKey = std::to_string(int64Property("track-list/count", 0)) + "|" +
            stringProperty("aid", "") + "|" + stringProperty("sid", "") + "|" +
            std::to_string(secondaryExternalId.load()) + "|" + stringProperty("path", "");
        if (trackKey != cachedTrackListKey || ++ticksSinceTrackListRefresh >= 10) {
            cachedAudioTracksJson = audioTracksJson();
            cachedSubtitleTracksJson = subtitleTracksJson();
            cachedTrackListKey = trackKey;
            ticksSinceTrackListRefresh = 0;
        }
        std::string audioTracks = cachedAudioTracksJson;
        std::string subtitleTracks = cachedSubtitleTracksJson;

        const auto finite = [](double value) { return std::isfinite(value) ? value : 0.0; };

        // Posted as a web message, not run with ExecuteScript: every tick's script text differs (the position),
        // so ExecuteScript compiled a new script twice a second and the controls renderer kept growing.
        std::ostringstream message;
        message.imbue(std::locale::classic());
        message << "{\"nuvioPlayerUpdate\":{\"duration\":" << finite(duration)
                << ",\"position\":" << finite(position)
                << ",\"bufferedMs\":" << bufferedMs
                << ",\"volumeLevel\":" << finite(volumeLevel)
                << ",\"paused\":" << (paused ? "true" : "false")
                << ",\"loading\":" << (loading ? "true" : "false");
        if (audioTracks != lastPostedAudioTracksJson) {
            message << ",\"audioTracks\":" << audioTracks;
        }
        if (subtitleTracks != lastPostedSubtitleTracksJson) {
            message << ",\"subtitleTracks\":" << subtitleTracks;
        }
        message << "}}";
        std::wstring wideMessage = toWide(message.str());
        if (SUCCEEDED(webView->PostWebMessageAsJson(wideMessage.c_str()))) {
            lastPostedAudioTracksJson = std::move(audioTracks);
            lastPostedSubtitleTracksJson = std::move(subtitleTracks);
        }
    }

    // Thumbfast seek previews: decodes the hovered time on a second libmpv instance and pushes the
    // frame to the controls as a JPEG data URL.
    void requestSeekThumbnail(long long positionMs, bool prewarmOnly = false) {
        if (stopping.load()) return;
        SeekThumbnailer::Source source;
        {
            std::lock_guard<std::mutex> lock(mpvMutex);
            if (!mpv) return;
            source.url = lastLoadedUrl;
            source.headerFields = thumbnailHeaderFields;
            source.setUserAgent = thumbnailSetUserAgent;
            const bool forceHls = forceHlsDemuxer.load();
            if (forceHls || isHlsSource(source.url)) appendHlsFileOptions(source.loadOptions, startupUserOptionNames);
            if (forceHls) {
                if (!source.loadOptions.empty()) source.loadOptions.push_back(',');
                source.loadOptions += "demuxer-lavf-format=hls";
            }
        }
        if (source.url.empty()) return;
        const std::string gamma = stringProperty("video-params/gamma", "");
        source.hdr = gamma == "pq" || gamma == "hlg";

        std::shared_ptr<SeekThumbnailer> active;
        {
            std::lock_guard<std::mutex> lock(thumbnailerMutex);
            if (!thumbnailer) {
                std::weak_ptr<WindowsMpvWebPlayer> weakSelf = shared_from_this();
                thumbnailer = std::make_shared<SeekThumbnailer>(
                    [weakSelf](long long frameMs, const std::string &jpegBase64, int width, int height, bool finalFrame) {
                        auto self = weakSelf.lock();
                        if (!self) return;
                        // A web message, not ExecuteScript: each frame would otherwise compile a new script
                        // carrying the whole JPEG.
                        std::string message = "{\"nuvioThumbfastFrame\":{\"positionMs\":" + std::to_string(frameMs) +
                            ",\"url\":\"data:image/jpeg;base64," + jpegBase64 + "\",\"width\":" + std::to_string(width) +
                            ",\"height\":" + std::to_string(height) + ",\"final\":" + (finalFrame ? "true" : "false") + "}}";
                        self->postUiTask([weakSelf, message = toWide(message)]() {
                            auto uiSelf = weakSelf.lock();
                            if (uiSelf && uiSelf->webView && uiSelf->controlsWebReady.load()) {
                                uiSelf->webView->PostWebMessageAsJson(message.c_str());
                            }
                        });
                    }
                );
            }
            active = thumbnailer;
        }
        if (prewarmOnly) active->prewarm(source, positionMs);
        else active->request(source, positionMs);
    }

    void handleWebMessage(const std::wstring &messageJson) {
        std::string type = extractJsonString(messageJson, L"type");
        if (type.empty()) return;
        double value = extractJsonNumber(messageJson, L"value", 0.0);
        // Input from the page (a seek while the controls are hidden, say) gets its result on the next tick.
        lastControlsSyncAt = 0;

        if (type == "controlsReady") {
            webViewAttemptInFlight = false;
            webViewFailureCount = 0;
            webViewRetryAt = 0;
            controlsWebReady.store(true);
            // A fresh page has no track lists yet: the next tick sends them in full.
            lastPostedAudioTracksJson.clear();
            lastPostedSubtitleTracksJson.clear();
            cachedTrackListKey.clear();
            controlsMemoryTargetLow = false;  // A recreated WebView starts at the normal target.
            flushPendingControlsJsonIfReady();
            syncControls();
            return;
        }
        if (type == "selectSubtitleTrack") {
            selectSubtitleTrackId((int)std::llround(value));
            syncControls();
            return;
        }
        if (type == "setPlaybackState" || type == "setPlaybackStateQuiet") {
            bool shouldPlay = value >= 0.5;
            if (shouldPlay && type == "setPlaybackState" && isEnded()) {
                seekToMilliseconds(0);
            }
            setPaused(!shouldPlay);
            sendPlayerEvent(type, value);
            return;
        }
        if (type == "thumbfastRequest") {
            requestSeekThumbnail((long long)std::llround(value));
            return;
        }
        if (type == "thumbfastPrewarm") {
            requestSeekThumbnail((long long)std::llround(value), true);
            return;
        }
        if (type == "dragWindow") {
            beginWindowDrag();
            return;
        }
        if (type == "resizeWindow") {
            int hitTest = (int)std::llround(value);
            if (hitTest >= 10 && hitTest <= 17) {
                beginWindowResize(hitTest);
            }
            return;
        }
        if (type == "importSubtitleDrop") {
            std::string path = extractJsonString(messageJson, L"path");
            std::string name = extractJsonString(messageJson, L"name");
            std::string content = extractJsonString(messageJson, L"content");
            if (path.empty() && !content.empty()) {
                wchar_t tempPath[MAX_PATH];
                if (GetTempPathW(MAX_PATH, tempPath)) {
                    std::wstring wideName = toWide(name.empty() ? "imported.srt" : name);
                    std::wstring fullTempFile = std::wstring(tempPath) + L"nuvio_" + wideName;
                    FILE *fp = _wfopen(fullTempFile.c_str(), L"wb");
                    if (fp) {
                        fwrite(content.data(), 1, content.size(), fp);
                        fclose(fp);
                        path = toUtf8(fullTempFile);
                    }
                }
            }
            if (!path.empty()) {
                {
                    std::lock_guard<std::mutex> lock(importedSubtitleMutex);
                    lastImportedSubtitleInfo = path + "|" + (name.empty() ? "Imported Subtitle" : name);
                }
                sendPlayerEvent("externalSubtitleImported", 0.0);
            }
            return;
        }
        sendPlayerEvent(type, value);
    }

    static std::string extractJsonString(const std::wstring &json, const std::wstring &field) {
        std::wstring key = L"\"" + field + L"\"";
        size_t keyIndex = json.find(key);
        if (keyIndex == std::wstring::npos) return std::string();
        size_t colon = json.find(L':', keyIndex + key.size());
        if (colon == std::wstring::npos) return std::string();
        size_t quote = json.find(L'"', colon + 1);
        if (quote == std::wstring::npos) return std::string();

        std::wstring result;
        bool escaping = false;
        for (size_t index = quote + 1; index < json.size(); index++) {
            wchar_t ch = json[index];
            if (escaping) {
                switch (ch) {
                    case L'"': result.push_back(L'"'); break;
                    case L'\\': result.push_back(L'\\'); break;
                    case L'/': result.push_back(L'/'); break;
                    case L'b': result.push_back(L'\b'); break;
                    case L'f': result.push_back(L'\f'); break;
                    case L'n': result.push_back(L'\n'); break;
                    case L'r': result.push_back(L'\r'); break;
                    case L't': result.push_back(L'\t'); break;
                    default: result.push_back(ch); break;
                }
                escaping = false;
                continue;
            }
            if (ch == L'\\') {
                escaping = true;
                continue;
            }
            if (ch == L'"') break;
            result.push_back(ch);
        }
        return toUtf8(result);
    }

    static double extractJsonNumber(const std::wstring &json, const std::wstring &field, double fallback) {
        std::wstring key = L"\"" + field + L"\"";
        size_t keyIndex = json.find(key);
        if (keyIndex == std::wstring::npos) return fallback;
        size_t colon = json.find(L':', keyIndex + key.size());
        if (colon == std::wstring::npos) return fallback;
        size_t start = json.find_first_not_of(L" \t\r\n", colon + 1);
        if (start == std::wstring::npos) return fallback;
        size_t end = start;
        while (end < json.size()) {
            wchar_t ch = json[end];
            if (!(std::iswdigit(ch) || ch == L'-' || ch == L'+' || ch == L'.' || ch == L'e' || ch == L'E')) {
                break;
            }
            end++;
        }
        if (end <= start) return fallback;
        try {
            return std::stod(json.substr(start, end - start));
        } catch (...) {
            return fallback;
        }
    }

    // Re-checks the source transfer when the video format is known or changes, so
    // RTX Video HDR is attached only to SDR sources.
    void updateRtxForSource() {
        const std::string gamma = stringProperty("video-params/gamma", "");
        if (gamma.empty()) return;
        const bool sourceIsHdr = gamma == "pq" || gamma == "hlg";
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv || !rtxHdrRequested || sourceIsHdr == rtxSourceIsHdr) return;
        rtxSourceIsHdr = sourceIsHdr;
        if (rtxFilterAttached) setRtxFilterLocked(true);
    }

    // Debug-log forwarding attaches this thread to the JVM on first use and stays attached until
    // the loop exits; attaching per message at mpv "v" level is far too costly.
    struct LogThreadAttachment {
        JavaVM *vm = nullptr;
        JNIEnv *env = nullptr;
        bool attached = false;
        ~LogThreadAttachment() {
            if (attached && vm) vm->DetachCurrentThread();
        }
    };

    void drainMpvEvents() {
        LogThreadAttachment logAttachment;
        while (!stopping.load()) {
            mpv_handle *current = nullptr;
            {
                std::lock_guard<std::mutex> lock(mpvMutex);
                current = mpv;
            }
            if (!current) {
                return;
            }

            mpv_event *event = mpvApi().waitEvent(current, 0.5);
            if (!event) continue;
            // Read before handleStartupEvent clears it: the end of a file being replaced is no failure.
            const bool replacedFileEnded = event->event_id == MPV_EVENT_END_FILE && replacingSource.load();
            if (event->event_id == MPV_EVENT_START_FILE) clearLoadError();
            updateSourceOpenStage(event->event_id);
            if (startupPhase.load()) handleStartupEvent(*event);
            if (event->event_id == MPV_EVENT_PLAYBACK_RESTART) {
                // MPV_EVENT_FILE_LOADED is not enough here: mpv posts it before
                // it applies the `start=` seek of a resuming loadfile. Playback
                // restart is the documented "seek is finished" signal, so the
                // first one after a resuming load is the one that means the
                // read-ahead from byte 0 is over.
                promoteResumeCache();
            }
            if (event->event_id == MPV_EVENT_SHUTDOWN) {
                return;
            }
            if (event->event_id == MPV_EVENT_VIDEO_RECONFIG) {
                updateRtxForSource();
                refitAspectZoom();
            }
            if (event->event_id == MPV_EVENT_PROPERTY_CHANGE && event->reply_userdata == kOsdDimensionsObserveId) {
                refitAspectZoom();
            }
            if (event->event_id == MPV_EVENT_LOG_MESSAGE && event->data) {
                const auto &message = *static_cast<const mpv_event_log_message *>(event->data);
                if (message.text && gDebugLogEnabled.load()) {
                    forwardDebugLog(logAttachment, message.level ? message.level : "", message.prefix ? message.prefix : "", message.text);
                }
                // Startup raises the level to "v" for HLS detection; failure handling keeps
                // seeing only fatal/error/warn (log_level <= 30), as before.
                if (message.text && message.log_level <= 30) {
                    handleMpvLog(message.prefix ? message.prefix : "", message.text);
                }
                if (message.text && message.log_level <= 40) {
                    recordLoadErrorLog(message.log_level, message.prefix ? message.prefix : "", message.text);
                }
            }
            if (event->event_id == MPV_EVENT_END_FILE && event->data && !replacedFileEnded && !stopping.load()) {
                const auto &end = *static_cast<const mpv_event_end_file *>(event->data);
                if (end.reason == MPV_END_FILE_REASON_ERROR) {
                    {
                        std::lock_guard<std::mutex> lock(loadErrorMutex);
                        loadErrorFile = mpvApi().errorText(end.error);
                    }
                    sendPlayerEvent("loadFailed", static_cast<double>(end.error));
                }
            }
        }
    }

    void clearLoadError() {
        std::lock_guard<std::mutex> lock(loadErrorMutex);
        loadErrorLog.clear();
        loadErrorFile.clear();
    }

    // Keeps the latest error, warning and info messages; the app picks the ones that explain a
    // failed load. Each entry is one "level<TAB>prefix<TAB>text" line.
    void recordLoadErrorLog(int level, const char *prefix, const char *text) {
        static constexpr size_t kMaxLines = 40;
        static constexpr size_t kMaxText = 400;
        std::string body(text);
        while (!body.empty() && (body.back() == '\n' || body.back() == '\r' || body.back() == ' ')) body.pop_back();
        if (body.empty()) return;
        if (body.size() > kMaxText) body.resize(kMaxText);
        std::string head(prefix);
        for (auto *part : {&head, &body}) {
            std::replace(part->begin(), part->end(), '\t', ' ');
            std::replace(part->begin(), part->end(), '\n', ' ');
            std::replace(part->begin(), part->end(), '\r', ' ');
        }
        std::lock_guard<std::mutex> lock(loadErrorMutex);
        loadErrorLog.push_back(std::to_string(level) + "\t" + head + "\t" + body);
        if (loadErrorLog.size() > kMaxLines) loadErrorLog.erase(loadErrorLog.begin());
    }

public:
    // The libmpv error the last file ended with, then its recent messages, one per line.
    std::string loadErrorDetails() {
        std::lock_guard<std::mutex> lock(loadErrorMutex);
        std::string out = loadErrorFile;
        for (const auto &line : loadErrorLog) {
            out.push_back('\n');
            out += line;
        }
        return out;
    }

private:

    void updateSourceOpenStage(mpv_event_id eventId) {
        if (eventId != MPV_EVENT_START_FILE && eventId != MPV_EVENT_FILE_LOADED &&
            eventId != MPV_EVENT_END_FILE) return;

        // Serialize with loadfile so outgoing events cannot complete a replacement.
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (eventId == MPV_EVENT_START_FILE) {
            sourceOpenStage.store(SourceOpenStage::Opening);
        } else if (sourceOpenStage.load() != SourceOpenStage::AwaitingStart) {
            sourceOpenStage.store(eventId == MPV_EVENT_FILE_LOADED
                ? SourceOpenStage::Opened : SourceOpenStage::Ended);
        }
    }

    // An HLS playlist served from a URL without "m3u8" (so not trimmed up front) is recognised
    // from FFmpeg's first response: its MIME type, or the lavf probe picking the hls demuxer.
    static bool isHlsDetectionLine(std::string_view prefix, std::string_view text) {
        if (prefix == "lavf") return text.rfind("Found 'hls'", 0) == 0;
        if (prefix != "ffmpeg") return false;
        if (text.rfind("Mime-type: '", 0) != 0) return false;
        std::string lower(text);
        std::transform(lower.begin(), lower.end(), lower.begin(), [](unsigned char c) { return (char)std::tolower(c); });
        return lower.find("mpegurl") != std::string::npos;
    }

    // FFmpeg's hls probe saw an HLS playlist but refused it because neither the URL extension
    // nor the MIME type is an HLS one (e.g. "playlist.jpg" served as image/jpeg). mpv then
    // opens it as something else (a still image for .jpg/.png) or fails.
    static bool isDisguisedHlsLine(std::string_view prefix, std::string_view text) {
        return prefix == "ffmpeg" &&
            text.rfind("Not detecting m3u8/hls with non standard extension", 0) == 0;
    }

    // Reopens the still-opening source with the hls demuxer forced. Runs on the event thread
    // before the image fallback can finish startup.
    void reloadAsForcedHls() {
        std::string url;
        {
            std::lock_guard<std::mutex> lock(mpvMutex);
            url = lastLoadedUrl;
        }
        if (url.empty() || forceHlsDemuxer.exchange(true)) return;
        // Leave the master trim alone: the forced reload already opens the source as HLS.
        hlsDetectionSent.store(true);
        (void)reloadStartupSource(url);
    }

    void handleStartupEvent(const mpv_event &event) {
        switch (event.event_id) {
            case MPV_EVENT_LOG_MESSAGE:
                if (event.data) {
                    const auto &message = *static_cast<const mpv_event_log_message *>(event.data);
                    if (message.text && !forceHlsDemuxer.load() && !replacingSource.load() &&
                        isDisguisedHlsLine(message.prefix ? message.prefix : "", message.text)) {
                        reloadAsForcedHls();
                        break;
                    }
                    if (message.text && !hlsDetectionSent.load() && !replacingSource.load() &&
                        isHlsDetectionLine(message.prefix ? message.prefix : "", message.text) &&
                        !hlsDetectionSent.exchange(true)) {
                        sendPlayerEvent("hlsDetected", 0.0);
                    }
                }
                break;
            case MPV_EVENT_START_FILE:
                // External tracks added to the replaced file went with it; let the app re-add
                // them now that the replacement is the playing file.
                if (replacementStarting.exchange(false)) sendPlayerEvent("startupSourceReplaced", 0.0);
                break;
            case MPV_EVENT_FILE_LOADED:
                // The source is open, so its content type is known: stop the verbose messages.
                if (!replacingSource.load()) setStartupLogLevel("warn");
                break;
            case MPV_EVENT_PLAYBACK_RESTART:
                finishStartup();
                return;
            case MPV_EVENT_END_FILE:
                // The file being replaced by reloadStartupSource ends first; startup goes on
                // with the replacement.
                if (replacingSource.exchange(false)) {
                    replacementStarting.store(true);
                    break;
                }
                finishStartup();
                return;
            default:
                break;
        }
        const auto elapsedMs = std::chrono::duration_cast<std::chrono::milliseconds>(
            std::chrono::steady_clock::now() - startupBegan).count();
        if (elapsedMs > kStartupPhaseMaxMs) {
            finishStartup();
        }
    }

    void setStartupLogLevel(const char *level) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (mpv) (void)mpvApi().requestLogMessages(mpv, mpvLogLevel(level));
    }

    void finishStartup() {
        startupPhase.store(false);
        initialStartPending.store(false);
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        (void)mpvApi().requestLogMessages(mpv, mpvLogLevel("warn"));
    }

public:
    // Called when debug logging is toggled mid-playback; startup keeps its own "v" level.
    void applyDebugLogLevel() {
        if (startupPhase.load()) return;
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (mpv) (void)mpvApi().requestLogMessages(mpv, mpvLogLevel("warn"));
    }

private:

    void forwardDebugLog(LogThreadAttachment &attachment, const char *level, const char *prefix, const char *text) {
        jclass sinkClass = gDebugLogClass.load();
        jmethodID sinkMethod = gDebugLogMethod.load();
        if (!sinkClass || !sinkMethod) return;
        if (!attachment.env) {
            attachment.vm = javaVm;
            attachment.env = jniEnvDidAttach(&attachment.attached);
            if (!attachment.env) return;
        }
        JNIEnv *env = attachment.env;
        jstring levelText = newJavaStringUtf8(env, level);
        jstring prefixText = newJavaStringUtf8(env, prefix);
        jstring messageText = newJavaStringUtf8(env, text);
        env->CallStaticVoidMethod(sinkClass, sinkMethod, levelText, prefixText, messageText);
        if (env->ExceptionCheck()) env->ExceptionClear();
        if (levelText) env->DeleteLocalRef(levelText);
        if (prefixText) env->DeleteLocalRef(prefixText);
        if (messageText) env->DeleteLocalRef(messageText);
    }

    void handleMpvLog(std::string_view prefix, std::string_view message) {
        bool svpFailed = false;
        bool nightModeFailed = false;
        {
            std::lock_guard<std::mutex> lock(mpvMutex);
            if (!mpv || stopping.load()) return;
            const auto disabled = [&](const std::string &label) {
                return message == "Disabling filter " + label + " because it has failed.\n";
            };
            if (!activeSvpLabel.empty() && disabled(activeSvpLabel)) {
                svpFailed = true;
                svpStatus = "failed";
                restoreWithoutSvpLocked();
            } else if (!activeAudioFilter.empty() && disabled(kNightFilterLabel)) {
                nightModeFailed = true;
                nightFilterStatus = "failed";
                if (changeFilterLocked("af", "remove", std::string("@") + kNightFilterLabel)) {
                    activeAudioFilter.clear();
                }
            } else if (rtxFilterAttached && (disabled(kRtxFilterLabel) || disabled(kRtxHdrFormatLabel))) {
                rtxStatus = "failed";
            } else if (!userShaderPaths.empty() || !appliedBundledShaders.empty()) {
                auto line = lowerCopy(std::string(message));
                std::replace(line.begin(), line.end(), '/', '\\');
                const bool failure = line.find("fail") != std::string::npos ||
                    line.find("error") != std::string::npos || line.find("could not") != std::string::npos;
                if (failure) {
                    for (const auto *paths : {&userShaderPaths, &appliedBundledShaders}) {
                        for (const auto &path : *paths) {
                            auto normalized = lowerCopy(path);
                            std::replace(normalized.begin(), normalized.end(), '/', '\\');
                            if (line.find(normalized) != std::string::npos) {
                                if (std::find(shaderReadFailures.begin(), shaderReadFailures.end(), path) == shaderReadFailures.end()) {
                                    shaderReadFailures.push_back(path);
                                }
                                return;
                            }
                        }
                    }
                    if (prefix.substr(0, 3) == "vo/" &&
                        (line.find("shader") != std::string::npos || line.find("glsl") != std::string::npos)) {
                        shaderError = "Renderer reported a shader error";
                    }
                }
            }
        }
        if (svpFailed) sendPlayerEvent("svp_error", 0.0);
        if (nightModeFailed) sendPlayerEvent("audio_night_filter_error", 0.0);
    }

    JNIEnv *jniEnvDidAttach(bool *didAttach) {
        if (didAttach) *didAttach = false;
        if (!javaVm) return nullptr;
        JNIEnv *env = nullptr;
        jint status = javaVm->GetEnv((void **)&env, JNI_VERSION_1_6);
        if (status == JNI_OK) return env;
        if (status != JNI_EDETACHED) return nullptr;
        if (javaVm->AttachCurrentThread((void **)&env, nullptr) != JNI_OK) {
            return nullptr;
        }
        if (didAttach) *didAttach = true;
        return env;
    }

    void sendPlayerEvent(const std::string &type, double value) {
        if (!eventSink || !eventMethod) return;
        bool didAttach = false;
        JNIEnv *env = jniEnvDidAttach(&didAttach);
        if (!env) return;

        jstring eventType = newJavaStringUtf8(env, type);
        env->CallVoidMethod(eventSink, eventMethod, eventType, (jdouble)value);
        if (env->ExceptionCheck()) {
            env->ExceptionClear();
        }
        if (eventType) {
            env->DeleteLocalRef(eventType);
        }
        if (didAttach) {
            javaVm->DetachCurrentThread();
        }
    }

    // HLS fetches every playlist and segment as its own HTTP request, so the
    // global network policy (30 s socket timeout, reconnect backoff up to 15 s)
    // is paid once per stuck request: opening probes each rendition in turn
    // and a hung or prematurely closed segment stalls playback for 30-60 s.
    // These are file-local loadfile options, so they reset when the file ends
    // and other stream types keep the global policy.
    static bool isHlsSource(const std::string &url) {
        std::string lower = url.substr(0, url.find('#'));
        std::transform(lower.begin(), lower.end(), lower.begin(), [](unsigned char c) { return (char)std::tolower(c); });
        if (lower.find("m3u8") != std::string::npos) return true;
        const std::string path = lower.substr(0, lower.find('?'));
        return path.size() >= 4 && path.compare(path.size() - 4, 4, ".m3u") == 0;
    }

    // mpv's %N% quoting keeps commas inside a loadfile option value.
    static std::string quoteMpvValue(const std::string &value) {
        return "%" + std::to_string(value.size()) + "%" + value;
    }

    static void appendHlsFileOptions(std::string &loadOptions, const std::vector<std::string> &userOptionNames) {
        const auto userSet = [&userOptionNames](const char *name) {
            return std::find(userOptionNames.begin(), userOptionNames.end(), name) != userOptionNames.end();
        };
        const auto append = [&loadOptions](const char *name, const std::string &value) {
            if (!loadOptions.empty()) loadOptions.push_back(',');
            loadOptions += name;
            loadOptions.push_back('=');
            loadOptions += quoteMpvValue(value);
        };
        // A stuck segment or playlist read fails after 10 s instead of 30 s.
        if (!userSet("network-timeout")) append("network-timeout", "10");
        // Same reconnect triggers as the global policy, but give up after the
        // 0 s and 1 s attempts (FFmpeg's next delay, 3 s, exceeds the cap) so
        // FFmpeg's HLS demuxer moves on instead of backing off for ~26 s.
        // FFmpeg's HLS demuxer forwards only a few AVIO options (headers,
        // cookies, user agent, rw_timeout, ...) to segment requests, so
        // network-timeout ("timeout") stops at the master playlist; rw_timeout
        // (microseconds) is what bounds a stalled segment read.
        // No reconnect_streamed: segments served chunked (no Content-Length) are
        // "streamed" to FFmpeg, so with it every normal segment end reads as a
        // dropped connection. FFmpeg then reconnects, and a server that ignores
        // Range sends the whole segment again, which is appended: timestamps jump
        // back and mpv resets playback to an earlier position.
        if (!userSet("stream-lavf-o")) {
            append("stream-lavf-o",
                "reconnect=1,reconnect_on_network_error=1,"
                "reconnect_on_http_error=" + quoteMpvValue("408,429,500,502,503,504") +
                ",reconnect_delay_max=2,rw_timeout=10000000");
        }
    }

    void sendPlayerLog(const char *prefix, int level, const char *text) {
        if (!eventSink || !logMethod || !text) return;
        bool didAttach = false;
        JNIEnv *env = jniEnvDidAttach(&didAttach);
        if (!env) return;

        jstring prefixText = newJavaStringUtf8(env, prefix ? prefix : "");
        jstring messageText = newJavaStringUtf8(env, text);
        env->CallVoidMethod(eventSink, logMethod, prefixText, (jint)level, messageText);
        if (env->ExceptionCheck()) {
            env->ExceptionClear();
        }
        if (prefixText) env->DeleteLocalRef(prefixText);
        if (messageText) env->DeleteLocalRef(messageText);
        if (didAttach) {
            javaVm->DetachCurrentThread();
        }
    }

    void setMpvOptionStringLocked(const char *name, const char *value) {
        (void)mpvApi().setOptionString(mpv, name, value);
    }

    // Applies a cache window before mpv_initialize, so the values are in place
    // by the time the first file is opened.
    void setCacheWindowLocked(const MpvCacheWindow &window) {
        setMpvOptionStringLocked("demuxer-max-bytes", std::to_string(window.maxBytes).c_str());
        setMpvOptionStringLocked("demuxer-max-back-bytes", std::to_string(window.maxBackBytes).c_str());
        setMpvOptionStringLocked("cache-secs", std::to_string((int64_t)window.seconds).c_str());
        setMpvOptionStringLocked("demuxer-readahead-secs", std::to_string((int64_t)window.seconds).c_str());
        setMpvOptionStringLocked("demuxer-seekable-cache", "yes");
        setMpvOptionStringLocked("force-seekable", "yes");
    }

    // Widens the demuxer cache from the resume window to the streaming window
    // after a resume's initial seek has landed. Setting the options as properties
    // (rather than options) is what makes this reach the already-open demuxer:
    // its worker re-reads the config and re-applies update_opts whenever it
    // changes, and a growing window is applied in place without dropping the
    // packets already buffered at the resumed position.
    void promoteResumeCache() {
        if (!resumeCachePending.exchange(false)) return;
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return;
        restoreStreamingCacheLocked();
    }

    // Caller owns mpvMutex. Keep an unfinished resume's smaller window intact.
    void restoreStreamingCacheLocked() {
        const auto window = effectivePlaybackBuffer(selectedCacheWindow, resumeCachePending.load(), svpCacheOverride);
        int64_t maxBytes = window.maxBytes;
        int64_t maxBackBytes = window.maxBackBytes;
        double seconds = window.seconds;
        std::string maxBytesStr = std::to_string(maxBytes);
        std::string maxBackBytesStr = std::to_string(maxBackBytes);
        std::string secondsStr = std::to_string((int64_t)seconds);
        if (!userOptionSetLocked("demuxer-max-bytes")) {
            (void)mpvApi().setPropertyString(mpv, "demuxer-max-bytes", maxBytesStr.c_str());
            (void)mpvApi().setProperty(mpv, "demuxer-max-bytes", MPV_FORMAT_INT64, &maxBytes);
        }
        if (!userOptionSetLocked("demuxer-max-back-bytes")) {
            (void)mpvApi().setPropertyString(mpv, "demuxer-max-back-bytes", maxBackBytesStr.c_str());
            (void)mpvApi().setProperty(mpv, "demuxer-max-back-bytes", MPV_FORMAT_INT64, &maxBackBytes);
        }
        if (!userOptionSetLocked("cache-secs")) {
            (void)mpvApi().setPropertyString(mpv, "cache-secs", secondsStr.c_str());
            (void)mpvApi().setProperty(mpv, "cache-secs", MPV_FORMAT_DOUBLE, &seconds);
        }
        if (!userOptionSetLocked("demuxer-readahead-secs")) {
            (void)mpvApi().setPropertyString(mpv, "demuxer-readahead-secs", secondsStr.c_str());
            (void)mpvApi().setProperty(mpv, "demuxer-readahead-secs", MPV_FORMAT_DOUBLE, &seconds);
        }
    }

    double doubleProperty(const char *name, double fallback) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return fallback;
        double value = fallback;
        int result = mpvApi().getProperty(mpv, name, MPV_FORMAT_DOUBLE, &value);
        if (result < 0) {
            return fallback;
        }
        return value;
    }

    long long int64Property(const char *name, long long fallback) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return fallback;
        int64_t value = fallback;
        int result = mpvApi().getProperty(mpv, name, MPV_FORMAT_INT64, &value);
        if (result < 0) {
            return fallback;
        }
        return value;
    }

    bool flagProperty(const char *name, bool fallback) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return fallback;
        int flag = fallback ? 1 : 0;
        int result = mpvApi().getProperty(mpv, name, MPV_FORMAT_FLAG, &flag);
        if (result < 0) {
            return fallback;
        }
        return flag != 0;
    }

    std::string stringProperty(const char *name, const std::string &fallback) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return fallback;
        char *value = nullptr;
        int propertyResult = mpvApi().getProperty(mpv, name, MPV_FORMAT_STRING, &value);
        if (propertyResult < 0 || !value) {
            return fallback;
        }
        std::string result(value);
        mpvApi().freeValue(value);
        return result;
    }

    bool setStringProperty(const char *name, const std::string &value) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        return mpv && mpvApi().setPropertyString(mpv, name, value.c_str()) >= 0;
    }

    // Caller owns mpvMutex. Options set by the custom mpv config win over app-driven values.
    bool userOptionSetLocked(const char *name) const {
        return std::find(startupUserOptionNames.begin(), startupUserOptionNames.end(), name) != startupUserOptionNames.end();
    }

    bool setAppStringProperty(const char *name, const std::string &value) {
        std::lock_guard<std::mutex> lock(mpvMutex);
        return mpv && !userOptionSetLocked(name) && mpvApi().setPropertyString(mpv, name, value.c_str()) >= 0;
    }

    bool command(const std::vector<std::string> &args) {
        if (args.empty()) return false;
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv) return false;
        std::vector<const char *> cargs;
        cargs.reserve(args.size() + 1);
        for (const std::string &arg : args) {
            cargs.push_back(arg.c_str());
        }
        cargs.push_back(nullptr);
        return mpvApi().command(mpv, cargs.data()) >= 0;
    }

    std::map<int, std::string> subtitleTrackIds() {
        std::map<int, std::string> tracks;
        const auto count = int64Property("track-list/count", 0);
        for (long long index = 0; index < count; ++index) {
            if (trackStringAtIndex(index, "type") != "sub") continue;
            const auto id = int64Property(("track-list/" + std::to_string(index) + "/id").c_str(), -1);
            if (id >= 0) tracks.emplace(static_cast<int>(id), trackStringAtIndex(index, "codec"));
        }
        return tracks;
    }

    SecondarySubtitleBounds measureSecondarySubtitle(const std::string &ass, int width) {
        auto stringNode = [](const char *text) {
            mpv_node node{};
            node.format = MPV_FORMAT_STRING;
            node.u.string = const_cast<char *>(text);
            return node;
        };
        auto intNode = [](int64_t value) {
            mpv_node node{};
            node.format = MPV_FORMAT_INT64;
            node.u.int64 = value;
            return node;
        };
        mpv_node yes{};
        yes.format = MPV_FORMAT_FLAG;
        yes.u.flag = 1;
        const char *keys[] = {"name", "id", "format", "data", "res_x", "res_y", "hidden", "compute_bounds"};
        char *mutableKeys[8];
        for (int i = 0; i < 8; ++i) mutableKeys[i] = const_cast<char *>(keys[i]);
        mpv_node values[] = {
            stringNode("osd-overlay"), intNode(SECONDARY_SUBTITLE_MEASUREMENT_ID),
            stringNode("ass-events"), stringNode(ass.c_str()), intNode(width), intNode(720), yes, yes,
        };
        mpv_node_list args{8, values, mutableKeys};
        mpv_node command{};
        command.format = MPV_FORMAT_NODE_MAP;
        command.u.list = &args;
        mpv_node result{};
        SecondarySubtitleBounds bounds;
        std::lock_guard<std::mutex> lock(mpvMutex);
        if (!mpv || mpvApi().commandNode(mpv, &command, &result) < 0) return bounds;
        if (result.format == MPV_FORMAT_NODE_MAP) {
            auto *list = result.u.list;
            for (int i = 0; i < list->num; ++i) {
                const auto &value = list->values[i];
                if (value.format != MPV_FORMAT_INT64 && value.format != MPV_FORMAT_DOUBLE) continue;
                const double coordinate = value.format == MPV_FORMAT_INT64
                    ? static_cast<double>(value.u.int64) : value.u.double_;
                const std::string key = list->keys[i];
                if (key == "x0") bounds.left = coordinate;
                if (key == "y0") bounds.top = coordinate;
                if (key == "x1") bounds.right = coordinate;
                if (key == "y1") bounds.bottom = coordinate;
            }
        }
        mpvApi().freeNodeContents(&result);
        return bounds;
    }

    void updateSecondarySubtitleVisibility() {
        const bool visible = subtitlesVisible && (secondarySubtitleBitmap || (secondarySubtitleEnabled && secondaryUseLibass));
        setStringProperty("secondary-sub-visibility", visible ? "yes" : "no");
    }

    void updateSecondarySubtitleOverlay(const std::string &ass, int width = 0, double height = 0) {
        if (ass == secondarySubtitleOverlay && width == secondarySubtitleOverlayWidth &&
            secondarySubtitleAppliedBox == secondarySubtitleBox &&
            (secondarySubtitleBox.empty() || height == secondarySubtitleOverlayHeight)) return;
        std::string output = ass;
        if (!ass.empty() && !secondarySubtitleBox.empty()) {
            const auto bounds = measureSecondarySubtitle(ass, width);
            if (bounds.right > bounds.left && bounds.bottom > bounds.top &&
                std::isfinite(bounds.left) && std::isfinite(bounds.top) &&
                std::isfinite(bounds.right) && std::isfinite(bounds.bottom)) {
                const auto x = std::to_string(bounds.left - SECONDARY_SUBTITLE_BOX_LEFT);
                const auto y = std::to_string(bounds.top - SECONDARY_SUBTITLE_BOX_TOP);
                // ASS vector paths use integer coordinates. Drawing scale 4 retains eighth-unit precision.
                const auto w = std::to_string(std::lround(8 * (bounds.right - bounds.left +
                    SECONDARY_SUBTITLE_BOX_LEFT + SECONDARY_SUBTITLE_BOX_RIGHT)));
                const auto h = std::to_string(std::lround(8 * (bounds.bottom - bounds.top +
                    SECONDARY_SUBTITLE_BOX_TOP + SECONDARY_SUBTITLE_BOX_BOTTOM)));
                output = "{\\an7\\pos(" + x + "," + y + ")\\bord0\\shad0\\blur0" + secondarySubtitleBox +
                    "\\p4}m 0 0 l " + w + " 0 " + w + " " + h + " 0 " + h + "{\\p0}\n" + ass;
            }
        }
        const bool applied = ass.empty()
            ? command({"osd-overlay", SECONDARY_SUBTITLE_OVERLAY_ID, "none", ""})
            : command({"osd-overlay", SECONDARY_SUBTITLE_OVERLAY_ID, "ass-events", output, std::to_string(width), "720"});
        if (applied) {
            secondarySubtitleOverlay = ass;
            secondarySubtitleOverlayWidth = width;
            secondarySubtitleOverlayHeight = height;
            secondarySubtitleAppliedBox = secondarySubtitleBox;
        }
    }

    double rawPositionSeconds() {
        double position = doubleProperty("time-pos", 0.0);
        if (resumeCachePending.load() && position > 0.0) {
            promoteResumeCache();
        }
        return std::isfinite(position) ? std::max(position, 0.0) : 0.0;
    }

    double effectiveCachePositionSeconds() {
        double position = rawPositionSeconds();
        // Only until the resume seek lands: afterwards a keyframe resume can legitimately sit
        // several seconds before the saved position.
        if (initialStartPending.load() && initialStartSeconds > 0.0 && position + 5.0 < initialStartSeconds) {
            return initialStartSeconds;
        }
        return position;
    }

    double cacheAheadSeconds() {
        double effectivePosition = effectiveCachePositionSeconds();
        double cacheDuration = doubleProperty("demuxer-cache-duration", 0.0);
        if (std::isfinite(cacheDuration) && cacheDuration > 0.0) {
            return cacheDuration;
        }

        double cacheTime = doubleProperty("demuxer-cache-time", 0.0);
        if (std::isfinite(cacheTime) && cacheTime > 0.0) {
            if (cacheTime >= effectivePosition) {
                return cacheTime - effectivePosition;
            }
            return 0.0;
        }

        return 0.0;
    }

    void removeExternalSubtitleTracks() {
        std::lock_guard<std::mutex> lock(secondarySubtitleMutex);
        long long count = int64Property("track-list/count", 0);
        if (count <= 0) return;
        for (long long index = count - 1; index >= 0; index--) {
            std::string prefix = "track-list/" + std::to_string(index);
            std::string type = stringProperty((prefix + "/type").c_str(), "");
            bool external = flagProperty((prefix + "/external").c_str(), false);
            if (type == "sub" && external) {
                long long trackId = int64Property((prefix + "/id").c_str(), -1);
                if (trackId >= 0 && trackId != secondaryExternalId.load()) {
                    command({"sub-remove", std::to_string(trackId)});
                }
            }
        }
    }

    std::string tracksJsonForType(const std::string &wantedType) {
        long long count = int64Property("track-list/count", 0);
        const auto primarySubtitleId = wantedType == "sub" ? int64Property("sid", -1) : -1;
        std::ostringstream json;
        json << "[";
        int logicalIndex = 0;
        bool first = true;
        for (long long index = 0; index < count; index++) {
            std::string prefix = "track-list/" + std::to_string(index);
            std::string type = stringProperty((prefix + "/type").c_str(), "");
            if (type != wantedType) continue;

            long long trackId = int64Property((prefix + "/id").c_str(), logicalIndex + 1);
            if (type == "sub" && trackId == secondaryExternalId.load()) continue;
            std::string title = trackStringAtIndex(index, "title");
            std::string language = trackStringAtIndex(index, "lang");
            std::string codec = trackStringAtIndex(index, "codec");
            std::string decoderDescription = trackStringAtIndex(index, "decoder-desc");
            std::string channels = trackStringAtIndex(index, "demux-channels");
            long long channelCount = int64Property((prefix + "/demux-channel-count").c_str(), 0);
            bool selected = type == "sub"
                ? trackId == primarySubtitleId
                : flagProperty((prefix + "/selected").c_str(), false);
            bool forced = flagProperty((prefix + "/forced").c_str(), false);
            // Styled and bitmap subtitle formats get a badge in the app, so keep the codec out of the label.
            const bool badgeCodec = type == "sub" && isBadgeSubtitleCodec(codec);
            std::string label = formatTrackTitle(
                type, logicalIndex, title, language,
                badgeCodec ? std::string() : codec,
                badgeCodec ? std::string() : decoderDescription,
                channels, (int)channelCount
            );

            if (!first) json << ",";
            first = false;
            json << "{"
                 << "\"index\":" << logicalIndex << ","
                 << "\"id\":\"" << jsonEscape(std::to_string(trackId)) << "\","
                 << "\"label\":\"" << jsonEscape(label) << "\","
                 << "\"language\":\"" << jsonEscape(language) << "\","
                 << "\"codec\":\"" << jsonEscape(codec) << "\","
                 << "\"selected\":" << (selected ? "true" : "false") << ","
                 << "\"forced\":" << (forced ? "true" : "false")
                 << "}";
            logicalIndex++;
        }
        json << "]";
        return json.str();
    }

    static bool isBadgeSubtitleCodec(const std::string &codec) {
        return codec == "ass" || codec == "ssa" || codec == "hdmv_pgs_subtitle" || codec == "pgssub" ||
            codec == "dvd_subtitle" || codec == "dvdsub" || codec == "dvb_subtitle" || codec == "dvbsub";
    }

    std::string trackStringAtIndex(long long index, const std::string &field) {
        return trim(stringProperty(("track-list/" + std::to_string(index) + "/" + field).c_str(), ""));
    }

    std::string formatTrackTitle(
        const std::string &type,
        int index,
        const std::string &title,
        const std::string &language,
        const std::string &codec,
        const std::string &decoderDescription,
        const std::string &channels,
        int channelCount
    ) {
        std::string base = !trim(title).empty()
            ? trim(title)
            : (!trim(language).empty()
                ? trim(language)
                : (type == "sub" ? "Subtitle " + std::to_string(index + 1) : "Track " + std::to_string(index + 1)));
        std::string codecName = codecDisplayName(codec);
        if (codecName.empty()) codecName = codecDisplayName(decoderDescription);
        std::string channelName = type == "audio" ? channelLayoutName(channels, channelCount) : "";

        std::vector<std::string> details;
        for (const std::string &detail : {channelName, codecName}) {
            if (!detail.empty() && !containsCaseInsensitive(base, detail)) {
                details.push_back(detail);
            }
        }
        if (details.empty()) return base;
        std::string suffix;
        for (size_t detailIndex = 0; detailIndex < details.size(); detailIndex++) {
            if (detailIndex > 0) suffix += ", ";
            suffix += details[detailIndex];
        }
        return base + " (" + suffix + ")";
    }

    std::string channelLayoutName(const std::string &channels, int channelCount) {
        std::string normalized = trim(channels);
        if (!normalized.empty() && lowerCopy(normalized).rfind("unknown", 0) != 0) {
            std::string lower = lowerCopy(normalized);
            if (lower == "mono") return "Mono";
            if (lower == "stereo") return "Stereo";
            return normalized;
        }
        switch (channelCount) {
            case 1: return "Mono";
            case 2: return "Stereo";
            case 6: return "5.1";
            case 8: return "7.1";
            default: return channelCount > 0 ? std::to_string(channelCount) + "ch" : "";
        }
    }

    std::string codecDisplayName(const std::string &value) {
        std::string raw = trim(value);
        if (raw.empty()) return "";
        std::string codec = lowerCopy(raw);
        if (codec.find("eac3") != std::string::npos || codec.find("e-ac-3") != std::string::npos || codec.find("e ac-3") != std::string::npos) {
            return codec.find("joc") != std::string::npos || codec.find("atmos") != std::string::npos ? "E-AC-3-JOC" : "E-AC-3";
        }
        if (codec.find("truehd") != std::string::npos || codec.find("true hd") != std::string::npos) return "TrueHD";
        if (codec.find("ac3") != std::string::npos || codec.find("ac-3") != std::string::npos) return "AC-3";
        if (codec.find("dts-hd") != std::string::npos || codec.find("dtshd") != std::string::npos || codec.find("dts hd") != std::string::npos) return "DTS-HD";
        if (codec.find("dts") != std::string::npos || codec == "dca") return "DTS";
        if (codec.find("aac") != std::string::npos) return "AAC";
        if (codec.find("mp3") != std::string::npos || codec.find("mpeg audio") != std::string::npos) return "MP3";
        if (codec.find("mp2") != std::string::npos) return "MP2";
        if (codec.find("opus") != std::string::npos) return "Opus";
        if (codec.find("vorbis") != std::string::npos) return "Vorbis";
        if (codec.find("flac") != std::string::npos) return "FLAC";
        if (codec.find("alac") != std::string::npos) return "ALAC";
        if (codec.find("pcm") != std::string::npos || codec.find("wav") != std::string::npos) return "WAV";
        if (codec.find("pgs") != std::string::npos || codec.find("hdmv") != std::string::npos) return "PGS";
        if (codec.find("subrip") != std::string::npos || codec == "srt") return "SRT";
        if (codec.find("ass") != std::string::npos || codec.find("ssa") != std::string::npos) return "SSA";
        if (codec.find("webvtt") != std::string::npos || codec == "vtt") return "VTT";
        if (codec.find("ttml") != std::string::npos) return "TTML";
        if (codec.find("mov_text") != std::string::npos || codec.find("tx3g") != std::string::npos) return "TX3G";
        if (codec.find("dvb") != std::string::npos) return "DVB";
        return raw;
    }
};

LRESULT CALLBACK messageWindowProc(HWND hwnd, UINT message, WPARAM wParam, LPARAM lParam) {
    if (message == WM_NCCREATE) {
        auto *create = reinterpret_cast<CREATESTRUCTW *>(lParam);
        SetWindowLongPtrW(hwnd, GWLP_USERDATA, reinterpret_cast<LONG_PTR>(create->lpCreateParams));
        return TRUE;
    }
    auto *player = reinterpret_cast<WindowsMpvWebPlayer *>(GetWindowLongPtrW(hwnd, GWLP_USERDATA));
    switch (message) {
        case WM_NUVIO_TASK:
            if (player) player->processUiTasks();
            return 0;
        case WM_TIMER:
            if (player && wParam == NUVIO_TIMER_ID) player->onTimer();
            if (player && wParam == NUVIO_SUBTITLE_TIMER_ID) player->onSubtitleTimer();
            return 0;
        case WM_NCDESTROY:
            SetWindowLongPtrW(hwnd, GWLP_USERDATA, 0);
            return 0;
        default:
            return DefWindowProcW(hwnd, message, wParam, lParam);
    }
}

LRESULT CALLBACK containerWindowProc(HWND hwnd, UINT message, WPARAM wParam, LPARAM lParam) {
    if (message == WM_NCCREATE) {
        auto *create = reinterpret_cast<CREATESTRUCTW *>(lParam);
        SetWindowLongPtrW(hwnd, GWLP_USERDATA, reinterpret_cast<LONG_PTR>(create->lpCreateParams));
        return TRUE;
    }
    auto *player = reinterpret_cast<WindowsMpvWebPlayer *>(GetWindowLongPtrW(hwnd, GWLP_USERDATA));
    switch (message) {
        case WM_KEYDOWN:
        case WM_SYSKEYDOWN:
            if (wParam == VK_F11) {
                if (player) player->sendPlayerEvent("toggleFullscreen", 0.0);
                return 0;
            }
            return DefWindowProcW(hwnd, message, wParam, lParam);
        case WM_LBUTTONDBLCLK:
            if (player) player->sendPlayerEvent("toggleFullscreen", 0.0);
            return 0;
        case WM_SIZE: {
            LONG w = LOWORD(lParam);
            LONG h = HIWORD(lParam);
            if (player && player->controller && w > 0 && h > 0) {
                RECT webBounds = {0, 0, w, h};
                player->controller->put_Bounds(webBounds);
            }
            return 0;
        }
        case WM_ERASEBKGND: {
            RECT rect = {};
            GetClientRect(hwnd, &rect);
            FillRect((HDC)wParam, &rect, (HBRUSH)GetStockObject(BLACK_BRUSH));
            return 1;
        }
        case WM_NCDESTROY:
            SetWindowLongPtrW(hwnd, GWLP_USERDATA, 0);
            return 0;
        default:
            return DefWindowProcW(hwnd, message, wParam, lParam);
    }
}

std::mutex playerHandlesMutex;
std::unordered_map<jlong, std::shared_ptr<WindowsMpvWebPlayer>> playerHandles;

std::shared_ptr<WindowsMpvWebPlayer> playerFromHandle(jlong handle) {
    std::lock_guard<std::mutex> lock(playerHandlesMutex);
    const auto found = playerHandles.find(handle);
    return found != playerHandles.end() ? found->second : nullptr;
}

} // namespace

BOOL APIENTRY DllMain(HMODULE module, DWORD reason, LPVOID) {
    if (reason == DLL_PROCESS_ATTACH) {
        gModule = module;
        DisableThreadLibraryCalls(module);
    }
    return TRUE;
}

static jlong createWindowsPlayer(
    JNIEnv *env,
    jlong hostViewPtr,
    jstring sourceUrl,
    jstring audioUrl,
    jobjectArray headerLines,
    jstring lavfOptions,
    jboolean playWhenReady,
    jlong initialPositionMs,
    jstring controlsPageUrl,
    jint decoderPriority,
    jboolean nvidiaRtxSuperResolutionEnabled,
    jboolean nvidiaRtxHdrEnabled,
    jobjectArray options,
    bool invalidConfig,
    jstring audioLanguages,
    jobject eventSink
) {
    HWND hostHwnd = (HWND)(intptr_t)hostViewPtr;
    std::string sourceUrlText = jstringToUtf8(env, sourceUrl);
    std::string audioUrlText = jstringToUtf8(env, audioUrl);
    std::vector<std::string> headerLineValues = jstringArrayToVector(env, headerLines);
    auto customOptions = jstringArrayToVector(env, options, true);
    if (customOptions.size() % 2 != 0) {
        throwJavaError(env, "Invalid custom mpv option pairs.");
        return 0;
    }
    std::string controlsPageUrlText = jstringToUtf8(env, controlsPageUrl);
    JavaVM *javaVm = nullptr;
    env->GetJavaVM(&javaVm);

    jobject eventSinkRef = nullptr;
    jmethodID eventMethod = nullptr;
    jmethodID logMethod = nullptr;
    if (eventSink) {
        eventSinkRef = env->NewGlobalRef(eventSink);
        jclass eventSinkClass = env->GetObjectClass(eventSink);
        eventMethod = env->GetMethodID(eventSinkClass, "onPlayerEvent", "(Ljava/lang/String;D)V");
        logMethod = env->GetMethodID(eventSinkClass, "onPlayerLog", "(Ljava/lang/String;ILjava/lang/String;)V");
        if (env->ExceptionCheck()) {
            env->ExceptionClear();
            logMethod = nullptr;
        }
        env->DeleteLocalRef(eventSinkClass);
        if (!eventMethod) {
            if (eventSinkRef) env->DeleteGlobalRef(eventSinkRef);
            throwJavaError(env, "Native player event sink is missing onPlayerEvent(String, Double).");
            return 0;
        }
    }

    auto player = std::make_shared<WindowsMpvWebPlayer>();
    if (audioLanguages) player->setStartupAudioLanguages(jstringToUtf8(env, audioLanguages));
    player->lavfOptions = jstringToUtf8(env, lavfOptions);
    try {
        player->initialize(
            hostHwnd,
            sourceUrlText,
            audioUrlText,
            headerLineValues,
            playWhenReady == JNI_TRUE,
            initialPositionMs,
            controlsPageUrlText,
            javaVm,
            decoderPriority,
            nvidiaRtxSuperResolutionEnabled == JNI_TRUE,
            nvidiaRtxHdrEnabled == JNI_TRUE,
            std::move(customOptions),
            invalidConfig,
            eventSinkRef,
            eventMethod,
            logMethod
        );
    } catch (const std::exception &error) {
        player->shutdown();
        throwJavaError(env, error.what());
        return 0;
    }

    auto *holder = new std::shared_ptr<WindowsMpvWebPlayer>(player);
    jlong handle = (jlong)(intptr_t)holder;
    {
        std::lock_guard<std::mutex> lock(playerHandlesMutex);
        playerHandles.emplace(handle, player);
    }
    return handle;
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_create(
    JNIEnv *env, jobject, jlong host, jstring source, jstring audio, jobjectArray headers, jstring lavf,
    jboolean play, jlong position, jstring controls, jint decoder, jboolean rtx, jboolean rtxHdr, jobject sink
) {
    return createWindowsPlayer(env, host, source, audio, headers, lavf, play, position, controls, decoder, rtx, rtxHdr, nullptr, false, nullptr, sink);
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_createWindows(
    JNIEnv *env, jobject, jlong host, jstring source, jstring audio, jobjectArray headers, jstring lavf,
    jboolean play, jlong position, jstring controls, jint decoder, jboolean rtx, jboolean rtxHdr, jobjectArray options,
    jstring audioLanguages, jobject sink
) {
    return createWindowsPlayer(env, host, source, audio, headers, lavf, play, position, controls, decoder, rtx, rtxHdr, options, !options, audioLanguages, sink);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setDebugLogging(
    JNIEnv *env, jobject, jboolean enabled, jclass sinkClass
) {
    if (enabled == JNI_TRUE && sinkClass && !gDebugLogClass.load()) {
        jmethodID method = env->GetStaticMethodID(
            sinkClass, "onMpvLog", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V");
        if (env->ExceptionCheck()) env->ExceptionClear();
        if (method) {
            gDebugLogMethod.store(method);
            gDebugLogClass.store((jclass)env->NewGlobalRef(sinkClass));
        }
    }
    gDebugLogEnabled.store(enabled == JNI_TRUE);
    std::vector<std::shared_ptr<WindowsMpvWebPlayer>> players;
    {
        std::lock_guard<std::mutex> lock(playerHandlesMutex);
        for (const auto &entry : playerHandles) players.push_back(entry.second);
    }
    for (const auto &player : players) player->applyDebugLogLevel();
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_windowsMpvHandle(JNIEnv *, jobject, jlong handle) {
    const auto player = playerFromHandle(handle);
    return player ? (jlong)(intptr_t)player->mpvHandle() : 0;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_usedDefaultWindowsMpvConfig(JNIEnv *, jobject, jlong handle) {
    const auto player = playerFromHandle(handle);
    return player && player->usedDefaultMpvConfig() ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jobjectArray JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_validateWindowsMpvOptions(
    JNIEnv *env, jobject, jobjectArray entries
) {
    try {
        auto &api = mpvApi();
        const auto options = jstringArrayToVector(env, entries, true);
        if (options.size() % 2 != 0) throw std::runtime_error("Invalid custom mpv option pairs.");
        if (setlocale(LC_NUMERIC, "C") == nullptr) throw std::runtime_error("Unable to set mpv numeric locale.");
        std::unique_ptr<mpv_handle, MpvApi::mpv_terminate_destroy_fn> handle(api.create(), api.terminateDestroy);
        if (!handle) throw std::runtime_error("Unable to create an mpv validation handle.");
        api.setOptionString(handle.get(), "config", "no");
        std::vector<std::string> errors(options.size() / 2);
        applyCustomMpvOptions(api, handle.get(), options, errors, false);
        const auto result = api.initialize(handle.get());
        if (result < 0) throw std::runtime_error(api.errorText(result));
        applyCustomMpvOptions(api, handle.get(), options, errors, true);
        // Keep option errors indexed by input entry, then report reserved labels per chain.
        for (const char *chain : {"vf", "af"}) {
            errors.push_back(hasReservedFilterLabel(api, handle.get(), chain) ? chain : "");
        }
        jclass stringClass = env->FindClass("java/lang/String");
        if (!stringClass) return nullptr;
        auto output = env->NewObjectArray(static_cast<jsize>(errors.size()), stringClass, nullptr);
        if (!output) return nullptr;
        for (jsize i = 0; i < static_cast<jsize>(errors.size()); ++i) {
            if (errors[i].empty()) continue;
            jstring error = env->NewStringUTF(errors[i].c_str());
            if (!error) return nullptr;
            env->SetObjectArrayElement(output, i, error);
            env->DeleteLocalRef(error);
        }
        return output;
    } catch (const std::exception &error) {
        throwJavaError(env, error.what());
        return nullptr;
    }
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_warmupWebView2(JNIEnv *env, jobject, jstring controlsPageUrl) {
    std::string controlsPageUrlText = jstringToUtf8(env, controlsPageUrl);
    return startWebView2Warmup(controlsPageUrlText) ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_shutdownWebView2Warmup(JNIEnv *, jobject) {
    stopWebView2Warmup();
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setWindowsDisplaySleepInhibited(JNIEnv *, jobject, jboolean inhibited) {
    return setDisplaySleepInhibited(inhibited == JNI_TRUE) ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_dispose(JNIEnv *, jobject, jlong handle) {
    std::shared_ptr<WindowsMpvWebPlayer> player;
    {
        std::lock_guard<std::mutex> lock(playerHandlesMutex);
        const auto found = playerHandles.find(handle);
        if (found == playerHandles.end()) return;
        player = std::move(found->second);
        playerHandles.erase(found);
    }
    delete reinterpret_cast<std::shared_ptr<WindowsMpvWebPlayer> *>(handle);
    player->shutdown();
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_windowsPlaybackStatsJson(JNIEnv *env, jobject, jlong handle) {
    const auto player = playerFromHandle(handle);
    if (!player) return nullptr;
    try {
        const auto stats = player->playbackStatsJson();
        return stats.empty() ? nullptr : newJavaStringUtf8(env, stats);
    } catch (const std::exception &error) {
        throwJavaError(env, error.what());
        return nullptr;
    }
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_windowsLoadErrorDetails(JNIEnv *env, jobject, jlong handle) {
    const auto player = playerFromHandle(handle);
    if (!player) return nullptr;
    return newJavaStringUtf8(env, player->loadErrorDetails());
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_updateControls(JNIEnv *env, jobject, jlong handle, jstring controlsJson) {
    auto player = playerFromHandle(handle);
    std::string controlsJsonText = jstringToUtf8(env, controlsJson);
    if (player) player->updateControlsJson(controlsJsonText);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_requestFocus(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    if (player) player->requestFocus();
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_beginWindowDrag(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    if (player) player->beginWindowDrag();
}

static LRESULT CALLBACK pipWindowSubclassProc(HWND hwnd, UINT message, WPARAM wParam, LPARAM lParam) {
    WNDPROC oldProc = reinterpret_cast<WNDPROC>(GetPropW(hwnd, L"NuvioPipOldProc"));

    if (message == WM_NCCALCSIZE) {
        return 0;
    }

    if (message == WM_NCHITTEST) {
        POINT pt = { GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam) };
        RECT rc = {};
        GetWindowRect(hwnd, &rc);
        const int border = 8;
        bool left = (pt.x >= rc.left && pt.x < rc.left + border);
        bool right = (pt.x < rc.right && pt.x >= rc.right - border);
        bool top = (pt.y >= rc.top && pt.y < rc.top + border);
        bool bottom = (pt.y < rc.bottom && pt.y >= rc.bottom - border);

        if (top && left) return HTTOPLEFT;
        if (top && right) return HTTOPRIGHT;
        if (bottom && left) return HTBOTTOMLEFT;
        if (bottom && right) return HTBOTTOMRIGHT;
        if (left) return HTLEFT;
        if (right) return HTRIGHT;
        if (top) return HTTOP;
        if (bottom) return HTBOTTOM;
        return HTCLIENT;
    }

    if (message == WM_SIZING) {
        PRECT rc = reinterpret_cast<PRECT>(lParam);
        float ratio = 16.0f / 9.0f;
        HANDLE prop = GetPropW(hwnd, L"NuvioPipRatio");
        if (prop) {
            float r = static_cast<float>(reinterpret_cast<uintptr_t>(prop)) / 10000.0f;
            if (r > 0.05f) ratio = r;
        }

        int minWinW = 320;
        int minWinH = std::max<int>(180, static_cast<int>(std::round(minWinW / ratio)));

        int currentW = std::max<int>(1, rc->right - rc->left);
        int currentH = std::max<int>(1, rc->bottom - rc->top);

        switch (wParam) {
            case WMSZ_LEFT: {
                int winW = std::max<int>(minWinW, currentW);
                int winH = std::max<int>(minWinH, static_cast<int>(std::round(winW / ratio)));
                rc->left = rc->right - winW;
                rc->top = rc->bottom - winH;
                return TRUE;
            }
            case WMSZ_RIGHT: {
                int winW = std::max<int>(minWinW, currentW);
                int winH = std::max<int>(minWinH, static_cast<int>(std::round(winW / ratio)));
                rc->right = rc->left + winW;
                rc->bottom = rc->top + winH;
                return TRUE;
            }
            case WMSZ_TOP: {
                int winH = std::max<int>(minWinH, currentH);
                int winW = std::max<int>(minWinW, static_cast<int>(std::round(winH * ratio)));
                rc->top = rc->bottom - winH;
                rc->right = rc->left + winW;
                return TRUE;
            }
            case WMSZ_BOTTOM: {
                int winH = std::max<int>(minWinH, currentH);
                int winW = std::max<int>(minWinW, static_cast<int>(std::round(winH * ratio)));
                rc->bottom = rc->top + winH;
                rc->right = rc->left + winW;
                return TRUE;
            }
            case WMSZ_BOTTOMRIGHT: {
                int winW, winH;
                if ((float)currentW / (float)currentH > ratio) {
                    winW = std::max<int>(minWinW, currentW);
                    winH = std::max<int>(minWinH, static_cast<int>(std::round(winW / ratio)));
                } else {
                    winH = std::max<int>(minWinH, currentH);
                    winW = std::max<int>(minWinW, static_cast<int>(std::round(winH * ratio)));
                }
                rc->right = rc->left + winW;
                rc->bottom = rc->top + winH;
                return TRUE;
            }
            case WMSZ_BOTTOMLEFT: {
                int winW, winH;
                if ((float)currentW / (float)currentH > ratio) {
                    winW = std::max<int>(minWinW, currentW);
                    winH = std::max<int>(minWinH, static_cast<int>(std::round(winW / ratio)));
                } else {
                    winH = std::max<int>(minWinH, currentH);
                    winW = std::max<int>(minWinW, static_cast<int>(std::round(winH * ratio)));
                }
                rc->left = rc->right - winW;
                rc->bottom = rc->top + winH;
                return TRUE;
            }
            case WMSZ_TOPRIGHT: {
                int winW, winH;
                if ((float)currentW / (float)currentH > ratio) {
                    winW = std::max<int>(minWinW, currentW);
                    winH = std::max<int>(minWinH, static_cast<int>(std::round(winW / ratio)));
                } else {
                    winH = std::max<int>(minWinH, currentH);
                    winW = std::max<int>(minWinW, static_cast<int>(std::round(winH * ratio)));
                }
                rc->right = rc->left + winW;
                rc->top = rc->bottom - winH;
                return TRUE;
            }
            case WMSZ_TOPLEFT: {
                int winW, winH;
                if ((float)currentW / (float)currentH > ratio) {
                    winW = std::max<int>(minWinW, currentW);
                    winH = std::max<int>(minWinH, static_cast<int>(std::round(winW / ratio)));
                } else {
                    winH = std::max<int>(minWinH, currentH);
                    winW = std::max<int>(minWinW, static_cast<int>(std::round(winH * ratio)));
                }
                rc->left = rc->right - winW;
                rc->top = rc->bottom - winH;
                return TRUE;
            }
            default:
                break;
        }
    }

    if (message == WM_GETMINMAXINFO) {
        LPMINMAXINFO mmi = reinterpret_cast<LPMINMAXINFO>(lParam);
        mmi->ptMinTrackSize.x = 320;
        mmi->ptMinTrackSize.y = 180;
        return 0;
    }

    if (message == WM_ERASEBKGND) {
        HDC hdc = reinterpret_cast<HDC>(wParam);
        RECT rc = {};
        GetClientRect(hwnd, &rc);
        FillRect(hdc, &rc, static_cast<HBRUSH>(GetStockObject(BLACK_BRUSH)));
        return 1;
    }

    if (message == WM_ENTERSIZEMOVE) {
        HANDLE playerProp = GetPropW(hwnd, L"NuvioPipPlayer");
        if (playerProp) {
            jlong playerHandle = static_cast<jlong>(reinterpret_cast<intptr_t>(playerProp));
            auto player = playerFromHandle(playerHandle);
            if (player) {
                player->notifyNativeResizeStarted();
            }
        }
    }

    if (message == WM_WINDOWPOSCHANGED) {
        LRESULT res = oldProc ? CallWindowProcW(oldProc, hwnd, message, wParam, lParam)
                              : DefWindowProcW(hwnd, message, wParam, lParam);
        WINDOWPOS* wp = reinterpret_cast<WINDOWPOS*>(lParam);
        if (!(wp->flags & SWP_NOSIZE) && wp->cx > 0 && wp->cy > 0) {
            RECT clientRect = {};
            GetClientRect(hwnd, &clientRect);
            int w = clientRect.right - clientRect.left;
            int h = clientRect.bottom - clientRect.top;
            if (w > 0 && h > 0) {
                HANDLE playerProp = GetPropW(hwnd, L"NuvioPipPlayer");
                if (playerProp) {
                    jlong playerHandle = static_cast<jlong>(reinterpret_cast<intptr_t>(playerProp));
                    auto player = playerFromHandle(playerHandle);
                    if (player) {
                        player->syncNativeBounds(w, h);
                    }
                }
            }
        }
        return res;
    }

    if (message == WM_EXITSIZEMOVE) {
        LRESULT res = oldProc ? CallWindowProcW(oldProc, hwnd, message, wParam, lParam)
                              : DefWindowProcW(hwnd, message, wParam, lParam);
        HANDLE playerProp = GetPropW(hwnd, L"NuvioPipPlayer");
        if (playerProp) {
            jlong playerHandle = static_cast<jlong>(reinterpret_cast<intptr_t>(playerProp));
            auto player = playerFromHandle(playerHandle);
            if (player) {
                RECT clientRect = {};
                GetClientRect(hwnd, &clientRect);
                int w = clientRect.right - clientRect.left;
                int h = clientRect.bottom - clientRect.top;
                if (w > 0 && h > 0) {
                    player->syncNativeBounds(w, h);
                }
                player->notifyNativeResizeEnded();
                player->requestFocus();
            }
        }
        return res;
    }

    if (message == WM_NCDESTROY) {
        RemovePropW(hwnd, L"NuvioPipRatio");
        RemovePropW(hwnd, L"NuvioPipPlayer");
        RemovePropW(hwnd, L"NuvioPipOldProc");
        if (oldProc) {
            SetWindowLongPtrW(hwnd, GWLP_WNDPROC, reinterpret_cast<LONG_PTR>(oldProc));
            return CallWindowProcW(oldProc, hwnd, message, wParam, lParam);
        }
        return DefWindowProcW(hwnd, message, wParam, lParam);
    }

    if (oldProc) {
        return CallWindowProcW(oldProc, hwnd, message, wParam, lParam);
    }
    return DefWindowProcW(hwnd, message, wParam, lParam);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setWindowResizable(
    JNIEnv *, jobject, jlong windowHwnd, jboolean enabled
) {
    HWND window = (HWND)(intptr_t)windowHwnd;
    if (!window || !IsWindow(window)) return;
    LONG_PTR style = GetWindowLongPtrW(window, GWL_STYLE);
    if (enabled == JNI_TRUE) {
        style |= (WS_THICKFRAME | WS_CLIPCHILDREN);
        style &= ~(WS_CAPTION | WS_SYSMENU | WS_MAXIMIZEBOX | WS_MINIMIZEBOX);
        if (!GetPropW(window, L"NuvioPipOldProc")) {
            WNDPROC oldProc = reinterpret_cast<WNDPROC>(
                SetWindowLongPtrW(window, GWLP_WNDPROC, reinterpret_cast<LONG_PTR>(pipWindowSubclassProc))
            );
            if (oldProc) {
                SetPropW(window, L"NuvioPipOldProc", reinterpret_cast<HANDLE>(oldProc));
            }
        }
        MARGINS margins = { 1, 1, 1, 1 };
        DwmExtendFrameIntoClientArea(window, &margins);
        DWORD cornerPreference = kDwmwcpRound;
        setDwmWindowAttribute(window, kDwmwaWindowCornerPreference, &cornerPreference, sizeof(cornerPreference));
        COLORREF borderColor = RGB(65, 65, 65);
        setDwmWindowAttribute(window, kDwmwaBorderColor, &borderColor, sizeof(borderColor));
        COLORREF captionColor = RGB(0, 0, 0);
        setDwmWindowAttribute(window, kDwmwaCaptionColor, &captionColor, sizeof(captionColor));
    } else {
        style &= ~(WS_THICKFRAME | WS_MAXIMIZEBOX | WS_MINIMIZEBOX);
        WNDPROC oldProc = reinterpret_cast<WNDPROC>(GetPropW(window, L"NuvioPipOldProc"));
        if (oldProc) {
            SetWindowLongPtrW(window, GWLP_WNDPROC, reinterpret_cast<LONG_PTR>(oldProc));
            RemovePropW(window, L"NuvioPipOldProc");
        }
        RemovePropW(window, L"NuvioPipPlayer");
        RemovePropW(window, L"NuvioPipRatio");
    }
    SetWindowLongPtrW(window, GWL_STYLE, style);
    SetWindowPos(window, nullptr, 0, 0, 0, 0,
        SWP_NOMOVE | SWP_NOSIZE | SWP_NOZORDER | SWP_NOACTIVATE | SWP_FRAMECHANGED);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setWindowAspectRatio(
    JNIEnv *, jobject, jlong windowHwnd, jfloat ratio
) {
    HWND window = (HWND)(intptr_t)windowHwnd;
    if (!window || !IsWindow(window)) return;
    if (ratio <= 0.05f) return;
    uintptr_t ratioInt = static_cast<uintptr_t>(std::round(ratio * 10000.0f));
    SetPropW(window, L"NuvioPipRatio", reinterpret_cast<HANDLE>(ratioInt));
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_layoutNativeSubviews(
    JNIEnv *, jobject, jlong handle
) {
    auto player = playerFromHandle(handle);
    if (player) {
        player->layoutNativeSubviewsAsync();
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_reparentSurfaceNative(JNIEnv *, jobject, jlong handle, jlong hostViewPtr) {
    auto player = playerFromHandle(handle);
    if (player) {
        HWND host = (HWND)(intptr_t)hostViewPtr;
        if (host && IsWindow(host)) {
            HWND rootWindow = GetAncestor(host, GA_ROOT);
            if (rootWindow && IsWindow(rootWindow) && GetPropW(rootWindow, L"NuvioPipOldProc")) {
                SetPropW(rootWindow, L"NuvioPipPlayer", reinterpret_cast<HANDLE>(static_cast<intptr_t>(handle)));
            }
        }
        player->reparentSurface(host);
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setPaused(JNIEnv *, jobject, jlong handle, jboolean paused) {
    auto player = playerFromHandle(handle);
    if (player) player->setPaused(paused == JNI_TRUE);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_seekTo(JNIEnv *, jobject, jlong handle, jlong positionMs) {
    auto player = playerFromHandle(handle);
    if (player) player->seekToMilliseconds(positionMs);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_seekBy(JNIEnv *, jobject, jlong handle, jlong offsetMs) {
    auto player = playerFromHandle(handle);
    if (player) player->seekByMilliseconds(offsetMs);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setSpeed(JNIEnv *, jobject, jlong handle, jfloat speed) {
    auto player = playerFromHandle(handle);
    if (player) player->setSpeed(speed);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_adjustVolume(JNIEnv *, jobject, jlong handle, jfloat delta) {
    auto player = playerFromHandle(handle);
    if (player) player->adjustVolume(delta);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setVolume(JNIEnv *, jobject, jlong handle, jfloat level) {
    auto player = playerFromHandle(handle);
    if (player) player->setVolume(level);
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_durationMs(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return player ? player->durationMs() : 0;
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_positionMs(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return player ? player->positionMs() : 0;
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_bufferedPositionMs(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return player ? player->bufferedPositionMs() : 0;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_isLoading(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return player && player->isLoading() ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_isOpeningWindowsSource(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return player && player->isOpeningSource() ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_isEnded(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return player && player->isEnded() ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_isPaused(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return !player || player->isPaused() ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_speed(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return player ? (jfloat)player->speed() : 1.0f;
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_volume(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return player ? (jfloat)player->volume() : 1.0f;
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setResizeMode(JNIEnv *, jobject, jlong handle, jint mode) {
    auto player = playerFromHandle(handle);
    if (player) player->setResizeMode(mode);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_audioTracksJson(JNIEnv *env, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return newJavaStringUtf8(env, player ? player->audioTracksJson() : "[]");
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_stringProperty(JNIEnv *env, jobject, jlong handle, jstring name) {
    auto player = playerFromHandle(handle);
    return newJavaStringUtf8(env, player ? player->mpvStringProperty(jstringToUtf8(env, name).c_str()) : "");
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_subtitleTracksJson(JNIEnv *env, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    return newJavaStringUtf8(env, player ? player->subtitleTracksJson() : "[]");
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_selectAudioTrack(JNIEnv *, jobject, jlong handle, jint trackId) {
    auto player = playerFromHandle(handle);
    if (player) player->selectAudioTrackId(trackId);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setAudioLanguages(JNIEnv *env, jobject, jlong handle, jstring languages) {
    auto player = playerFromHandle(handle);
    if (player) player->setAudioLanguages(jstringToUtf8(env, languages));
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_selectSubtitleTrack(JNIEnv *, jobject, jlong handle, jint trackId) {
    auto player = playerFromHandle(handle);
    if (player) player->selectSubtitleTrackId(trackId);
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_selectSecondarySubtitle(
    JNIEnv *env, jobject, jlong handle, jint trackId, jstring path
) {
    auto player = playerFromHandle(handle);
    return player && player->selectSecondarySubtitle(trackId, jstringToUtf8(env, path)) ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setSecondarySubtitleStyle(
    JNIEnv *env, jobject, jlong handle, jstring tags, jstring box, jstring fontsDir,
    jint offset, jint delayMs, jboolean useLibass
) {
    auto player = playerFromHandle(handle);
    if (player) {
        player->setSecondarySubtitleStyle(
            jstringToUtf8(env, tags), jstringToUtf8(env, box), jstringToUtf8(env, fontsDir),
            offset, delayMs, useLibass == JNI_TRUE
        );
    }
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setWindowsGlslShaders(
    JNIEnv *env, jobject, jlong handle, jobjectArray shaders
) {
    const auto player = playerFromHandle(handle);
    return player && player->setGlslShaders(jstringArrayToVector(env, shaders)) ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_windowsCommand(
    JNIEnv *env, jobject, jlong handle, jobjectArray args
) {
    const auto player = playerFromHandle(handle);
    return player && player->runCommand(jstringArrayToVector(env, args)) ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setWindowsAudioNightFilter(
    JNIEnv *env, jobject, jlong handle, jstring filter
) {
    const auto player = playerFromHandle(handle);
    return player && player->setAudioFilter(jstringToUtf8(env, filter)) ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_configureSvpRuntime(JNIEnv *env, jobject, jstring directory) {
    if (!directory) return JNI_FALSE;
    const jchar *characters = env->GetStringChars(directory, nullptr);
    if (!characters) return JNI_FALSE;
    std::wstring path(reinterpret_cast<const wchar_t *>(characters), env->GetStringLength(directory));
    env->ReleaseStringChars(directory, characters);
    std::lock_guard<std::mutex> lock(svpRuntimeMutex);
    // Never replace DLLs already in use by Python or mpv within this process.
    if (svpScriptModule) return path == svpRuntimeDirectory ? JNI_TRUE : JNI_FALSE;
    if (svpDllDirectory && path != svpRuntimeDirectory) {
        RemoveDllDirectory(svpDllDirectory);
        svpDllDirectory = nullptr;
    }
    svpRuntimeDirectory = path;
    return ensureVapourSynthLoadedLocked() ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_isSvpAvailable(JNIEnv *, jobject) {
    return ensureVapourSynthLoaded() ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setPlaybackBufferPresetNative(JNIEnv *, jobject, jlong handle, jint presetId) {
    auto player = playerFromHandle(handle);
    if (player) player->setPlaybackBufferPreset(presetId);
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setSvpFilter(JNIEnv *env, jobject, jlong handle, jboolean enabled, jstring vpyPath) {
    auto player = playerFromHandle(handle);
    if (player) {
        std::string pathText = jstringToUtf8(env, vpyPath);
        return player->setSvpFilter((bool)enabled, pathText) ? JNI_TRUE : JNI_FALSE;
    }
    return JNI_FALSE;
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_addSubtitleUrl(JNIEnv *env, jobject, jlong handle, jstring url) {
    auto player = playerFromHandle(handle);
    if (player) player->addSubtitleUrl(jstringToUtf8(env, url));
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_addAudioUrl(JNIEnv *env, jobject, jlong handle, jstring url) {
    auto player = playerFromHandle(handle);
    if (player) player->addAudioUrl(jstringToUtf8(env, url));
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_reloadStartupSource(JNIEnv *env, jobject, jlong handle, jstring url) {
    auto player = playerFromHandle(handle);
    if (!player) return JNI_FALSE;
    try {
        return player->reloadStartupSource(jstringToUtf8(env, url)) ? JNI_TRUE : JNI_FALSE;
    } catch (const std::exception &error) {
        throwJavaError(env, error.what());
        return JNI_FALSE;
    }
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_replaceSource(JNIEnv *env, jobject, jlong handle, jstring url, jlong positionMs) {
    auto player = playerFromHandle(handle);
    if (!player) return JNI_FALSE;
    try {
        return player->replaceSource(jstringToUtf8(env, url), (long long)positionMs) ? JNI_TRUE : JNI_FALSE;
    } catch (const std::exception &error) {
        throwJavaError(env, error.what());
        return JNI_FALSE;
    }
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_popLastImportedSubtitle(JNIEnv *env, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    if (!player) return nullptr;
    std::string info = player->popLastImportedSubtitle();
    return newJavaStringUtf8(env, info);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_clearExternalSubtitles(JNIEnv *, jobject, jlong handle) {
    auto player = playerFromHandle(handle);
    if (player) player->removeExternalSubtitles();
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_clearExternalSubtitlesAndSelect(JNIEnv *, jobject, jlong handle, jint trackId) {
    auto player = playerFromHandle(handle);
    if (player) player->removeExternalSubtitlesAndSelect(trackId);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_applyWindowChrome(
    JNIEnv *,
    jobject,
    jlong windowHwnd,
    jboolean darkMode,
    jint captionColorRgb,
    jint borderColorRgb,
    jint textColorRgb
) {
    HWND hwnd = (HWND)(intptr_t)windowHwnd;
    applyDwmWindowChrome(
        hwnd,
        darkMode == JNI_TRUE,
        rgbIntToColorRef(captionColorRgb),
        rgbIntToColorRef(borderColorRgb),
        rgbIntToColorRef(textColorRgb)
    );

    // The window's default class brush is white, so any region Windows erases before Skia
    // repaints it flashes white. Erase to black instead; against the near-black UI it is
    // invisible even if a repaint lags.
    if (hwnd && IsWindow(hwnd)) {
        SetClassLongPtrW(hwnd, GCLP_HBRBACKGROUND, (LONG_PTR)GetStockObject(BLACK_BRUSH));
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setWindowBorderlessFullscreen(
    JNIEnv *,
    jobject,
    jlong windowHwnd,
    jboolean fullscreen,
    jint x,
    jint y,
    jint width,
    jint height
) {
    setBorderlessFullscreen(
        (HWND)(intptr_t)windowHwnd,
        fullscreen == JNI_TRUE,
        x,
        y,
        width,
        height
    );
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setSubtitleVisible(JNIEnv *, jobject, jlong handle, jboolean visible) {
    auto player = playerFromHandle(handle);
    if (player) player->setSubtitleVisible(visible == JNI_TRUE);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setSubtitleDelayMs(JNIEnv *, jobject, jlong handle, jint delayMs) {
    auto player = playerFromHandle(handle);
    if (player) player->setSubtitleDelayMs(delayMs);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_applySubtitleStyle(
    JNIEnv *env,
    jobject,
    jlong handle,
    jstring textColor,
    jstring backgroundColor,
    jstring outlineColor,
    jfloat outlineSize,
    jboolean bold,
    jfloat fontSize,
    jint subPos,
    jboolean useLibass,
    jboolean stripSdh
) {
    auto player = playerFromHandle(handle);
    if (!player) return;
    player->applySubtitleStyle(
        jstringToUtf8(env, textColor),
        jstringToUtf8(env, backgroundColor),
        jstringToUtf8(env, outlineColor),
        outlineSize,
        bold == JNI_TRUE,
        fontSize,
        subPos,
        useLibass == JNI_TRUE,
        stripSdh == JNI_TRUE
    );
}

extern "C" JNIEXPORT void JNICALL
Java_com_nuvio_app_features_player_desktop_NativePlayerBridge_setSubtitleAppearance(
    JNIEnv *env,
    jobject,
    jlong handle,
    jstring font,
    jstring fontsDir,
    jstring shadowColor,
    jfloat shadowOffset
) {
    auto player = playerFromHandle(handle);
    if (!player) return;
    player->applySubtitleAppearance(
        jstringToUtf8(env, font),
        jstringToUtf8(env, fontsDir),
        jstringToUtf8(env, shadowColor),
        shadowOffset
    );
}
