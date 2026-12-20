package com.example.model

enum class AppLanguage(val code: String) {
    HINDI("hi"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String): AppLanguage =
            if (code == "en") ENGLISH else HINDI
    }
}
