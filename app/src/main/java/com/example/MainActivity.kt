package com.example

import android.Manifest
import android.app.KeyguardManager
import android.content.Context
import android.graphics.Bitmap
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AgreementEntity
import com.example.data.CuttingEntity
import com.example.data.DeletedRecordEntity
import com.example.data.EnglishStrings
import com.example.data.FarmerAdvanceEntity
import com.example.data.KannadaStrings
import com.example.data.LabourAdvanceEntity
import com.example.data.LocalAppStrings
import com.example.ui.AppPage
import com.example.ui.CoconutViewModel
import com.example.ui.components.BillPreviewDialog
import com.example.ui.components.BrandedTopHeader
import com.example.ui.components.CoconutBottomNav
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.NotificationsDialog
import com.example.ui.components.PrimaryButton
import com.example.ui.screens.AccountSummaryScreen
import com.example.ui.screens.AdvanceScreen
import com.example.ui.screens.AgreementsScreen
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.BillsScreen
import com.example.ui.screens.BusinessProfileScreen
import com.example.ui.screens.CoconutStockScreen
import com.example.ui.screens.DataExportScreen
import com.example.ui.screens.DeletedRecordsScreen
import com.example.ui.screens.FarmerAdvanceScreen
import com.example.ui.screens.FarmerSearchScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LabourAdvanceScreen
import com.example.ui.screens.LanguageSettingsScreen
import com.example.ui.screens.MoreToolsScreen
import com.example.ui.screens.PaymentHistoryScreen
import com.example.ui.screens.RecentAgreementsScreen
import com.example.ui.screens.SeparateListsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UpdateInfoScreen
import com.example.ui.theme.CoconutTradersTheme
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkOnDarkSub
import com.example.ui.theme.SurfacePage
import com.example.util.BillGenerator
import com.example.util.NotificationHelper

private sealed interface PendingConfirm {
    data class TrashAgreement(val item: AgreementEntity) : PendingConfirm
    data class TrashFarmerAdvance(val item: FarmerAdvanceEntity) : PendingConfirm
    data class TrashLabourAdvance(val item: LabourAdvanceEntity) : PendingConfirm
    data class TrashCutting(val item: CuttingEntity) : PendingConfirm
    data class PurgeDeleted(val item: DeletedRecordEntity) : PendingConfirm
    data object ClearAll : PendingConfirm
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoconutTradersApp()
        }
    }
}

