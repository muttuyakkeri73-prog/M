package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgreementEntity
import com.example.data.AppDatabase
import com.example.data.BackupSnapshotEntity
import com.example.data.BusinessProfileEntity
import com.example.data.CoconutRepository
import com.example.data.CuttingEntity
import com.example.data.DeletedRecordEntity
import com.example.data.FarmerAdvanceEntity
import com.example.data.Formatters
import com.example.data.LabourAdvanceEntity
import com.example.util.BillGenerator
import com.example.util.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppPage(val isBottomTab: Boolean = false) {
    HOME(isBottomTab = true),
    AGREEMENTS(isBottomTab = true),
    ADVANCE(isBottomTab = true),
    BILLS(isBottomTab = true),
    MORE(isBottomTab = true),
    LABOUR,
    FARMER_ADVANCE,
    FARMER_SEARCH,
    STOCK,
    REPORTS,
    RECENT_AGREEMENTS,
    PAYMENT_HISTORY,
    BUSINESS_PROFILE,
    SEPARATE_LISTS,
    DOCUMENT_GALLERY,
    DATA_EXPORT,
    BACKUP,
    DELETED,
    SETTINGS,
    LANGUAGE,
    APP_LOCK,
    HELP,
    UPDATE_INFO,
}

data class ExpiringAgreement(
    val agreement: AgreementEntity,
    val daysLeft: Int,
)

data class ActivityEntry(
    val key: String,
    val kind: ActivityKind,
    val title: String,
    val detail: String,
    val date: String,
    val sortTime: Long,
)

enum class ActivityKind { AGREEMENT, ADVANCE, CUTTING, LABOUR }

data class MainUiState(
    val agreements: List<AgreementEntity> = emptyList(),
    val farmerAdvances: List<FarmerAdvanceEntity> = emptyList(),
    val labourAdvances: List<LabourAdvanceEntity> = emptyList(),
    val cuttingEntries: List<CuttingEntity> = emptyList(),
    val deletedRecords: List<DeletedRecordEntity> = emptyList(),
    val backups: List<BackupSnapshotEntity> = emptyList(),
    val profile: BusinessProfileEntity = BusinessProfileEntity(),
    val isLoaded: Boolean = false,
) {
    val totalAgreements: Int get() = agreements.size
    val uniqueFarmers: Int
        get() = (agreements.map { it.name.trim().lowercase() } +
            farmerAdvances.map { it.name.trim().lowercase() })
            .filter { it.isNotBlank() }
            .toSet().size
    val totalCoconuts: Int get() = cuttingEntries.sumOf { it.count }
    val agreementTotalAmount: Double get() = agreements.sumOf { it.total }
    val agreementAdvanceAmount: Double get() = agreements.sumOf { it.advance }
    val agreementBalanceAmount: Double get() = agreements.sumOf { it.balance }
    val farmerAdvanceTotal: Double get() = farmerAdvances.sumOf { it.amount }
    val labourAdvanceTotal: Double get() = labourAdvances.sumOf { it.amount }
    val combinedAdvanceTotal: Double get() = agreementAdvanceAmount + farmerAdvanceTotal

    val expiringSoon: List<ExpiringAgreement>
        get() = agreements.mapNotNull { a ->
            val days = Formatters.daysUntil(a.expiry) ?: return@mapNotNull null
            if (days in 0..15) ExpiringAgreement(a, days) else null
        }.sortedBy { it.daysLeft }

    val recentActivity: List<ActivityEntry>
        get() = buildList {
            agreements.forEach {
                add(
                    ActivityEntry(
                        key = "agr_${it.id}",
                        kind = ActivityKind.AGREEMENT,
                        title = "Agreement Added",
                        detail = "${it.name} · ${Formatters.money(it.total)}",
                        date = Formatters.formatDate(it.date),
                        sortTime = it.createdAt,
                    )
                )
            }
            farmerAdvances.forEach {
                add(
                    ActivityEntry(
                        key = "adv_${it.id}",
                        kind = ActivityKind.ADVANCE,
                        title = "Farmer Advance",
                        detail = "${it.name} · ${Formatters.money(it.amount)}",
                        date = Formatters.formatDate(it.date),
                        sortTime = it.createdAt,
                    )
                )
            }
            cuttingEntries.forEach {
                add(
                    ActivityEntry(
                        key = "cut_${it.id}",
                        kind = ActivityKind.CUTTING,
                        title = "Coconut Cutting",
                        detail = "${it.farmer} · ${Formatters.count(it.count)} coconuts",
                        date = Formatters.formatDate(it.date),
                        sortTime = it.createdAt,
                    )
                )
            }
            labourAdvances.forEach {
                add(
                    ActivityEntry(
                        key = "lab_${it.id}",
                        kind = ActivityKind.LABOUR,
                        title = "Labour Advance",
                        detail = "${it.name} · ${Formatters.money(it.amount)}",
                        date = Formatters.formatDate(it.date),
                        sortTime = it.createdAt,
                    )
                )
            }
        }.sortedByDescending { it.sortTime }.take(5)
}

class CoconutViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CoconutRepository(AppDatabase.getInstance(application))

    val uiState: StateFlow<MainUiState> = combine(
        repository.agreements,
        repository.farmerAdvances,
        repository.labourAdvances,
        repository.cuttingEntries,
        repository.deletedRecords,
        repository.backups,
        repository.profile,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        MainUiState(
            agreements = values[0] as List<AgreementEntity>,
            farmerAdvances = values[1] as List<FarmerAdvanceEntity>,
            labourAdvances = values[2] as List<LabourAdvanceEntity>,
            cuttingEntries = values[3] as List<CuttingEntity>,
            deletedRecords = values[4] as List<DeletedRecordEntity>,
            backups = values[5] as List<BackupSnapshotEntity>,
            profile = values[6] as BusinessProfileEntity,
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(),
    )

    private val _currentPage = MutableStateFlow(AppPage.HOME)
    val currentPage: StateFlow<AppPage> = _currentPage.asStateFlow()

    private val _selectedFarmerProfile = MutableStateFlow<String?>(null)
    val selectedFarmerProfile: StateFlow<String?> = _selectedFarmerProfile.asStateFlow()

    private val _editingAgreement = MutableStateFlow<AgreementEntity?>(null)
    val editingAgreement: StateFlow<AgreementEntity?> = _editingAgreement.asStateFlow()

    private val _notificationsOpen = MutableStateFlow(false)
    val notificationsOpen: StateFlow<Boolean> = _notificationsOpen.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private fun emitMessage(msg: String) {
        viewModelScope.launch { _messages.emit(msg) }
    }

    fun navigateTo(page: AppPage) {
        _notificationsOpen.value = false
        if (page != AppPage.ADVANCE) {
            _selectedFarmerProfile.value = null
        }
        _currentPage.value = page
    }

    fun navigateBack() {
        when {
            _notificationsOpen.value -> _notificationsOpen.value = false
            _currentPage.value == AppPage.ADVANCE && _selectedFarmerProfile.value != null ->
                _selectedFarmerProfile.value = null
            _currentPage.value == AppPage.AGREEMENTS && _editingAgreement.value != null ->
                _editingAgreement.value = null
            _currentPage.value != AppPage.HOME -> _currentPage.value = AppPage.HOME
        }
    }

    fun toggleNotifications() {
        _notificationsOpen.value = !_notificationsOpen.value
    }

    fun closeNotifications() {
        _notificationsOpen.value = false
    }

    fun openFarmerProfile(farmerName: String) {
        _selectedFarmerProfile.value = farmerName
    }

    fun closeFarmerProfile() {
        _selectedFarmerProfile.value = null
    }

    fun startEditAgreement(agreement: AgreementEntity) {
        _editingAgreement.value = agreement
        _currentPage.value = AppPage.AGREEMENTS
    }

    fun clearEditAgreement() {
        _editingAgreement.value = null
    }

    fun saveAgreement(agreement: AgreementEntity) {
        val isUpdate = agreement.id != 0L
        viewModelScope.launch {
            repository.saveAgreement(agreement)
            _editingAgreement.value = null
            emitMessage(if (isUpdate) "Agreement updated." else "Agreement saved.")
        }
    }

    fun saveFarmerAdvance(name: String, amount: Double, date: String, remarks: String) {
        viewModelScope.launch {
            repository.saveFarmerAdvance(
                FarmerAdvanceEntity(
                    name = name.trim(),
                    amount = amount,
                    date = date,
                    remarks = remarks.trim(),
                )
            )
            emitMessage("Farmer advance saved.")
        }
    }

    fun saveLabourAdvance(name: String, amount: Double, date: String, remarks: String) {
        viewModelScope.launch {
            repository.saveLabourAdvance(
                LabourAdvanceEntity(
                    name = name.trim(),
                    amount = amount,
                    date = date,
                    remarks = remarks.trim(),
                )
            )
            emitMessage("Labour advance saved.")
        }
    }

    fun saveCuttingEntry(farmer: String, count: Int, date: String) {
        viewModelScope.launch {
            repository.saveCutting(
                CuttingEntity(
                    farmer = farmer.trim(),
                    count = count,
                    date = date,
                )
            )
            emitMessage("Cutting entry saved.")
        }
    }

    fun softDeleteAgreement(item: AgreementEntity) {
        viewModelScope.launch {
            repository.softDeleteAgreement(item)
            if (_editingAgreement.value?.id == item.id) _editingAgreement.value = null
            emitMessage("Moved to Deleted Records.")
        }
    }

    fun softDeleteFarmerAdvance(item: FarmerAdvanceEntity) {
        viewModelScope.launch {
            repository.softDeleteFarmerAdvance(item)
            emitMessage("Moved to Deleted Records.")
        }
    }

    fun softDeleteLabourAdvance(item: LabourAdvanceEntity) {
        viewModelScope.launch {
            repository.softDeleteLabourAdvance(item)
            emitMessage("Moved to Deleted Records.")
        }
    }

    fun softDeleteCutting(item: CuttingEntity) {
        viewModelScope.launch {
            repository.softDeleteCutting(item)
            emitMessage("Moved to Deleted Records.")
        }
    }

    fun restoreDeleted(record: DeletedRecordEntity) {
        viewModelScope.launch {
            repository.restoreDeleted(record)
            emitMessage("Record restored.")
        }
    }

    fun purgeDeleted(id: Long) {
        viewModelScope.launch {
            repository.purgeDeleted(id)
            emitMessage("Record permanently deleted.")
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _selectedFarmerProfile.value = null
            _editingAgreement.value = null
            emitMessage("All app data deleted.")
        }
    }

    fun saveBusinessProfile(
        businessName: String,
        ownerName: String,
        mobile: String,
        address: String,
    ) {
        viewModelScope.launch {
            repository.saveProfile(businessName, ownerName, mobile, address)
            emitMessage("Business profile saved and synced to bills.")
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            repository.setLanguage(lang)
            emitMessage(if (lang == "kn") "ಕನ್ನಡ ಆಯ್ಕೆ ಮಾಡಲಾಗಿದೆ." else "English selected.")
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAppLockEnabled(enabled)
            emitMessage(if (enabled) "App Lock enabled." else "App Lock disabled.")
        }
    }

    fun shareAgreementWhatsApp(context: Context, agreement: AgreementEntity) {
        viewModelScope.launch {
            runCatching {
                BillGenerator.shareAgreementText(context, agreement, uiState.value.profile)
            }.onFailure {
                emitMessage("Could not open share sheet.")
            }
        }
    }

    fun shareBillPhoto(context: Context, agreement: AgreementEntity) {
        viewModelScope.launch {
            runCatching {
                BillGenerator.shareBillPhoto(context, agreement, uiState.value.profile)
            }.onFailure {
                emitMessage("Could not generate bill photo.")
            }
        }
    }

    fun shareAgreementPdf(context: Context, agreement: AgreementEntity) {
        viewModelScope.launch {
            runCatching {
                BillGenerator.shareAgreementPdf(context, agreement, uiState.value.profile)
            }.onFailure {
                emitMessage("Could not generate bill PDF.")
            }
        }
    }

    fun shareSummaryPdf(context: Context) {
        viewModelScope.launch {
            val s = uiState.value
            runCatching {
                BillGenerator.shareSummaryReportPdf(
                    context = context,
                    agreements = s.agreements,
                    totalFarmerAdv = s.farmerAdvanceTotal,
                    totalLabourAdv = s.labourAdvanceTotal,
                    totalCoconuts = s.totalCoconuts,
                    p = s.profile,
                )
            }.onFailure {
                emitMessage("Could not generate summary PDF.")
            }
        }
    }

    fun writeBackupJsonToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val json = repository.buildBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open file")
                }
            }.onSuccess {
                emitMessage("JSON backup saved.")
            }.onFailure {
                emitMessage("Backup export failed.")
            }
        }
    }

    fun writeCsvToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val csv = repository.buildCsvContent()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open file")
                }
            }.onSuccess {
                emitMessage("Excel CSV exported.")
            }.onFailure {
                emitMessage("CSV export failed.")
            }
        }
    }

    fun restoreBackupFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: error("Cannot read file")
                }
                repository.restoreFromBackupJson(raw).getOrThrow()
            }.onSuccess { count ->
                emitMessage("Backup restored ($count records).")
            }.onFailure {
                emitMessage("Invalid backup file.")
            }
        }
    }

    fun triggerExpiryNotification(context: Context) {
        val list = uiState.value.expiringSoon.map { it.agreement }
        NotificationHelper.showExpiryReminderIfNeeded(context, list)
    }
}
