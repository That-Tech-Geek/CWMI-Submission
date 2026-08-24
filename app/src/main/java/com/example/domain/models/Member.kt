package com.example.domain.models

import java.text.NumberFormat
import java.util.Locale

/**
 * Monetary representation in minor units (paise) to prevent any floating-point errors.
 * 1 INR = 100 Paise.
 */
typealias Paise = Long

object MoneyUtils {
  fun formatInr(paise: Paise): String {
    val rupees = paise / 100
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    val formatted = format.format(rupees)
    // Replace standard currency symbol if needed to ensure clean ₹ display
    return if (formatted.startsWith("₹")) formatted else "₹" + formatted.replace("INR", "").trim()
  }

  fun rupeesToPaise(rupees: Long): Paise = rupees * 100L
  fun paiseToRupees(paise: Paise): Long = paise / 100L
}

enum class CacheFreshness {
  FRESH,      // Verified within minutes
  STALE,      // Cached from previous session/day
  UNKNOWN     // Unable to verify
}

data class Member(
  val memberId: String = "DEMO-001",
  val name: String = "Ramesh Kumar Sharma",
  val uan: String = "101294829104",
  val totalBalancePaise: Paise = 8_200_000L,       // ₹82,000
  val employeeSharePaise: Paise = 4_100_000L,     // ₹41,000
  val employerSharePaise: Paise = 2_700_000L,     // ₹27,000
  val pensionSharePaise: Paise = 1_400_000L,      // ₹14,000
  val monthlyBasicPlusDaPaise: Paise = 2_500_000L,// ₹25,000
  val membershipMonths: Int = 96,                 // 8 years (96 months)
  val kycStatus: String = "VERIFIED",
  val bankStatus: String = "VERIFIED",
  val aadharLinked: Boolean = true,
  val lastVerifiedAt: String = "Today at 13:42 IST",
  val freshness: CacheFreshness = CacheFreshness.FRESH,
  val stateVersion: Int = 17
)

data class ContributionRecord(
  val id: String,
  val wageMonth: String,
  val employeeSharePaise: Paise,
  val employerSharePaise: Paise,
  val pensionFundPaise: Paise,
  val depositDate: String
)

enum class WithdrawalPurpose(
  val code: String,
  val title: String,
  val titleHi: String,
  val epfoPara: String,
  val minServiceMonths: Int,
  val description: String,
  val descriptionHi: String,
  val maxLimitText: String
) {
  EDUCATION(
    code = "education",
    title = "Higher Education",
    titleHi = "उच्च शिक्षा",
    epfoPara = "EPF Para 68K",
    minServiceMonths = 84, // 7 years
    description = "Post-matriculation education of children / self",
    descriptionHi = "बच्चों या स्वयं की उच्च शिक्षा के लिए",
    maxLimitText = "Up to 50% of employee contribution"
  ),
  MARRIAGE(
    code = "marriage",
    title = "Marriage",
    titleHi = "विवाह",
    epfoPara = "EPF Para 68K",
    minServiceMonths = 84, // 7 years
    description = "Marriage of self, son, daughter, brother or sister",
    descriptionHi = "स्वयं, बेटा, बेटी, भाई या बहन का विवाह",
    maxLimitText = "Up to 50% of employee contribution"
  ),
  MEDICAL(
    code = "medical",
    title = "Medical Treatment",
    titleHi = "चिकित्सा उपचार",
    epfoPara = "EPF Para 68J",
    minServiceMonths = 0, // No min service
    description = "Major illness / hospitalization for self or family",
    descriptionHi = "स्वयं या परिवार के सदस्यों के गंभीर इलाज हेतु",
    maxLimitText = "6 months basic wages + DA, or total employee share"
  ),
  HOUSING(
    code = "housing",
    title = "Purchase / Construction of House",
    titleHi = "मकान / प्लॉट क्रय या निर्माण",
    epfoPara = "EPF Para 68B",
    minServiceMonths = 60, // 5 years
    description = "Purchase of dwelling house/flat or construction",
    descriptionHi = "मकान, फ्लैट खरीदने अथवा निर्माण कार्य हेतु",
    maxLimitText = "Up to 90% of total balance (Employee + Employer)"
  ),
  RETIREMENT(
    code = "retirement",
    title = "Pre-Retirement / Final Settlement",
    titleHi = "सेवानिवृत्ति पूर्व / अंतिम निपटान",
    epfoPara = "EPF Para 69",
    minServiceMonths = 0,
    description = "After attaining age 54 years or on superannuation",
    descriptionHi = "54 वर्ष की आयु पूर्ण होने पर अथवा सेवानिवृत्ति पर",
    maxLimitText = "Up to 90% of total balance"
  )
}
