package com.nuvio.app.features.onboarding

import com.nuvio.app.core.ui.remoteNavigationTarget
import com.nuvio.app.core.ui.NavigationFeel
import com.nuvio.app.core.ui.NavigationMotionSettings
import com.nuvio.app.core.ui.remoteNavigationGroup

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import com.nuvio.app.core.ui.nuvioVerticalScroll
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.unit.Dp
import com.nuvio.app.core.ui.AppBasicAlertDialog
import com.nuvio.app.core.ui.navigationGlass
import com.nuvio.app.core.ui.DarkGlassPanelContent
import com.nuvio.app.core.ui.remoteNavigationModal
import com.nuvio.app.features.settings.AppIconRepository
import com.nuvio.app.features.settings.transparentPreviewResource
import com.nuvio.app.features.settings.DesktopNavigationLayout
import com.nuvio.app.features.settings.SurfaceStyle
import com.nuvio.app.features.settings.labelRes
import com.nuvio.app.features.settings.IosEnumSelectionDialog
import com.nuvio.app.features.settings.seekPreviewSourceDescription
import com.nuvio.app.features.settings.SeekrApiKeyDialog
import com.nuvio.app.features.settings.SettingsNavigationRow
import nuvio.composeapp.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import com.nuvio.app.isDesktop
import com.nuvio.app.isWindows
import com.nuvio.app.core.ui.desktopPageHorizontalPaddingForWidth
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Shape
import com.nuvio.app.core.ui.LocalNavigationGlassState
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import com.nuvio.app.core.ui.NuvioLazyColumn
import com.nuvio.app.core.ui.NuvioDesktopVerticalScrollbar
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.nuvio.app.core.ui.DialogButton
import com.nuvio.app.core.ui.DialogButtonStyle
import com.nuvio.app.core.ui.DialogButtons
import com.nuvio.app.core.ui.NuvioBackButton
import com.nuvio.app.core.ui.NuvioTokens
import com.nuvio.app.core.ui.NuvioToastController
import com.nuvio.app.core.ui.PlatformBackHandler
import com.nuvio.app.core.ui.nuvio
import com.nuvio.app.features.anime.AnimeFillerSettingsRepository
import com.nuvio.app.features.details.MetaEpisodeCardStyle
import com.nuvio.app.features.details.MetaScreenSettingsRepository
import com.nuvio.app.features.home.HomeCatalogSettingsRepository
import com.nuvio.app.features.home.components.HomeInteractiveGradientBackground
import com.nuvio.app.features.p2p.P2pSettingsRepository
import com.nuvio.app.features.player.AnimeUpscalerMode
import com.nuvio.app.features.player.AnimeUpscalerOption
import com.nuvio.app.features.player.PlayerSettingsRepository
import com.nuvio.app.features.player.PlayerUiMode
import com.nuvio.app.features.player.SeekPreviewSource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nuvio.app.features.player.SubtitleOutlineEffect
import com.nuvio.app.features.player.SubtitleStyleState
import com.nuvio.app.features.player.outlineWidthLabel
import com.nuvio.app.features.player.toStorageHexString
import com.nuvio.app.features.player.SvpMotionOption
import com.nuvio.app.features.player.SvpRuntimeDownloadState
import com.nuvio.app.features.player.SvpRuntimeStatus
import com.nuvio.app.features.player.VideoEnhancementsHardwareNote
import com.nuvio.app.features.player.SvpRuntimeInstaller
import com.nuvio.app.features.settings.SettingsGroupDivider
import com.nuvio.app.features.home.AppInterface
import com.nuvio.app.features.settings.AppInterfaceSettingsRow
import com.nuvio.app.features.settings.SettingsSwitchRow
import com.nuvio.app.features.settings.ThemeSettingsRepository

data class RecommendedPresetState(
    val navigationFeel: NavigationFeel = NavigationFeel.Smooth,
    val surfaceStyle: SurfaceStyle = SurfaceStyle.Default,
    val desktopNavigationLayout: DesktopNavigationLayout = DesktopNavigationLayout.Sidebar,
    val seekPreviewEnabled: Boolean = true,
    val seekPreviewSource: SeekPreviewSource = SeekPreviewSource.THUMBFAST,
    val auraBackgroundEnabled: Boolean = true,
    val appInterface: AppInterface = AppInterface.Default,
    val playerUiMode: PlayerUiMode = PlayerUiMode.CODEINE_XO,
    val showSeekbarWhileSeeking: Boolean = true,
    val animeUpscalerOption: AnimeUpscalerOption = AnimeUpscalerOption.AUTO,
    val animeUpscalerMode: AnimeUpscalerMode = AnimeUpscalerMode.FAST,
    val svpMotionOption: SvpMotionOption = SvpMotionOption.OFF,
    val animeFillerDetectionEnabled: Boolean = true,
    val subtitleOutlineEffect: SubtitleOutlineEffect = SubtitleStyleState.DEFAULT.outlineEffect,
    val subtitleOutlineWidth: Float = SubtitleStyleState.DEFAULT.outlineWidth,
    val subtitleColor: Color = SubtitleStyleState.DEFAULT.textColor,
    val episodeCardStyle: MetaEpisodeCardStyle = MetaEpisodeCardStyle.Enhanced,
    val showTorrentStatsOverlay: Boolean = true,
)

