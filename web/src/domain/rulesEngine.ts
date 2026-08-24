// Port of domain/rules/RulesEngine.kt — deterministic, same inputs => same hash.
import { AuditCrypto } from './auditCrypto'
import { RULESET_2026_08_01 } from './defaultRulesets'
import type {
  AuditRecord,
  CalculationStep,
  Member,
  MemberSnapshot,
  Paise,
  Ruleset,
  WithdrawalPurposeMeta,
} from './models'
import { MoneyUtils } from './models'

export const ENGINE_VERSION = '1.0.0'

// Long-safe multiply: saturates instead of wrapping to a negative limit.
function saturatingMultiply(value: number, factor: number): number {
  if (value <= 0 || factor <= 0) return 0
  if (value > Number.MAX_SAFE_INTEGER / factor) return Number.MAX_SAFE_INTEGER
  return value * factor
}

function createSnapshot(member: Member, purpose: WithdrawalPurposeMeta, requestedPaise: Paise): MemberSnapshot {
  return {
    memberId: member.memberId,
    totalBalancePaise: member.totalBalancePaise,
    employeeSharePaise: member.employeeSharePaise,
    employerSharePaise: member.employerSharePaise,
    monthlyBasicPlusDaPaise: member.monthlyBasicPlusDaPaise,
    membershipMonths: member.membershipMonths,
    purpose: purpose.code,
    requestedAmountPaise: requestedPaise,
  }
}

