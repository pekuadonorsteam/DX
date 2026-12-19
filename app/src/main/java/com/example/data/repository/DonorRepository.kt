package com.example.data.repository

import com.example.data.local.DonorDao
import com.example.data.local.DonorEntity
import com.example.data.local.NoticeEntity
import com.example.data.local.SyncMetaEntity
import com.example.data.model.Donor
import com.example.data.model.Notice
import com.example.data.model.SyncMeta
import com.example.data.remote.PekuaRemoteDataSource
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.supervisorScope

sealed class SyncResult {
    data class Success(val donorCount: Int) : SyncResult()
    data class PartialSuccess(val donorsOk: Boolean, val noticeOk: Boolean, val hasCache: Boolean) : SyncResult()
    data class OfflineFallback(val hasCache: Boolean, val errorMessage: String?) : SyncResult()
}

class DonorRepository(
    private val dao: DonorDao,
    private val remote: PekuaRemoteDataSource = PekuaRemoteDataSource(),
) {
    val donorsFlow: Flow<List<Donor>> = dao.observeAllDonors().map { entities ->
        entities.map { entity ->
            Donor(
                id = entity.id,
                name = entity.name,
                bloodGroup = entity.bloodGroup,
                phone = entity.phone,
                address = entity.address,
            )
        }
    }

    val noticeFlow: Flow<Notice?> = dao.observeNotice().map { entity ->
        entity?.let {
            Notice(
                active = it.active,
                title = it.title,
                publishedAt = it.publishedAt,
                message = it.message,
            )
        }
    }

    val syncMetaFlow: Flow<SyncMeta?> = dao.observeSyncMeta().map { entity ->
        entity?.let {
            SyncMeta(
                lastSyncedAtMillis = it.lastSyncedAtMillis,
                hasSyncedOnce = it.hasSyncedOnce,
            )
        }
    }

    suspend fun syncFromGitHub(): SyncResult = supervisorScope {
        val donorsDeferred = async {
            runCatching { remote.fetchDonors() }
        }
        val noticeDeferred = async {
            runCatching { remote.fetchNotice() }
        }

        val donorsResult = donorsDeferred.await()
        val noticeResult = noticeDeferred.await()

        val donorsOk = donorsResult.isSuccess
        val noticeOk = noticeResult.isSuccess

        donorsResult.onSuccess { list ->
            val entities = list.map { donor ->
                DonorEntity(
                    id = donor.id,
                    name = donor.name,
                    bloodGroup = donor.bloodGroup,
                    phone = donor.phone,
                    address = donor.address,
                )
            }
            dao.replaceAllDonors(entities)
        }

        noticeResult.onSuccess { notice ->
            dao.upsertNotice(
                NoticeEntity(
                    id = 1,
                    active = notice.active,
                    title = notice.title,
                    publishedAt = notice.publishedAt,
                    message = notice.message,
                )
            )
        }

        val cachedCount = dao.getDonorCount()

        if (donorsOk || noticeOk) {
            dao.upsertSyncMeta(
                SyncMetaEntity(
                    id = 1,
                    lastSyncedAtMillis = System.currentTimeMillis(),
                    hasSyncedOnce = true,
                )
            )
        }

        when {
            donorsOk && noticeOk -> SyncResult.Success(donorsResult.getOrNull()?.size ?: cachedCount)
            donorsOk || noticeOk -> SyncResult.PartialSuccess(
                donorsOk = donorsOk,
                noticeOk = noticeOk,
                hasCache = cachedCount > 0,
            )
            else -> SyncResult.OfflineFallback(
                hasCache = cachedCount > 0,
                errorMessage = donorsResult.exceptionOrNull()?.localizedMessage
                    ?: noticeResult.exceptionOrNull()?.localizedMessage,
            )
        }
    }
}