// Thumbfast needs no key; it only exists on Windows, so other platforms always use Seekr.
private fun seekrKeyMissing(enabled: Boolean, source: SeekPreviewSource, hasKey: Boolean): Boolean =
    enabled && (!isWindows || source == SeekPreviewSource.SEEKR) && !hasKey

internal fun applyRecommendedPreset(state: RecommendedPresetState) {
    if (isDesktop) NavigationMotionSettings.select(state.navigationFeel)
    ThemeSettingsRepository.ensureLoaded()
    ThemeSettingsRepository.setAuraBackgroundEnabled(state.auraBackgroundEnabled)
    ThemeSettingsRepository.setSurfaceStyle(state.surfaceStyle)
    if (isDesktop) ThemeSettingsRepository.setDesktopNavigationLayout(state.desktopNavigationLayout)

    HomeCatalogSettingsRepository.snapshot()
    HomeCatalogSettingsRepository.setAppInterface(state.appInterface)

    PlayerSettingsRepository.ensureLoaded()
    PlayerSettingsRepository.setSeekPreviewEnabled(state.seekPreviewEnabled)
    if (isWindows) PlayerSettingsRepository.setSeekPreviewSource(state.seekPreviewSource)
    PlayerSettingsRepository.setPlayerUiMode(state.playerUiMode)
    PlayerSettingsRepository.setShowSeekbarWhileSeeking(state.showSeekbarWhileSeeking)
    PlayerSettingsRepository.setAnimeUpscalerOption(state.animeUpscalerOption)
    PlayerSettingsRepository.setAnimeUpscalerMode(state.animeUpscalerMode)
    PlayerSettingsRepository.setSvpMotionOption(state.svpMotionOption)

    val currentSubStyle = PlayerSettingsRepository.uiState.value.subtitleStyle
    PlayerSettingsRepository.setSubtitleStyle(
        currentSubStyle.copy(
            outlineEffect = state.subtitleOutlineEffect,
            outlineWidth = state.subtitleOutlineWidth,
            textColor = state.subtitleColor,
            outlineColor = Color.Black,
            outlineEnabled = state.subtitleOutlineEffect.needsOutline,
        ),
    )

    AnimeFillerSettingsRepository.ensureLoaded()
    AnimeFillerSettingsRepository.setEnabled(state.animeFillerDetectionEnabled)

    MetaScreenSettingsRepository.ensureLoaded()
    MetaScreenSettingsRepository.setEpisodeCardStyle(state.episodeCardStyle)

    P2pSettingsRepository.ensureLoaded()
    P2pSettingsRepository.setShowTorrentStatsOverlay(state.showTorrentStatsOverlay)
}

