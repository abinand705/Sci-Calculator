package com.example.math

import kotlin.math.*

class MathEvaluator(private val useDegrees: Boolean = true) {

    fun evaluate(str: String): Double {
        val prepared = preprocess(str)
        if (prepared.isEmpty()) return 0.0
        return object : Any() {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < prepared.length) prepared[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < prepared.length) throw RuntimeException("Unexpected symbol: " + ch.toChar())
                return x
            }

            // Expression = Term (+/- Term)
            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm()
                    else if (eat('-'.code)) x -= parseTerm()
                    else break
                }
                return x
            }

            // Term = Factor (* / % Factor)
            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code) || eat('×'.code)) x *= parseFactor()
                    else if (eat('/'.code) || eat('÷'.code)) {
                        val denominator = parseFactor()
                        if (denominator == 0.0) throw ArithmeticException("Division by zero")
                        x /= denominator
                    } else if (eat('%'.code)) {
                        x %= parseFactor()
                    } else break
                }
                return x
            }

            // Factor = (+/- Factor) or (Factor ^ Factor) or Unit
            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor() // unary plus
                if (eat('-'.code)) return -parseFactor() // unary minus

                var x: Double
                val startPos = this.pos
                if (eat('('.code)) { // parentheses
                    x = parseExpression()
                    eat(')'.code)
                } else if (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) { // numbers
                    while (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) nextChar()
                    val numStr = prepared.substring(startPos, this.pos)
                    x = numStr.toDouble()
                } else if (ch >= 'a'.code && ch <= 'z'.code || ch == 'π'.code || ch == 'e'.code) { // functions or constants
                    while ((ch >= 'a'.code && ch <= 'z'.code) || ch == 'π'.code || ch == 'e'.code) nextChar()
                    val func = prepared.substring(startPos, this.pos)
                    if (func == "pi" || func == "π") {
                        x = Math.PI
                    } else if (func == "e") {
                        x = Math.E
                    } else {
                        // Check if function has parenthesis
                        if (eat('('.code)) {
                            val arg = parseExpression()
                            eat(')'.code)
                            x = evalFunction(func, arg)
                        } else {
                            val arg = parseFactor()
                            x = evalFunction(func, arg)
                        }
                    }
                } else {
                    throw RuntimeException("Unexpected token: " + ch.toChar())
                }

                if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation

                return x
            }

            fun evalFunction(func: String, arg: Double): Double {
                val rad = if (useDegrees) Math.toRadians(arg) else arg
                return when (func) {
                    "sin" -> sin(rad)
                    "cos" -> cos(rad)
                    "tan" -> {
                        val t = tan(rad)
                        if (abs(t) > 1e15) throw ArithmeticException("Tangent undefined")
                        t
                    }
                    "asin" -> {
                        val res = asin(arg)
                        if (res.isNaN()) throw ArithmeticException("asin out of bounds")
                        if (useDegrees) Math.toDegrees(res) else res
                    }
                    "acos" -> {
                        val res = acos(arg)
                        if (res.isNaN()) throw ArithmeticException("acos out of bounds")
                        if (useDegrees) Math.toDegrees(res) else res
                    }
                    "atan" -> {
                        val res = atan(arg)
                        if (useDegrees) Math.toDegrees(res) else res
                    }
                    "log" -> {
                        if (arg <= 0.0) throw ArithmeticException("Log of non-positive number")
                        log10(arg)
                    }
                    "ln" -> {
                        if (arg <= 0.0) throw ArithmeticException("Log of non-positive number")
                        ln(arg)
                    }
                    "sqrt" -> {
                        if (arg < 0.0) throw ArithmeticException("Square root of negative number")
                        sqrt(arg)
                    }
                    "exp" -> exp(arg)
                    "abs" -> abs(arg)
                    else -> throw RuntimeException("Unknown function: $func")
                }
            }
        }.parse()
    }

    private fun preprocess(expr: String): String {
        var clean = expr.lowercase()
            .replace(" ", "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("π", "pi")
        
        // Let's replace raw '√' prefix function representation with 'sqrt' for our parser
        // e.g. "√(9)" -> "sqrt(9)" or "√9" -> "sqrt9"
        clean = clean.replace("√", "sqrt")

        // Add implicit multiplication: e.g. "2pi" -> "2*pi", "2(1+1)" -> "2*(1+1)", "(1+1)2" -> "(1+1)*2"
        val sb = StringBuilder()
        for (i in 0 until clean.length) {
            val curr = clean[i]
            sb.append(curr)
            if (i < clean.length - 1) {
                val next = clean[i + 1]
                val isCurrMultiplier = curr.isDigit() || curr == ')' || curr == 'i' || curr == 'e'
                val isNextMultiplicand = next == '(' || next == 'π' || next == 'e' || 
                        (next == 's' && i + 4 <= clean.length && clean.substring(nextCharPos(i), nextCharPos(i) + 4) == "sqrt") ||
                        (next == 'c' && i + 3 <= clean.length && clean.substring(nextCharPos(i), nextCharPos(i) + 3) == "cos") ||
                        (next == 't' && i + 3 <= clean.length && clean.substring(nextCharPos(i), nextCharPos(i) + 3) == "tan") ||
                        (next == 'l' && i + 2 <= clean.length && clean.substring(nextCharPos(i), nextCharPos(i) + 2) == "ln") ||
                        (next == 'l' && i + 3 <= clean.length && clean.substring(nextCharPos(i), nextCharPos(i) + 3) == "log")
                
                if (isCurrMultiplier && isNextMultiplicand) {
                    sb.append('*')
                }
            }
        }
        return sb.toString()
    }

    private fun nextCharPos(currentIdx: Int): Int {
        return currentIdx + 1
    }
}
