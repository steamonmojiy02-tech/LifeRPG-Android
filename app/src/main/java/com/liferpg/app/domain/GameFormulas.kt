package com.liferpg.app.domain

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

enum class Gender(val label: String) {
    MALE("Nam"),
    FEMALE("Nữ")
}

data class StatRank(val code: String, val label: String)

data class RolledStats(val str: Int, val cha: Int, val intStat: Int) {
    val total: Int get() = str + cha + intStat
}

object GameFormulas {
    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    /**
     * Mốc chốt ngày lúc 04:00 sáng theo GDD để tránh đi ngủ sau 00:00 bị nhảy nhầm ngày mới.
     */
    fun getGameDateKey(now: LocalDateTime = LocalDateTime.now()): String {
        val effectiveDate = if (now.hour < 4) now.toLocalDate().minusDays(1) else now.toLocalDate()
        return effectiveDate.format(dateFormatter)
    }

    /**
     * Công thức EXP cần để lên cấp tiếp theo (từ cấp L lên L+1): round(100 * L^1.45)
     */
    fun expNeededForLevel(level: Int): Int {
        return (100.0 * level.coerceAtLeast(1).toDouble().pow(1.45)).roundToInt()
    }

    fun getStatRank(value: Int): StatRank = when {
        value <= 20 -> StatRank("E", "Khởi đầu")
        value <= 50 -> StatRank("D", "Phổ thông")
        value <= 100 -> StatRank("C", "Nổi bật")
        value <= 200 -> StatRank("B", "Ưu tú")
        value <= 350 -> StatRank("A", "Xuất chúng")
        else -> StatRank("S", "Huyền thoại")
    }

    /**
     * 4 giai đoạn tiến hóa ngoại hình theo chỉ số:
     * GĐ 1: 1–25 | GĐ 2: 26–75 | GĐ 3: 76–150 | GĐ 4: 151+
     */
    fun getEvoStage(value: Int): Int = when {
        value <= 25 -> 1
        value <= 75 -> 2
        value <= 150 -> 3
        else -> 4
    }

    fun getNextEvoThreshold(value: Int): Int? = when {
        value <= 25 -> 26
        value <= 75 -> 76
        value <= 150 -> 151
        else -> null
    }

    fun getStreakMultiplier(streak: Int): Double = when {
        streak >= 30 -> 1.5
        streak >= 14 -> 1.4
        streak >= 7 -> 1.25
        streak >= 3 -> 1.1
        else -> 1.0
    }

    fun getCharacterTitle(level: Int, streak: Int): String = when {
        streak >= 30 -> "Kỷ luật sắt"
        level >= 30 -> "Bậc thầy lối sống"
        level >= 20 -> "Hình mẫu lý tưởng"
        level >= 10 -> "Người rèn luyện"
        streak >= 3 -> "Khởi nhịp"
        else -> "Tân binh"
    }

    /**
     * Roll 3 chỉ số ngẫu nhiên 1–20.
     * Nếu balanced = true: ràng buộc tổng trong khoảng 25–40.
     */
    fun rollInitialStats(balanced: Boolean): RolledStats {
        if (!balanced) {
            return RolledStats(
                str = Random.nextInt(1, 21),
                cha = Random.nextInt(1, 21),
                intStat = Random.nextInt(1, 21)
            )
        }
        repeat(200) {
            val s = Random.nextInt(1, 21)
            val c = Random.nextInt(1, 21)
            val i = Random.nextInt(1, 21)
            if (s + c + i in 25..40) {
                return RolledStats(s, c, i)
            }
        }
        return RolledStats(11, 11, 10)
    }
}