@Composable
fun OnboardingScreen(
    isReviewMode: Boolean = false,
    onComplete: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val tokens = MaterialTheme.nuvio
    var currentStep by rememberSaveable { mutableIntStateOf(if (isReviewMode) 1 else 0) }
    var presetState by remember { mutableStateOf(RecommendedPresetState(navigationFeel = NavigationMotionSettings.feel.value)) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var presetApplied by remember { mutableStateOf(false) }
    var draftState by remember { mutableStateOf(presetState) }
    // A null draft follows the saved key; an empty draft explicitly clears it.
    var draftSeekrApiKey by remember { mutableStateOf<String?>(null) }
    val playerSettings by remember {
        PlayerSettingsRepository.ensureLoaded()
        PlayerSettingsRepository.uiState
    }.collectAsStateWithLifecycle()

    val totalSteps = 3

    PlatformBackHandler(enabled = true) {
        if (currentStep > 0) {
            currentStep--
        } else if (isReviewMode && onBack != null) {
            onBack()
        }
    }

    OnboardingGlassScene(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.colors.background),
    ) {
        HomeInteractiveGradientBackground(modifier = Modifier.fillMaxSize())
        val backButtonStartPadding = if (isDesktop) desktopPageHorizontalPaddingForWidth(maxWidth.value) else 24.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // ─── Header Navigation Bar ───
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = backButtonStartPadding, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (isReviewMode && onBack != null) {
                    NuvioBackButton(
                        usePageStyle = true,
                        onClick = onBack,
                        modifier = Modifier.size(if (isDesktop) 48.dp else 36.dp),
                        shape = tokens.shapes.compactCard,
                        containerColor = tokens.colors.surface,
                        contentColor = tokens.colors.textPrimary,
                        buttonSize = if (isDesktop) 48.dp else NuvioTokens.Space.s36,
                        iconSize = tokens.icons.md,
                    )
                } else if (currentStep > 0) {
                    NuvioBackButton(
                        usePageStyle = true,
                        onClick = { currentStep-- },
                        modifier = Modifier.size(if (isDesktop) 48.dp else 36.dp),
                        shape = tokens.shapes.compactCard,
                        containerColor = tokens.colors.surface,
                        contentColor = tokens.colors.textPrimary,
                        buttonSize = if (isDesktop) 48.dp else NuvioTokens.Space.s36,
                        iconSize = tokens.icons.md,
                    )
                } else {
                    Spacer(modifier = Modifier.size(if (isDesktop) 48.dp else 36.dp))
                }

                // Step dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (i in 0 until totalSteps) {
                        val active = i == currentStep
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 24.dp else 6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    if (active) tokens.colors.accent else tokens.colors.textMuted.copy(alpha = 0.4f),
                                ),
                        )
                    }
                }

                if (isReviewMode && onBack != null) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .remoteNavigationTarget(shape = RoundedCornerShape(8.dp)).clickable(onClick = onBack)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        color = Color.Transparent,
                    ) {
                        Text(
                            text = "Exit",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.colors.textMuted,
                        )
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .remoteNavigationTarget(shape = RoundedCornerShape(8.dp)).clickable(onClick = onComplete)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        color = Color.Transparent,
                    ) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.colors.textMuted,
                        )
                    }
                }
            }

            // ─── Step Content ───
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { width -> width / 2 } + fadeIn())
                                .togetherWith(slideOutHorizontally { width -> -width / 2 } + fadeOut())
                        } else {
                            (slideInHorizontally { width -> -width / 2 } + fadeIn())
                                .togetherWith(slideOutHorizontally { width -> width / 2 } + fadeOut())
                        }
                    },
                    label = "onboarding_step",
                ) { step ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (step) {
                            0 -> WelcomeStepContent(
                                isTablet = true,
                                onNext = { currentStep = 1 },
                            )
                            1 -> RecommendedSetupStepContent(
                                isTablet = true,
                                presetState = presetState,
                                presetApplied = presetApplied,
                                hasSeekrApiKey = playerSettings.seekrApiKey.isNotBlank(),
                                onOpenReviewDialog = {
                                    PlayerSettingsRepository.ensureLoaded()
                                    draftState = presetState
                                    draftSeekrApiKey = null
                                    showReviewDialog = true
                                },
                                onApplyDirectly = {
                                    val defaults = RecommendedPresetState(navigationFeel = presetState.navigationFeel)
                                    presetState = defaults
                                    applyRecommendedPreset(defaults)
                                    presetApplied = true
                                },
                                onNext = { currentStep = 2 },
                                onBack = { currentStep = 0 },
                            )
                            2 -> ReadyStepContent(
                                isTablet = true,
                                isReviewMode = isReviewMode,
                                presetApplied = presetApplied,
                                usesRecommendedSettings = presetState == RecommendedPresetState(),
                                seekPreviewNeedsKey = seekrKeyMissing(
                                    playerSettings.seekPreviewEnabled,
                                    playerSettings.seekPreviewSource,
                                    playerSettings.seekrApiKey.isNotBlank(),
                                ),
                                onFinish = onComplete,
                                onBack = { currentStep = 1 },
                            )
                        }
                    }
                }
            }
        }

        // ─── Staged Review Dialog ───
        if (showReviewDialog) {
            RecommendedPresetReviewDialog(
                state = draftState,
                onStateChange = { draftState = it },
                seekrApiKey = draftSeekrApiKey ?: playerSettings.seekrApiKey,
                onSeekrApiKeyChange = { draftSeekrApiKey = it },
                dialogHeight = (maxHeight * 0.8f).coerceAtMost(800.dp),
                onDismissRequest = { showReviewDialog = false },
                onConfirm = {
                    applyRecommendedPreset(draftState)
                    draftSeekrApiKey?.let(PlayerSettingsRepository::setSeekrApiKey)
                    presetState = draftState
                    presetApplied = true
                    showReviewDialog = false
                },
            )
        }
    }
}

