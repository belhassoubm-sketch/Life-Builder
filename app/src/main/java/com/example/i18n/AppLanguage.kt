package com.example.i18n

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val isRtl: Boolean
) {
    EN("en", "English", false),
    FR("fr", "Français", false),
    AR("ar", "العربية", true),
    DAR("dar", "الدارجة المغربية", true);

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: EN
    }
}
