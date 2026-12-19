package com.mansibit.hafezi.util

/** Converts ASCII digits to Bengali digits, e.g. 604 -> ৬০৪. In English mode digits stay ASCII. */
fun Int.toBn(): String = toString().toBn()

fun String.toBn(): String {
    if (AppLang.english) return this
    return map { c -> if (c in '0'..'9') ('০' + (c - '0')) else c }.joinToString("")
}

/** Turns Bengali digits (৪০৪) back into ASCII (404) so number inputs work with either script. */
fun String.normalizeDigits(): String = map { c -> if (c in '০'..'৯') ('0' + (c - '০')) else c }.joinToString("").trim()
