package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppConstants
import com.example.data.local.AppDatabase
import com.example.data.model.Donor
import com.example.data.model.Notice
import com.example.data.model.SyncMeta
import com.example.data.repository.DonorRepository
import com.example.data.repository.SyncResult
import com.example.ui.util.PlatformActions
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DonorUiState(
    val allDonors: List<Donor> = emptyList(),
    val filteredDonors: List<Donor> = emptyList(),
    val bloodGroupCounts: Map<String, Int> = AppConstants.BLOOD_GROUPS.associateWith { 0 },
    val totalCount: Int = 0,
    val selectedBloodGroup: String? = null,
    val searchQuery: String = "",
    val notice: Notice? = null,
    val isSyncing: Boolean = false,
    val isInitialLoading: Boolean = true,
    val isOfflineCached: Boolean = false,
    val syncErrorMessage: String? = null,
    val lastSyncedAtMillis: Long? = null,
)

private data class FilterState(
    val selectedBloodGroup: String? = null,
    val searchQuery: String = "",
)

private data class SyncStatusState(
    val isSyncing: Boolean = false,
    val hasCompletedInitialSyncAttempt: Boolean = false,
    val isOfflineCached: Boolean = false,
    val errorMessage: String? = null,
)

class DonorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DonorRepository = DonorRepository(
        dao = AppDatabase.getInstance(application).donorDao()
    )

    private val filterState = MutableStateFlow(FilterState())
    private val syncStatus = MutableStateFlow(SyncStatusState())

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    val uiState: StateFlow<DonorUiState> = combine(
        repository.donorsFlow,
        repository.noticeFlow,
        repository.syncMetaFlow,
        filterState,
        syncStatus,
    ) { donors, notice, syncMeta, filter, status ->
        buildUiState(donors, notice, syncMeta, filter, status)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DonorUiState(),
    )

    init {
        refreshData(isManual = false)
    }

    fun onSearchQueryChange(query: String) {
        filterState.value = filterState.value.copy(searchQuery = query)
    }

    fun onSelectBloodGroup(group: String?) {
        val normalized = group?.trim()?.uppercase()
        val next = if (normalized != null && filterState.value.selectedBloodGroup == normalized) {
            null
        } else {
            normalized
        }
        filterState.value = filterState.value.copy(selectedBloodGroup = next)
    }

    fun clearFilters() {
        filterState.value = FilterState()
    }

    fun refreshData(isManual: Boolean = true) {
        if (syncStatus.value.isSyncing) return
        viewModelScope.launch {
            syncStatus.value = syncStatus.value.copy(isSyncing = true)
            when (val result = repository.syncFromGitHub()) {
                is SyncResult.Success -> {
                    syncStatus.value = SyncStatusState(
                        isSyncing = false,
                        hasCompletedInitialSyncAttempt = true,
                        isOfflineCached = false,
                        errorMessage = null,
                    )
                    if (isManual) {
                        _toastEvent.tryEmit("তথ্য সফলভাবে আপডেট হয়েছে (${result.donorCount} জন)")
                    }
                }

                is SyncResult.PartialSuccess -> {
                    syncStatus.value = SyncStatusState(
                        isSyncing = false,
                        hasCompletedInitialSyncAttempt = true,
                        isOfflineCached = true,
                        errorMessage = "আংশিক তথ্য সিঙ্ক হয়েছে — সংরক্ষিত ডেটা দেখানো হচ্ছে",
                    )
                    if (isManual) {
                        _toastEvent.tryEmit("আংশিক তথ্য আপডেট হয়েছে")
                    }
                }

                is SyncResult.OfflineFallback -> {
                    syncStatus.value = SyncStatusState(
                        isSyncing = false,
                        hasCompletedInitialSyncAttempt = true,
                        isOfflineCached = true,
                        errorMessage = if (result.hasCache) {
                            "Offline cached data"
                        } else {
                            "ইন্টারনেট সংযোগ পাওয়া যায়নি"
                        },
                    )
                    if (isManual) {
                        val msg = if (result.hasCache) {
                            "অফলাইন — পূর্বে সংরক্ষিত ডেটা দেখানো হচ্ছে"
                        } else {
                            "ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন"
                        }
                        _toastEvent.tryEmit(msg)
                    }
                }
            }
        }
    }

    private fun buildUiState(
        donors: List<Donor>,
        notice: Notice?,
        syncMeta: SyncMeta?,
        filter: FilterState,
        status: SyncStatusState,
    ): DonorUiState {
        val counts = LinkedHashMap<String, Int>()
        AppConstants.BLOOD_GROUPS.forEach { counts[it] = 0 }
        donors.forEach { donor ->
            val bg = donor.bloodGroup.trim().uppercase()
            if (bg in counts) {
                counts[bg] = (counts[bg] ?: 0) + 1
            } else if (bg.isNotEmpty()) {
                counts[bg] = (counts[bg] ?: 0) + 1
            }
        }

        val normalizedQuery = PlatformActions.normalizeBengaliDigits(filter.searchQuery.trim().lowercase())

        val filtered = donors.filter { donor ->
            val matchesGroup = filter.selectedBloodGroup == null ||
                donor.bloodGroup.equals(filter.selectedBloodGroup, ignoreCase = true)

            val matchesQuery = if (normalizedQuery.isEmpty()) {
                true
            } else {
                val donorName = donor.name.lowercase()
                val donorGroup = donor.bloodGroup.lowercase()
                val donorPhone = PlatformActions.normalizeBengaliDigits(donor.phone.lowercase())
                val donorAddress = donor.address.lowercase()
                donorName.contains(normalizedQuery) ||
                    donorGroup.contains(normalizedQuery) ||
                    donorPhone.contains(normalizedQuery) ||
                    donorAddress.contains(normalizedQuery)
            }
            matchesGroup && matchesQuery
        }

        val isInitialLoading = donors.isEmpty() && !status.hasCompletedInitialSyncAttempt && status.isSyncing

        return DonorUiState(
            allDonors = donors,
            filteredDonors = filtered,
            bloodGroupCounts = counts,
            totalCount = donors.size,
            selectedBloodGroup = filter.selectedBloodGroup,
            searchQuery = filter.searchQuery,
            notice = notice?.takeIf { it.active && (it.title.isNotBlank() || it.message.isNotBlank()) },
            isSyncing = status.isSyncing,
            isInitialLoading = isInitialLoading,
            isOfflineCached = status.isOfflineCached,
            syncErrorMessage = status.errorMessage,
            lastSyncedAtMillis = syncMeta?.lastSyncedAtMillis,
        )
    }
}
