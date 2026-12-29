package com.example.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.WibClock
import com.example.data.AppTab
import com.example.data.PhaseId
import com.example.data.PreviewMode
import com.example.ui.components.ActiveTimerStrip
import com.example.ui.components.StatusBadge
import com.example.ui.components.grayscaleMode
import com.example.ui.modals.EmergencyProtocolModal
import com.example.ui.modals.QuoteEditorModal
import com.example.ui.modals.SettingsModal
import com.example.ui.modals.ShutdownOverlay
import com.example.ui.screens.AturanScreen
import com.example.ui.screens.BukuScreen
import com.example.ui.screens.HariIniScreen
import com.example.ui.screens.JadwalScreen
import com.example.ui.screens.Peta90Screen
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoFont
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderStrong
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.StoicAmber

@Composable
fun Reset90App(vm: Reset90ViewModel = viewModel()) {
    val context = LocalContext.current
    val state by vm.state.collectAsStateWithLifecycle()
    val realNowMs by vm.realNowMs.collectAsStateWithLifecycle()
    val currentTab by vm.currentTab.collectAsStateWithLifecycle()
    val showEmergency by vm.showEmergencyModal.collectAsStateWithLifecycle()
    val showSettings by vm.showSettingsModal.collectAsStateWithLifecycle()
    val showQuickQuote by vm.showQuickQuoteModal.collectAsStateWithLifecycle()
    val isAmbientPlaying by vm.isAmbientPlaying.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val deepAiState by vm.deepAiState.collectAsStateWithLifecycle()
    val fastAiState by vm.fastAiState.collectAsStateWithLifecycle()
    val quoteAiState by vm.quoteAiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearNotice()
        }
    }

    // Back handler on secondary tabs returns calmly to Hari Ini
    BackHandler(enabled = currentTab != AppTab.HARI_INI) {
        vm.selectTab(AppTab.HARI_INI)
    }

    // SAF JSON Export / Import launchers
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(vm.exportJsonBackup().toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                }
            }.getOrNull()
            if (!content.isNullOrBlank()) {
                vm.importJsonBackup(content)
            }
        }
    }

    val effectiveNowMs = remember(realNowMs, state.previewMode) {
        WibClock.effectiveNowMs(realNowMs, state.previewMode)
    }
    val activePhase = remember(effectiveNowMs) { WibClock.activePhaseFor(effectiveNowMs) }
    val dayNumber = remember(effectiveNowMs) { WibClock.dayNumberFor(effectiveNowMs) }
    val isGrayscale = remember(effectiveNowMs, realNowMs, state.controlGate, state.penaltyUntilMs, state.temporaryColorUntilMs) {
        WibClock.isGrayscaleEnforced(
            nowMs = effectiveNowMs,
            realNowMs = realNowMs,
            controlGate = state.controlGate,
            penaltyUntilMs = state.penaltyUntilMs,
            temporaryColorUntilMs = state.temporaryColorUntilMs,
        )
    }
    val isTempColorOpen = realNowMs < state.temporaryColorUntilMs
    val todayKeyDay = dayNumber.coerceIn(1, 90)
    val todayRecord = remember(state.days, todayKeyDay) {
        vm.dayRecordFor(state, todayKeyDay)
    }

    // Outer matte backdrop (centers max 480dp shell on tablets/desktops)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .grayscaleMode(isGrayscale),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 480.dp)
                .background(ObsidianBackground)
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            // Sticky Top Status Strip
            TopStatusHeader(
                activePhase = activePhase,
                dayNumber = dayNumber,
                effectiveNowMs = effectiveNowMs,
                isGrayscale = isGrayscale,
                isTempColorOpen = isTempColorOpen,
                isPreview = state.previewMode != PreviewMode.REAL,
                onToggleColor = { vm.toggleTemporaryColor() },
                onOpenSettings = { vm.openSettingsModal() },
                onExitPreview = { vm.setPreviewMode(PreviewMode.REAL) },
            )

            HorizontalDivider(color = ObsidianBorder)

            // Active running countdown banner (visible across all tabs)
            state.activeTimer?.let { timer ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    ActiveTimerStrip(
                        timer = timer,
                        realNowMs = realNowMs,
                        onStop = { vm.stopActiveTimer() },
                    )
                }
            }

            // Main Tab Viewport
            Box(modifier = Modifier.weight(1f)) {
                when (currentTab) {
                    AppTab.HARI_INI -> HariIniScreen(
                        state = state,
                        effectiveNowMs = effectiveNowMs,
                        realNowMs = realNowMs,
                        isAmbientPlaying = isAmbientPlaying,
                        todayRecord = todayRecord,
                        onTogglePreStart = vm::togglePreStartItem,
                        onToggleMusicSlot = vm::toggleMusicSlot,
                        onToggleEval = vm::toggleEvaluation,
                        onStartTimer = vm::startTimer,
                        onToggleAmbient = vm::toggleAmbient,
                        onChangeAmbientType = vm::setAmbientSoundType,
                        onChangeAmbientVolume = vm::setAmbientVolume,
                        onOpenSchedule = { vm.selectTab(AppTab.JADWAL) },
                    )
                    AppTab.JADWAL -> JadwalScreen(
                        state = state,
                        effectiveNowMs = effectiveNowMs,
                        todayRecord = todayRecord,
                        onSelectEntertainment = vm::selectEntertainment,
                        onToggleEval = vm::toggleEvaluation,
                        onStartTimer = vm::startTimer,
                        onOpenQuickQuote = vm::openQuickQuoteModal,
                    )
                    AppTab.PETA_90 -> Peta90Screen(
                        state = state,
                        effectiveNowMs = effectiveNowMs,
                        realNowMs = realNowMs,
                        deepAiState = deepAiState,
                        onToggleControlGate = vm::toggleControlGate,
                        onActivatePenalty = vm::activateThreeDayPenalty,
                        onClearPenalty = vm::clearPenaltyEarly,
                        onRunDeepAnalysis = vm::runDeepPatternAnalysis,
                        onResetDeepAi = vm::resetDeepAiState,
                    )
                    AppTab.BUKU -> BukuScreen(
                        state = state,
                        onEnchiridionChange = vm::updateEnchiridionPoint,
                        onMeditationsChange = vm::updateMeditationsBook,
                        onVagabondUnitChange = vm::updateVagabondUnit,
                        onVagabondProgressChange = vm::updateVagabondProgress,
                        onVagabondTotalChange = vm::updateVagabondTotal,
                        onOpenAddQuote = vm::openQuickQuoteModal,
                        onDeleteQuote = vm::deleteQuote,
                    )
                    AppTab.ATURAN -> AturanScreen(
                        state = state,
                        fastAiState = fastAiState,
                        onLogSlip = vm::logSlip,
                        onRequestSlipGrounding = { text ->
                            vm.requestFastGrounding(triggerTag = "Slip", isSlip = true, contextText = text)
                        },
                    )
                }

                // Snackbar host above emergency anchor
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) { data ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianSurfaceHigh,
                        border = BorderStroke(1.dp, ObsidianBorderStrong),
                    ) {
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            // Pinned Emergency Anchor Button (reachable from every tab!)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ObsidianBackground,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("emergency_protocol_button")
                            .clickable(onClick = vm::openEmergencyModal),
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianSurfaceElevated,
                        border = BorderStroke(1.dp, InkPrimary.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = InkPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "TANGAN GATAL — PROTOKOL DARURAT",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = MonoFont,
                                    letterSpacing = 0.6.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = InkPrimary,
                            )
                        }
                    }
                }
            }

            // Sticky 5-Tab Bottom Navigation Bar with system navigation bar inset padding
            BottomNavBar(
                currentTab = currentTab,
                onSelect = vm::selectTab,
            )
        }
    }

    // Full-screen modals
    if (showEmergency) {
        EmergencyProtocolModal(
            fastAiState = fastAiState,
            onRequestGrounding = { trigger ->
                vm.requestFastGrounding(triggerTag = trigger, isSlip = false)
            },
            onComplete = vm::completeUrgeProtocol,
            onDismiss = vm::closeEmergencyModal,
        )
    }

    if (showSettings) {
        SettingsModal(
            currentPreviewMode = state.previewMode,
            onSelectPreviewMode = vm::setPreviewMode,
            onExportJson = { exportLauncher.launch("reset90_backup.json") },
            onImportJson = { importLauncher.launch(arrayOf("application/json", "*/*")) },
            onResetAll = vm::resetAllData,
            onDismiss = vm::closeSettingsModal,
        )
    }

    if (showQuickQuote) {
        QuoteEditorModal(
            quoteAiState = quoteAiState,
            onRequestAiReflection = vm::requestQuoteReflection,
            onSave = vm::saveQuote,
            onDismiss = vm::closeQuickQuoteModal,
        )
    }

    if (state.showShutdownOverlay) {
        ShutdownOverlay(onAcknowledge = vm::dismissShutdownOverlay)
    }
}

