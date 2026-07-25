package com.aistudio.carracing.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.carracing.data.db.UserStatsEntity
import com.aistudio.carracing.data.db.VehicleEntity
import com.aistudio.carracing.data.repository.PartType
import com.aistudio.carracing.model.VehiclePresets
import com.aistudio.carracing.model.VehicleSpec
import com.aistudio.carracing.ui.RacingViewModel
import com.aistudio.carracing.ui.ScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarageScreen(
    viewModel: RacingViewModel,
    userStats: UserStatsEntity,
    selectedVehicleSpec: VehicleSpec,
    selectedVehicleEntity: VehicleEntity?,
    allVehicles: List<VehicleEntity>
) {
    val scrollState = rememberScrollState()

    var primaryColor by remember(selectedVehicleEntity) {
        mutableStateOf(selectedVehicleEntity?.primaryColorHex?.let { Color(it.toInt()) } ?: selectedVehicleSpec.defaultPrimaryColor)
    }
    var accentColor by remember(selectedVehicleEntity) {
        mutableStateOf(selectedVehicleEntity?.accentColorHex?.let { Color(it.toInt()) } ?: selectedVehicleSpec.defaultAccentColor)
    }
    var rimColor by remember(selectedVehicleEntity) {
        mutableStateOf(selectedVehicleEntity?.rimColorHex?.let { Color(it.toInt()) } ?: Color.LightGray)
    }
    var underglowColor by remember(selectedVehicleEntity) {
        mutableStateOf(selectedVehicleEntity?.underglowColorHex?.let { Color(it.toInt()) } ?: Color(0xFF00E5FF))
    }
    var isUnderglowEnabled by remember(selectedVehicleEntity) {
        mutableStateOf(selectedVehicleEntity?.isUnderglowEnabled ?: true)
    }
    var selectedSpoilerIndex by remember(selectedVehicleEntity) {
        mutableStateOf(selectedVehicleEntity?.spoilerIndex ?: 1)
    }

    val colorOptions = listOf(
        Color(0xFFDC2626), // Crimson Red
        Color(0xFF2563EB), // Deep Blue
        Color(0xFF00E5FF), // Electric Cyan
        Color(0xFF8B5CF6), // Midnight Purple
        Color(0xFF10B981), // Neon Emerald
        Color(0xFFF59E0B), // Gold Amber
        Color(0xFFEC4899), // Hot Pink
        Color(0xFF1E293B)  // Matte Obsidian
    )

    val isUnlocked = selectedVehicleEntity?.isUnlocked ?: selectedVehicleSpec.isDefaultUnlocked

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "CUSTOM GARAGE & TUNING",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateTo(ScreenState.HOME) },
                        modifier = Modifier.testTag("garage_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF2B2930),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = "Coins",
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "${userStats.coins}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFFE6E1E5)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0A0A))
            )
        },
        containerColor = Color(0xFF0A0A0A)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp)
        ) {
            // 1. Vehicle Preview Canvas Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                        )
                    )
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(Color(0xFF00E5FF).copy(alpha = 0.4f), Color.Transparent)
                        ),
                        RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Interactive Top-Down / 3/4 Vehicle Canvas Preview
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cX = size.width / 2f
                    val cY = size.height / 2f

                    // Draw Underglow Neon if enabled
                    if (isUnderglowEnabled) {
                        drawCircle(
                            color = underglowColor.copy(alpha = 0.4f),
                            radius = 95f,
                            center = Offset(cX, cY)
                        )
                    }

                    // Draw Shadow
                    drawOval(
                        color = Color(0x66000000),
                        topLeft = Offset(cX - 90f, cY + 40f),
                        size = Size(180f, 25f)
                    )

                    // Draw Car Body Shape (Top-down high performance aero chassis)
                    val carWidth = 140f
                    val carHeight = 70f
                    val carRect = Offset(cX - carWidth / 2f, cY - carHeight / 2f)

                    // Wheels
                    val wheelColor = rimColor
                    val wW = 28f
                    val wH = 14f
                    // Front Left & Right
                    drawRoundRect(wheelColor, Offset(cX + 30f, cY - carHeight / 2f - 6f), Size(wW, wH), CornerRadius(4f))
                    drawRoundRect(wheelColor, Offset(cX + 30f, cY + carHeight / 2f - 8f), Size(wW, wH), CornerRadius(4f))
                    // Rear Left & Right
                    drawRoundRect(wheelColor, Offset(cX - 55f, cY - carHeight / 2f - 6f), Size(wW, wH), CornerRadius(4f))
                    drawRoundRect(wheelColor, Offset(cX - 55f, cY + carHeight / 2f - 8f), Size(wW, wH), CornerRadius(4f))

                    // Primary Body Chassis
                    val bodyPath = Path().apply {
                        moveTo(cX + 65f, cY) // Nose tip
                        cubicTo(cX + 55f, cY - 30f, cX + 20f, cY - 32f, cX - 40f, cY - 32f) // Top edge
                        lineTo(cX - 65f, cY - 25f) // Rear left wing
                        lineTo(cX - 65f, cY + 25f) // Rear right wing
                        cubicTo(cX - 40f, cY + 32f, cX + 20f, cY + 32f, cX + 65f, cY) // Bottom edge
                        close()
                    }
                    drawPath(path = bodyPath, color = primaryColor)

                    // Accent Racing Stripe
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(cX - 55f, cY - 6f),
                        size = Size(115f, 12f),
                        cornerRadius = CornerRadius(4f)
                    )

                    // Glass Windshield Roof Dome
                    drawOval(
                        color = Color(0xDD0F172A),
                        topLeft = Offset(cX - 20f, cY - 18f),
                        size = Size(50f, 36f)
                    )

                    // Spoiler Attachment
                    if (selectedSpoilerIndex > 0) {
                        drawRect(
                            color = Color(0xFF020617),
                            topLeft = Offset(cX - 72f, cY - 28f),
                            size = Size(10f, 56f)
                        )
                    }
                }

                // Car Spec Header Info
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = selectedVehicleSpec.name.uppercase(),
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Text(
                        text = selectedVehicleSpec.category,
                        fontSize = 12.sp,
                        color = Color(0xFF00E5FF)
                    )
                }
            }

            // 2. Vehicle Selector Carousel
            Text(
                text = "VEHICLE FLEET",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF94A3B8),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                letterSpacing = 1.sp
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(VehiclePresets.ALL_VEHICLES) { spec ->
                    val isSelected = selectedVehicleSpec.id == spec.id
                    val entity = allVehicles.find { it.vehicleId == spec.id }
                    val unlocked = entity?.isUnlocked ?: spec.isDefaultUnlocked

                    Card(
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { viewModel.selectVehicleForGarage(spec.id) }
                            .testTag("vehicle_select_${spec.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF1E293B) else Color(0xFF161B26)
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF00E5FF)) else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = spec.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            if (!unlocked) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = Color(0xFFF59E0B),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${spec.unlockPriceCoins} Coins",
                                        fontSize = 12.sp,
                                        color = Color(0xFFF59E0B),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Text(
                                    text = "UNLOCKED",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Unlock Vehicle CTA
            if (!isUnlocked) {
                Button(
                    onClick = { viewModel.unlockVehicle(selectedVehicleSpec) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(50.dp)
                        .testTag("unlock_vehicle_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(imageVector = Icons.Default.LockOpen, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "UNLOCK FOR ${selectedVehicleSpec.unlockPriceCoins} COINS",
                        color = Color.Black,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 3. Customization Palette (Primary, Accent, Rims)
            Text(
                text = "BODY & LIIVERY COLOR",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF94A3B8),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                letterSpacing = 1.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                colorOptions.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (primaryColor == color) 3.dp else 1.dp,
                                color = if (primaryColor == color) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable {
                                primaryColor = color
                                viewModel.updateVehicleCustomization(
                                    primaryColor, accentColor, rimColor, underglowColor, isUnderglowEnabled, selectedSpoilerIndex
                                )
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Underglow Toggle
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161B26))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFF00E5FF))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = "Neon Underglow Light", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Switch(
                        checked = isUnderglowEnabled,
                        onCheckedChange = {
                            isUnderglowEnabled = it
                            viewModel.updateVehicleCustomization(
                                primaryColor, accentColor, rimColor, underglowColor, isUnderglowEnabled, selectedSpoilerIndex
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Performance Tuning Upgrades Bay
            Text(
                text = "PERFORMANCE TUNING BAY",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF94A3B8),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                letterSpacing = 1.sp
            )

            val engineLvl = selectedVehicleEntity?.engineLevel ?: 1
            val handlingLvl = selectedVehicleEntity?.handlingLevel ?: 1
            val brakeLvl = selectedVehicleEntity?.brakeLevel ?: 1
            val nitroLvl = selectedVehicleEntity?.nitroLevel ?: 1

            UpgradeBarItem(
                title = "Engine Power & Top Speed",
                level = engineLvl,
                maxLevel = 5,
                costCoins = engineLvl * 1200,
                onUpgrade = { viewModel.upgradePart(PartType.ENGINE, engineLvl * 1200) }
            )
            UpgradeBarItem(
                title = "Handling & Tire Grip",
                level = handlingLvl,
                maxLevel = 5,
                costCoins = handlingLvl * 1000,
                onUpgrade = { viewModel.upgradePart(PartType.HANDLING, handlingLvl * 1000) }
            )
            UpgradeBarItem(
                title = "Brake Power & Drift Control",
                level = brakeLvl,
                maxLevel = 5,
                costCoins = brakeLvl * 800,
                onUpgrade = { viewModel.upgradePart(PartType.BRAKES, brakeLvl * 800) }
            )
            UpgradeBarItem(
                title = "Nitro Boost System",
                level = nitroLvl,
                maxLevel = 5,
                costCoins = nitroLvl * 1500,
                onUpgrade = { viewModel.upgradePart(PartType.NITRO, nitroLvl * 1500) }
            )
        }
    }
}

@Composable
fun UpgradeBarItem(
    title: String,
    level: Int,
    maxLevel: Int,
    costCoins: Int,
    onUpgrade: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161B26))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 1..maxLevel) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (i <= level) Color(0xFF00E5FF) else Color(0xFF334155))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            if (level < maxLevel) {
                Button(
                    onClick = onUpgrade,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    modifier = Modifier.testTag("upgrade_button_${title.take(6)}")
                ) {
                    Text(text = "UP +$costCoins", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                }
            } else {
                Surface(
                    color = Color(0xFF10B981).copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "MAXED",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
