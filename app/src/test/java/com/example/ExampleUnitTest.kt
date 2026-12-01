package com.example

import com.example.data.security.SecurityPreferences
import com.example.ui.screens.MathExpressionEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun accessKeyVerification_acceptsAyangamer95Only() {
        assertTrue(SecurityPreferences.verifyAccessKey("Ayangamer95"))
        assertTrue(SecurityPreferences.verifyAccessKey(" Ayangamer95 "))
        assertFalse(SecurityPreferences.verifyAccessKey("ayangamer95"))
        assertFalse(SecurityPreferences.verifyAccessKey("wrong"))
    }

    @Test
    fun scientificEvaluator_handlesFunctionsAndPrecedence() {
        val res1 = MathExpressionEvaluator.evaluate("2 + 3 * 4^2", useDegrees = true)
        assertEquals(50.0, res1, 1e-9)

        val sin30 = MathExpressionEvaluator.evaluate("sin(30)", useDegrees = true)
        assertEquals(0.5, sin30, 1e-6)

        val sqrtVal = MathExpressionEvaluator.evaluate("sqrt(144) + log(100)", useDegrees = true)
        assertEquals(14.0, sqrtVal, 1e-6)
    }
}
