package com.exam.moviles.util

object Logger {
    fun debug(tag: String, message: String) = log("DEBUG", tag, message)
    fun info(tag: String, message: String)  = log("INFO",  tag, message)
    fun error(tag: String, message: String, cause: Throwable? = null) {
        log("ERROR", tag, message)
        cause?.let { log("ERROR", tag, it.toString()) }
    }

    private fun log(level: String, tag: String, message: String) {
        println("[$level] [$tag] $message")
    }
}
