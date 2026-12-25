package com.avano.data.diet

import com.avano.data.local.entity.ProfileEntity
import kotlinx.serialization.Serializable

@Serializable
data class Meal(val slot: String, val items: List<String>)

@Serializable
data class DietResult(
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val bmr: Int,
    val tdee: Int,
    val meals: List<Meal>,
    val disclaimer: String
)

/**
 * Offline nutrition estimate using the Mifflin-St Jeor equation for BMR and a
 * standard activity multiplier for TDEE. This is a general wellness estimate,
 * NOT medical or dietetic advice.
 */
object DietEngine {

    private val activityFactor = mapOf(
        "sedentary" to 1.2,
        "light" to 1.375,
        "moderate" to 1.55,
        "active" to 1.725,
        "athlete" to 1.9
    )

    fun calculate(p: ProfileEntity): DietResult {
        val bmr = when (p.gender) {
            "male" -> 10 * p.weightKg + 6.25 * p.heightCm - 5 * p.age + 5
            "female" -> 10 * p.weightKg + 6.25 * p.heightCm - 5 * p.age - 161
            else -> 10 * p.weightKg + 6.25 * p.heightCm - 5 * p.age - 78 // neutral
        }
        val factor = activityFactor[p.activity] ?: 1.55
        val tdee = (bmr * factor).toInt()

        val target = when (p.goal) {
            "lose" -> (tdee * 0.80).toInt()
            "gain" -> (tdee * 1.12).toInt()
            else -> tdee
        }

        // Simple macro split: protein 1.8 g/kg, fat 25% kcal, rest carbs.
        val proteinG = (1.8 * p.weightKg).toInt()
        val fatG = ((target * 0.25) / 9).toInt()
        val carbsG = (((target - proteinG * 4 - fatG * 9).coerceAtLeast(0)) / 4).toInt()

        val meals = listOf(
            Meal("صبحانه", listOf("تخم‌مرغ/پنیر کم‌چرب", "نان سبوس‌دار", "سبزیجات", "یک میوه")),
            Meal("میان‌وعده", listOf("ماست یونانی یا حبوبات", "مغزها (یک مشت کوچک)")),
            Meal("ناهار", listOf("منبع پروتئین (مرغ/ماهی/حبوبات)", "برنج یا نان سبوس‌دار", "سالاد فراوان + روغن زیتون")),
            Meal("عصرانه", listOf("میوه + کره‌بادام‌زمینی", "یا اسموتی")),
            Meal("شام", listOf("سبزیجات پخته + پروتئین سبک", "سوپ یا خوراک حبوبات"))
        )

        return DietResult(
            calories = target,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            bmr = bmr.toInt(),
            tdee = tdee,
            meals = meals,
            disclaimer = "این فقط یک برآورد عمومی سلامت‌محور است و جای مشاورهٔ پزشک یا متخصص تغذیه را نمی‌گیرد."
        )
    }
}
