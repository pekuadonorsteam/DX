package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppConstants
import com.example.data.model.Donor
import com.example.ui.components.AboutAppDialog
import com.example.ui.components.AppDrawerContent
import com.example.ui.components.BloodGroupFilterGrid
import com.example.ui.components.BuyCoffeeDialog
import com.example.ui.components.CorrectionDialog
import com.example.ui.components.DonorCard
import com.example.ui.components.DonorSearchBar
import com.example.ui.components.EmergencyNoticeCard
import com.example.ui.components.JoinDonorDialog
import com.example.ui.components.PekuaTopAppBar
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceWhite
import com.example.ui.util.PlatformActions
import com.example.ui.viewmodel.DonorViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PekuaBloodDonorScreen(
    viewModel: DonorViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showCorrectionDialog by remember { mutableStateOf(false) }
    var correctionTargetDonor by remember { mutableStateOf<Donor?>(null) }
    var showJoinDonorDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showBuyCoffeeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collectLatest { message ->
            PlatformActions.showToast(context, message)
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    // Wrap ModalNavigationDrawer in RTL so it cleanly slides from the right edge (under hamburger icon)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    AppDrawerContent(
                        totalDonors = uiState.totalCount,
                        lastSyncedAtMillis = uiState.lastSyncedAtMillis,
                        onPrivacyPolicyClick = {
                            scope.launch { drawerState.close() }
                            showPrivacyDialog = true
                        },
                        onAboutAppClick = {
                            scope.launch { drawerState.close() }
                            showAboutDialog = true
                        },
                        onBuyCoffeeClick = {
                            scope.launch { drawerState.close() }
                            showBuyCoffeeDialog = true
                        },
                        onAddAsDonorClick = {
                            scope.launch { drawerState.close() }
                            showJoinDonorDialog = true
                        },
                        onRequestCorrectionClick = {
                            scope.launch { drawerState.close() }
                            correctionTargetDonor = null
                            showCorrectionDialog = true
                        },
                        onSyncNowClick = {
                            scope.launch { drawerState.close() }
                            viewModel.refreshData(isManual = true)
                        },
                        onShareAppClick = {
                            scope.launch { drawerState.close() }
                            PlatformActions.shareApp(context, uiState.totalCount)
                        },
                    )
                }
            },
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Scaffold(
                    containerColor = CanvasBackground,
                    topBar = {
                        PekuaTopAppBar(
                            isSyncing = uiState.isSyncing,
                            onRefreshClick = { viewModel.refreshData(isManual = true) },
                            onMenuClick = { scope.launch { drawerState.open() } },
                        )
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            onClick = { showJoinDonorDialog = true },
                            containerColor = CrimsonPrimary,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(999.dp),
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 10.dp,
                            ),
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.PersonAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            text = {
                                Text(
                                    text = "ডোনার হিসেবে যোগ দিন",
                                    fontFamily = HindSiliguriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                )
                            },
                            modifier = Modifier.testTag("fab_join_donor"),
                        )
                    },
                ) { innerPadding ->
                    PullToRefreshBox(
                        isRefreshing = uiState.isSyncing && uiState.allDonors.isNotEmpty(),
                        onRefresh = { viewModel.refreshData(isManual = true) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 640.dp)
                                    .testTag("donors_lazy_list"),
                                contentPadding = PaddingValues(top = 14.dp, bottom = 104.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                // Search bar (sits directly beneath top bar after removing red-marked brand/offline banners)
                                item(key = "search_bar") {
                                    DonorSearchBar(
                                        query = uiState.searchQuery,
                                        onQueryChange = viewModel::onSearchQueryChange,
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                    )
                                }

                                // Blood group filter grid with live counts
                                item(key = "blood_group_grid") {
                                    BloodGroupFilterGrid(
                                        counts = uiState.bloodGroupCounts,
                                        totalCount = uiState.totalCount,
                                        selectedGroup = uiState.selectedBloodGroup,
                                        onSelectGroup = viewModel::onSelectBloodGroup,
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                    )
                                }

                                // Emergency notice card (strictly only when active == true)
                                val activeNotice = uiState.notice
                                if (activeNotice != null) {
                                    item(key = "emergency_notice") {
                                        EmergencyNoticeCard(
                                            notice = activeNotice,
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                        )
                                    }
                                }

                                // Available Donors Section Header
                                item(key = "donors_section_header") {
                                    AvailableDonorsHeader(
                                        count = uiState.filteredDonors.size,
                                        selectedGroup = uiState.selectedBloodGroup,
                                        hasActiveFilter = uiState.selectedBloodGroup != null || uiState.searchQuery.isNotBlank(),
                                        lastSyncedAtMillis = uiState.lastSyncedAtMillis,
                                        onClearFilter = viewModel::clearFilters,
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                    )
                                }

                                // Loading / Empty / Donor Cards
                                when {
                                    uiState.isInitialLoading -> {
                                        item(key = "initial_loading") {
                                            InitialLoadingState(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 28.dp),
                                            )
                                        }
                                    }

                                    uiState.allDonors.isEmpty() -> {
                                        item(key = "empty_no_data") {
                                            EmptyNoDataState(
                                                isOffline = uiState.isOfflineCached,
                                                onRetry = { viewModel.refreshData(isManual = true) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp),
                                            )
                                        }
                                    }

                                    uiState.filteredDonors.isEmpty() -> {
                                        item(key = "empty_filtered") {
                                            EmptyFilteredState(
                                                onClearFilter = viewModel::clearFilters,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp),
                                            )
                                        }
                                    }

                                    else -> {
                                        items(
                                            items = uiState.filteredDonors,
                                            key = { donor -> "${donor.id}_${donor.phone}" },
                                        ) { donor ->
                                            DonorCard(
                                                donor = donor,
                                                onCallClick = { PlatformActions.dialPhone(context, it.phone) },
                                                onCopyPhoneClick = {
                                                    PlatformActions.copyToClipboard(
                                                        context = context,
                                                        label = "Donor Phone",
                                                        text = it.phone,
                                                        toastMessage = "${it.name}-এর নম্বর কপি হয়েছে",
                                                    )
                                                },
                                                onShareClick = { PlatformActions.shareDonor(context, it) },
                                                onCorrectionClick = {
                                                    correctionTargetDonor = it
                                                    showCorrectionDialog = true
                                                },
                                                modifier = Modifier.padding(horizontal = 16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Correction ("সংশোধন") Dialog
    if (showCorrectionDialog) {
        CorrectionDialog(
            targetDonor = correctionTargetDonor,
            onDismiss = { showCorrectionDialog = false },
            onOpenForm = {
                PlatformActions.openUrl(context, AppConstants.UPDATE_DONOR_FORM_URL)
            },
            onCopyFormUrl = {
                PlatformActions.copyToClipboard(
                    context = context,
                    label = "Update Donor Form URL",
                    text = AppConstants.UPDATE_DONOR_FORM_URL,
                    toastMessage = "সংশোধন ফর্মের লিংক কপি হয়েছে",
                )
            },
            onCopyDonorRef = { donor ->
                PlatformActions.copyToClipboard(
                    context = context,
                    label = "Donor Reference",
                    text = "ID: #${donor.id}, Name: ${donor.name}, Group: ${donor.bloodGroup}, Phone: ${donor.phone}",
                    toastMessage = "রক্তদাতার রেফারেন্স তথ্য কপি হয়েছে",
                )
            },
        )
    }

    // Join as Donor ("ডোনার হিসেবে যোগ দিন") Dialog
    if (showJoinDonorDialog) {
        JoinDonorDialog(
            onDismiss = { showJoinDonorDialog = false },
            onOpenForm = {
                PlatformActions.openUrl(context, AppConstants.NEW_DONOR_FORM_URL)
            },
            onCopyFormUrl = {
                PlatformActions.copyToClipboard(
                    context = context,
                    label = "New Donor Form URL",
                    text = AppConstants.NEW_DONOR_FORM_URL,
                    toastMessage = "নিবন্ধন ফর্মের লিংক কপি হয়েছে",
                )
            },
        )
    }

    // Buy a Coffee Dialog
    if (showBuyCoffeeDialog) {
        BuyCoffeeDialog(
            onDismiss = { showBuyCoffeeDialog = false },
            onBuyCoffee = {
                PlatformActions.openUrl(context, AppConstants.BUY_COFFEE_URL)
            },
        )
    }

    // Privacy Policy Dialog (all 9 exact sections)
    if (showPrivacyDialog) {
        PrivacyPolicyDialog(
            onDismiss = { showPrivacyDialog = false },
            onOpenOnline = {
                PlatformActions.openUrl(context, AppConstants.PRIVACY_POLICY_URL)
            },
        )
    }

    // About App & About Developer Dialog
    if (showAboutDialog) {
        AboutAppDialog(
            totalDonors = uiState.totalCount,
            lastSyncedAtMillis = uiState.lastSyncedAtMillis,
            isOfflineCached = uiState.isOfflineCached,
            onDismiss = { showAboutDialog = false },
            onContactWhatsApp = {
                PlatformActions.openWhatsApp(context, AppConstants.DEVELOPER_WHATSAPP_INTL)
            },
            onContactEmail = {
                PlatformActions.openEmail(context, AppConstants.DEVELOPER_EMAIL)
            },
        )
    }
}

@Composable
private fun AvailableDonorsHeader(
    count: Int,
    selectedGroup: String?,
    hasActiveFilter: Boolean,
    lastSyncedAtMillis: Long?,
    onClearFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = Icons.Rounded.Groups,
                contentDescription = null,
                tint = CrimsonPrimary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (selectedGroup != null) {
                    "$selectedGroup রক্তদাতা ($count জন)"
                } else {
                    "উপলব্ধ রক্তদাতা ($count জন)"
                },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = HindSiliguriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                ),
                color = InkPrimary,
            )
        }

        if (hasActiveFilter) {
            TextButton(
                onClick = onClearFilter,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("clear_filter_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.FilterAltOff,
                    contentDescription = null,
                    tint = CrimsonPrimary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "সব দেখুন",
                    fontFamily = HindSiliguriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = CrimsonPrimary,
                )
            }
        } else if (lastSyncedAtMillis != null && lastSyncedAtMillis > 0L) {
            Surface(
                color = CrimsonContainer,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, CrimsonBorder),
            ) {
                Text(
                    text = "আপডেট: ${PlatformActions.formatSyncTime(lastSyncedAtMillis)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                    ),
                    color = CrimsonPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
private fun InitialLoadingState(modifier: Modifier = Modifier) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator(
                color = CrimsonPrimary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "রক্তদাতার তথ্য লোড হচ্ছে...",
                fontFamily = HindSiliguriFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = InkPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "প্রথমবার ডেটা সিঙ্ক করে অফলাইনের জন্য সংরক্ষণ করা হচ্ছে",
                fontFamily = HindSiliguriFontFamily,
                fontSize = 12.5.sp,
                color = InkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun EmptyNoDataState(
    isOffline: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = CrimsonPrimary,
                modifier = Modifier.size(44.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isOffline) "ইন্টারনেট সংযোগ পাওয়া যায়নি" else "কোনো রক্তদাতা পাওয়া যায়নি",
                fontFamily = HindSiliguriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = InkPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "প্রথমবার তালিকা লোড করতে ইন্টারনেট চালু করে পুনরায় চেষ্টা করুন। একবার লোড হলে অফলাইনেও দেখতে পারবেন।",
                fontFamily = HindSiliguriFontFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = InkSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonPrimary,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_retry_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "পুনরায় চেষ্টা করুন",
                    fontFamily = HindSiliguriFontFamily,
                )
            }
        }
    }
}

@Composable
private fun EmptyFilteredState(
    onClearFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = InkMuted,
                modifier = Modifier.size(42.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "কোনো মিল পাওয়া যায়নি",
                fontFamily = HindSiliguriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = InkPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "অন্য কোনো নাম, রক্তের গ্রুপ, ফোন নম্বর অথবা ঠিকানা দিয়ে খুঁজে দেখুন।",
                fontFamily = HindSiliguriFontFamily,
                fontSize = 13.sp,
                color = InkMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onClearFilter,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonPrimary,
                    contentColor = Color.White,
                ),
                modifier = Modifier.height(48.dp),
            ) {
                Text(
                    text = "সব রক্তদাতা দেখুন",
                    fontFamily = HindSiliguriFontFamily,
                )
            }
        }
    }
}