@Composable
private fun TopStatusHeader(
    activePhase: PhaseId,
    dayNumber: Int,
    effectiveNowMs: Long,
    isGrayscale: Boolean,
    isTempColorOpen: Boolean,
    isPreview: Boolean,
    onToggleColor: () -> Unit,
    onOpenSettings: () -> Unit,
    onExitPreview: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianSurface)
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = if (activePhase == PhaseId.PRE_START) {
                            "MENUJU START"
                        } else {
                            "HARI ${dayNumber.coerceIn(1, 90)} / 90"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = MonoFont,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = InkPrimary,
                    )
                    StatusBadge(
                        text = if (isGrayscale) "GRAYSCALE" else "WARNA",
                        borderColor = if (isGrayscale) ObsidianBorderStrong else InkPrimary.copy(alpha = 0.6f),
                        textColor = if (isGrayscale) InkSecondary else InkPrimary,
                    )
                }
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = activePhase.shortTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                    Text(
                        text = WibClock.formatWibClock(effectiveNowMs),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFont),
                        color = InkSecondary,
                    )
                }
            }

            // Quick eye-icon toggle "Buka Warna Sementara"
            IconButton(
                onClick = onToggleColor,
                modifier = Modifier.testTag("toggle_temp_color_btn"),
            ) {
                Icon(
                    imageVector = if (isTempColorOpen) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    contentDescription = if (isTempColorOpen) "Kembalikan Grayscale" else "Buka Warna Sementara",
                    tint = if (isTempColorOpen) InkPrimary else InkMuted,
                    modifier = Modifier.size(20.dp),
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("open_settings_btn"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Pengaturan",
                    tint = InkSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        AnimatedVisibility(
            visible = isPreview,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp, top = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ObsidianBackground)
                    .border(1.dp, StoicAmber.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .clickable(onClick = onExitPreview)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Mode Uji aktif — data asli aman",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                )
                Text(
                    text = "Kembali Real",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = InkPrimary,
                )
            }
        }
    }
}

@Composable
private fun BottomNavBar(
    currentTab: AppTab,
    onSelect: (AppTab) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ObsidianSurface,
        border = BorderStroke(0.5.dp, ObsidianBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val icon: ImageVector = when (tab) {
                    AppTab.HARI_INI -> if (selected) Icons.Rounded.CalendarToday else Icons.Outlined.CalendarToday
                    AppTab.JADWAL -> if (selected) Icons.Rounded.Schedule else Icons.Outlined.Schedule
                    AppTab.PETA_90 -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
                    AppTab.BUKU -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
                    AppTab.ATURAN -> if (selected) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("nav_tab_${tab.name.lowercase()}")
                        .clickable { onSelect(tab) },
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) ObsidianSurfaceHigh else Color.Transparent)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (selected) InkPrimary else InkMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = if (selected) InkPrimary else InkMuted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
