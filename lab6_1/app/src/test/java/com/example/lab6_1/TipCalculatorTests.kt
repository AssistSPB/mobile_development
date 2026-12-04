package com.example.lab6_1

import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.NumberFormat

class TipCalculatorTests {

    @Test
    fun calculateTip_20PercentWithoutRounding() {
        val expected = NumberFormat.getCurrencyInstance().format(2.0)

        val actual = calculateTip(
            amount = 10.0,
            tipPercent = 20.0,
            roundUp = false
        )

        assertEquals(expected, actual)
    }
}
