package com.example.domain.localization

enum class AppLanguage(
  val code: String,
  val nativeName: String,
  val englishName: String,
  val isRtl: Boolean = false
) {
  ENGLISH("en", "English", "English"),
  ASSAMESE("as", "অসমীয়া", "Assamese"),
  BENGALI("bn", "বাংলা", "Bengali"),
  BODO("brx", "बर'", "Bodo"),
  DOGRI("doi", "डोगरी", "Dogri"),
  GUJARATI("gu", "ગુજરાતી", "Gujarati"),
  HINDI("hi", "हिन्दी", "Hindi"),
  KANNADA("kn", "ಕನ್ನಡ", "Kannada"),
  KASHMIRI("ks", "کٲشُر / कॉशुर", "Kashmiri", true),
  KONKANI("kok", "कोंकणी", "Konkani"),
  MAITHILI("mai", "मैथिली", "Maithili"),
  MALAYALAM("ml", "മലയാളം", "Malayalam"),
  MANIPURI("mni", "মৈতৈলোন্", "Manipuri"),
  MARATHI("mr", "मराठी", "Marathi"),
  NEPALI("ne", "नेपाली", "Nepali"),
  ODIA("or", "ଓଡ଼ିଆ", "Odia (Oriya)"),
  PUNJABI("pa", "ਪੰਜਾਬੀ", "Punjabi"),
  SANSKRIT("sa", "संस्कृतम्", "Sanskrit"),
  SANTALI("sat", "ᱥᱟᱱᱛᱟᱲᱤ", "Santali"),
  SINDHI("sd", "سنڌي / सिन्धी", "Sindhi", true),
  TAMIL("ta", "தமிழ்", "Tamil"),
  TELUGU("te", "తెలుగు", "Telugu"),
  URDU("ur", "اردو", "Urdu", true);

  companion object {
    val ALL_22_SCHEDULED_LANGUAGES = listOf(
      ASSAMESE, BENGALI, BODO, DOGRI, GUJARATI, HINDI, KANNADA, KASHMIRI,
      KONKANI, MAITHILI, MALAYALAM, MANIPURI, MARATHI, NEPALI, ODIA, PUNJABI,
      SANSKRIT, SANTALI, SINDHI, TAMIL, TELUGU, URDU
    )

    fun fromCode(code: String): AppLanguage {
      return values().firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
  }
}
