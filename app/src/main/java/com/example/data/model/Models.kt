package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DonorDto(
    @Json(name = "id") val id: Long? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "bloodGroup") val bloodGroup: String? = null,
    @Json(name = "phone") val phone: String? = null,
    @Json(name = "address") val address: String? = null,
)

@JsonClass(generateAdapter = true)
data class NoticeDto(
    @Json(name = "active") val active: Boolean? = false,
    @Json(name = "title") val title: String? = null,
    @Json(name = "publishedAt") val publishedAt: String? = null,
    @Json(name = "message") val message: String? = null,
)

data class Donor(
    val id: Long,
    val name: String,
    val bloodGroup: String,
    val phone: String,
    val address: String,
) {
    /**
     * First visible character for the circular letter avatar (e.g. "রহিম" -> "র").
     */
    val avatarLetter: String
        get() {
            val trimmed = name.trim()
            if (trimmed.isEmpty()) return "?"
            val codePoint = trimmed.codePointAt(0)
            return String(Character.toChars(codePoint)).uppercase()
        }
}

data class Notice(
    val active: Boolean,
    val title: String,
    val publishedAt: String,
    val message: String,
)

data class SyncMeta(
    val lastSyncedAtMillis: Long,
    val hasSyncedOnce: Boolean,
)
