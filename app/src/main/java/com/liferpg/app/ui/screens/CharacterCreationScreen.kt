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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liferpg.app.domain.GameFormulas
import com.liferpg.app.domain.Gender
import com.liferpg.app.ui.components.ModularAvatarCanvas
import com.liferpg.app.ui.theme.AmberGold
import com.liferpg.app.ui.theme.ChaPink
import com.liferpg.app.ui.theme.IntCyan
import com.liferpg.app.ui.theme.SlateBg
import com.liferpg.app.ui.theme.SlateBorder
import com.liferpg.app.ui.theme.SlateCard
import com.liferpg.app.ui.theme.StrOrange
import com.liferpg.app.ui.theme.VioletPrimary

@Composable
fun CharacterCreationScreen(
    onStartGame: (name: String, gender: Gender, str: Int, cha: Int, intStat: Int) -> Unit
) {
    var name by remember { mutableStateOf("Minh") }
    var gender by remember { mutableStateOf(Gender.MALE) }
    var balancedMode by remember { mutableStateOf(true) }
    var rollsLeft by remember { mutableIntStateOf(3) }
    var rolled by remember { mutableStateOf(GameFormulas.rollInitialStats(balanced = true)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Tạo Nhân Vật Khởi Đầu",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = "Chọn giới tính & quay 3 chỉ số (1–20)",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8)
        )

        Spacer(Modifier.height(20.dp))

        ModularAvatarCanvas(
            gender = gender,
            str = rolled.str,
            cha = rolled.cha,
            intStat = rolled.intStat,
            level = 1,
            moodTired = false,
            size = 180.dp
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 20) name = it },
            label = { Text("Tên nhân vật") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilterChip(
                selected = gender == Gender.MALE,
                onClick = {
                    gender = Gender.MALE
                    if (name == "Linh") name = "Minh"
                },
                label = { Text("♂ Nam") },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = gender == Gender.FEMALE,
                onClick = {
                    gender = Gender.FEMALE
                    if (name == "Minh") name = "Linh"
                },
                label = { Text("♀ Nữ") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = balancedMode,
                onClick = {
                    balancedMode = true
                    rollsLeft = 3
                    rolled = GameFormulas.rollInitialStats(true)
                },
                label = { Text("Cân bằng (25–40)", fontSize = 12.sp) },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = !balancedMode,
                onClick = {
                    balancedMode = false
                    rolled = GameFormulas.rollInitialStats(false)
                },
                label = { Text("Tự do (3–60)", fontSize = 12.sp) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateCard, RoundedCornerShape(18.dp))
                .border(1.dp, SlateBorder, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tổng chỉ số: ${rolled.total}",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 13.sp
                )
                Text(
                    text = if (balancedMode) "Còn $rollsLeft/3 lượt Roll" else "Roll không giới hạn",
                    color = AmberGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RollStatBox("Sức mạnh", rolled.str, StrOrange, Modifier.weight(1f))
                RollStatBox("Nhan sắc", rolled.cha, ChaPink, Modifier.weight(1f))
                RollStatBox("Trí tuệ", rolled.intStat, IntCyan, Modifier.weight(1f))
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (!balancedMode || rollsLeft > 0) {
                            if (balancedMode) rollsLeft -= 1
                            rolled = GameFormulas.rollInitialStats(balancedMode)
                        }
                    },
                    enabled = !balancedMode || rollsLeft > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("🎲 Quay lại")
                }

                Button(
                    onClick = { onStartGame(name, gender, rolled.str, rolled.cha, rolled.intStat) },
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Text("Bắt đầu →", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RollStatBox(label: String, value: Int, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(SlateBg, RoundedCornerShape(12.dp))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, fontSize = 11.sp, color = accent, fontWeight = FontWeight.SemiBold)
        Text(text = "$value", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
    }
}
