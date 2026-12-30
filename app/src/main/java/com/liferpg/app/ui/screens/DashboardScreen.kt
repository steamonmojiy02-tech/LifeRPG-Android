package com.liferpg.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liferpg.app.data.local.CharacterProfileEntity
import com.liferpg.app.data.local.DailyLogEntity
import com.liferpg.app.domain.GameFormulas
import com.liferpg.app.domain.Gender
import com.liferpg.app.ui.components.ModularAvatarCanvas
import com.liferpg.app.ui.theme.AmberGold
import com.liferpg.app.ui.theme.ChaPink
import com.liferpg.app.ui.theme.EmeraldOk
import com.liferpg.app.ui.theme.IntCyan
import com.liferpg.app.ui.theme.SlateBg
import com.liferpg.app.ui.theme.SlateBorder
import com.liferpg.app.ui.theme.SlateCard
import com.liferpg.app.ui.theme.StrOrange
import com.liferpg.app.ui.theme.VioletPrimary

@Composable
fun DashboardScreen(
    profile: CharacterProfileEntity,
    todayLog: DailyLogEntity,
    hasStepSensor: Boolean,
    statusMessage: String?,
    onAllocatePoint: (String) -> Unit,
    onAddSimulatedSteps: (Int) -> Unit,
    onCheckSleepBed: () -> Unit,
    onCheckSleepWake: () -> Unit,
    onCheckMeal: (Int) -> Unit,
    onCompleteFocus: () -> Unit,
    onSimulateEndDay: () -> Unit,
    onResetCharacter: () -> Unit
) {
    val needExp = GameFormulas.expNeededForLevel(profile.level)
    val mult = GameFormulas.getStreakMultiplier(profile.totalStreak)
    val gender = if (profile.gender == Gender.FEMALE.name) Gender.FEMALE else Gender.MALE
    val title = GameFormulas.getCharacterTitle(profile.level, profile.totalStreak)

    val walkOk = todayLog.steps >= 3000
    val sleepOk = todayLog.sleepBed || todayLog.sleepWake
    val mealCount = listOf(todayLog.mealBreakfast, todayLog.mealLunch, todayLog.mealDinner).count { it }
    val mealOk = mealCount >= 2
    val metGroups = listOf(walkOk, sleepOk, mealOk).count { it }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateCard, RoundedCornerShape(18.dp))
                .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${profile.name} · Lv.${profile.level} ($title)",
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontSize = 16.sp
                )
                Text(
                    text = "Ngày ${profile.dayCount} · 🔥 ${profile.totalStreak} ngày (×$mult) · ❄️ ${profile.freezeCards}/2",
                    color = AmberGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (profile.exp.toFloat() / needExp.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = VioletPrimary,
                    trackColor = SlateBg
                )
                Text(
                    text = "${profile.exp} / $needExp EXP",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }
            TextButton(onClick = onResetCharacter) {
                Text("Tạo lại", color = Color(0xFFFDA4AF), fontSize = 12.sp)
            }
        }

        // Toast-like inline feedback banner
        if (!statusMessage.isNullOrBlank()) {
            Text(
                text = statusMessage,
                color = Color(0xFFA7F3D0),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF064E3B), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        // Avatar & Stage Overview
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateCard, RoundedCornerShape(20.dp))
                .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Ngoại hình 5 lớp", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                Text(
                    text = if (profile.moodTired) "😴 Hơi uể oải" else "😊 Đầy năng lượng",
                    color = if (profile.moodTired) AmberGold else EmeraldOk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
            ModularAvatarCanvas(
                gender = gender,
                str = profile.str,
                cha = profile.cha,
                intStat = profile.intStat,
                level = profile.level,
                moodTired = profile.moodTired,
                size = 190.dp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "STR GĐ${GameFormulas.getEvoStage(profile.str)} · CHA GĐ${GameFormulas.getEvoStage(profile.cha)} · INT GĐ${GameFormulas.getEvoStage(profile.intStat)}",
                fontSize = 12.sp,
                color = Color(0xFFCBD5E1),
                fontWeight = FontWeight.Medium
            )
        }

        // 3 Core Stats
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateCard, RoundedCornerShape(20.dp))
                .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Chỉ số nhân vật", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                if (profile.freePoints > 0) {
                    Text(
                        text = "✨ Còn ${profile.freePoints} điểm tiềm năng",
                        color = VioletPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
            StatRow("💪 Sức mạnh (STR)", profile.str, profile.strSubExp, StrOrange, profile.freePoints > 0) {
                onAllocatePoint("STR")
            }
            StatRow("✨ Nhan sắc (CHA)", profile.cha, profile.chaSubExp, ChaPink, profile.freePoints > 0) {
                onAllocatePoint("CHA")
            }
            StatRow("🧠 Trí tuệ (INT)", profile.intStat, profile.intSubExp, IntCyan, profile.freePoints > 0) {
                onAllocatePoint("INT")
            }
        }

        // Walking Card (Hardware Step Counter + Test Button)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateCard, RoundedCornerShape(20.dp))
                .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("👟 Đi bộ hôm nay", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                Text(
                    text = "${todayLog.steps} / 10.000 bước",
                    color = StrOrange,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (todayLog.steps / 10_000f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = StrOrange,
                trackColor = SlateBg
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (hasStepSensor) {
                    "Cảm biến đếm bước phần cứng đang bật (tự động cộng mốc 2k / 5k / 8k / 10k)."
                } else {
                    "Thiết bị/Emulator chưa có cảm biến đếm bước — dùng nút bên dưới để test."
                },
                fontSize = 11.sp,
                color = Color(0xFF94A3B8)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onAddSimulatedSteps(1000) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+1.000 bước (Test nhanh)", color = StrOrange)
            }
        }

        // Sleep & Meals Check-in
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateCard, RoundedCornerShape(20.dp))
                .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("🌙 Ngủ & 🥗 Ăn uống đúng giờ", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCheckSleepBed,
                    enabled = !todayLog.sleepBed,
                    colors = ButtonDefaults.buttonColors(containerColor = ChaPink),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (todayLog.sleepBed) "✅ Đã ngủ" else "Ngủ <23h", fontSize = 12.sp)
                }
                Button(
                    onClick = onCheckSleepWake,
                    enabled = !todayLog.sleepWake,
                    colors = ButtonDefaults.buttonColors(containerColor = ChaPink),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (todayLog.sleepWake) "✅ Đã dậy" else "Dậy <7h30", fontSize = 12.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealButton("Sáng", todayLog.mealBreakfast, Modifier.weight(1f)) { onCheckMeal(0) }
                MealButton("Trưa", todayLog.mealLunch, Modifier.weight(1f)) { onCheckMeal(1) }
                MealButton("Tối", todayLog.mealDinner, Modifier.weight(1f)) { onCheckMeal(2) }
            }
        }

        // Phase 2 INT Placeholder / Demo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateCard, RoundedCornerShape(18.dp))
                .border(1.dp, IntCyan.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("🧠 Trí tuệ (Giai đoạn 2)", fontWeight = FontWeight.Bold, color = IntCyan, fontSize = 13.sp)
                Text(
                    text = "Hôm nay: ${todayLog.intExpToday}/25 INT EXP · ${todayLog.focusSessionsToday}/3 phiên",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onCompleteFocus,
                colors = ButtonDefaults.buttonColors(containerColor = IntCyan)
            ) {
                Text("Focus 25p", color = Color(0xFF020617), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Streak Summary & End Day (Test)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateCard, RoundedCornerShape(20.dp))
                .border(1.dp, VioletPrimary.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Text(
                text = "Giữ Streak hôm nay: $metGroups / 3 nhóm ${if (metGroups >= 2) "(Đạt chuẩn!)" else "(Cần ≥2)"}",
                color = if (metGroups >= 2) EmeraldOk else AmberGold,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onSimulateEndDay,
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("🌙 Chốt ngày & Sang ngày mới (Test Streak)", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StatRow(
    label: String,
    value: Int,
    subExp: Int,
    accent: Color,
    canAllocate: Boolean,
    onAllocate: () -> Unit
) {
    val rank = GameFormulas.getStatRank(value)
    val nextEvo = GameFormulas.getNextEvoThreshold(value)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlateBg, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("$label · Hạng ${rank.code}", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    text = if (nextEvo != null) "Mốc tiến hóa tiếp: $nextEvo điểm" else "Đã đạt mốc tiến hóa tối đa",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$value", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                if (canAllocate) {
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onAllocate,
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                    ) {
                        Text("+1", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (subExp / 10f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = accent,
            trackColor = SlateCard
        )
    }
}

@Composable
private fun MealButton(label: String, done: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !done,
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOk),
        modifier = modifier
    ) {
        Text(if (done) "✅ $label" else label, fontSize = 12.sp)
    }
}
