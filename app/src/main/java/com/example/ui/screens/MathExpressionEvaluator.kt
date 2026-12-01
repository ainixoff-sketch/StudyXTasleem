package com.example.ui.screens

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object MathExpressionEvaluator {
    fun evaluate(rawExpr: String, useDegrees: Boolean): Double {
        val expr = rawExpr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .replace(" ", "")
        require(expr.isNotEmpty()) { "Empty expression" }
        val parser = Parser(expr, useDegrees)
        val result = parser.parseExpression()
        if (parser.pos < expr.length) {
            throw IllegalArgumentException("Unexpected character: ${expr[parser.pos]}")
        }
        require(!result.isNaN() && !result.isInfinite()) { "Math domain error" }
        return result
    }

    fun formatResult(value: Double): String {
        if (value == -0.0) return "0"
        val rounded = kotlin.math.round(value)
        if (abs(value - rounded) < 1e-10 && abs(value) < 1e14) {
            return rounded.toLong().toString()
        }
        return String.format("%.8f", value).trimEnd('0').trimEnd('.')
    }

    private class Parser(private val s: String, private val useDegrees: Boolean) {
        var pos = 0

        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> break
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; x *= parsePower() }
                    '/' -> {
                        pos++
                        val d = parsePower()
                        require(d != 0.0) { "Division by zero" }
                        x /= d
                    }
                    '%' -> { pos++; x %= parsePower() }
                    else -> break
                }
            }
            return x
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            if (pos < s.length && s[pos] == '^') {
                pos++
                return base.pow(parsePower())
            }
            return base
        }

        private fun parseUnary(): Double {
            if (pos < s.length && s[pos] == '+') {
                pos++
                return parseUnary()
            }
            if (pos < s.length && s[pos] == '-') {
                pos++
                return -parseUnary()
            }
            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            if (pos >= s.length) throw IllegalArgumentException("Unexpected end")
            val ch = s[pos]
            if (ch == '(') {
                pos++
                val v = parseExpression()
                if (pos < s.length && s[pos] == ')') pos++
                return v
            }
            if (ch in '0'..'9' || ch == '.') {
                val start = pos
                while (pos < s.length && (s[pos] in '0'..'9' || s[pos] == '.')) pos++
                return s.substring(start, pos).toDouble()
            }
            if (ch.isLetter()) {
                val start = pos
                while (pos < s.length && s[pos].isLetter()) pos++
                val name = s.substring(start, pos).lowercase()
                if (name == "pi") return PI
                if (name == "e") return Math.E
                val arg = if (pos < s.length && s[pos] == '(') {
                    pos++
                    val inner = parseExpression()
                    if (pos < s.length && s[pos] == ')') pos++
                    inner
                } else {
                    parseUnary()
                }
                val rad = if (useDegrees) Math.toRadians(arg) else arg
                return when (name) {
                    "sin" -> sin(rad)
                    "cos" -> cos(rad)
                    "tan" -> tan(rad)
                    "sqrt" -> {
                        require(arg >= 0.0) { "Negative sqrt" }
                        sqrt(arg)
                    }
                    "log" -> {
                        require(arg > 0.0) { "Invalid log" }
                        log10(arg)
                    }
                    "ln" -> {
                        require(arg > 0.0) { "Invalid ln" }
                        ln(arg)
                    }
                    "abs" -> abs(arg)
                    else -> throw IllegalArgumentException("Unknown function: $name")
                }
            }
            throw IllegalArgumentException("Unexpected: $ch")
        }
    }
}
