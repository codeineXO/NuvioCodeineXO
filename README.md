<div align="center">

  <h1>NuvioCodeineXO Desktop</h1>
  
  <p>
    An enhanced edition of Nuvio Desktop with Anime4K shaders, 60 FPS smooth motion interpolation, anime filler markers, seek preview, HLS quality switching, deep subtitle styling with dual subtitles, mobile remote, keyboard and controller navigation, in app stream filters, watch party feature, minimal player UI, better discord rpc, UI optimizations, better navigation layout, faster and smoother playback.
  </p>

  <a href="https://github.com/codeineXO/NuvioCodeineXO/releases/latest">
    <img src="https://placehold.co/300x60/2ea44f/ffffff.png?text=DOWNLOAD" alt="DOWNLOAD" />
  </a>

  <p><sub>Click the button above → find the <b>.exe</b> file under <b>Assets</b> and download it.</sub></p>

</div>

---

## ✨ Features & Fork Highlights

Here is the breakdown of features and improvements on **NuvioCodeineXO** that are not present in official Nuvio Desktop:

### 🌸 Anime Features
* **Anime Upscaler Shaders (Anime4K):** Integrated MPV post-processing shader pipelines (`Anime4K Fast`, `Anime4K Sharp HQ`, and `Line Recovery`) switchable in-player on the fly.
* **Anime Filler Markers:** Automatic anime filler detection that highlights episodes with Mixed Canon and Anime Filler badges across episode lists, quick drawers, and player overlays. Option to hide and skip pure filler episodes is included. 

### 🎬 Player & Playback
* **Motion Smoothing (Frame Interpolation):** Converts videos into fluid high-framerate playback (60fps+) in real time. Automatically applies tailored smoothness for anime versus live-action movies and TV shows, switchable on the fly (`Off`, `Anime Only`, `All Media`) from the player Enhancements menu.
* **Custom MPV Config:** Option to copy-paste your custom MPV configs to optimize the video playback to your preference.
* **Random Title Picker ("Shuffle"):** Shuffle tool that lets you roll for random movies, shows and anime with handy filters and a quick preview before diving in.
* **Seek Previews:** Highly customizable seek preview thumbnails on hover and scrub powered by Thumbfast (default, on-demand frames) and Seekr, with adjustable preview size.
* **Eye Filter:** Optional night-light or dimmer overlay with configurable color and opacity, plus an instant keyboard toggle. Black-and-white and grain filters, and a frosted haze filter for people with hemophobia.
* **Stream Fallback:** Option to enable stream fallback to automatically fallback to another stream if the first one fails.
* **In Player Playback Statistics Overlay:** View Stats for Nerds in player with all kinds of statistics.
* **Docked Mini Player:** Pops playback out into a small docked desktop window so you can browse menus and catalogs without stopping playback, with play/pause, progress and one-click expand.
* **CodeineXO Player UI & Quick Menu:** Alternate modern player layout with natural text shadows, faint buffer progress bar, compact popup quick menu, soft-blurred panels with black tint, and episode rating badges.
* **Streamlined In-Player Controls:** Right-click to cycle audio/subtitle tracks instantly, toggle between elapsed and remaining time, "show seekbar while seeking" toggle, rounded track styling, and refined Picture-in-Picture (PiP) controls.
* **Live Network & Stream Stats:** Real-time overlay showing download speed, seeders, and peers directly on the player for both P2P and HTTP streams.
* **Audio Night Mode (Dynamic Range Compression):** Real-time loudness normalization filter accessible in the player audio panel and settings to boost soft dialogue while reducing loud dynamic peaks, with selectable night mode levels.
* **Precision Seeking & Stutter Fixes:** Smooth precision seeking, 10-second seek, 3-second seek and  1-second micro-seeking and optimized streaming buffer cache.
* **In-app Trailer:** Plays trailer inside the app without opening in a browser.
* **HLS Quality Switching:** Switch HLS stream quality in the player and set a default resolution. A resolution badge shows on the quality cog. Startup is faster, playlists and keys are prefetched in parallel, and stalled segments are retried.
* **Parallel Connections:** Direct streams can download over several connections at once for faster buffering.
* **Maximum Volume:** Set how far the player volume can go.
* **Playback Buffer Presets:** Choose how much the player buffers ahead.
* **Richer Playback Stats:** Compact stats panel with tabs for format, HDR, output, audio output, file size and network.
* **Clock Overlay:** Optional on-screen clock in both player UIs.
### 🎨 Subtitle Customizations
* **Granular Subtitle Styling:** Custom hex color picker for text, outline, and background box (with adjustable box opacity).
* **Typography & Outline Styles:** 10 curated clean fonts (and custom fonts), outline thickness modifier, and selectable outline effects (`Classic Outline`, `Glow`, `Halo`, `Background Box`, and `None`).
* **Import External Subtitles:** Option to import external subtitle of choice, including by drag-and-drop.
* **Dual Subtitles:** Select a secondary subtitle to show above primary subtitle for whatever reason.

