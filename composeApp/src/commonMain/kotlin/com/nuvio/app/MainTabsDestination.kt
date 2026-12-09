package com.nuvio.app

import com.nuvio.app.core.ui.LocalFrostedGlassEnabled
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import com.nuvio.app.core.ui.collectIsRemoteHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.rounded.Download
import nuvio.composeapp.generated.resources.picker_title
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.core.ui.LocalNuvioBottomNavigationOverlayPadding
import com.nuvio.app.core.ui.LocalDesktopSidebarContentInset
import com.nuvio.app.core.ui.LocalVerticalBarPadding
import com.nuvio.app.core.ui.LocalNuvioNavBarScrollState
import com.nuvio.app.core.ui.NuvioNavBarScrollState
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.NuvioClassicNavigationBar
import com.nuvio.app.core.ui.DesktopNavigationBar
import com.nuvio.app.core.ui.FloatingNavigationBar
import com.nuvio.app.core.ui.FloatingNavigationItem
import com.nuvio.app.core.ui.PlatformBackHandler
import com.nuvio.app.core.ui.isRemoteKeyboardNavigationActive
import com.nuvio.app.core.ui.rememberNuvioNavBarScrollState
import com.nuvio.app.core.ui.navigationGlassSource
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.features.home.components.HomeInteractiveGradientBackground
import com.nuvio.app.features.search.LocalSearchBackdropState
import com.nuvio.app.features.library.LocalLibraryListState
import androidx.compose.foundation.lazy.rememberLazyListState
import com.nuvio.app.features.home.AppInterface
import com.nuvio.app.features.home.HomeCatalogSettingsRepository
import com.nuvio.app.features.profiles.NuvioProfile
import com.nuvio.app.features.profiles.ProfileSwitcherTab
import com.nuvio.app.features.settings.DesktopNavigationLayout
import com.nuvio.app.features.settings.NavBarStyle
import com.nuvio.app.features.settings.ThemeSettingsRepository
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.compose_nav_home
import com.nuvio.app.core.build.AppFeaturePolicy
import com.nuvio.app.features.downloads.DownloadsNavIcon
import nuvio.composeapp.generated.resources.compose_nav_library
import nuvio.composeapp.generated.resources.compose_settings_root_downloads_title
import nuvio.composeapp.generated.resources.compose_nav_profile
import nuvio.composeapp.generated.resources.compose_nav_search
import nuvio.composeapp.generated.resources.compose_nav_settings
import nuvio.composeapp.generated.resources.sidebar_library
import nuvio.composeapp.generated.resources.sidebar_search
import org.jetbrains.compose.resources.stringResource
@Composable
internal fun MainTabsDestination(
    selectedTab: AppScreenTab,
    initialHomeReady: Boolean,
    rootRouteActive: Boolean,
    useTabletFloatingTabBar: Boolean,
    useNativeNavigation: Boolean,
    useNativeTabBar: Boolean,
    liquidGlassNativeTabBarSupported: Boolean,
    liquidGlassNativeTabBarEnabled: Boolean,
    desktopNavigationLayout: DesktopNavigationLayout,
    requests: AppTabRequests,
    state: AppTabState,
    actions: (isTabletLayout: Boolean) -> AppTabActions,
    onBack: () -> Unit,
    onTabSelected: (AppScreenTab) -> Unit,
    onRandomPickerClick: () -> Unit = {},
    randomPickerContent: (@Composable () -> Unit)? = null,
    randomPickerSelected: Boolean = false,
    onProfileSelected: (NuvioProfile) -> Unit,
    onAddProfileRequested: () -> Unit,
) {
    PlatformBackHandler(enabled = rootRouteActive && !isDesktop, onBack = onBack)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val isTabletLayout = useTabletFloatingTabBar || screenWidth >= 768.dp
        val tabActions = remember(actions, isTabletLayout) { actions(isTabletLayout) }
        val useNativeBottomTabs = if (useNativeNavigation) {
            useNativeTabBar
        } else {
            liquidGlassNativeTabBarSupported && liquidGlassNativeTabBarEnabled && initialHomeReady
        }
        val useDesktopSidebar = isDesktop &&
            isTabletLayout &&
            !useNativeBottomTabs &&
            desktopNavigationLayout == DesktopNavigationLayout.Sidebar
        val useDesktopTopBar = isDesktop && !useNativeBottomTabs && !useDesktopSidebar
        val useFloatingTopBar = !isDesktop && isTabletLayout && !useNativeBottomTabs
        val homeCatalogSettingsUiState by remember { HomeCatalogSettingsRepository.uiState }.collectAsStateWithLifecycle()
        val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val homeAppInterface = homeCatalogSettingsUiState.appInterface
        // Per tab, so a crossfading tab never takes on the incoming tab's inset mid-fade.
        val topChromePadding: (AppScreenTab) -> androidx.compose.ui.unit.Dp? =
            remember(useFloatingTopBar, useDesktopTopBar, statusBarPadding, screenWidth, homeAppInterface) {
                { tab ->
                    if (useDesktopTopBar) {
                        if (tab == AppScreenTab.Search || tab == AppScreenTab.Library || tab == AppScreenTab.Downloads ||
                            (tab == AppScreenTab.Home && homeAppInterface != AppInterface.Official)
                        ) {
                            val navigationIconSize = when {
                                screenWidth < 800.dp -> 26.dp
                                screenWidth > 1600.dp -> 30.dp
                                else -> 28.dp
                            }
                            // Match the floating bar's top inset and height, then leave a small content gap.
                            statusBarPadding + 10.dp + navigationIconSize + 20.dp + NuvioTokens.Space.s16
                        } else {
                            statusBarPadding + 48.dp + 64.dp
                        }
                    } else if (useFloatingTopBar) {
                        max(statusBarPadding + 24.dp, 48.dp) + 64.dp
                    } else {
                        null
                    }
                }
            }
        val tabsRouteActiveState = rememberUpdatedState(rootRouteActive)
        val navBarScrollState = rememberNuvioNavBarScrollState()
        LaunchedEffect(selectedTab, randomPickerSelected) {
            navBarScrollState.switchToTab(selectedTab)
        }
        val navBarHazeState = rememberHazeState()
        val searchBackdropState = rememberHazeState()
        val libraryListState = rememberLazyListState()
        val navBarStyleSetting by remember { ThemeSettingsRepository.navBarStyle }.collectAsStateWithLifecycle()

        val sidebarHoverSource = remember { MutableInteractionSource() }
        val isSidebarHovered by sidebarHoverSource.collectIsRemoteHoveredAsState()
        var isProfileStackVisible by remember { mutableStateOf(false) }
        var isSidebarFocused by remember { mutableStateOf(false) }
        val isKeyboardNavigationActive = isRemoteKeyboardNavigationActive

        val isSidebarExpanded = when (navBarStyleSetting) {
            NavBarStyle.EXPANDED -> true
            NavBarStyle.COMPACT -> isProfileStackVisible
            else -> isSidebarHovered || (isKeyboardNavigationActive && isSidebarFocused) || isProfileStackVisible // ADAPTIVE
        }

        val animatedSidebarWidth by animateDpAsState(
            targetValue = if (isSidebarExpanded) DesktopSidebarExpandedWidth else DesktopSidebarCollapsedWidth,
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
            label = "desktop_sidebar_width",
        )

        // Adaptive expansion floats over the page without resizing its content.
        val reservedSidebarWidth = when (navBarStyleSetting) {
            NavBarStyle.EXPANDED -> DesktopSidebarExpandedWidth
            NavBarStyle.COMPACT -> animatedSidebarWidth
            else -> DesktopSidebarCollapsedWidth
        }
        val contentStartPadding = if (useDesktopSidebar) {
            reservedSidebarWidth + DesktopSidebarOuterInset * 2
        } else {
            0.dp
        }
        val navBarGlowEnabled by ThemeSettingsRepository.navBarGlowEnabled.collectAsStateWithLifecycle()
        var isTopProfileSwitcherOpen by remember { mutableStateOf(false) }
        val downloadsTabEnabled = AppFeaturePolicy.downloadsEnabled
        val downloadsTabLabel = stringResource(Res.string.compose_settings_root_downloads_title)
        val floatingNavigationItems = listOfNotNull(
            FloatingNavigationItem(
                selected = !randomPickerSelected && selectedTab == AppScreenTab.Home,
                onClick = { onTabSelected(AppScreenTab.Home) },
                icon = Icons.Filled.Home,
                label = stringResource(Res.string.compose_nav_home),
            ),
            FloatingNavigationItem(
                selected = !randomPickerSelected && selectedTab == AppScreenTab.Search,
                onClick = { onTabSelected(AppScreenTab.Search) },
                drawable = Res.drawable.sidebar_search,
                label = stringResource(Res.string.compose_nav_search),
            ),
            FloatingNavigationItem(
                selected = randomPickerSelected,
                onClick = onRandomPickerClick,
                icon = Icons.Filled.Casino,
                label = stringResource(Res.string.picker_title),
            ),
            FloatingNavigationItem(
                selected = !randomPickerSelected && selectedTab == AppScreenTab.Library,
                onClick = { onTabSelected(AppScreenTab.Library) },
                drawable = Res.drawable.sidebar_library,
                label = stringResource(Res.string.compose_nav_library),
            ),
            if (downloadsTabEnabled) {
                val downloadsSelected = !randomPickerSelected && selectedTab == AppScreenTab.Downloads
                FloatingNavigationItem(
                    selected = downloadsSelected,
                    onClick = { onTabSelected(AppScreenTab.Downloads) },
                    icon = Icons.Rounded.Download,
                    label = downloadsTabLabel,
                    iconContent = { modifier, tint -> DownloadsNavIcon(tint = tint, modifier = modifier, selected = downloadsSelected) },
                )
            } else null,
            FloatingNavigationItem(
                selected = !randomPickerSelected && selectedTab == AppScreenTab.Settings,
                onClick = { onTabSelected(AppScreenTab.Settings) },
                label = stringResource(if (isDesktop) Res.string.compose_nav_settings else Res.string.compose_nav_profile),
                content = { onClick ->
                    ProfileSwitcherTab(
                        selected = !randomPickerSelected && selectedTab == AppScreenTab.Settings,
                        onClick = onClick,
                        onProfileSelected = onProfileSelected,
                        onAddProfileRequested = onAddProfileRequested,
                        hazeState = navBarHazeState,
                        onPopupStateChanged = { isTopProfileSwitcherOpen = it },
                        avatarSize = if (isDesktop && screenWidth < 800.dp) 26 else if (isDesktop && screenWidth > 1600.dp) 30 else 28,
                        popupBelowAnchor = isDesktop || isTabletLayout,
                    )
                },
            ),
        )

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (initialHomeReady) 1f else 0f),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                if (!isDesktop && !isTabletLayout && !useNativeBottomTabs && navBarStyleSetting == NavBarStyle.CLASSIC) {
                    NuvioClassicNavigationBar {
                        NavItem(
                            selected = !randomPickerSelected && selectedTab == AppScreenTab.Home,
                            onClick = { onTabSelected(AppScreenTab.Home) },
                            icon = Icons.Filled.Home,
                            contentDescription = stringResource(Res.string.compose_nav_home),
                        )
                        NavItem(
                            selected = !randomPickerSelected && selectedTab == AppScreenTab.Search,
                            onClick = { onTabSelected(AppScreenTab.Search) },
                            icon = Res.drawable.sidebar_search,
                            contentDescription = stringResource(Res.string.compose_nav_search),
                        )
                        NavItem(
                            selected = !randomPickerSelected && selectedTab == AppScreenTab.Library,
                            onClick = { onTabSelected(AppScreenTab.Library) },
                            icon = Res.drawable.sidebar_library,
                            contentDescription = stringResource(Res.string.compose_nav_library),
                        )
                        NavItem(
                            selected = !randomPickerSelected && selectedTab == AppScreenTab.Settings,
                            onClick = { onTabSelected(AppScreenTab.Settings) },
                        ) {
                            ProfileSwitcherTab(
                                selected = !randomPickerSelected && selectedTab == AppScreenTab.Settings,
                                onClick = { onTabSelected(AppScreenTab.Settings) },
                                onProfileSelected = onProfileSelected,
                                onAddProfileRequested = onAddProfileRequested,
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                val requiresNavBarHaze = if (useDesktopTopBar || useDesktopSidebar) {
                    true
                } else if (isTabletLayout) {
                    useFloatingTopBar
                } else {
                    !useNativeBottomTabs && navBarStyleSetting != NavBarStyle.CLASSIC
                }
                val shouldAttachNestedScroll = if (isDesktop || isTabletLayout) {
                    true
                } else {
                    navBarStyleSetting == NavBarStyle.ADAPTIVE
                }
                CompositionLocalProvider(
                    LocalSearchBackdropState provides searchBackdropState.takeIf { isDesktop },
                    LocalLibraryListState provides libraryListState.takeIf { isDesktop },
                    LocalDesktopSidebarContentInset provides 0.dp,
                    LocalNuvioBottomNavigationOverlayPadding provides if (useNativeBottomTabs) 49.dp else if (!isDesktop && !isTabletLayout && navBarStyleSetting != NavBarStyle.CLASSIC) 72.dp else 0.dp,
                    LocalNuvioNavBarScrollState provides navBarScrollState,
                ) {
                    AppTabHost(
                        selectedTab = selectedTab,
                        shuffleSelected = randomPickerSelected,
                        // Poster and settings pages share a full-window background, without a rectangle at the sidebar inset.
                        // Each tab draws it inside its own pane so it fades with that tab rather than vanishing at the switch.
                        paneBackground = { tabKey -> if (isDesktop) TabPaneBackground(tabKey, navBarHazeState, searchBackdropState) },
                        shuffleContent = if (randomPickerContent != null) { {
                            // Like Home, Shuffle draws its backdrop under the sidebar and insets only its content.
                            CompositionLocalProvider(LocalDesktopSidebarContentInset provides contentStartPadding) {
                                randomPickerContent()
                            }
                        } } else null,
                        requests = requests,
                        state = state.copy(
                            tabsRouteActiveState = tabsRouteActiveState,
                            topChromePadding = topChromePadding,
                        ),
                        actions = tabActions,
                        sidebarInset = contentStartPadding,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (LocalFrostedGlassEnabled.current && requiresNavBarHaze) Modifier.hazeSource(state = navBarHazeState) else Modifier)
                            .then(if (shouldAttachNestedScroll) Modifier.nestedScroll(navBarScrollState.nestedScrollConnection) else Modifier)
                            .padding(innerPadding)
                    )
                }

                if (useFloatingTopBar) {
                    TabletFloatingTopBar(
                        selectedTab = selectedTab,
                        onTabSelected = onTabSelected,
                        onProfileSelected = onProfileSelected,
                        onAddProfileRequested = onAddProfileRequested,
                        navBarStyleSetting = navBarStyleSetting,
                        isHeroEnabled = homeCatalogSettingsUiState.heroEnabled ||
                            homeCatalogSettingsUiState.appInterface == AppInterface.PersistentHero,
                        hazeState = navBarHazeState,
                        scrollState = navBarScrollState,
                        windowWidth = screenWidth,
                        keepTransparentOnScroll = selectedTab == AppScreenTab.Home &&
                            homeCatalogSettingsUiState.appInterface == AppInterface.PersistentHero,
                    )
                }

                if (isTabletLayout && !useNativeBottomTabs && !isDesktop) {
                    val tabletNavBarScrollState = remember { NuvioNavBarScrollState().apply { collapse() } }
                    FloatingNavigationBar(
                        modifier = Modifier.align(Alignment.TopCenter).widthIn(max = 416.dp),
                        scrollState = tabletNavBarScrollState,
                        hazeState = navBarHazeState,
                        contentPadding = PaddingValues(
                            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 10.dp,
                            bottom = 8.dp,
                        ),
                        compactSize = true,
                        items = floatingNavigationItems,
                        glowEnabled = navBarGlowEnabled,
                    )
                }

                if (useDesktopTopBar) {
                    com.nuvio.app.core.ui.ImmersiveChromeHost(Modifier.align(Alignment.TopCenter)) {
                    DesktopNavigationBar(
                        items = floatingNavigationItems,
                        navigationRoute = if (randomPickerSelected) com.nuvio.app.navigation.RandomPickerRoute
                            else com.nuvio.app.navigation.TabsRoute to selectedTab,
                        modifier = Modifier,
                        contentPadding = PaddingValues(
                            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 10.dp,
                            bottom = 8.dp,
                        ),
                        scrollState = navBarScrollState,
                        hazeState = navBarHazeState,
                        navBarStyle = navBarStyleSetting,
                        isHeroEnabled = homeCatalogSettingsUiState.heroEnabled ||
                            homeCatalogSettingsUiState.appInterface == AppInterface.PersistentHero,
                        profileSwitcherOpen = isTopProfileSwitcherOpen,
                        windowWidth = screenWidth,
                        glowEnabled = navBarGlowEnabled,
                        keepTransparentOnScroll = !randomPickerSelected &&
                            homeCatalogSettingsUiState.appInterface == AppInterface.PersistentHero,
                    )
                    }
                }

                if (!isDesktop && !isTabletLayout && !useNativeBottomTabs && navBarStyleSetting != NavBarStyle.CLASSIC) {
                    when (navBarStyleSetting) {
                        NavBarStyle.EXPANDED -> navBarScrollState.expand()
                        NavBarStyle.COMPACT -> navBarScrollState.collapse()
                        else -> {}
                    }
                    FloatingNavigationBar(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        scrollState = navBarScrollState,
                        hazeState = navBarHazeState,
                        items = floatingNavigationItems,
                        glowEnabled = navBarGlowEnabled,
                    )
                }
            }
        }
    }
}

