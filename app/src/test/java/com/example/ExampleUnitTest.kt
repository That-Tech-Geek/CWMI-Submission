package com.example

import com.example.domain.audit.AuditCrypto
import com.example.domain.models.DecisionOutcome
import com.example.domain.models.Member
import com.example.domain.models.MoneyUtils
import com.example.domain.models.WithdrawalPurpose
import com.example.domain.rules.DefaultRulesets
import com.example.domain.rules.RulesEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  private val baseMember = Member(
    memberId = "DEMO-001",
    name = "Ramesh Kumar Sharma",
    uan = "101294829104",
    totalBalancePaise = 8_200_000L,       // ₹82,000
    employeeSharePaise = 4_100_000L,     // ₹41,000
    employerSharePaise = 2_700_000L,     // ₹27,000
    pensionSharePaise = 1_400_000L,      // ₹14,000
    monthlyBasicPlusDaPaise = 2_500_000L,// ₹25,000
    membershipMonths = 96,                 // 8 years
    kycStatus = "VERIFIED",
    bankStatus = "VERIFIED"
  )

  @Test
  fun testCase001_education_within_limit_eligible() {
    // CASE 001: Education requested ₹40,000 when balance is ₹82,000
    // Maximum eligible = 50% of ₹82,000 = ₹41,000
    // ₹40,000 <= ₹41,000 -> ELIGIBLE
    val requestedPaise = MoneyUtils.rupeesToPaise(40_000L)
    val result = RulesEngine.evaluate(
      member = baseMember,
      purpose = WithdrawalPurpose.EDUCATION,
      requestedAmountPaise = requestedPaise,
      ruleset = DefaultRulesets.RULESET_2026_08_01
    )

    assertEquals(DecisionOutcome.ELIGIBLE, result.outcome)
    assertEquals(4_100_000L, result.maxEligibleAmountPaise)
    assertEquals("EPFO_2026_08_01", result.rulesetVersion)
    assertTrue(result.decisionHash.isNotEmpty())
  }

  @Test
  fun testCase002_education_exceeds_limit_ineligible() {
    // CASE 002: Education requested ₹50,000 when balance is ₹82,000
    // Maximum eligible = ₹41,000
    // ₹50,000 > ₹41,000 -> EXCEEDS_MAX_ELIGIBLE
    val requestedPaise = MoneyUtils.rupeesToPaise(50_000L)
    val result = RulesEngine.evaluate(
      member = baseMember,
      purpose = WithdrawalPurpose.EDUCATION,
      requestedAmountPaise = requestedPaise,
      ruleset = DefaultRulesets.RULESET_2026_08_01
    )

    assertEquals(DecisionOutcome.EXCEEDS_MAX_ELIGIBLE, result.outcome)
    assertEquals(4_100_000L, result.maxEligibleAmountPaise)
  }

  @Test
  fun testCase003_insufficient_service_period() {
    // Service of 36 months (< 84 months required for Higher Education)
    val juniorMember = baseMember.copy(membershipMonths = 36)
    val result = RulesEngine.evaluate(
      member = juniorMember,
      purpose = WithdrawalPurpose.EDUCATION,
      requestedAmountPaise = MoneyUtils.rupeesToPaise(30_000L)
    )

    assertEquals(DecisionOutcome.INSUFFICIENT_SERVICE, result.outcome)
  }

  @Test
  fun testCase004_unverified_kyc() {
    val unverifiedMember = baseMember.copy(kycStatus = "PENDING")
    val result = RulesEngine.evaluate(
      member = unverifiedMember,
      purpose = WithdrawalPurpose.MEDICAL,
      requestedAmountPaise = MoneyUtils.rupeesToPaise(20_000L)
    )

    assertEquals(DecisionOutcome.KYC_INCOMPLETE, result.outcome)
  }

  @Test
  fun testReproducibility_exact_sha256_hash_invariance() {
    val requestedPaise = MoneyUtils.rupeesToPaise(40_000L)
    val result1 = RulesEngine.evaluate(baseMember, WithdrawalPurpose.EDUCATION, requestedPaise)
    val result2 = RulesEngine.evaluate(baseMember, WithdrawalPurpose.EDUCATION, requestedPaise)

    // Same inputs + same ruleset + same engine = exact same decision hash
    assertEquals(result1.decisionHash, result2.decisionHash)
    assertEquals(result1.maxEligibleAmountPaise, result2.maxEligibleAmountPaise)
  }
}
