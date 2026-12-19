package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AppConstants
import com.example.data.model.Donor
import com.example.ui.theme.CallGreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.util.PlatformActions

private const val ABOUT_APP_EXACT_TEXT =
    "পেকুয়া ব্লাড ডোনার একটি মানবিক ও স্বেচ্ছাসেবী উদ্যোগ, যার মূল উদ্দেশ্য পেকুয়া উপজেলার রক্তদাতা এবং রক্তের প্রয়োজনে থাকা মানুষের মধ্যে সহজ, দ্রুত ও নির্ভরযোগ্য যোগাযোগ তৈরি করা। জরুরি মুহূর্তে সঠিক রক্তদাতাকে খুঁজে পেতে সহায়তা করা এবং স্বেচ্ছায় রক্তদানে মানুষকে উৎসাহিত করাই এই উদ্যোগের প্রধান লক্ষ্য। মানুষের প্রয়োজনে প্রযুক্তিকে কাজে লাগিয়ে একটি সুন্দর ও মানবিক প্ল্যাটফর্ম গড়ে তোলার ছোট্ট প্রচেষ্টা এটি। অ্যাপটির উন্নয়ন, রক্ষণাবেক্ষণ ও নতুন ফিচার যুক্ত করার কাজ চলমান। আপনাদের পরামর্শ, সহযোগিতা ও ভালোবাসাই আমাদের এগিয়ে যাওয়ার অনুপ্রেরণা। একটি ছোট্ট উদ্যোগ, হয়তো বাঁচাতে পারে একটি প্রাণ। ❤️ \uD83D\uDCCD পেকুয়া উপজেলা, কক্সবাজার।"

private const val ABOUT_DEVELOPER_EXACT_TEXT =
    "হ্যালো! আমি মিজবাহ। একজন Vibe Coder। নতুন কিছু তৈরি করতে, আইডিয়া নিয়ে কাজ করতে এবং প্রযুক্তির মাধ্যমে ছোট ছোট সমস্যার সমাধান করতে ভালোবাসি। পেকুয়া ব্লাড ডোনার আমার তেমনই একটি ছোট্ট প্রচেষ্টা। আশা করি, অ্যাপটি মানুষের উপকারে আসবে। ভালো লাগলে পাশে থাকবেন, ভুল হলে জানাবেন। ❤️"

private const val BUY_COFFEE_EXACT_TEXT =
    "পেকুয়া ব্লাড ডোনার শুধু একটি অ্যাপ নয়, এটি মানুষের প্রয়োজনে মানুষের পাশে দাঁড়ানোর একটি ছোট্ট উদ্যোগ। আমাদের টিম এই উদ্যোগটি আরও সুন্দরভাবে পরিচালনা ও উন্নত করতে নিয়মিত সময় ও শ্রম দিয়ে কাজ করে যাচ্ছে। আপনার ছোট্ট একটি সহযোগিতা আমাদের টিমকে নতুন উদ্যমে কাজ করতে অনুপ্রাণিত করবে। আমাদের টিমের জন্য এক কাপ কফি কিনে পাশে থাকতে পারেন। আপনার সহযোগিতা আমাদের কাছে অনেক মূল্যবান। ❤️"