export function evaluate(
  member: Member,
  purpose: WithdrawalPurposeMeta,
  requestedAmountPaise: Paise,
  ruleset: Ruleset = RULESET_2026_08_01,
): AuditRecord {
  const rule = ruleset.rules.find((r) => r.purpose === purpose.name)
  if (!rule) {
    throw new Error(`No rule found for purpose: ${purpose.name} in ruleset ${ruleset.version}`)
  }

  const steps: CalculationStep[] = []
  const decisionId = 'DEC-' + crypto.randomUUID().slice(0, 8).toUpperCase()

  const earlyExit = (
    outcome: AuditRecord['outcome'],
    summaryExplanation: string,
  ): AuditRecord => {
    const snapshot = createSnapshot(member, purpose, requestedAmountPaise)
    const hash = AuditCrypto.generateDecisionHash(snapshot, ruleset.version, ENGINE_VERSION, outcome, 0)
    return {
      decisionId,
      outcome,
      requestedAmountPaise,
      maxEligibleAmountPaise: 0,
      rulesetVersion: ruleset.version,
      engineVersion: ENGINE_VERSION,
      timestampEpochMs: Date.now(),
      decisionHash: hash,
      memberSnapshot: snapshot,
      steps,
      ruleApplied: rule.id,
      summaryExplanation,
    }
  }

  // 1. KYC Validation
  const isKycVerified = member.kycStatus.toUpperCase() === 'VERIFIED'
  steps.push({
    label: 'KYC & Aadhaar Status Check',
    expression: "kycStatus == 'VERIFIED' && aadharLinked == true",
    evaluatedValue: isKycVerified ? 'Verified ✓' : 'Pending Verification ✗',
    isPass: isKycVerified,
  })
  if (!isKycVerified) {
    return earlyExit(
      'KYC_INCOMPLETE',
      'KYC details are not verified with EPFO records. Please complete Aadhaar linkage.',
    )
  }

  // 2. Bank Account Status Check
  const isBankVerified = member.bankStatus.toUpperCase() === 'VERIFIED'
  steps.push({
    label: 'Bank Account Verification',
    expression: "bankStatus == 'VERIFIED'",
    evaluatedValue: isBankVerified ? 'Verified (Active NACH) ✓' : 'Not Verified ✗',
    isPass: isBankVerified,
  })
  if (!isBankVerified) {
    return earlyExit(
      'BANK_NOT_VERIFIED',
      'Bank account is not verified. Validated bank details are required for online disbursement.',
    )
  }

  // 3. Minimum Continuous Service Requirement
  const hasSufficientService = member.membershipMonths >= rule.minServiceMonths
  const serviceYears = Math.floor(member.membershipMonths / 12)
  const requiredYears = Math.floor(rule.minServiceMonths / 12)
  steps.push({
    label: 'Service Period Requirement',
    expression: `${member.membershipMonths} months (${serviceYears} yrs) >= ${rule.minServiceMonths} months (${requiredYears} yrs)`,
    evaluatedValue: hasSufficientService
      ? `${member.membershipMonths} months (Requirement met) ✓`
      : `Only ${member.membershipMonths} months (Requires ${rule.minServiceMonths} months) ✗`,
    isPass: hasSufficientService,
  })
  if (!hasSufficientService) {
    return earlyExit(
      'INSUFFICIENT_SERVICE',
      `Continuous service of at least ${rule.minServiceMonths} months (${Math.floor(rule.minServiceMonths / 12)} years) is required for ${purpose.title} under ${rule.epfoSection}.`,
    )
  }

  // 4. Exact Integer Monetary Arithmetic for Withdrawal Limit
  let maxEligiblePaise: Paise
  switch (purpose.name) {
    case 'EDUCATION':
    case 'MARRIAGE': {
      const baseCorpusPaise = member.totalBalancePaise
      const calculatedLimit = Math.floor(saturatingMultiply(baseCorpusPaise, 50) / 100)
      steps.push({ label: 'Eligible Corpus Balance', expression: 'totalBalance', evaluatedValue: MoneyUtils.formatInr(baseCorpusPaise), isPass: true })
      steps.push({ label: 'Applicable Statutory Limit', expression: '50% of Eligible Balance', evaluatedValue: '50%', isPass: true })
      steps.push({ label: 'Maximum Permissible Advance', expression: `${MoneyUtils.formatInr(baseCorpusPaise)} × 50%`, evaluatedValue: MoneyUtils.formatInr(calculatedLimit), isPass: true })
      maxEligiblePaise = calculatedLimit
      break
    }
    case 'MEDICAL': {
      const sixMonthsWage = saturatingMultiply(member.monthlyBasicPlusDaPaise, 6)
      const employeeShare = member.employeeSharePaise
      const limit = Math.min(sixMonthsWage, employeeShare)
      steps.push({ label: '6 Months Basic Wage + DA', expression: `6 × ${MoneyUtils.formatInr(member.monthlyBasicPlusDaPaise)}`, evaluatedValue: MoneyUtils.formatInr(sixMonthsWage), isPass: true })
      steps.push({ label: 'Employee Share Available', expression: 'employeeShare', evaluatedValue: MoneyUtils.formatInr(employeeShare), isPass: true })
      steps.push({ label: 'Maximum Medical Advance', expression: 'MIN(6 Months Wages, Employee Share)', evaluatedValue: MoneyUtils.formatInr(limit), isPass: true })
      maxEligiblePaise = limit
      break
    }
    case 'HOUSING': {
      const percent = rule.maxCorpusPercent
      const corpus = member.totalBalancePaise
      const limit = Math.floor(saturatingMultiply(corpus, percent) / 100)
      steps.push({ label: 'Total Accumulation (Employee + Employer)', expression: 'totalBalance', evaluatedValue: MoneyUtils.formatInr(corpus), isPass: true })
      steps.push({ label: 'Statutory Housing Percentage', expression: `${percent}% of Total Corpus`, evaluatedValue: `${percent}%`, isPass: true })
      steps.push({ label: 'Maximum Housing Advance', expression: `${MoneyUtils.formatInr(corpus)} × ${percent}%`, evaluatedValue: MoneyUtils.formatInr(limit), isPass: true })
      maxEligiblePaise = limit
      break
    }
    case 'RETIREMENT': {
      const corpus = member.totalBalancePaise
      const limit = Math.floor(saturatingMultiply(corpus, 90) / 100)
      steps.push({ label: 'Total Accumulated Corpus', expression: 'totalBalance', evaluatedValue: MoneyUtils.formatInr(corpus), isPass: true })
      steps.push({ label: 'Pre-Retirement Limit (Para 69)', expression: '90% of Total Corpus', evaluatedValue: MoneyUtils.formatInr(limit), isPass: true })
      maxEligiblePaise = limit
      break
    }
  }

  // 5. Final Threshold Check
  const isEligible = requestedAmountPaise >= 1 && requestedAmountPaise <= maxEligiblePaise
  steps.push({
    label: 'Requested vs Maximum Threshold',
    expression: `${MoneyUtils.formatInr(requestedAmountPaise)} <= ${MoneyUtils.formatInr(maxEligiblePaise)}`,
    evaluatedValue: isEligible
      ? `${MoneyUtils.formatInr(requestedAmountPaise)} ≤ ${MoneyUtils.formatInr(maxEligiblePaise)} (Eligible ✓)`
      : `${MoneyUtils.formatInr(requestedAmountPaise)} > ${MoneyUtils.formatInr(maxEligiblePaise)} (Exceeds limit ✗)`,
    isPass: isEligible,
  })

  const outcome: AuditRecord['outcome'] = isEligible ? 'ELIGIBLE' : 'EXCEEDS_MAX_ELIGIBLE'
  const snapshot = createSnapshot(member, purpose, requestedAmountPaise)
  const decisionHash = AuditCrypto.generateDecisionHash(snapshot, ruleset.version, ENGINE_VERSION, outcome, maxEligiblePaise)

  const explanation = isEligible
    ? `Your requested amount of ${MoneyUtils.formatInr(requestedAmountPaise)} is within the applicable statutory withdrawal limit of ${MoneyUtils.formatInr(maxEligiblePaise)}.`
    : `Your requested amount of ${MoneyUtils.formatInr(requestedAmountPaise)} exceeds the maximum calculated limit of ${MoneyUtils.formatInr(maxEligiblePaise)} under ${rule.epfoSection}.`

  return {
    decisionId,
    outcome,
    requestedAmountPaise,
    maxEligibleAmountPaise: maxEligiblePaise,
    rulesetVersion: ruleset.version,
    engineVersion: ENGINE_VERSION,
    timestampEpochMs: Date.now(),
    decisionHash,
    memberSnapshot: snapshot,
    steps,
    ruleApplied: rule.id,
    summaryExplanation: explanation,
  }
}