@Composable
private fun CoconutTradersApp(
    viewModel: CoconutViewModel = viewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()
    val selectedFarmer by viewModel.selectedFarmerProfile.collectAsStateWithLifecycle()
    val editingAgreement by viewModel.editingAgreement.collectAsStateWithLifecycle()
    val notificationsOpen by viewModel.notificationsOpen.collectAsStateWithLifecycle()

    val isKannada = state.profile.language == "kn"
    val strings = if (isKannada) KannadaStrings else EnglishStrings

    val snackbarHostState = remember { SnackbarHostState() }
    var pendingConfirm by remember { mutableStateOf<PendingConfirm?>(null) }
    var previewPair by remember { mutableStateOf<Pair<AgreementEntity, Bitmap>?>(null) }
    var hasNotifPerm by remember { mutableStateOf(NotificationHelper.hasPermission(context)) }
    var isUnlocked by remember { mutableStateOf(false) }

    val keyguardManager = remember {
        context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    }
    val isDeviceSecure = remember { keyguardManager.isDeviceSecure }

    // Trigger system biometric / device credential unlock when required
    val deviceAuthLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            isUnlocked = true
        }
    }

    fun launchUnlockPrompt() {
        if (!isDeviceSecure) {
            isUnlocked = true
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val builder = BiometricPrompt.Builder(context)
                .setTitle("Coconut Traders")
                .setSubtitle("Unlock to access your business records")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                    android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            } else {
                @Suppress("DEPRECATION")
                builder.setDeviceCredentialAllowed(true)
            }
            val prompt = builder.build()
            prompt.authenticate(
                CancellationSignal(),
                ContextCompat.getMainExecutor(context),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        isUnlocked = true
                    }
                },
            )
        } else {
            @Suppress("DEPRECATION")
            val intent = keyguardManager.createConfirmDeviceCredentialIntent(
                "Coconut Traders",
                "Unlock to access your business records",
            )
            if (intent != null) deviceAuthLauncher.launch(intent) else isUnlocked = true
        }
    }

    // SAF launchers (zero storage permission!)
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.writeBackupJsonToUri(context, uri)
    }
    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) viewModel.writeCsvToUri(context, uri)
    }
    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.restoreBackupFromUri(context, uri)
    }
    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        if (granted) {
            viewModel.triggerExpiryNotification(context)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Automatically fire expiry reminder notification once data is loaded if permitted
    LaunchedEffect(state.isLoaded, state.expiringSoon.size, hasNotifPerm) {
        if (state.isLoaded && hasNotifPerm && state.expiringSoon.isNotEmpty()) {
            viewModel.triggerExpiryNotification(context)
        }
    }

    // Recycle preview bitmap cleanly on dismiss
    DisposableEffect(previewPair) {
        val current = previewPair
        onDispose {
            current?.second?.takeIf { !it.isRecycled }?.recycle()
        }
    }

    val openPreview: (AgreementEntity) -> Unit = { agreement ->
        val bmp = BillGenerator.renderAgreementBitmap(agreement, state.profile)
        previewPair = agreement to bmp
    }

    val needsLockGate = state.isLoaded && state.profile.appLockEnabled && isDeviceSecure && !isUnlocked

    LaunchedEffect(needsLockGate) {
        if (needsLockGate) {
            launchUnlockPrompt()
        }
    }

    BackHandler(enabled = currentPage != AppPage.HOME || selectedFarmer != null || editingAgreement != null || notificationsOpen) {
        viewModel.navigateBack()
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        CoconutTradersTheme(isKannada = isKannada) {
            if (needsLockGate) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(EmeraldDeep, EmeraldDark, EmeraldPrimary))),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(32.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White.copy(alpha = 0.14f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fingerprint,
                                contentDescription = "Locked",
                                tint = Color.White,
                                modifier = Modifier.padding(20.dp).size(48.dp),
                            )
                        }
                        Text(
                            text = state.profile.businessName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Text(
                            text = strings.appLockDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkOnDarkSub,
                        )
                        Spacer(Modifier.height(6.dp))
                        PrimaryButton(
                            text = strings.unlockNow,
                            icon = Icons.Filled.Fingerprint,
                            onClick = ::launchUnlockPrompt,
                        )
                    }
                }
                return@CoconutTradersTheme
            }

            Scaffold(
                containerColor = SurfacePage,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    CoconutBottomNav(
                        currentPage = currentPage,
                        onSelect = viewModel::navigateTo,
                    )
                },
            ) { innerPadding ->
                val scrollState = rememberScrollState()
                LaunchedEffect(currentPage, selectedFarmer) {
                    scrollState.scrollTo(0)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                        .verticalScroll(scrollState),
                ) {
                    BrandedTopHeader(
                        profile = state.profile,
                        expiringCount = state.expiringSoon.size,
                        onProfileClick = { viewModel.navigateTo(AppPage.BUSINESS_PROFILE) },
                        onSettingsClick = { viewModel.navigateTo(AppPage.SETTINGS) },
                        onBellClick = { viewModel.toggleNotifications() },
                        onBrandClick = { viewModel.navigateTo(AppPage.HOME) },
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp),
                        ) {
                            Crossfade(targetState = currentPage, label = "page_transition") { page ->
                                when (page) {
                                    AppPage.HOME -> HomeScreen(
                                        state = state,
                                        onNavigate = viewModel::navigateTo,
                                    )
                                    AppPage.AGREEMENTS -> AgreementsScreen(
                                        agreements = state.agreements,
                                        editing = editingAgreement,
                                        onSave = viewModel::saveAgreement,
                                        onCancelEdit = viewModel::clearEditAgreement,
                                        onStartEdit = viewModel::startEditAgreement,
                                        onDelete = { pendingConfirm = PendingConfirm.TrashAgreement(it) },
                                        onWhatsApp = { viewModel.shareAgreementWhatsApp(context, it) },
                                        onPhoto = { viewModel.shareBillPhoto(context, it) },
                                        onPdf = { viewModel.shareAgreementPdf(context, it) },
                                        onPreview = openPreview,
                                    )
                                    AppPage.ADVANCE -> AdvanceScreen(
                                        advances = state.farmerAdvances,
                                        cuttingEntries = state.cuttingEntries,
                                        selectedFarmer = selectedFarmer,
                                        onSaveAdvance = viewModel::saveFarmerAdvance,
                                        onOpenProfile = viewModel::openFarmerProfile,
                                        onCloseProfile = viewModel::closeFarmerProfile,
                                        onSaveCutting = viewModel::saveCuttingEntry,
                                        onDeleteAdvance = { pendingConfirm = PendingConfirm.TrashFarmerAdvance(it) },
                                        onDeleteCutting = { pendingConfirm = PendingConfirm.TrashCutting(it) },
                                    )
                                    AppPage.BILLS -> BillsScreen(
                                        agreements = state.agreements,
                                        isGalleryMode = false,
                                        onPreview = openPreview,
                                        onPhoto = { viewModel.shareBillPhoto(context, it) },
                                        onPdf = { viewModel.shareAgreementPdf(context, it) },
                                        onWhatsApp = { viewModel.shareAgreementWhatsApp(context, it) },
                                    )
                                    AppPage.MORE -> MoreToolsScreen(
                                        onNavigate = viewModel::navigateTo,
                                    )
                                    AppPage.LABOUR -> LabourAdvanceScreen(
                                        records = state.labourAdvances,
                                        onSave = viewModel::saveLabourAdvance,
                                        onDelete = { pendingConfirm = PendingConfirm.TrashLabourAdvance(it) },
                                    )
                                    AppPage.FARMER_ADVANCE -> FarmerAdvanceScreen(
                                        records = state.farmerAdvances,
                                        onSave = viewModel::saveFarmerAdvance,
                                        onDelete = { pendingConfirm = PendingConfirm.TrashFarmerAdvance(it) },
                                    )
                                    AppPage.FARMER_SEARCH -> FarmerSearchScreen(state = state)
                                    AppPage.STOCK -> CoconutStockScreen(
                                        cuttingEntries = state.cuttingEntries,
                                        onAddCuttingClick = { viewModel.navigateTo(AppPage.ADVANCE) },
                                        onDeleteCutting = { pendingConfirm = PendingConfirm.TrashCutting(it) },
                                    )
                                    AppPage.REPORTS -> AccountSummaryScreen(
                                        state = state,
                                        onExportJson = { exportJsonLauncher.launch("coconut-traders-backup.json") },
                                        onRestoreJson = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                        onExportPdf = { viewModel.shareSummaryPdf(context) },
                                    )
                                    AppPage.RECENT_AGREEMENTS -> RecentAgreementsScreen(
                                        agreements = state.agreements,
                                        onWhatsApp = { viewModel.shareAgreementWhatsApp(context, it) },
                                        onPhoto = { viewModel.shareBillPhoto(context, it) },
                                        onPdf = { viewModel.shareAgreementPdf(context, it) },
                                        onPreview = openPreview,
                                        onEdit = viewModel::startEditAgreement,
                                        onDelete = { pendingConfirm = PendingConfirm.TrashAgreement(it) },
                                    )
                                    AppPage.PAYMENT_HISTORY -> PaymentHistoryScreen(state = state)
                                    AppPage.BUSINESS_PROFILE -> BusinessProfileScreen(
                                        profile = state.profile,
                                        onSave = viewModel::saveBusinessProfile,
                                    )
                                    AppPage.SEPARATE_LISTS -> SeparateListsScreen(
                                        state = state,
                                        onWhatsApp = { viewModel.shareAgreementWhatsApp(context, it) },
                                        onPhoto = { viewModel.shareBillPhoto(context, it) },
                                        onPdf = { viewModel.shareAgreementPdf(context, it) },
                                        onPreview = openPreview,
                                        onEditAgreement = viewModel::startEditAgreement,
                                        onDeleteAgreement = { pendingConfirm = PendingConfirm.TrashAgreement(it) },
                                        onDeleteFarmerAdv = { pendingConfirm = PendingConfirm.TrashFarmerAdvance(it) },
                                        onDeleteLabourAdv = { pendingConfirm = PendingConfirm.TrashLabourAdvance(it) },
                                    )
                                    AppPage.DOCUMENT_GALLERY -> BillsScreen(
                                        agreements = state.agreements,
                                        isGalleryMode = true,
                                        onPreview = openPreview,
                                        onPhoto = { viewModel.shareBillPhoto(context, it) },
                                        onPdf = { viewModel.shareAgreementPdf(context, it) },
                                        onWhatsApp = { viewModel.shareAgreementWhatsApp(context, it) },
                                    )
                                    AppPage.DATA_EXPORT -> DataExportScreen(
                                        onExportCsv = { exportCsvLauncher.launch("coconut-traders-export.csv") },
                                        onExportJson = { exportJsonLauncher.launch("coconut-traders-backup.json") },
                                        onExportPdf = { viewModel.shareSummaryPdf(context) },
                                        onRestoreJson = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                    )
                                    AppPage.BACKUP -> BackupScreen(
                                        backups = state.backups,
                                        onExportJson = { exportJsonLauncher.launch("coconut-traders-backup.json") },
                                        onRestoreJson = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                    )
                                    AppPage.DELETED -> DeletedRecordsScreen(
                                        deletedRecords = state.deletedRecords,
                                        onRestore = viewModel::restoreDeleted,
                                        onPurge = { pendingConfirm = PendingConfirm.PurgeDeleted(it) },
                                    )
                                    AppPage.SETTINGS -> SettingsScreen(
                                        onExportJson = { exportJsonLauncher.launch("coconut-traders-backup.json") },
                                        onRestoreJson = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                        onClearAll = { pendingConfirm = PendingConfirm.ClearAll },
                                        onOpenLanguage = { viewModel.navigateTo(AppPage.LANGUAGE) },
                                        onOpenAppLock = { viewModel.navigateTo(AppPage.APP_LOCK) },
                                    )
                                    AppPage.LANGUAGE -> LanguageSettingsScreen(
                                        currentLang = state.profile.language,
                                        onSelectLanguage = viewModel::setLanguage,
                                    )
                                    AppPage.APP_LOCK -> AppLockScreen(
                                        isEnabled = state.profile.appLockEnabled,
                                        isDeviceSecure = isDeviceSecure,
                                        onToggle = { enable ->
                                            if (enable) isUnlocked = true
                                            viewModel.setAppLockEnabled(enable)
                                        },
                                    )
                                    AppPage.HELP -> HelpSupportScreen()
                                    AppPage.UPDATE_INFO -> UpdateInfoScreen(
                                        businessName = state.profile.businessName,
                                    )
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }

            if (notificationsOpen) {
                NotificationsDialog(
                    expiringSoon = state.expiringSoon,
                    hasNotificationPerm = hasNotifPerm,
                    onEnableNotifications = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            if (!hasNotifPerm) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.triggerExpiryNotification(context)
                            }
                        } else {
                            hasNotifPerm = true
                            viewModel.triggerExpiryNotification(context)
                        }
                    },
                    onViewAgreement = { viewModel.navigateTo(AppPage.AGREEMENTS) },
                    onDismiss = viewModel::closeNotifications,
                )
            }

            previewPair?.let { (agreement, bitmap) ->
                BillPreviewDialog(
                    agreement = agreement,
                    bitmap = bitmap,
                    onSharePhoto = { viewModel.shareBillPhoto(context, agreement) },
                    onSharePdf = { viewModel.shareAgreementPdf(context, agreement) },
                    onShareWhatsApp = { viewModel.shareAgreementWhatsApp(context, agreement) },
                    onDismiss = { previewPair = null },
                )
            }

            when (val confirm = pendingConfirm) {
                is PendingConfirm.TrashAgreement -> ConfirmActionDialog(
                    title = strings.confirmMoveTrashTitle,
                    message = strings.confirmMoveTrashMsg,
                    confirmText = strings.delete,
                    cancelText = strings.cancel,
                    onConfirm = {
                        viewModel.softDeleteAgreement(confirm.item)
                        pendingConfirm = null
                    },
                    onDismiss = { pendingConfirm = null },
                )
                is PendingConfirm.TrashFarmerAdvance -> ConfirmActionDialog(
                    title = strings.confirmMoveTrashTitle,
                    message = strings.confirmMoveTrashMsg,
                    confirmText = strings.delete,
                    cancelText = strings.cancel,
                    onConfirm = {
                        viewModel.softDeleteFarmerAdvance(confirm.item)
                        pendingConfirm = null
                    },
                    onDismiss = { pendingConfirm = null },
                )
                is PendingConfirm.TrashLabourAdvance -> ConfirmActionDialog(
                    title = strings.confirmMoveTrashTitle,
                    message = strings.confirmMoveTrashMsg,
                    confirmText = strings.delete,
                    cancelText = strings.cancel,
                    onConfirm = {
                        viewModel.softDeleteLabourAdvance(confirm.item)
                        pendingConfirm = null
                    },
                    onDismiss = { pendingConfirm = null },
                )
                is PendingConfirm.TrashCutting -> ConfirmActionDialog(
                    title = strings.confirmMoveTrashTitle,
                    message = strings.confirmMoveTrashMsg,
                    confirmText = strings.delete,
                    cancelText = strings.cancel,
                    onConfirm = {
                        viewModel.softDeleteCutting(confirm.item)
                        pendingConfirm = null
                    },
                    onDismiss = { pendingConfirm = null },
                )
                is PendingConfirm.PurgeDeleted -> ConfirmActionDialog(
                    title = strings.confirmPurgeTitle,
                    message = strings.confirmPurgeMsg,
                    confirmText = strings.delete,
                    cancelText = strings.cancel,
                    onConfirm = {
                        viewModel.purgeDeleted(confirm.item.id)
                        pendingConfirm = null
                    },
                    onDismiss = { pendingConfirm = null },
                )
                PendingConfirm.ClearAll -> ConfirmActionDialog(
                    title = strings.confirmClearAllTitle,
                    message = strings.confirmClearAllMsg,
                    confirmText = strings.deleteAllData,
                    cancelText = strings.cancel,
                    onConfirm = {
                        viewModel.clearAllData()
                        pendingConfirm = null
                    },
                    onDismiss = { pendingConfirm = null },
                )
                null -> Unit
            }
        }
    }
}