### ✨ Visuals, UX & Settings
* **Stream Results Filter:** Filter and sort stream results in app across all titles and episodes, and option to apply the filter in auto stream playback and fallback. 
* **Phone Remote Navigation:** Use your phone or mobile device as a remote for navigating the app and controlling playback, with a trackpad mode, tablet layout, a list of connected devices, and stream filters, sort and auto-select from the phone.
* **Keyboard Navigation:** Use keyboard arrow keys, enter, backspace and escape for navigating posters, settings, pages etc.
* **Touchscreen Navigation:** Supports full touchscreen navigation with scrolling momentum.
* **Controller Navigation:** Use controller for navigating posters, settings, pages etc. X plays/pauses and the bumpers switch tabs or seek.
* **Posters and Cards Glow:** Ambient adaptive glow around the edges of posters, collections and episode cards. 
* **Updated Interface:** Three dedicated interface layouts for effortless navigation- Persistent Hero, Scroll Posters and Official.
* **Poster Hover Previews:** Redesigned landscape hover preview with details and ratings.
* **Clickable Ratings:** All rating badges are clickable to open in browser. 
* **Aurora Backdrop & Frosted Glass Aesthetics:** Ambient interactive background glow with frosted glass styling across panels, cards and surfaces.
* **Redesigned the Sidebar:** Floating sidebar with frosted glass style.
* **Dedicated CodeineXO Settings:** Consolidated fork options into a hub of folder pages where every row can be found in settings search, with Seekr API key integration and mirrored playback controls.
* **Sharp Vector Badges & Ratings:** Crisp vector SVG rating badges across catalog cards, hero headers, and episode rows for high-DPI clarity.
* **Catalog Navigation & Polish:** Drag-to-scroll and directional arrow buttons on carousels, sidebar quick exit button, and copy addon manifest link shortcuts.
* **App & Player UI Scaling:** Independently adjust the application interface and player-control size.
* **Enhanced Discord Rich Presence:** Richer Discord RPC with customizable activity types ("Watching" vs. "Playing"), uncropped full portrait posters, small badge display for episode thumbnails, active mini-player tracking, and interactive artwork linking directly to IMDb.
* **Addon & Plugin Management:** One-click bulk refresh for addons and plugins, plus master switches to enable or disable entire plugin sources.
* **Custom Download Folder:** Uncapped download speed and option to choose download folder with auto transfer from old folder. 
* **Show Metadata Info:** Show metadata source and ID with other useful information on details and stream selection screens.
* **Library Watched Tab:** Lists every title you've watched, with a one-click cross to mark it unwatched.
* **Watched & Library Markers:** Posters show a library marker, which a watched badge replaces once you've seen the title. Optionally dim or hide watched titles on Home.
* **Spoiler Blur Controls:** Unblur-on-hover options for spoiler-blurred episode thumbnails.
* **Ken Burns Hero:** Optional slow zoom on the Persistent Hero backdrop.
* **Title Display:** Show titles as a logo or as plain text, and optionally hide the release year under posters.
* **Surface Styles:** Choose Flat, Dark Glass or Frosted Glass for panels and cards.
* **Smarter Stream Page:** Marks the last-played and failed streams and jumps back to them. Adds a resume/restart toggle, quick copy/download actions on stream cards, and an info hero in the style of the details page.
* **Continue Watching:** A View All page, a corner remove button, and filler markers in Up Next, which also skips fillers when they're hidden.
* **Downloads Tab:** A dedicated tab with search, a type filter, series context menus, and a notice when a download fails after its retries.
* **Plugin Repository Tools:** Reorder repositories, copy their links, and turn all of a repository's providers on or off at once.
* **Addon Disk Cache:** Addon responses are cached on disk, as on mobile, for faster loads.
* **Smooth Transitions:** Soft crossfades between pages and tabs, and a hand cursor over clickable elements.
* **Diagnostics:** Opt-in debug logging, with a pulsing "Logging" pill in the app and player while it's on. Replaces the Sentry setting inherited from official Nuvio.

### ⚡ P2P Engine & Core Performance
* **NuvioEngine-Only Streaming:** Fully dropped external TorrServer dependency in favor of native NuvioEngine backend with configurable persistent torrent caching, optimized HTTP stream buffering, audio channel routing fixes, and fast mid-file resume.
### 🪟 Windows Desktop Isolation & Installer
* **Isolated Environment:** Runs entirely out of dedicated `NuvioCodeineXO` data directories without conflicting with or overwriting official Nuvio settings or shortcuts.
* **Custom Installer & In-App Updater:** Dedicated Windows .exe installer, an interactive uninstall prompt asking whether to retain or wipe data, and an updater tracking the fork’s GitHub latest releases.
* **Single Instance & Exit Confirmation:** Only one copy of the app can run at a time, and the sidebar and top bar ask before exiting.

---

## ⌨️ Keyboard Shortcuts
* **Fully Customizable:** A dedicated settings page lets you rebind every player shortcut. Tooltips in the player show each control's shortcut.

---

## ⚖️ Disclaimer

Nuvio is a client-side media browser and player for user-provided sources and extensions. It does not host, store, or distribute any media content.