@Composable
private fun WelcomeStepContent(
    isTablet: Boolean,
    onNext: () -> Unit,
) {
    val tokens = MaterialTheme.nuvio

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val iconState by remember {
            AppIconRepository.ensureLoaded()
            AppIconRepository.state
        }.collectAsStateWithLifecycle()
        Image(
            painter = painterResource(iconState.selected.transparentPreviewResource),
            contentDescription = "NuvioCodeineXO logo",
            modifier = Modifier.size(112.dp),
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Welcome to NuvioCodeineXO",
            style = MaterialTheme.typography.headlineLarge,
            color = tokens.colors.textPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onNext,
            modifier = (Modifier
                .widthIn(min = 220.dp, max = 320.dp)
                .heightIn(min = 50.dp)).remoteNavigationTarget(shape = tokens.shapes.button),
            shape = tokens.shapes.button,
            colors = ButtonDefaults.buttonColors(
                containerColor = tokens.colors.accent,
                contentColor = tokens.colors.onAccent,
            ),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Get Started",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun OnboardingGlassScene(
    modifier: Modifier,
    content: @Composable BoxWithConstraintsScope.() -> Unit,
) {
    CompositionLocalProvider(LocalNavigationGlassState provides rememberHazeState()) {
        BoxWithConstraints(modifier = modifier, content = content)
    }
}

@Composable
private fun OnboardingGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.nuvio.shapes.compactCard,
    color: Color = Color.Transparent,
    border: BorderStroke? = null,
    panel: Boolean = false,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.navigationGlass(shape = shape, panel = panel, backgroundOnly = true),
        shape = shape,
        color = color,
        border = border,
        content = { DarkGlassPanelContent(content) },
    )
}

@Composable
private fun FeatureHighlightRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    val tokens = MaterialTheme.nuvio
    OnboardingGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = tokens.shapes.compactCard,
        color = Color.Transparent,
        border = BorderStroke(tokens.borders.hairline, tokens.colors.borderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OnboardingGlassSurface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(10.dp),
                color = tokens.colors.accent.copy(alpha = 0.12f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tokens.colors.accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.colors.textMuted,
                )
            }
        }
    }
}

