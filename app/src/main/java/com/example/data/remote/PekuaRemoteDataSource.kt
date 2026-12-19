package com.example.data.remote

import com.example.data.AppConstants
import com.example.data.model.Donor
import com.example.data.model.DonorDto
import com.example.data.model.Notice
import com.example.data.model.NoticeDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class PekuaRemoteDataSource(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build(),
    moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build(),
) {
    private val donorListAdapter = moshi.adapter<List<DonorDto>>(
        Types.newParameterizedType(List::class.java, DonorDto::class.java)
    )
    private val noticeAdapter = moshi.adapter(NoticeDto::class.java)

    suspend fun fetchDonors(): List<Donor> = withContext(Dispatchers.IO) {
        val body = executeGet(cacheBustedUrl(AppConstants.DONORS_JSON_URL))
        val parsed = donorListAdapter.fromJson(body)
            ?: throw IOException("Empty donor list response")
        parsed.mapIndexedNotNull { index, dto ->
            val name = dto.name?.trim().orEmpty()
            val bloodGroup = dto.bloodGroup?.trim()?.uppercase().orEmpty()
            val phone = dto.phone?.trim().orEmpty()
            val address = dto.address?.trim().orEmpty()
            if (name.isEmpty() && phone.isEmpty()) {
                null
            } else {
                Donor(
                    id = dto.id ?: (index + 1L),
                    name = name.ifEmpty { "Unknown Donor" },
                    bloodGroup = bloodGroup.ifEmpty { "N/A" },
                    phone = phone,
                    address = address.ifEmpty { "পেকুয়া, কক্সবাজার" },
                )
            }
        }
    }

    suspend fun fetchNotice(): Notice = withContext(Dispatchers.IO) {
        val body = executeGet(cacheBustedUrl(AppConstants.NOTICE_JSON_URL))
        val dto = noticeAdapter.fromJson(body)
            ?: throw IOException("Empty notice response")
        Notice(
            active = dto.active == true,
            title = dto.title?.trim().orEmpty(),
            publishedAt = dto.publishedAt?.trim().orEmpty(),
            message = dto.message?.trim().orEmpty(),
        )
    }

    private fun cacheBustedUrl(baseUrl: String): String {
        val sep = if (baseUrl.contains("?")) "&" else "?"
        return "${baseUrl}${sep}t=${System.currentTimeMillis()}"
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .cacheControl(CacheControl.Builder().noCache().noStore().build())
            .header("Cache-Control", "no-cache")
            .header("Pragma", "no-cache")
            .header("Accept", "application/json")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code}: ${response.message}")
            }
            val rawBytes = response.body?.bytes() ?: throw IOException("Empty response body")
            // Strip UTF-8 BOM if present in GitHub raw files
            return rawBytes.toString(Charsets.UTF_8).removePrefix("\uFEFF").trim()
        }
    }
}
