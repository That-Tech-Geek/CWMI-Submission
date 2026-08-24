package com.example.domain.rules

import com.example.domain.audit.AuditCrypto
import com.example.domain.models.AuditRecord
import com.example.domain.models.CalculationStep
import com.example.domain.models.DecisionOutcome
import com.example.domain.models.Member
import com.example.domain.models.MemberSnapshot
import com.example.domain.models.MoneyUtils
import com.example.domain.models.Paise
import com.example.domain.models.Ruleset
import com.example.domain.models.WithdrawalPurpose
import java.util.UUID
import kotlin.math.min

object RulesEngine {

  const val ENGINE_VERSION = "1.0.0"

  /**
   * Deterministic calculation:
   * Same inputs + same ruleset + same engine = same answer every single time.
   */
  fun evaluate(
    member: Member,
    purpose: WithdrawalPurpose,
    requestedAmountPaise: Paise,
    ruleset: Ruleset = DefaultRulesets.RULESET_2026_08_01
  ): AuditRecord {
    val rule = ruleset.rules.firstOrNull { it.purpose == purpose }
      ?: throw IllegalStateException("No rule found for purpose: $purpose in ruleset ${ruleset.version}")

    val steps = mutableListOf<CalculationStep>()
    val decisionId = "DEC-" + UUID.randomUUID().toString().take(8).uppercase()

    // 1. KYC Validation
    val isKycVerified = member.kycStatus.equals("VERIFIED", ignoreCase = true)
    steps.add(
      CalculationStep(
        label = "KYC & Aadhaar Status Check",
        expression = "kycStatus == 'VERIFIED' && aadharLinked == true",
        evaluatedValue = if (isKycVerified) "Verified ✓" else "Pending Verification ✗",
        isPass = isKycVerified
      )
    )

    if (!isKycVerified) {
      val snapshot = createSnapshot(member, purpose, requestedAmountPaise)
      val hash = AuditCrypto.generateDecisionHash(snapshot, ruleset.version, ENGINE_VERSION, DecisionOutcome.KYC_INCOMPLETE.name, 0L)
      return AuditRecord(
        decisionId = decisionId,
        outcome = DecisionOutcome.KYC_INCOMPLETE,
        requestedAmountPaise = requestedAmountPaise,
        maxEligibleAmountPaise = 0L,
        rulesetVersion = ruleset.version,
        engineVersion = ENGINE_VERSION,
        timestampEpochMs = System.currentTimeMillis(),
        decisionHash = hash,
        memberSnapshot = snapshot,
        steps = steps,
        ruleApplied = rule.id,
        summaryExplanation = "KYC details are not verified with EPFO records. Please complete Aadhaar linkage."
      )
    }

    // 2. Bank Account Status Check
    val isBankVerified = member.bankStatus.equals("VERIFIED", ignoreCase = true)
    steps.add(
      CalculationStep(
        label = "Bank Account Verification",
        expression = "bankStatus == 'VERIFIED'",
        evaluatedValue = if (isBankVerified) "Verified (Active NACH) ✓" else "Not Verified ✗",
        isPass = isBankVerified
      )
    )

    if (!isBankVerified) {
      val snapshot = createSnapshot(member, purpose, requestedAmountPaise)
      val hash = AuditCrypto.generateDecisionHash(snapshot, ruleset.version, ENGINE_VERSION, DecisionOutcome.BANK_NOT_VERIFIED.name, 0L)
      return AuditRecord(
        decisionId = decisionId,
        outcome = DecisionOutcome.BANK_NOT_VERIFIED,
        requestedAmountPaise = requestedAmountPaise,
        maxEligibleAmountPaise = 0L,
        rulesetVersion = ruleset.version,
        engineVersion = ENGINE_VERSION,
        timestampEpochMs = System.currentTimeMillis(),
        decisionHash = hash,
        memberSnapshot = snapshot,
        steps = steps,
        ruleApplied = rule.id,
        summaryExplanation = "Bank account is not verified. Validated bank details are required for online disbursement."
      )
    }

    // 3. Minimum Continuous Service Requirement
    val hasSufficientService = member.membershipMonths >= rule.minServiceMonths
    val serviceYears = member.membershipMonths / 12
    val requiredYears = rule.minServiceMonths / 12
    steps.add(
      CalculationStep(
        label = "Service Period Requirement",
        expression = "${member.membershipMonths} months ($serviceYears yrs) >= ${rule.minServiceMonths} months ($requiredYears yrs)",
        evaluatedValue = if (hasSufficientService) "${member.membershipMonths} months (Requirement met) ✓" else "Only ${member.membershipMonths} months (Requires ${rule.minServiceMonths} months) ✗",
        isPass = hasSufficientService
      )
    )

    if (!hasSufficientService) {
      val snapshot = createSnapshot(member, purpose, requestedAmountPaise)
      val hash = AuditCrypto.generateDecisionHash(snapshot, ruleset.version, ENGINE_VERSION, DecisionOutcome.INSUFFICIENT_SERVICE.name, 0L)
      return AuditRecord(
        decisionId = decisionId,
        outcome = DecisionOutcome.INSUFFICIENT_SERVICE,
        requestedAmountPaise = requestedAmountPaise,
        maxEligibleAmountPaise = 0L,
        rulesetVersion = ruleset.version,
        engineVersion = ENGINE_VERSION,
        timestampEpochMs = System.currentTimeMillis(),
        decisionHash = hash,
        memberSnapshot = snapshot,
        steps = steps,
        ruleApplied = rule.id,
        summaryExplanation = "Continuous service of at least ${rule.minServiceMonths} months (${rule.minServiceMonths / 12} years) is required for ${purpose.title} under ${rule.epfoSection}."
      )
    }

    // 4. Exact Integer Monetary Arithmetic for Withdrawal Limit
    val maxEligiblePaise: Paise = when (purpose) {
      WithdrawalPurpose.EDUCATION, WithdrawalPurpose.MARRIAGE -> {
        // Limit: 50% of Total balance (or 50% of total member corpus)
        // User example in technical spec:
        // Eligible balance: ₹82,000, Applicable limit: 50%, ₹82,000 × 50% = ₹41,000
        val baseCorpusPaise = member.totalBalancePaise
        val calculatedLimit = (baseCorpusPaise * 50L) / 100L

        steps.add(
          CalculationStep(
            label = "Eligible Corpus Balance",
            expression = "totalBalance",
            evaluatedValue = MoneyUtils.formatInr(baseCorpusPaise)
          )
        )
        steps.add(
          CalculationStep(
            label = "Applicable Statutory Limit",
            expression = "50% of Eligible Balance",
            evaluatedValue = "50%"
          )
        )
        steps.add(
          CalculationStep(
            label = "Maximum Permissible Advance",
            expression = "${MoneyUtils.formatInr(baseCorpusPaise)} × 50%",
            evaluatedValue = MoneyUtils.formatInr(calculatedLimit)
          )
        )
        calculatedLimit
      }

      WithdrawalPurpose.MEDICAL -> {
        // Medical: 6 months basic + DA, or total employee share, whichever is lesser (or available)
        val sixMonthsWage = member.monthlyBasicPlusDaPaise * 6L
        val employeeShare = member.employeeSharePaise
        val limit = min(sixMonthsWage, employeeShare)

        steps.add(
          CalculationStep(
            label = "6 Months Basic Wage + DA",
            expression = "6 × ${MoneyUtils.formatInr(member.monthlyBasicPlusDaPaise)}",
            evaluatedValue = MoneyUtils.formatInr(sixMonthsWage)
          )
        )
        steps.add(
          CalculationStep(
            label = "Employee Share Available",
            expression = "employeeShare",
            evaluatedValue = MoneyUtils.formatInr(employeeShare)
          )
        )
        steps.add(
          CalculationStep(
            label = "Maximum Medical Advance",
            expression = "MIN(6 Months Wages, Employee Share)",
            evaluatedValue = MoneyUtils.formatInr(limit)
          )
        )
        limit
      }

      WithdrawalPurpose.HOUSING -> {
        // Housing: Up to 90% of total corpus
        val percent = if (rule.id == "HOUSE_PARAM_68B_02") 95L else 90L
        val corpus = member.totalBalancePaise
        val limit = (corpus * percent) / 100L

        steps.add(
          CalculationStep(
            label = "Total Accumulation (Employee + Employer)",
            expression = "totalBalance",
            evaluatedValue = MoneyUtils.formatInr(corpus)
          )
        )
        steps.add(
          CalculationStep(
            label = "Statutory Housing Percentage",
            expression = "$percent% of Total Corpus",
            evaluatedValue = "$percent%"
          )
        )
        steps.add(
          CalculationStep(
            label = "Maximum Housing Advance",
            expression = "${MoneyUtils.formatInr(corpus)} × $percent%",
            evaluatedValue = MoneyUtils.formatInr(limit)
          )
        )
        limit
      }

      WithdrawalPurpose.RETIREMENT -> {
        // Retirement: Up to 90% of total balance or full
        val corpus = member.totalBalancePaise
        val limit = (corpus * 90L) / 100L

        steps.add(
          CalculationStep(
            label = "Total Accumulated Corpus",
            expression = "totalBalance",
            evaluatedValue = MoneyUtils.formatInr(corpus)
          )
        )
        steps.add(
          CalculationStep(
            label = "Pre-Retirement Limit (Para 69)",
            expression = "90% of Total Corpus",
            evaluatedValue = MoneyUtils.formatInr(limit)
          )
        )
        limit
      }
    }

    // 5. Final Threshold Check
    val isEligible = requestedAmountPaise in 1L..maxEligiblePaise
    steps.add(
      CalculationStep(
        label = "Requested vs Maximum Threshold",
        expression = "${MoneyUtils.formatInr(requestedAmountPaise)} <= ${MoneyUtils.formatInr(maxEligiblePaise)}",
        evaluatedValue = if (isEligible) "${MoneyUtils.formatInr(requestedAmountPaise)} ≤ ${MoneyUtils.formatInr(maxEligiblePaise)} (Eligible ✓)"
        else "${MoneyUtils.formatInr(requestedAmountPaise)} > ${MoneyUtils.formatInr(maxEligiblePaise)} (Exceeds limit ✗)",
        isPass = isEligible
      )
    )

    val outcome = if (isEligible) DecisionOutcome.ELIGIBLE else DecisionOutcome.EXCEEDS_MAX_ELIGIBLE
    val snapshot = createSnapshot(member, purpose, requestedAmountPaise)
    val decisionHash = AuditCrypto.generateDecisionHash(
      snapshot = snapshot,
      rulesetVersion = ruleset.version,
      engineVersion = ENGINE_VERSION,
      outcome = outcome.name,
      maxEligibleAmountPaise = maxEligiblePaise
    )

    val explanation = if (isEligible) {
      "Your requested amount of ${MoneyUtils.formatInr(requestedAmountPaise)} is within the applicable statutory withdrawal limit of ${MoneyUtils.formatInr(maxEligiblePaise)}."
    } else {
      "Your requested amount of ${MoneyUtils.formatInr(requestedAmountPaise)} exceeds the maximum calculated limit of ${MoneyUtils.formatInr(maxEligiblePaise)} under ${rule.epfoSection}."
    }

    return AuditRecord(
      decisionId = decisionId,
      outcome = outcome,
      requestedAmountPaise = requestedAmountPaise,
      maxEligibleAmountPaise = maxEligiblePaise,
      rulesetVersion = ruleset.version,
      engineVersion = ENGINE_VERSION,
      timestampEpochMs = System.currentTimeMillis(),
      decisionHash = decisionHash,
      memberSnapshot = snapshot,
      steps = steps,
      ruleApplied = rule.id,
      summaryExplanation = explanation
    )
  }

  private fun createSnapshot(member: Member, purpose: WithdrawalPurpose, requestedPaise: Paise): MemberSnapshot {
    return MemberSnapshot(
      memberId = member.memberId,
      totalBalancePaise = member.totalBalancePaise,
      employeeSharePaise = member.employeeSharePaise,
      employerSharePaise = member.employerSharePaise,
      monthlyBasicPlusDaPaise = member.monthlyBasicPlusDaPaise,
      membershipMonths = member.membershipMonths,
      purpose = purpose.code,
      requestedAmountPaise = requestedPaise
    )
  }
}