internal fun usesSharedTabBackground(selectedTab: AppScreenTab, shuffleSelected: Boolean): Boolean =
    shuffleSelected || selectedTab in setOf(AppScreenTab.Search, AppScreenTab.Library, AppScreenTab.Downloads, AppScreenTab.Settings)

/** The shared poster/settings background, drawn per pane; Home paints its own backdrop and gets none. */
@Composable
private fun TabPaneBackground(tabKey: String, navBarHazeState: HazeState, searchBackdropState: HazeState) {
    val shuffle = tabKey == "Shuffle"
    val tab = if (shuffle) AppScreenTab.Home else AppScreenTab.fromName(tabKey)
    if (!usesSharedTabBackground(tab, shuffle)) return
    val auraBackgroundEnabled by ThemeSettingsRepository.auraBackgroundEnabled.collectAsStateWithLifecycle()
    val frostedGlass = LocalFrostedGlassEnabled.current
    val backgroundModifier = Modifier.fillMaxSize()
        .then(if (frostedGlass) Modifier.hazeSource(navBarHazeState, zIndex = -1f) else Modifier)
        .then(if (frostedGlass && tab == AppScreenTab.Search && !shuffle) Modifier.hazeSource(searchBackdropState, zIndex = -1f) else Modifier)
    if (auraBackgroundEnabled) {
        HomeInteractiveGradientBackground(modifier = backgroundModifier)
    } else {
        Box(
            modifier = backgroundModifier
                .navigationGlassSource(zIndex = -1f)
                .background(MaterialTheme.nuvio.colors.background),
        )
    }
}
