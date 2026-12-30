package com.liferpg.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.liferpg.app.data.local.CharacterProfileEntity
import com.liferpg.app.data.local.DailyLogEntity
import com.liferpg.app.data.local.LifeRpgDao
import com.liferpg.app.domain.GameFormulas
import com.liferpg.app.domain.Gender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class LifeRpgUiState(
    val isLoading: Boolean = true,
    val profile: CharacterProfileEntity? = null,
    val todayLog: DailyLogEntity? = null,
    val statusMessage: String? = null
)

class LifeRpgViewModel(
    private val dao: LifeRpgDao
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<LifeRpgUiState> = dao.observeProfile()
        .flatMapLatest { profile ->
            if (profile == null) {
                flowOf(LifeRpgUiState(isLoading = false, profile = null, todayLog = null))
            } else {
                combine(
                    dao.observeDailyLog(profile.lastActiveDateKey),
                    _statusMessage
                ) { log, msg ->
                    LifeRpgUiState(
                        isLoading = false,
                        profile = profile,
                        todayLog = log ?: DailyLogEntity(dateKey = profile.lastActiveDateKey),
                        statusMessage = msg
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LifeRpgUiState(isLoading = true)
        )

    init {
        checkDailyRolloverIfNeeded()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun createCharacter(name: String, gender: Gender, str: Int, cha: Int, intStat: Int) {
        viewModelScope.launch {
            val todayKey = GameFormulas.getGameDateKey()
            val cleanName = name.trim().ifEmpty { if (gender == Gender.MALE) "Minh" else "Linh" }
            val profile = CharacterProfileEntity(
                id = 1,
                name = cleanName,
                gender = gender.name,
                str = str,
                cha = cha,
                intStat = intStat,
                lastActiveDateKey = todayKey
            )
            dao.saveProfile(profile)
            dao.saveDailyLog(DailyLogEntity(dateKey = todayKey))
            _statusMessage.value = "Chào mừng $cleanName bắt đầu hành trình!"
        }
    }

    fun resetCharacter() {
        viewModelScope.launch {
            dao.clearProfile()
            dao.clearDailyLogs()
        }
    }

    fun checkDailyRolloverIfNeeded() {
        viewModelScope.launch {
            val profile = dao.getProfile() ?: return@launch
            val actualTodayKey = GameFormulas.getGameDateKey()
            if (profile.lastActiveDateKey != actualTodayKey) {
                finalizeDayAndAdvance(profile, nextDateKey = actualTodayKey)
            }
        }
    }

    /**
     * Nút test thủ công sang ngày mới để kiểm thử hệ thống Streak & Freeze ngay trên điện thoại.
     */
    fun simulateEndDay() {
        viewModelScope.launch {
            val profile = dao.getProfile() ?: return@launch
            val nextKey = "SIM_DAY_${profile.dayCount + 1}"
            finalizeDayAndAdvance(profile, nextDateKey = nextKey)
        }
    }

    private suspend fun finalizeDayAndAdvance(
        profile: CharacterProfileEntity,
        nextDateKey: String
    ) {
        val log = dao.getDailyLog(profile.lastActiveDateKey)
            ?: DailyLogEntity(dateKey = profile.lastActiveDateKey)

        val walkOk = log.steps >= 3000
        val sleepOk = log.sleepBed || log.sleepWake
        val mealCount = listOf(log.mealBreakfast, log.mealLunch, log.mealDinner).count { it }
        val mealOk = mealCount >= 2
        val metGroups = listOf(walkOk, sleepOk, mealOk).count { it }

        var newTotalStreak = profile.totalStreak
        var newFreeze = profile.freezeCards
        val message: String

        if (metGroups >= 2) {
            newTotalStreak += 1
            if (newTotalStreak % 7 == 0 && newFreeze < 2) {
                newFreeze += 1
                message = "🔥 Streak $newTotalStreak ngày! Nhận +1 Thẻ Đóng băng."
            } else {
                message = "🔥 Sang ngày ${profile.dayCount + 1}! Chuỗi hiện tại: $newTotalStreak ngày."
            }
        } else {
            if (newTotalStreak > 0 && newFreeze > 0) {
                newFreeze -= 1
                message = "❄️ Đã tự dùng 1 Thẻ Đóng băng để giữ Streak $newTotalStreak ngày."
            } else {
                newTotalStreak = 0
                message = "⚠️ Đứt chuỗi Streak (Soft Reset: chỉ số giữ nguyên 100%)."
            }
        }

        val updatedProfile = profile.copy(
            totalStreak = newTotalStreak,
            walkStreak = if (walkOk) profile.walkStreak + 1 else 0,
            sleepStreak = if (sleepOk) profile.sleepStreak + 1 else 0,
            mealStreak = if (mealOk) profile.mealStreak + 1 else 0,
            freezeCards = newFreeze,
            moodTired = (!sleepOk && mealCount < 2),
            dayCount = profile.dayCount + 1,
            lastActiveDateKey = nextDateKey
        )
        dao.saveProfile(updatedProfile)
        dao.saveDailyLog(DailyLogEntity(dateKey = nextDateKey))
        _statusMessage.value = message
    }

    /**
     * Nhận dữ liệu bước chân từ cảm biến phần cứng TYPE_STEP_COUNTER.
     */
    fun onHardwareStepReading(cumulativeSinceBoot: Float) {
        viewModelScope.launch {
            val profile = dao.getProfile() ?: return@launch
            val log = dao.getDailyLog(profile.lastActiveDateKey)
                ?: DailyLogEntity(dateKey = profile.lastActiveDateKey)

            val baseline = if (log.sensorBaseline < 0f || cumulativeSinceBoot < log.sensorBaseline) {
                cumulativeSinceBoot
            } else {
                log.sensorBaseline
            }
            val sensorStepsToday = (cumulativeSinceBoot - baseline).toInt().coerceAtLeast(0)
            val updatedSteps = maxOf(log.steps, sensorStepsToday)

            applyStepsUpdate(profile, log.copy(sensorBaseline = baseline), updatedSteps)
        }
    }

    /**
     * Nút giả lập bước chân (+1.000 bước) dành cho lúc test trên Emulator.
     */
    fun addSimulatedSteps(delta: Int) {
        viewModelScope.launch {
            val profile = dao.getProfile() ?: return@launch
            val log = dao.getDailyLog(profile.lastActiveDateKey)
                ?: DailyLogEntity(dateKey = profile.lastActiveDateKey)
            val target = (log.steps + delta).coerceAtMost(12_000)
            applyStepsUpdate(profile, log, target)
        }
    }

    private suspend fun applyStepsUpdate(
        profile: CharacterProfileEntity,
        log: DailyLogEntity,
        newSteps: Int
    ) {
        var curProfile = profile
        var curLog = log.copy(steps = newSteps)
        var gainedText = ""

        if (newSteps >= 2000 && !curLog.hit2k) {
            curLog = curLog.copy(hit2k = true)
            curProfile = grantRewards(curProfile, strExp = 3, charExp = 20)
            gainedText = "👟 Đạt 2.000 bước (+3 STR EXP)"
        }
        if (newSteps >= 5000 && !curLog.hit5k) {
            curLog = curLog.copy(hit5k = true)
            curProfile = grantRewards(curProfile, strExp = 5, chaExp = 2, charExp = 40)
            gainedText = "👟 Đạt 5.000 bước (+5 STR, +2 CHA EXP)"
        }
        if (newSteps >= 8000 && !curLog.hit8k) {
            curLog = curLog.copy(hit8k = true)
            curProfile = grantRewards(curProfile, strExp = 7, chaExp = 3, charExp = 60)
            gainedText = "👟 Đạt 8.000 bước (+7 STR, +3 CHA EXP)"
        }
        if (newSteps >= 10000 && !curLog.hit10k) {
            curLog = curLog.copy(hit10k = true)
            curProfile = grantRewards(curProfile, strExp = 5, charExp = 30)
            gainedText = "🏆 Đạt trần 10.000 bước hôm nay!"
        }

        dao.saveProfile(curProfile)
        dao.saveDailyLog(curLog)
        if (gainedText.isNotEmpty()) {
            _statusMessage.value = gainedText
        }
    }

    fun checkInSleepBed() {
        viewModelScope.launch {
            val profile = dao.getProfile() ?: return@launch
            val log = dao.getDailyLog(profile.lastActiveDateKey)
                ?: DailyLogEntity(dateKey = profile.lastActiveDateKey)
            if (log.sleepBed) return@launch

            var p = grantRewards(profile, chaExp = 10, strExp = 3, charExp = 50)
            var l = log.copy(sleepBed = true)
            if (l.sleepWake && !l.sleepBonusClaimed) {
                l = l.copy(sleepBonusClaimed = true)
                p = grantRewards(p, chaExp = 5)
            }
            dao.saveProfile(p)
            dao.saveDailyLog(l)
            _statusMessage.value = "🌙 Đã check-in đi ngủ đúng giờ (+10 CHA EXP)"
        }
    }

    fun checkInSleepWake() {
        viewModelScope.launch {
            val profile = dao.getProfile() ?: return@launch
            val log = dao.getDailyLog(profile.lastActiveDateKey)
                ?: DailyLogEntity(dateKey = profile.lastActiveDateKey)
            if (log.sleepWake) return@launch

            var p = grantRewards(profile, chaExp = 10, strExp = 5, charExp = 50)
            var l = log.copy(sleepWake = true)
            if (l.sleepBed && !l.sleepBonusClaimed) {
                l = l.copy(sleepBonusClaimed = true)
                p = grantRewards(p, chaExp = 5)
            }
            dao.saveProfile(p)
            dao.saveDailyLog(l)
            _statusMessage.value = "☀️ Đã check-in thức dậy đúng giờ (+10 CHA EXP)"
        }
    }

    fun checkInMeal(mealIndex: Int) {
        viewModelScope.launch {
            val profile = dao.getProfile() ?: return@launch
            val log = dao.getDailyLog(profile.lastActiveDateKey)
                ?: DailyLogEntity(dateKey = profile.lastActiveDateKey)

            val alreadyDone = when (mealIndex) {
                0 -> log.mealBreakfast
                1 -> log.mealLunch
                else -> log.mealDinner
            }
            if (alreadyDone) return@launch

            var l = when (mealIndex) {
                0 -> log.copy(mealBreakfast = true)
                1 -> log.copy(mealLunch = true)
                else -> log.copy(mealDinner = true)
            }
            var p = grantRewards(profile, chaExp = 4, strExp = 4, charExp = 25)

            if (l.mealBreakfast && l.mealLunch && l.mealDinner && !l.mealBonusClaimed) {
                l = l.copy(mealBonusClaimed = true)
                p = grantRewards(p, chaExp = 3, strExp = 3, charExp = 15)
                _statusMessage.value = "🥗 Đủ 3 bữa đúng giờ! Nhận thêm thưởng Bonus."
            } else {
                _statusMessage.value = "🥗 Check-in bữa ăn thành công (+4 CHA, +4 STR EXP)"
            }
            dao.saveProfile(p)
            dao.saveDailyLog(l)
        }
    }

    fun completeDemoFocusSession() {
        viewModelScope.launch {
            val profile = dao.getProfile() ?: return@launch
            val log = dao.getDailyLog(profile.lastActiveDateKey)
                ?: DailyLogEntity(dateKey = profile.lastActiveDateKey)

            if (log.focusSessionsToday >= 3 || log.intExpToday >= 25) {
                _statusMessage.value = "🧠 Đã đạt trần +25 INT EXP hôm nay!"
                return@launch
            }
            val gain = minOf(8, 25 - log.intExpToday)
            val p = grantRewards(profile, intExp = gain, charExp = 40)
            val l = log.copy(
                focusSessionsToday = log.focusSessionsToday + 1,
                intExpToday = log.intExpToday + gain
            )
            dao.saveProfile(p)
            dao.saveDailyLog(l)
            _statusMessage.value = "🧠 Hoàn thành phiên Focus 25p (+$gain INT EXP)"
        }
    }

    fun allocateFreePoint(statKey: String) {
        viewModelScope.launch {
            val p = dao.getProfile() ?: return@launch
            if (p.freePoints <= 0) return@launch
            val updated = when (statKey) {
                "STR" -> p.copy(str = p.str + 1, freePoints = p.freePoints - 1)
                "CHA" -> p.copy(cha = p.cha + 1, freePoints = p.freePoints - 1)
                else -> p.copy(intStat = p.intStat + 1, freePoints = p.freePoints - 1)
            }
            dao.saveProfile(updated)
        }
    }

    private fun grantRewards(
        profile: CharacterProfileEntity,
        strExp: Int = 0,
        chaExp: Int = 0,
        intExp: Int = 0,
        charExp: Int = 0
    ): CharacterProfileEntity {
        val mult = GameFormulas.getStreakMultiplier(profile.totalStreak)

        fun applySub(currentStat: Int, currentSub: Int, raw: Int): Pair<Int, Int> {
            if (raw <= 0) return currentStat to currentSub
            var stat = currentStat
            var sub = currentSub + (raw * mult).roundToInt()
            while (sub >= 10) {
                sub -= 10
                stat += 1
            }
            return stat to sub
        }

        val (newStr, newStrSub) = applySub(profile.str, profile.strSubExp, strExp)
        val (newCha, newChaSub) = applySub(profile.cha, profile.chaSubExp, chaExp)
        val (newInt, newIntSub) = applySub(profile.intStat, profile.intSubExp, intExp)

        var lv = profile.level
        var exp = profile.exp + (charExp * mult).roundToInt()
        var freePts = profile.freePoints

        while (lv < 100 && exp >= GameFormulas.expNeededForLevel(lv)) {
            exp -= GameFormulas.expNeededForLevel(lv)
            lv += 1
            freePts += 2
            _statusMessage.value = "🎉 Lên cấp Lv.$lv! Nhận +2 Điểm Tiềm năng."
        }

        return profile.copy(
            level = lv,
            exp = exp,
            freePoints = freePts,
            str = newStr,
            cha = newCha,
            intStat = newInt,
            strSubExp = newStrSub,
            chaSubExp = newChaSub,
            intSubExp = newIntSub
        )
    }

    class Factory(private val dao: LifeRpgDao) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LifeRpgViewModel(dao) as T
        }
    }
}
