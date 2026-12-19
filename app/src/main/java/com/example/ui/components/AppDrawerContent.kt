package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SurfaceWhite
import com.example.ui.util.PlatformActions

@Composable
fun AppDrawerContent(
    totalDonors: Int,
    lastSyncedAtMillis: Long?,
    onPrivacyPolicyClick: () -> Unit,
    onAboutAppClick: () -> Unit,
    onBuyCoffeeClick: () -> Unit,
    onAddAsDonorClick: () -> Unit,
    onRequestCorrectionClick: () -> Unit,
    onSyncNowClick: () -> Unit,
    onShareAppClick: () -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = SurfaceWhite,
        drawerShape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp),
        modifier = Modifier
            .width(304.dp)
            .fillMaxHeight(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
        ) {
            // Crimson Drawer Header with Bengali blood-drop logo (name underneath icon)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CrimsonBright, CrimsonPrimary, CrimsonDark)
                        )
                    )
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 20.dp, vertical = 22.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = "পেকুয়া ব্লাড ডোনার",
                            tint = CrimsonPrimary,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "পেকুয়া ব্লাড ডোনার",
                        fontFamily = HindSiliguriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    ) {
                        Text(
                            text = "মোট রক্তদাতা: $totalDonors জন",
                            fontFamily = HindSiliguriFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            DrawerSectionLabel("প্রধান মেনু")
            DrawerActionItem(
                icon = Icons.Rounded.PersonAdd,
                title = "Add as Donor",
                subtitle = "ডোনার হিসেবে যোগ দিন",
                testTag = "drawer_add_donor",
                onClick = onAddAsDonorClick,
            )
            DrawerActionItem(
                icon = Icons.Rounded.EditNote,
                title = "Request Correction",
                subtitle = "তথ্য সংশোধনের অনুরোধ",
                testTag = "drawer_request_correction",
                onClick = onRequestCorrectionClick,
            )
            DrawerActionItem(
                icon = Icons.Rounded.Sync,
                title = "Sync Now",
                subtitle = "সর্বশেষ: ${PlatformActions.formatSyncTime(lastSyncedAtMillis)}",
                testTag = "drawer_sync_now",
                onClick = onSyncNowClick,
            )
            DrawerActionItem(
                icon = Icons.Rounded.Share,
                title = "Share App",
                subtitle = "অ্যাপটি অন্যদের সাথে শেয়ার করুন",
                testTag = "drawer_share_app",
                onClick = onShareAppClick,
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(
                color = CardBorder,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))

            DrawerSectionLabel("তথ্য ও সহায়তা")
            DrawerActionItem(
                icon = Icons.Rounded.PrivacyTip,
                title = "Privacy Policy",
                subtitle = "গোপনীয়তা নীতিমালা",
                testTag = "drawer_privacy_policy",
                onClick = onPrivacyPolicyClick,
            )
            DrawerActionItem(
                icon = Icons.Rounded.Coffee,
                title = "Buy a Coffee ☕",
                subtitle = "এক কাপ কফি দিয়ে পাশে থাকুন",
                testTag = "drawer_buy_coffee",
                onClick = onBuyCoffeeClick,
            )
            DrawerActionItem(
                icon = Icons.Rounded.Info,
                title = "About App & Developer",
                subtitle = "অ্যাপ ও ডেভেলপার সম্পর্কে",
                testTag = "drawer_about_app",
                onClick = onAboutAppClick,
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "পেকুয়া ব্লাড ডোনার",
                fontFamily = HindSiliguriFontFamily,
                fontSize = 12.sp,
                color = InkMuted,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        fontFamily = HindSiliguriFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.5.sp,
        letterSpacing = 0.4.sp,
        color = InkMuted,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
    )
}

@Composable
private fun DrawerActionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = {
            Column {
                Text(
                    text = title,
                    fontFamily = HindSiliguriFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    color = InkPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = HindSiliguriFontFamily,
                        fontSize = 12.sp,
                    ),
                    color = InkMuted,
                )
            }
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = CrimsonPrimary,
                modifier = Modifier.size(22.dp),
            )
        },
        selected = false,
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = NavigationDrawerItemDefaults.colors(
            unselectedContainerColor = Color.Transparent,
        ),
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .testTag(testTag),
    )
}