@Composable
private fun RecommendedSetupStepContent(
    isTablet: Boolean,
    presetState: RecommendedPresetState,
    presetApplied: Boolean,
    hasSeekrApiKey: Boolean,
    onOpenReviewDialog: () -> Unit,
    onApplyDirectly: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
) {
    val tokens = MaterialTheme.nuvio

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .nuvioVerticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Recommended Setup",
            style = MaterialTheme.typography.headlineLarge,
            color = tokens.colors.textPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "One-click activation for the definitive CodeineXO streaming configuration.",
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Prominent Preset Card
        OnboardingGlassSurface(
            panel = true,
            modifier = Modifier
                .fillMaxWidth()
                .remoteNavigationTarget(shape = RoundedCornerShape(NuvioTokens.Radius.xl)).clickable(onClick = onOpenReviewDialog),
            color = Color.Transparent,
            border = BorderStroke(
                width = if (presetApplied) 1.5.dp else 1.dp,
                color = if (presetApplied) tokens.colors.accent else tokens.colors.borderSubtle,
            ),
            shape = RoundedCornerShape(NuvioTokens.Radius.xl),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OnboardingGlassSurface(
                            modifier = Modifier.size(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = tokens.colors.accent.copy(alpha = 0.16f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = tokens.colors.accent,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Apply Recommended CodeineXO Setup",
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Customize your recommended settings",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.colors.textMuted,
                            )
                        }
                    }

                    if (presetApplied) {
                        OnboardingGlassSurface(
                            modifier = Modifier.widthIn(max = 180.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = tokens.colors.accent.copy(alpha = 0.2f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = tokens.colors.accent,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (presetState == RecommendedPresetState()) "Applied Recommended Settings" else "Applied Custom Settings",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.colors.accent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(
                    thickness = tokens.borders.hairline,
                    color = tokens.colors.borderSubtle,
                )
                Spacer(modifier = Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FeatureHighlightRow(
                        icon = Icons.Rounded.Settings,
                        title = "Appearance",
                        subtitle = if (isDesktop) "Backdrop, frosted glass, navigation, and poster layout" else "Backdrop, frosted glass, and poster layout",
                    )
                    FeatureHighlightRow(
                        icon = Icons.Rounded.ArrowForward,
                        title = "Playback",
                        subtitle = "Player UI, seeking, subtitles, and network stats",
                    )
                    FeatureHighlightRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Enhancements",
                        subtitle = "Anime upscaling, motion interpolation, and episode options",
                    )
                }
                if (seekrKeyMissing(presetState.seekPreviewEnabled, presetState.seekPreviewSource, hasSeekrApiKey)) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Seek Previews: API key required. Add your key in Customize.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.colors.textSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onOpenReviewDialog,
                        modifier = (Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)).remoteNavigationTarget(shape = tokens.shapes.button),
                        shape = tokens.shapes.button,
                        border = BorderStroke(1.dp, tokens.colors.borderDefault),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = tokens.colors.textPrimary,
                        ),
                    ) {
                        Text(
                            text = "Customize",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    Button(
                        onClick = onApplyDirectly,
                        modifier = (Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)).remoteNavigationTarget(shape = tokens.shapes.button),
                        shape = tokens.shapes.button,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.colors.accent,
                            contentColor = tokens.colors.onAccent,
                        ),
                    ) {
                        Text(
                            text = "Apply Recommended Settings",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Navigation actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = (Modifier
                    .weight(0.4f)
                    .heightIn(min = 48.dp)).remoteNavigationTarget(shape = tokens.shapes.button),
                shape = tokens.shapes.button,
                border = BorderStroke(1.dp, tokens.colors.borderDefault),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = tokens.colors.textPrimary,
                ),
            ) {
                Text("Back")
            }

            Button(
                onClick = onNext,
                modifier = (Modifier
                    .weight(0.6f)
                    .heightIn(min = 48.dp)).remoteNavigationTarget(shape = tokens.shapes.button),
                shape = tokens.shapes.button,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.colors.accent,
                    contentColor = tokens.colors.onAccent,
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = if (presetApplied) "Continue" else "Continue with Current Settings",
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadyStepContent(
    isTablet: Boolean,
    isReviewMode: Boolean,
    presetApplied: Boolean,
    usesRecommendedSettings: Boolean,
    seekPreviewNeedsKey: Boolean,
    onFinish: () -> Unit,
    onBack: () -> Unit,
) {
    val tokens = MaterialTheme.nuvio

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .nuvioVerticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingGlassSurface(
            modifier = Modifier.size(80.dp),
            shape = RoundedCornerShape(22.dp),
            color = tokens.colors.accent.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, tokens.colors.accent.copy(alpha = 0.35f)),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = tokens.colors.accent,
                    modifier = Modifier.size(42.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (isReviewMode) "Preset Configuration Ready" else "You're Ready to Stream!",
            style = MaterialTheme.typography.headlineLarge,
            color = tokens.colors.textPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = when {
                !presetApplied -> "You're continuing with your current settings. You can adjust them anytime in Settings."
                usesRecommendedSettings -> "Recommended settings are active. You can adjust them anytime in Settings."
                else -> "Your custom settings are active. You can adjust them anytime in Settings."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = tokens.colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (seekPreviewNeedsKey) {
                FeatureHighlightRow(
                    icon = Icons.Rounded.Settings,
                    title = "Seek Previews: API key required",
                    subtitle = "Add your Seekr API key in Settings > Playback to enable thumbnail previews.",
                )
            }
            FeatureHighlightRow(
                icon = Icons.Rounded.Settings,
                title = "Settings Re-access",
                subtitle = "Open Settings > CodeineXO or General anytime to launch this setup wizard again.",
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = (Modifier
                    .weight(0.4f)
                    .heightIn(min = 50.dp)).remoteNavigationTarget(shape = tokens.shapes.button),
                shape = tokens.shapes.button,
                border = BorderStroke(1.dp, tokens.colors.borderDefault),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = tokens.colors.textPrimary,
                ),
            ) {
                Text("Back")
            }

            Button(
                onClick = onFinish,
                modifier = (Modifier
                    .weight(0.6f)
                    .heightIn(min = 50.dp)).remoteNavigationTarget(shape = tokens.shapes.button),
                shape = tokens.shapes.button,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.colors.accent,
                    contentColor = tokens.colors.onAccent,
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = if (isReviewMode) "Finish Review" else "Launch CodeineXO",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.Done,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecommendedPresetReviewDialog(
    state: RecommendedPresetState,
    onStateChange: (RecommendedPresetState) -> Unit,
    seekrApiKey: String,
    onSeekrApiKeyChange: (String) -> Unit,
    dialogHeight: Dp,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
) {
    val tokens = MaterialTheme.nuvio

    val listState = rememberLazyListState()
    var showKeyDialog by remember { mutableStateOf(false) }
    var showSourceDialog by remember { mutableStateOf(false) }
    PlatformBackHandler(enabled = !showKeyDialog, onBack = onDismissRequest)

    AppBasicAlertDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .height(dialogHeight)
                .remoteNavigationModal()
                .navigationGlass(shape = tokens.shapes.dialog, panel = true, backgroundOnly = true)
                .padding(tokens.spacing.dialogPadding),
        ) {
            DarkGlassPanelContent {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Customize",
                            style = MaterialTheme.typography.titleLarge,
                            color = tokens.colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Customize any item before applying to your profile.",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.colors.textMuted,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OnboardingGlassSurface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .remoteNavigationTarget(shape = RoundedCornerShape(8.dp)).clickable {
                                    onStateChange(RecommendedPresetState())
                                    NuvioToastController.show("Reset to recommended defaults")
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            color = Color.Transparent,
                            border = BorderStroke(tokens.borders.hairline, tokens.colors.borderSubtle),
                        ) {
                            Text(
                                text = "Reset Defaults",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.colors.accent,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        OnboardingGlassSurface(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .remoteNavigationTarget(shape = CircleShape).clickable(onClick = onDismissRequest),
                            color = Color.Transparent,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = tokens.colors.textMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(
                    thickness = tokens.borders.hairline,
                    color = tokens.colors.borderSubtle,
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Share the list state so wheel scrolling and thumb dragging stay in sync.
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    NuvioLazyColumn(
                        state = listState,
                        modifier = Modifier.remoteNavigationGroup().fillMaxSize(),
                        contentPadding = PaddingValues(end = if (isDesktop) 16.dp else 0.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            OnboardingSectionTitle("Appearance")
                            OnboardingSettingsGroup {
                                SettingsSwitchRow(
                                    title = stringResource(Res.string.xo_aura_title),
                                    description = stringResource(Res.string.xo_aura_description),
                                    checked = state.auraBackgroundEnabled,
                                    isTablet = false,
                                    onCheckedChange = { onStateChange(state.copy(auraBackgroundEnabled = it)) },
                                )
                                SettingsGroupDivider(isTablet = false)
                                AppInterfaceSettingsRow(
                                    value = state.appInterface,
                                    isTablet = false,
                                    onSelected = { onStateChange(state.copy(appInterface = it)) },
                                )
                                SettingsGroupDivider(isTablet = false)
                                PresetSegmentRow(
                                    title = stringResource(Res.string.settings_surface_style),
                                    description = stringResource(Res.string.settings_surface_style_description),
                                    options = SurfaceStyle.entries.map { it to stringResource(it.labelRes) },
                                    selected = state.surfaceStyle,
                                    onSelect = { onStateChange(state.copy(surfaceStyle = it)) },
                                )
                                if (isDesktop) {
                                    SettingsGroupDivider(isTablet = false)
                                    PresetSegmentRow(
                                        title = stringResource(Res.string.settings_appearance_desktop_navigation),
                                        description = "Choose where navigation appears",
                                        options = DesktopNavigationLayout.entries.map { it to stringResource(it.labelRes) },
                                        selected = state.desktopNavigationLayout,
                                        onSelect = { onStateChange(state.copy(desktopNavigationLayout = it)) },
                                    )
                                    SettingsGroupDivider(isTablet = false)
                                    PresetSegmentRow(
                                        title = stringResource(Res.string.settings_navigation_feel),
                                        description = stringResource(Res.string.settings_navigation_feel_description),
                                        options = NavigationFeel.entries.map { feel ->
                                            feel to stringResource(if (feel == NavigationFeel.Smooth) Res.string.settings_navigation_feel_smooth
                                                else Res.string.settings_navigation_feel_snappy)
                                        },
                                        selected = state.navigationFeel,
                                        onSelect = { onStateChange(state.copy(navigationFeel = it)) },
                                        supportingContent = {
                                            Text(
                                                text = stringResource(if (state.navigationFeel == NavigationFeel.Smooth)
                                                    Res.string.settings_navigation_feel_smooth_description
                                                    else Res.string.settings_navigation_feel_snappy_description),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.nuvio.colors.textMuted,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                        item {
                            OnboardingSectionTitle("Playback")
                            OnboardingSettingsGroup {
                                PresetSegmentRow<PlayerUiMode>(
                                    title = stringResource(Res.string.settings_playback_player_ui),
                                    description = "Player interface theme and layout",
                                    options = listOf(
                                        PlayerUiMode.CODEINE_XO to stringResource(PlayerUiMode.CODEINE_XO.labelRes),
                                        PlayerUiMode.OFFICIAL to stringResource(PlayerUiMode.OFFICIAL.labelRes),
                                    ),
                                    selected = state.playerUiMode,
                                    onSelect = { onStateChange(state.copy(playerUiMode = it)) },
                                )
                                SettingsGroupDivider(isTablet = false)
                                SettingsSwitchRow(
                                    title = stringResource(Res.string.settings_playback_show_seekbar_while_seeking),
                                    description = "Show fluid seekbar bar overlay during fast-forward/rewind",
                                    checked = state.showSeekbarWhileSeeking,
                                    isTablet = false,
                                    onCheckedChange = { onStateChange(state.copy(showSeekbarWhileSeeking = it)) },
                                )
                                SettingsGroupDivider(isTablet = false)
                                SettingsSwitchRow(
                                    title = stringResource(Res.string.settings_playback_seek_previews),
                                    description = stringResource(Res.string.settings_playback_seek_previews_description),
                                    checked = state.seekPreviewEnabled,
                                    isTablet = false,
                                    onCheckedChange = { onStateChange(state.copy(seekPreviewEnabled = it)) },
                                )
                                if (state.seekPreviewEnabled && isWindows) {
                                    SettingsGroupDivider(isTablet = false)
                                    SettingsNavigationRow(
                                        title = stringResource(Res.string.xo_seek_preview_source),
                                        description = onboardingSeekPreviewSourceLabel(state.seekPreviewSource),
                                        isTablet = false,
                                        onClick = { showSourceDialog = true },
                                    )
                                }
                                if (state.seekPreviewEnabled && (!isWindows || state.seekPreviewSource == SeekPreviewSource.SEEKR)) {
                                    SettingsGroupDivider(isTablet = false)
                                    SettingsNavigationRow(
                                        title = stringResource(Res.string.settings_playback_seekr_api_key),
                                        description = if (seekrApiKey.isBlank()) "API key required" else "\u2022".repeat(8),
                                        isTablet = false,
                                        onClick = { showKeyDialog = true },
                                    )
                                }
                                SettingsGroupDivider(isTablet = false)
                                SettingsSwitchRow(
                                    title = "Network Stats in Player",
                                    description = "Real-time P2P peer count, seeds, and download speed overlay",
                                    checked = state.showTorrentStatsOverlay,
                                    isTablet = false,
                                    onCheckedChange = { onStateChange(state.copy(showTorrentStatsOverlay = it)) },
                                )
                            }
                        }

                        item {
                            OnboardingSectionTitle("Video Enhancements")
                            OnboardingSettingsGroup {
                                VideoEnhancementsHardwareNote()
                                PresetSegmentRow<AnimeUpscalerOption>(
                                    title = "Anime Upscaler",
                                    description = "High quality scaling for anime streams",
                                    options = AnimeUpscalerOption.entries.map { it to it.label },
                                    optionMaxLines = 2,
                                    selected = state.animeUpscalerOption,
                                    onSelect = { onStateChange(state.copy(animeUpscalerOption = it)) },
                                )
                                if (state.animeUpscalerOption != AnimeUpscalerOption.OFF) {
                                    SettingsGroupDivider(isTablet = false)
                                    PresetSegmentRow<AnimeUpscalerMode>(
                                        title = "Upscaler Mode",
                                        description = "Processing shader intensity",
                                        options = AnimeUpscalerMode.entries.map { it to it.label },
                                        optionMaxLines = 2,
                                        selected = state.animeUpscalerMode,
                                        onSelect = { onStateChange(state.copy(animeUpscalerMode = it)) },
                                    )
                                }
                                SettingsGroupDivider(isTablet = false)
                                SvpMotionPresetRow(
                                    selected = state.svpMotionOption,
                                    onSelect = { onStateChange(state.copy(svpMotionOption = it)) },
                                )
                            }
                        }

                        item {
                            OnboardingSectionTitle("Subtitles")
                            OnboardingSettingsGroup {
                                PresetSegmentRow<SubtitleOutlineEffect>(
                                    title = "Outline Style",
                                    description = "Subtitle edge effect with ${state.subtitleOutlineWidth.outlineWidthLabel()}px width and #${state.subtitleColor.toStorageHexString().takeLast(6)} text color",
                                    options = listOf(
                                        SubtitleOutlineEffect.OUTLINE_AND_SHADOW to "Halo",
                                        SubtitleOutlineEffect.OUTLINE to SubtitleOutlineEffect.OUTLINE.label,
                                        SubtitleOutlineEffect.SOFT_GLOW to "Glow",
                                    ),
                                    selected = state.subtitleOutlineEffect,
                                    onSelect = { onStateChange(state.copy(subtitleOutlineEffect = it)) },
                                )
                            }
                        }
                        item {
                            OnboardingSectionTitle("Episodes")
                            OnboardingSettingsGroup {
                                PresetSegmentRow<MetaEpisodeCardStyle>(
                                    title = stringResource(Res.string.settings_meta_episode_cards),
                                    description = "Detailed thumbnail metadata layout",
                                    options = listOf(
                                        MetaEpisodeCardStyle.Enhanced to "Enhanced",
                                        MetaEpisodeCardStyle.Horizontal to "Horizontal",
                                        MetaEpisodeCardStyle.List to "List",
                                    ),
                                    selected = state.episodeCardStyle,
                                    onSelect = { onStateChange(state.copy(episodeCardStyle = it)) },
                                )
                                SettingsGroupDivider(isTablet = false)
                                SettingsSwitchRow(
                                    title = "Anime Filler Detection",
                                    description = "Highlight and mark filler episodes in episode lists",
                                    checked = state.animeFillerDetectionEnabled,
                                    isTablet = false,
                                    onCheckedChange = { onStateChange(state.copy(animeFillerDetectionEnabled = it)) },
                                )
                            }
                        }
                    }
                    if (isDesktop) {
                        NuvioDesktopVerticalScrollbar(
                            state = listState,
                            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(
                    thickness = tokens.borders.hairline,
                    color = tokens.colors.borderSubtle,
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons
                DialogButtons {
                    DialogButton(
                        text = "Cancel",
                        onClick = onDismissRequest,
                        style = DialogButtonStyle.Secondary,
                    )
                    DialogButton(
                        text = "Apply",
                        onClick = onConfirm,
                        style = DialogButtonStyle.Primary,
                    )
                }
            }
        }
    }
    if (showKeyDialog) {
        SeekrApiKeyDialog(
            initialValue = seekrApiKey,
            onSave = {
                onSeekrApiKeyChange(it)
                showKeyDialog = false
            },
            onDismiss = { showKeyDialog = false },
        )
    }
    if (showSourceDialog && isWindows) {
        IosEnumSelectionDialog(
            title = stringResource(Res.string.xo_seek_preview_source),
            options = SeekPreviewSource.entries,
            selected = state.seekPreviewSource,
            label = { onboardingSeekPreviewSourceLabel(it) },
            description = { seekPreviewSourceDescription(it) },
            onSelect = {
                onStateChange(state.copy(seekPreviewSource = it))
                showSourceDialog = false
            },
            onDismiss = { showSourceDialog = false },
        )
    }
}

@Composable
private fun onboardingSeekPreviewSourceLabel(source: SeekPreviewSource): String = when (source) {
    SeekPreviewSource.SEEKR -> stringResource(Res.string.xo_seek_preview_source_seekr)
    SeekPreviewSource.THUMBFAST -> stringResource(Res.string.xo_seek_preview_source_thumbfast)
}

@Composable
private fun OnboardingSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.nuvio.colors.textSecondary,
        modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 8.dp),
    )
}

@Composable
private fun OnboardingSettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    val tokens = MaterialTheme.nuvio
    OnboardingGlassSurface(
        color = Color.Transparent,
        shape = tokens.shapes.compactCard,
        border = BorderStroke(tokens.borders.hairline, tokens.colors.borderSubtle),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), content = content)
    }
}

@Composable
private fun <T> PresetSegmentRow(
    title: String,
    description: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    optionMaxLines: Int = 1,
    isOptionEnabled: (T) -> Boolean = { true },
    supportingContent: (@Composable () -> Unit)? = null,
) {
    val tokens = MaterialTheme.nuvio
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = tokens.colors.textPrimary,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.colors.textMuted,
            )
            supportingContent?.invoke()
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            options.forEach { (option, label) ->
                val isSelected = option == selected
                val enabled = isOptionEnabled(option)
                OnboardingGlassSurface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .then(if (enabled) Modifier.remoteNavigationTarget(shape = RoundedCornerShape(8.dp)) else Modifier)
                        .clickable(enabled = enabled) { onSelect(option) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) tokens.colors.accent.copy(alpha = 0.2f) else Color.Transparent,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else tokens.borders.hairline,
                        color = if (isSelected) tokens.colors.accent else tokens.colors.borderSubtle,
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (optionMaxLines > 1) 48.dp else 0.dp)
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!enabled) tokens.colors.textMuted else if (isSelected) tokens.colors.accent else tokens.colors.textSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = optionMaxLines,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SvpMotionPresetRow(
    selected: SvpMotionOption,
    onSelect: (SvpMotionOption) -> Unit,
) {
    val runtimeState by SvpRuntimeInstaller.state.collectAsStateWithLifecycle()
    PresetSegmentRow(
        title = "Motion Interpolation (SVP)",
        description = stringResource(Res.string.motion_smoothing_description),
        options = SvpMotionOption.entries.map { it to it.label },
        optionMaxLines = 2,
        selected = selected,
        onSelect = onSelect,
        isOptionEnabled = { it == SvpMotionOption.OFF || runtimeState is SvpRuntimeDownloadState.Installed },
        supportingContent = {
            if (SvpRuntimeInstaller.isSupported) {
                SvpRuntimeStatus(state = runtimeState)
            }
        },
    )
}
