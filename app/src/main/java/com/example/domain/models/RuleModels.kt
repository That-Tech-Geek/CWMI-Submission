package com.example.domain.models

data class EpfoRule(
  val id: String,
  val version: String,
  val purpose: WithdrawalPurpose,
  val epfoSection: String,
  val effectiveDate: String,
  val minServiceMonths: Int,
  val formulaDescription: String,
  val requiredDocuments: List<String>,
  val statutorySource: String
)

data class Ruleset(
  val version: String,
  val releaseDate: String,
  val signature: String,
  val sha256Checksum: String,
  val description: String,
  val rules: List<EpfoRule>
)

enum class DecisionOutcome {
  ELIGIBLE,
  EXCEEDS_MAX_ELIGIBLE,
  INSUFFICIENT_SERVICE,
  KYC_INCOMPLETE,
  BANK_NOT_VERIFIED
}

data class CalculationStep(
  val label: String,
  val expression: String,
  val evaluatedValue: String,
  val isPass: Boolean = true
)

data class AuditRecord(
  val decisionId: String,
  val outcome: DecisionOutcome,
  val requestedAmountPaise: Paise,
  val maxEligibleAmountPaise: Paise,
  val rulesetVersion: String,
  val engineVersion: String,
  val timestampEpochMs: Long,
  val decisionHash: String,
  val memberSnapshot: MemberSnapshot,
  val steps: List<CalculationStep>,
  val ruleApplied: String,
  val summaryExplanation: String
)

data class MemberSnapshot(
  val memberId: String,
  val totalBalancePaise: Paise,
  val employeeSharePaise: Paise,
  val employerSharePaise: Paise,
  val monthlyBasicPlusDaPaise: Paise,
  val membershipMonths: Int,
  val purpose: String,
  val requestedAmountPaise: Paise
)
