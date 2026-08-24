package com.example.domain.rules

import com.example.domain.audit.AuditCrypto
import com.example.domain.models.EpfoRule
import com.example.domain.models.Ruleset
import com.example.domain.models.WithdrawalPurpose

object DefaultRulesets {

  val RULESET_2026_08_01: Ruleset by lazy {
    val rules = listOf(
      EpfoRule(
        id = "EDU_PARAM_68K_01",
        version = "2026.08.01",
        purpose = WithdrawalPurpose.EDUCATION,
        epfoSection = "Para 68K(1)(a) Employees' Provident Funds Scheme, 1952",
        effectiveDate = "2026-08-01",
        minServiceMonths = 84, // 7 years
        formulaDescription = "MIN(Employee Share * 50%, Total Employee Share)",
        requiredDocuments = listOf("Admission offer letter / Fee schedule from recognized institute", "Undertaking in Form 31"),
        statutorySource = "Ministry of Labour and Employment, Notification G.S.R. 412(E)"
      ),
      EpfoRule(
        id = "MARR_PARAM_68K_01",
        version = "2026.08.01",
        purpose = WithdrawalPurpose.MARRIAGE,
        epfoSection = "Para 68K(1)(b) Employees' Provident Funds Scheme, 1952",
        effectiveDate = "2026-08-01",
        minServiceMonths = 84, // 7 years
        formulaDescription = "MIN(Employee Share * 50%, Total Employee Share)",
        requiredDocuments = listOf("Marriage invitation card", "Self-declaration undertaking"),
        statutorySource = "Ministry of Labour and Employment, Notification G.S.R. 412(E)"
      ),
      EpfoRule(
        id = "MED_PARAM_68J_01",
        version = "2026.08.01",
        purpose = WithdrawalPurpose.MEDICAL,
        epfoSection = "Para 68J Employees' Provident Funds Scheme, 1952",
        effectiveDate = "2026-08-01",
        minServiceMonths = 0, // Immediate
        formulaDescription = "MIN(Employee Share, Monthly Wage * 6)",
        requiredDocuments = listOf("Certificate of hospitalization/doctor prescription", "Form 31 medical Annexure"),
        statutorySource = "EPFO Central Board of Trustees Guideline 68J"
      ),
      EpfoRule(
        id = "HOUSE_PARAM_68B_01",
        version = "2026.08.01",
        purpose = WithdrawalPurpose.HOUSING,
        epfoSection = "Para 68B Employees' Provident Funds Scheme, 1952",
        effectiveDate = "2026-08-01",
        minServiceMonths = 60, // 5 years
        formulaDescription = "MIN((Employee Share + Employer Share) * 90%, Total Corpus)",
        requiredDocuments = listOf("Agreement for Sale / Allotment letter / Approved house plan", "Bank loan sanction copy if applicable"),
        statutorySource = "EPFO Operational Manual Chapter 8 - Housing"
      ),
      EpfoRule(
        id = "RET_PARAM_69_01",
        version = "2026.08.01",
        purpose = WithdrawalPurpose.RETIREMENT,
        epfoSection = "Para 69 Employees' Provident Funds Scheme, 1952",
        effectiveDate = "2026-08-01",
        minServiceMonths = 0,
        formulaDescription = "MIN(Total Balance * 90%, Total Balance)",
        requiredDocuments = listOf("Age verification document (Birth cert/Passport/Aadhaar)", "Employer service closure letter"),
        statutorySource = "EPFO Notification on Pre-Retirement Benefit"
      )
    )

    val contentForHash = rules.joinToString(";") { "${it.id}:${it.formulaDescription}:${it.minServiceMonths}" }
    Ruleset(
      version = "EPFO_2026_08_01",
      releaseDate = "01-Aug-2026",
      signature = "ED-EPFO-CENTRAL-SIG-20260801-VALID",
      sha256Checksum = AuditCrypto.sha256(contentForHash),
      description = "Official EPFO Deterministic Ruleset (v2026.08.01)",
      rules = rules
    )
  }

  val RULESET_2026_09_01: Ruleset by lazy {
    val base = RULESET_2026_08_01
    val updatedRules = base.rules.map {
      if (it.purpose == WithdrawalPurpose.HOUSING) {
        it.copy(
          id = "HOUSE_PARAM_68B_02",
          version = "2026.09.01",
          formulaDescription = "MIN((Employee Share + Employer Share) * 95%, Total Corpus)"
        )
      } else it.copy(version = "2026.09.01")
    }
    val contentForHash = updatedRules.joinToString(";") { "${it.id}:${it.formulaDescription}:${it.minServiceMonths}" }
    Ruleset(
      version = "EPFO_2026_09_01",
      releaseDate = "01-Sep-2026 (Preview)",
      signature = "ED-EPFO-CENTRAL-SIG-20260901-VALID",
      sha256Checksum = AuditCrypto.sha256(contentForHash),
      description = "EPFO Updated Ruleset with Expanded Housing Advance (v2026.09.01)",
      rules = updatedRules
    )
  }

  val ALL_RULESETS = listOf(RULESET_2026_08_01, RULESET_2026_09_01)
}