@Composable
fun CorrectionDialog(
    targetDonor: Donor?,
    onDismiss: () -> Unit,
    onOpenForm: () -> Unit,
    onCopyFormUrl: () -> Unit,
    onCopyDonorRef: ((Donor) -> Unit)? = null,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("correction_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                DialogHeader(
                    icon = Icons.Rounded.EditNote,
                    title = "তথ্য সংশোধনের অনুরোধ",
                    subtitle = "অ্যাডমিন রিভিউয়ের মাধ্যমে আপডেট",
                    onDismiss = onDismiss,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "কোনো রক্তদাতার নাম, ফোন নম্বর, রক্তের গ্রুপ অথবা ঠিকানা ভুল থাকলে বা পরিবর্তন করতে চাইলে নিচের Google Form টি পূরণ করুন। অ্যাডমিন টিম আপনার তথ্য যাচাই ও রিভিউ করে দ্রুত ডিরেক্টরি আপডেট করে দেবেন।",
                    fontFamily = HindSiliguriFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = InkSecondary,
                )

                if (targetDonor != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = CrimsonContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CrimsonBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "নির্বাচিত রক্তদাতা (ID: #${targetDonor.id})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrimsonPrimary,
                                )
                                Text(
                                    text = "${targetDonor.name} · ${targetDonor.bloodGroup}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (onCopyDonorRef != null) {
                                IconButton(
                                    onClick = { onCopyDonorRef(targetDonor) },
                                    modifier = Modifier.testTag("copy_donor_ref_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "রক্তদাতার রেফারেন্স কপি করুন",
                                        tint = CrimsonPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                UrlDisplayBox(
                    label = "Google Form লিংক",
                    url = AppConstants.UPDATE_DONOR_FORM_URL,
                )

                Spacer(modifier = Modifier.height(18.dp))

                DialogDualButtons(
                    openLabel = "ফর্ম খুলুন",
                    copyLabel = "কপি করুন",
                    onOpen = onOpenForm,
                    onCopy = onCopyFormUrl,
                    openTag = "correction_open_button",
                    copyTag = "correction_copy_button",
                )
            }
        }
    }
}

@Composable
fun JoinDonorDialog(
    onDismiss: () -> Unit,
    onOpenForm: () -> Unit,
    onCopyFormUrl: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("join_donor_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                DialogHeader(
                    icon = Icons.Rounded.PersonAdd,
                    title = "ডোনার হিসেবে যোগ দিন",
                    subtitle = "মানবতার সেবায় এগিয়ে আসুন",
                    onDismiss = onDismiss,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "পেকুয়া উপজেলার স্বেচ্ছাসেবী রক্তদাতা তালিকায় আপনার নাম যুক্ত করতে নিচের Google Form টি পূরণ করুন। আপনার তথ্য যাচাইয়ের পর ডিরেক্টরিতে যুক্ত করা হবে।",
                    fontFamily = HindSiliguriFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = InkSecondary,
                )

                Spacer(modifier = Modifier.height(14.dp))

                UrlDisplayBox(
                    label = "নতুন ডোনার নিবন্ধন ফর্ম",
                    url = AppConstants.NEW_DONOR_FORM_URL,
                )

                Spacer(modifier = Modifier.height(18.dp))

                DialogDualButtons(
                    openLabel = "ফর্ম খুলুন",
                    copyLabel = "কপি করুন",
                    onOpen = onOpenForm,
                    onCopy = onCopyFormUrl,
                    openTag = "join_open_button",
                    copyTag = "join_copy_button",
                )
            }
        }
    }
}

