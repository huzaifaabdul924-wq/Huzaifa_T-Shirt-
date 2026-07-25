package com.aistudio.carracing.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.carracing.ui.RaceSummaryData
import com.aistudio.carracing.ui.RacingViewModel
import com.aistudio.carracing.ui.ScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RaceSummaryScreen(
    viewModel: RacingViewModel,
    raceSummary: RaceSummaryData?
) {
    val summary = raceSummary ?: RaceSummaryData(1, 45000L, 14200L, 2400, 2500, true)

    Scaffold(
        containerColor = Color(0xFF0A0A0A)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Trophy Banner
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                if (summary.rankPosition == 1) Color(0xFFFFD700) else Color(0xFFD0BCFF),
                                Color(0xFF381E72)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (summary.rankPosition == 1) Icons.Default.EmojiEvents else Icons.Default.MilitaryTech,
                    contentDescription = "Trophy",
                    tint = Color.White,
                    modifier = Modifier.size(54.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (summary.rankPosition == 1) "VICTORY! CHAMPION" else "RACE FINISHED - P${summary.rankPosition}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFE6E1E5)
            )

            Text(
                text = "APEX RACING LEAGUE RESULTS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD0BCFF),
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Stats Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF49454F))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SummaryRow(label = "FINAL POSITION", value = "P${summary.rankPosition}", isHighlight = true)
                    HorizontalDivider(color = Color(0xFF1E293B))
                    SummaryRow(
                        label = "BEST LAP TIME",
                        value = "%.2f s".format(summary.bestLapMillis / 1000f)
                    )
                    HorizontalDivider(color = Color(0xFF1E293B))
                    SummaryRow(label = "DRIFT POINTS", value = "${summary.driftScore} pts")
                    HorizontalDivider(color = Color(0xFF1E293B))
                    SummaryRow(label = "PRIZE EARNED", value = "+${summary.coinsEarned} 🪙", isGold = true)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.navigateTo(ScreenState.HOME) },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("summary_home_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF49454F))
                ) {
                    Text(text = "MAIN MENU", fontWeight = FontWeight.Bold, color = Color(0xFFE6E1E5))
                }

                Button(
                    onClick = { viewModel.startRace() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("summary_retry_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0BCFF), contentColor = Color(0xFF381E72))
                ) {
                    Text(text = "RACE AGAIN", fontWeight = FontWeight.Black, color = Color(0xFF381E72))
                }
            }
        }
    }
}

@Composable
fun SummaryRow(
    label: String,
    value: String,
    isHighlight: Boolean = false,
    isGold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFCAC4D0))
        Text(
            text = value,
            fontSize = if (isHighlight) 18.sp else 15.sp,
            fontWeight = FontWeight.Black,
            color = when {
                isGold -> Color(0xFFFFD700)
                isHighlight -> Color(0xFFD0BCFF)
                else -> Color(0xFFE6E1E5)
            }
        )
    }
}
