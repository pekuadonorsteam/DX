package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Notice
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CountPillBackground
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonOutlineGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SurfaceWhite

@Composable
fun DonorSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("donor_search_input"),
            placeholder = {
                Text(
                    text = "নাম, গ্রুপ, ফোন বা ঠিকানা দিয়ে খুঁজুন...",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "খুঁজুন",
                    tint = CrimsonPrimary,
                    modifier = Modifier.size(22.dp),
                )
            },
            trailingIcon = {
                AnimatedVisibility(
                    visible = query.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("search_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "সার্চ মুছুন",
                            tint = InkMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = InkPrimary,
                fontSize = 15.sp,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                focusedBorderColor = CrimsonPrimary.copy(alpha = 0.65f),
                unfocusedBorderColor = CardBorder,
                cursorColor = CrimsonPrimary,
            ),
        )
    }
}

@Composable
fun BloodGroupFilterGrid(
    counts: Map<String, Int>,
    totalCount: Int,
    selectedGroup: String?,
    onSelectGroup: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Row 1: A+, A-, B+
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            listOf("A+", "A-", "B+").forEach { group ->
                BloodGroupChipCard(
                    label = group,
                    count = counts[group] ?: 0,
                    isSelected = selectedGroup == group,
                    onClick = { onSelectGroup(group) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Row 2: B-, AB+, AB-
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            listOf("B-", "AB+", "AB-").forEach { group ->
                BloodGroupChipCard(
                    label = group,
                    count = counts[group] ?: 0,
                    isSelected = selectedGroup == group,
                    onClick = { onSelectGroup(group) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Row 3: সব রক্তদাতা (All), O+, O-
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AllDonorsChipCard(
                totalCount = totalCount,
                isSelected = selectedGroup == null,
                onClick = { onSelectGroup(null) },
                modifier = Modifier.weight(1f),
            )
            listOf("O+", "O-").forEach { group ->
                BloodGroupChipCard(
                    label = group,
                    count = counts[group] ?: 0,
                    isSelected = selectedGroup == group,
                    onClick = { onSelectGroup(group) },
                    modifier = Modifier.weight(1f),
                    tallHeight = true,
                )
            }
        }
    }
}

@Composable
private fun AllDonorsChipCard(
    totalCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outerBorder = if (isSelected) CrimsonPrimary else CardBorder
    val outerBg = if (isSelected) SurfaceWhite else SurfaceWhite

    Surface(
        color = outerBg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, outerBorder),
        shadowElevation = if (isSelected) 4.dp else 1.dp,
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("filter_group_ALL"),
    ) {
        Box(
            modifier = Modifier
                .padding(if (isSelected) 2.5.dp else 0.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    if (isSelected) {
                        Brush.linearGradient(listOf(CrimsonBright, CrimsonDark))
                    } else {
                        Brush.linearGradient(listOf(SurfaceWhite, SurfaceWhite))
                    }
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "সব\nরক্তদাতা",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        lineHeight = 15.sp,
                    ),
                    color = if (isSelected) Color.White else InkPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = if (isSelected) Color.Black.copy(alpha = 0.22f) else CountPillBackground,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = totalCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                        ),
                        color = if (isSelected) Color.White else InkPrimary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BloodGroupChipCard(
    label: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tallHeight: Boolean = false,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) CrimsonPrimary else SurfaceWhite,
        animationSpec = tween(180),
        label = "chip_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else InkPrimary,
        animationSpec = tween(180),
        label = "chip_content",
    )
    val borderColor = if (isSelected) CrimsonDark else CardBorder
    val pillBg = if (isSelected) Color.White.copy(alpha = 0.22f) else CountPillBackground
    val pillText = if (isSelected) Color.White else InkMuted

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
        shadowElevation = if (isSelected) 4.dp else 1.dp,
        modifier = modifier
            .height(if (tallHeight) 64.dp else 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("filter_group_${label.replace("+", "pos").replace("-", "neg")}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                ),
                color = contentColor,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                color = pillBg,
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                    ),
                    color = pillText,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun EmergencyNoticeCard(
    notice: Notice,
    modifier: Modifier = Modifier,
) {
    val pulseTransition = rememberInfiniteTransition(label = "notice_pulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_dot",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = CrimsonPrimary.copy(alpha = 0.35f),
                spotColor = CrimsonPrimary.copy(alpha = 0.35f),
            )
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(CrimsonBright, CrimsonPrimary, CrimsonDark)
                )
            )
            .padding(16.dp)
            .testTag("emergency_notice_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            // White megaphone square badge
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 2.dp,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = "জরুরি ঘোষণা",
                        tint = CrimsonPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (notice.title.isNotBlank()) {
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, CrimsonOutlineGlow.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .alpha(dotAlpha)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFD6D9)),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = notice.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                ),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (notice.publishedAt.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "প্রকাশিত: ${notice.publishedAt}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                            ),
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (notice.message.isNotBlank()) {
                    Text(
                        text = notice.message,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                        ),
                        color = Color.White,
                    )
                }
            }
        }
    }
}
