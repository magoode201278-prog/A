package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Athkar
import com.example.data.model.AthkarType
import com.example.ui.theme.EmeraldPrimaryLight
import com.example.ui.theme.VioletPurple
import com.example.ui.viewmodel.MunawwaViewModel

/**
 * Dedicated UI Component to display Morning and Evening Athkar
 * with real-time completion progress indicators, animated counters,
 * and quick-sharing capabilities.
 */
@Composable
fun MorningEveningAthkarComponent(
    viewModel: MunawwaViewModel,
    modifier: Modifier = Modifier
) {
    val activeType by viewModel.activeAthkarType.collectAsState()
    val morningList by viewModel.morningAthkar.collectAsState()
    val eveningList by viewModel.eveningAthkar.collectAsState()

    val currentList = if (activeType == AthkarType.MORNING) morningList else eveningList
    val totalCount = currentList.size
    val completedCount = remember(currentList) { currentList.count { it.isCompleted || it.currentCount >= it.repeatCount } }
    val overallProgress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

    val morningCompletedCount = remember(morningList) { morningList.count { it.isCompleted || it.currentCount >= it.repeatCount } }
    val eveningCompletedCount = remember(eveningList) { eveningList.count { it.isCompleted || it.currentCount >= it.repeatCount } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("morning_evening_athkar_component")
    ) {
        // 1. Segmented Selector Pills (Morning vs Evening)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Morning Pill
            AthkarTypeSelectorTab(
                title = "أذكار الصباح",
                iconEmoji = "🌅",
                badgeText = "$morningCompletedCount/${morningList.size}",
                isSelected = activeType == AthkarType.MORNING,
                accentColor = Color(0xFFF59E0B),
                onClick = { viewModel.setActiveAthkarType(AthkarType.MORNING) },
                modifier = Modifier.weight(1f)
            )

            // Evening Pill
            AthkarTypeSelectorTab(
                title = "أذكار المساء",
                iconEmoji = "🌇",
                badgeText = "$eveningCompletedCount/${eveningList.size}",
                isSelected = activeType == AthkarType.EVENING,
                accentColor = VioletPurple,
                onClick = { viewModel.setActiveAthkarType(AthkarType.EVENING) },
                modifier = Modifier.weight(1f)
            )
        }

        // 2. Athkar Items List with Progress Header
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Overall Progress Summary Hero Card
            item(key = "progress_header_${activeType.name}") {
                AthkarOverallProgressCard(
                    type = activeType,
                    completedCount = completedCount,
                    totalCount = totalCount,
                    progress = overallProgress,
                    onResetAll = { viewModel.resetAllAthkar(activeType) }
                )
            }

            // List of Athkar Cards
            items(currentList, key = { it.id }) { athkarItem ->
                AthkarCardItem(
                    athkar = athkarItem,
                    onIncrement = { viewModel.incrementAthkar(athkarItem.id, activeType) },
                    onReset = { viewModel.resetAthkar(athkarItem.id, activeType) }
                )
            }
        }
    }
}

/**
 * Segmented Selector Tab Pill for Morning / Evening selection
 */
@Composable
private fun AthkarTypeSelectorTab(
    title: String,
    iconEmoji: String,
    badgeText: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            1.5.dp,
            if (isSelected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = iconEmoji, fontSize = 18.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface
                )
            }

            Surface(
                shape = CircleShape,
                color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/**
 * Hero Card displaying the overall completion progress and encouraging status
 */
@Composable
private fun AthkarOverallProgressCard(
    type: AthkarType,
    completedCount: Int,
    totalCount: Int,
    progress: Float,
    onResetAll: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 350),
        label = "overall_progress_anim"
    )

    val isAllCompleted = completedCount >= totalCount && totalCount > 0
    val progressPercent = (progress * 100).toInt()

    val gradientColors = if (type == AthkarType.MORNING) {
        listOf(Color(0xFFF59E0B), Color(0xFF10B981))
    } else {
        listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, gradientColors.first().copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("athkar_overall_progress_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            gradientColors.first().copy(alpha = 0.12f),
                            gradientColors.last().copy(alpha = 0.03f)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(56.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.fillMaxSize(),
                            color = if (isAllCompleted) EmeraldPrimaryLight else gradientColors.first(),
                            strokeWidth = 6.dp,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text(
                            text = "$progressPercent%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = if (type == AthkarType.MORNING) "ورد الصباح المبارك 🌅" else "ورد المساء السكينة 🌇",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isAllCompleted) "ما شاء الله! أتممت الورد بالكامل 🌟"
                            else "أتممت $completedCount من أصل $totalCount ذكراً",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (isAllCompleted) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isAllCompleted) EmeraldPrimaryLight else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onResetAll,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = "تصفير كل أذكار الورد",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Linear Progress Bar
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (isAllCompleted) EmeraldPrimaryLight else gradientColors.first(),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

/**
 * Individual Athkar Card item with text, virtue, animated repetition counter, and quick share
 */
@Composable
private fun AthkarCardItem(
    athkar: Athkar,
    onIncrement: () -> Unit,
    onReset: () -> Unit
) {
    val context = LocalContext.current
    val isDone = athkar.isCompleted || athkar.currentCount >= athkar.repeatCount

    val itemProgressAnim by animateFloatAsState(
        targetValue = athkar.progress,
        animationSpec = tween(durationMillis = 200),
        label = "item_progress_anim"
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) EmeraldPrimaryLight.copy(alpha = 0.08f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isDone) EmeraldPrimaryLight.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDone) 1.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("athkar_card_${athkar.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Reference, Target Badge, Action Icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (athkar.reference.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = athkar.reference,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDone) EmeraldPrimaryLight.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (athkar.repeatCount == 1) "مرة واحدة" else "يكرّر ${athkar.repeatCount} مرات",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = if (isDone) EmeraldPrimaryLight else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    // Copy Thikr
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("ذكر", "${athkar.text}\n— ${athkar.virtue}")
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "تم نسخ الذكر بنجاح", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "نسخ الذكر",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Share Thikr via WhatsApp / Chooser
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "«${athkar.text}»\n\n• الفضل: ${athkar.virtue}\n\nمشاركة من تطبيق المنوّع (تطوير عبدالمجيد الشريف)"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "مشاركة الذكر عبر"))
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "مشاركة الذكر",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Reset Single Thikr
                    if (athkar.currentCount > 0) {
                        IconButton(
                            onClick = onReset,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "تصفير العداد",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Thikr Arabic Text
            Text(
                text = athkar.text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 28.sp,
                    fontSize = 17.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Virtue / Benefit
            if (athkar.virtue.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "• الفضل: ${athkar.virtue}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Item Progress Bar
            LinearProgressIndicator(
                progress = { itemProgressAnim },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (isDone) EmeraldPrimaryLight else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Interactive Tap Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${athkar.currentCount}",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDone) EmeraldPrimaryLight else MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = " / ${athkar.repeatCount}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isDone) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "مكتمل",
                            tint = EmeraldPrimaryLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Tap Button (minimum 48dp touch target)
                Button(
                    onClick = onIncrement,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDone) EmeraldPrimaryLight else MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("tap_athkar_${athkar.id}")
                ) {
                    if (isDone) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "تم الإكمال",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    } else {
                        Text(
                            text = if (athkar.remainingCount == 1) "تسبيح (+1)" else "تسبيح (+1) • باقي ${athkar.remainingCount}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