@Composable
fun BuyCoffeeDialog(
    onDismiss: () -> Unit,
    onBuyCoffee: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("buy_coffee_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                DialogHeader(
                    icon = Icons.Rounded.Coffee,
                    title = "এক কাপ কফি দিয়ে পাশে থাকুন ☕",
                    subtitle = "স্বেচ্ছাসেবী টিমকে উৎসাহিত করুন",
                    onDismiss = onDismiss,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = BUY_COFFEE_EXACT_TEXT,
                    fontFamily = HindSiliguriFontFamily,
                    fontSize = 14.5.sp,
                    lineHeight = 23.sp,
                    color = InkSecondary,
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("coffee_later_button"),
                    ) {
                        Text(
                            text = "পরে করব",
                            fontFamily = HindSiliguriFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary,
                            maxLines = 1,
                        )
                    }

                    Button(
                        onClick = onBuyCoffee,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonPrimary,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("coffee_buy_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Coffee,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Buy Coffee ☕",
                            fontFamily = HindSiliguriFontFamily,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit,
    onOpenOnline: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("privacy_policy_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                DialogHeader(
                    icon = Icons.Rounded.PrivacyTip,
                    title = "Privacy Policy – পেকুয়া ব্লাড ডোনার",
                    subtitle = "Last updated: Pekua Donors",
                    onDismiss = onDismiss,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Pekua Donors respects your privacy and is committed to protecting your personal information. This Privacy Policy explains how our Blood Donor Directory App collects, uses, stores, and protects your information.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                    ),
                    color = InkSecondary,
                )

                Spacer(modifier = Modifier.height(14.dp))

                PolicySection(
                    heading = "1. Information We Collect",
                    body = "We may collect the following information when you use our app: Name, Mobile phone number, Blood group, Address, Profile information voluntarily provided by users, and other information necessary for blood donor registration and directory services."
                )
                PolicySection(
                    heading = "2. How We Use Your Information",
                    body = "We use the collected information to: Register and manage blood donor profiles, help people find suitable blood donors, display donor information in the directory, allow users to contact potential blood donors, improve the functionality and user experience of our app, and maintain the security and reliability of our services."
                )
                PolicySection(
                    heading = "3. Information Sharing",
                    body = "Your donor information may be displayed to other app users to help people find blood donors. We do not sell, rent, or trade your personal information to third parties. We may disclose information when required by applicable laws or to protect the safety and rights of our users."
                )
                PolicySection(
                    heading = "4. Data Security",
                    body = "We take reasonable measures to protect your personal information against unauthorized access, alteration, disclosure, or destruction. However, no method of electronic storage or internet transmission is completely secure, and we cannot guarantee absolute security."
                )
                PolicySection(
                    heading = "5. User Privacy and Control",
                    body = "Users should provide accurate information during registration. If you wish to update or remove your donor information, you can contact us. We encourage users not to share sensitive personal information unnecessarily."
                )
                PolicySection(
                    heading = "6. Children's Privacy",
                    body = "Our app is not specifically designed for children under the age of 13. We do not knowingly collect personal information from children under 13 without appropriate consent."
                )
                PolicySection(
                    heading = "7. Third-Party Services",
                    body = "Our app may use third-party services for hosting, analytics, notifications, or other essential features. These services may process certain information according to their own privacy policies."
                )
                PolicySection(
                    heading = "8. Changes to This Privacy Policy",
                    body = "We may update this Privacy Policy from time to time. Any changes will be published on this page. We encourage users to review this Privacy Policy periodically to stay informed about how their information is protected."
                )
                PolicySection(
                    heading = "9. Contact Us",
                    body = "If you have any questions, concerns, or requests regarding this Privacy Policy or your personal information, please contact us:\n\nEmail: pekuadonorsteam@gmail.com"
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text(
                            text = "বন্ধ করুন",
                            fontFamily = HindSiliguriFontFamily,
                            color = InkPrimary,
                        )
                    }
                    Button(
                        onClick = onOpenOnline,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonPrimary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("privacy_open_online_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "অনলাইনে দেখুন",
                            fontFamily = HindSiliguriFontFamily,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AboutAppDialog(
    totalDonors: Int,
    lastSyncedAtMillis: Long?,
    isOfflineCached: Boolean,
    onDismiss: () -> Unit,
    onContactWhatsApp: () -> Unit,
    onContactEmail: () -> Unit,
) {
    val context = LocalContext.current
    val versionLabel = remember(context) { PlatformActions.getInstalledVersionLabel(context) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = SurfaceWhite,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("about_app_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                // Header with new Bengali logo (blood-drop + name underneath)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(CrimsonBright, CrimsonDark))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = "পেকুয়া ব্লাড ডোনার",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "পেকুয়া ব্লাড ডোনার",
                            fontFamily = HindSiliguriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = InkPrimary,
                        )
                        Text(
                            text = "সংস্করণ $versionLabel",
                            fontFamily = HindSiliguriFontFamily,
                            fontSize = 12.sp,
                            color = InkMuted,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = InkMuted,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Exact About App ONE continuous paragraph
                Text(
                    text = ABOUT_APP_EXACT_TEXT,
                    fontFamily = HindSiliguriFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 22.5.sp,
                    color = InkSecondary,
                )

                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = SurfaceSubtle,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        AboutStatRow(label = "মোট সংরক্ষিত রক্তদাতা", value = "$totalDonors জন")
                        Spacer(modifier = Modifier.height(6.dp))
                        AboutStatRow(
                            label = "সর্বশেষ সিঙ্ক",
                            value = PlatformActions.formatSyncTime(lastSyncedAtMillis),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AboutStatRow(
                            label = "অ্যাপ সংস্করণ",
                            value = versionLabel,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        AboutStatRow(
                            label = "ডেটা অবস্থা",
                            value = if (isOfflineCached) "অফলাইন ক্যাশ সক্রিয়" else "লাইভ সিঙ্ক সক্রিয়",
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = CardBorder)
                Spacer(modifier = Modifier.height(16.dp))

                // About Developer Section Card
                Text(
                    text = "About Developer",
                    fontFamily = HindSiliguriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = CrimsonPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = CrimsonContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CrimsonBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_developer_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Exact uploaded photograph of Mizbah
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(3.dp, CrimsonPrimary),
                            shadowElevation = 4.dp,
                            color = SurfaceWhite,
                            modifier = Modifier.size(96.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.developer_mizbah),
                                contentDescription = "মিজবাহ - ডেভেলপার",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape),
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "মিজবাহ",
                            fontFamily = HindSiliguriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = InkPrimary,
                        )
                        Surface(
                            color = SurfaceWhite,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, CrimsonBorder),
                        ) {
                            Text(
                                text = "Vibe Coder",
                                fontFamily = HindSiliguriFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = CrimsonPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Exact ONE continuous intro paragraph
                        Text(
                            text = ABOUT_DEVELOPER_EXACT_TEXT,
                            fontFamily = HindSiliguriFontFamily,
                            fontSize = 13.5.sp,
                            lineHeight = 22.sp,
                            color = InkSecondary,
                            textAlign = TextAlign.Start,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // WhatsApp Contact Button
                        Button(
                            onClick = onContactWhatsApp,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CallGreen,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("developer_whatsapp_button"),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_whatsapp),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "WhatsApp-এ যোগাযোগ করুন",
                                fontFamily = HindSiliguriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "WhatsApp: ${AppConstants.DEVELOPER_WHATSAPP_DISPLAY}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = InkMuted,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Gmail Contact Button
                        Button(
                            onClick = onContactEmail,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonPrimary,
                                contentColor = Color.White,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("developer_email_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ইমেইলে যোগাযোগ করুন",
                                fontFamily = HindSiliguriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppConstants.DEVELOPER_EMAIL,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = InkMuted,
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Developed with ❤️ by Mizbah",
                            fontFamily = HindSiliguriFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = CrimsonDark,
                        )
                        Text(
                            text = "Version $versionLabel",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = InkMuted,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(
                        text = "বন্ধ করুন",
                        fontFamily = HindSiliguriFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            color = CrimsonContainer,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CrimsonBorder),
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CrimsonPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = HindSiliguriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.5.sp,
                color = InkPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                fontFamily = HindSiliguriFontFamily,
                fontSize = 12.sp,
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "বন্ধ করুন",
                tint = InkMuted,
            )
        }
    }
}

@Composable
private fun UrlDisplayBox(
    label: String,
    url: String,
) {
    Surface(
        color = SurfaceSubtle,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                fontFamily = HindSiliguriFontFamily,
                fontSize = 11.sp,
                color = InkMuted,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = url,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                ),
                color = CrimsonDark,
            )
        }
    }
}

@Composable
private fun DialogDualButtons(
    openLabel: String,
    copyLabel: String,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    openTag: String,
    copyTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onCopy,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CrimsonBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = CrimsonContainer.copy(alpha = 0.6f),
                contentColor = CrimsonPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag(copyTag),
        ) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = copyLabel,
                fontFamily = HindSiliguriFontFamily,
                maxLines = 1,
            )
        }

        Button(
            onClick = onOpen,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CrimsonPrimary,
                contentColor = Color.White,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier
                .weight(1.25f)
                .height(48.dp)
                .testTag(openTag),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = openLabel,
                fontFamily = HindSiliguriFontFamily,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PolicySection(
    heading: String,
    body: String,
) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
            color = InkPrimary,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                lineHeight = 20.sp,
            ),
            color = InkSecondary,
        )
    }
}

@Composable
private fun AboutStatRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = HindSiliguriFontFamily,
            fontSize = 13.sp,
            color = InkMuted,
        )
        Text(
            text = value,
            fontFamily = HindSiliguriFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = InkPrimary,
        )
    }
}
