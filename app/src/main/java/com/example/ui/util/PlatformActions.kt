package com.example.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.AppConstants
import com.example.data.model.Donor
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PlatformActions {

    fun dialPhone(context: Context, phone: String) {
        val cleaned = normalizeBengaliDigits(phone).filter { it.isDigit() || it == '+' }
        if (cleaned.isEmpty()) {
            showToast(context, "ফোন নম্বর পাওয়া যায়নি")
            return
        }
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$cleaned")
        }
        runCatching { context.startActivity(intent) }
            .onFailure { showToast(context, "ডায়ালার খোলা যায়নি") }
    }

    fun copyToClipboard(context: Context, label: String, text: String, toastMessage: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        showToast(context, toastMessage)
    }

    fun openUrl(context: Context, url: String): Boolean {
        val safeUrl = url.trim()
        if (!safeUrl.startsWith("http://") && !safeUrl.startsWith("https://")) {
            showToast(context, "অবৈধ লিংক")
            return false
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            showToast(context, "ব্রাউজার খোলা যায়নি — লিংকটি কপি করে ব্যবহার করুন")
            false
        }
    }

    fun openWhatsApp(context: Context, internationalNumber: String = AppConstants.DEVELOPER_WHATSAPP_INTL) {
        val digits = internationalNumber.filter { it.isDigit() }
        val waUri = Uri.parse("https://wa.me/$digits")
        val waIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
            setPackage("com.whatsapp")
        }
        val openedApp = runCatching {
            context.startActivity(waIntent)
            true
        }.getOrDefault(false)

        if (!openedApp) {
            // Fallback to WhatsApp Business or default browser
            val browserIntent = Intent(Intent.ACTION_VIEW, waUri)
            val openedBrowser = runCatching {
                context.startActivity(browserIntent)
                true
            }.getOrDefault(false)

            if (!openedBrowser) {
                copyToClipboard(
                    context,
                    "WhatsApp Number",
                    AppConstants.DEVELOPER_WHATSAPP_DISPLAY,
                    "WhatsApp পাওয়া যায়নি — নম্বর কপি করা হয়েছে: ${AppConstants.DEVELOPER_WHATSAPP_DISPLAY}",
                )
            }
        }
    }

    fun openEmail(context: Context, email: String = AppConstants.DEVELOPER_EMAIL) {
        val mailUri = Uri.parse("mailto:$email?subject=${Uri.encode("পেকুয়া ব্লাড ডোনার")}")
        val emailIntent = Intent(Intent.ACTION_SENDTO, mailUri)
        val opened = runCatching {
            context.startActivity(Intent.createChooser(emailIntent, "ইমেইল অ্যাপ নির্বাচন করুন"))
            true
        }.getOrDefault(false)

        if (!opened) {
            copyToClipboard(
                context,
                "Email",
                email,
                "ইমেইল অ্যাপ পাওয়া যায়নি — ইমেইল কপি করা হয়েছে: $email",
            )
        }
    }

    fun getInstalledVersionLabel(context: Context): String {
        return runCatching {
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            val versionName = pkgInfo.versionName ?: "1.0"
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }
            "v$versionName ($versionCode)"
        }.getOrDefault("v1.0")
    }

    fun shareDonor(context: Context, donor: Donor) {
        val shareText = buildString {
            appendLine("🩸 রক্তদাতার তথ্য — পেকুয়া ব্লাড ডোনার")
            appendLine("নাম: ${donor.name}")
            appendLine("রক্তের গ্রুপ: ${donor.bloodGroup}")
            appendLine("ফোন: ${donor.phone}")
            appendLine("ঠিকানা: ${donor.address}")
            append("পেকুয়া উপজেলা রক্তদাতা নির্দেশিকা · কক্সবাজার")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${donor.name} (${donor.bloodGroup}) - পেকুয়া ব্লাড ডোনার")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(sendIntent, "রক্তদাতার তথ্য শেয়ার করুন")
        runCatching { context.startActivity(chooser) }
            .onFailure { showToast(context, "শেয়ার করা যায়নি") }
    }

    /**
     * Shares the actual distributable APK using FileProvider when the app is installed as a
     * standalone APK (NOT split APKs from an AAB). Falls back to sharing app info text if a
     * complete standalone APK is unavailable.
     */
    fun shareApp(context: Context, totalDonors: Int) {
        val appInfo = context.applicationInfo
        val isSplitInstall = !appInfo.splitSourceDirs.isNullOrEmpty()
        val sourceApk = appInfo.sourceDir?.let { File(it) }

        if (!isSplitInstall && sourceApk != null && sourceApk.exists() && sourceApk.canRead()) {
            val shared = runCatching {
                val shareDir = File(context.cacheDir, "shared_apk").apply { mkdirs() }
                val destApk = File(shareDir, "Pekua_Blood_Donor.apk")
                if (!destApk.exists() || destApk.length() != sourceApk.length()) {
                    sourceApk.inputStream().use { input ->
                        destApk.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                }
                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    destApk,
                )
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.android.package-archive"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    putExtra(Intent.EXTRA_SUBJECT, "পেকুয়া ব্লাড ডোনার (APK)")
                    clipData = ClipData.newRawUri("Pekua_Blood_Donor.apk", contentUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(sendIntent, "পেকুয়া ব্লাড ডোনার APK শেয়ার করুন").apply {
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(chooser)
                true
            }.getOrDefault(false)

            if (shared) return
        }

        // Fallback when installed via split APKs (AAB) or APK copying is unavailable
        shareAppTextFallback(context, totalDonors)
    }

    private fun shareAppTextFallback(context: Context, totalDonors: Int) {
        val shareText = buildString {
            appendLine("🩸 পেকুয়া ব্লাড ডোনার")
            appendLine("পেকুয়া উপজেলা রক্তদাতা নির্দেশিকা · কক্সবাজার")
            if (totalDonors > 0) {
                appendLine("বর্তমানে নিবন্ধিত রক্তদাতা: $totalDonors জন")
            }
            appendLine("ডোনার হিসেবে যুক্ত হোন: ${AppConstants.NEW_DONOR_FORM_URL}")
            append("জরুরি প্রয়োজনে রক্তদাতা খুঁজুন অথবা স্বেচ্ছায় রক্তদানে এগিয়ে আসুন।")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "পেকুয়া ব্লাড ডোনার")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(sendIntent, "অ্যাপটি শেয়ার করুন")
        runCatching { context.startActivity(chooser) }
            .onFailure { showToast(context, "শেয়ার করা যায়নি") }
    }

    fun showToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun normalizeBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(
                when (ch) {
                    '০' -> '0'
                    '১' -> '1'
                    '২' -> '2'
                    '৩' -> '3'
                    '৪' -> '4'
                    '৫' -> '5'
                    '৬' -> '6'
                    '৭' -> '7'
                    '৮' -> '8'
                    '৯' -> '9'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    fun formatSyncTime(millis: Long?): String {
        if (millis == null || millis <= 0L) return "এখনও সিঙ্ক হয়নি"
        val formatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return formatter.format(Date(millis))
    }
}
