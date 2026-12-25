package com.avano.data.diet

import com.avano.data.local.entity.ProfileEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DietEngineTest {

    @Test
    fun `male maintain profile matches Mifflin-St Jeor`() {
        val p = ProfileEntity(
            gender = "male", age = 30, heightCm = 180, weightKg = 80,
            activity = "moderate", goal = "maintain"
        )
        val r = DietEngine.calculate(p)
        // BMR = 10*80 + 6.25*180 - 5*30 + 5 = 1780 ; TDEE = 1780*1.55 = 2759
        assertEquals(1780, r.bmr)
        assertEquals(2759, r.tdee)
        assertEquals(2759, r.calories)
        assertEquals(144, r.proteinG) // 1.8 * 80
        assertTrue(r.carbsG > 0 && r.fatG > 0)
    }

    @Test
    fun `lose goal reduces calories`() {
        val base = ProfileEntity(gender = "female", age = 25, heightCm = 165, weightKg = 60,
            activity = "light", goal = "maintain")
        val lose = base.copy(goal = "lose")
        assertTrue(DietEngine.calculate(lose).calories < DietEngine.calculate(base).calories)
    }
}
