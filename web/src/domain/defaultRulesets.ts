// Port of domain/rules/DefaultRulesets.kt
import { AuditCrypto } from './auditCrypto'
import type { EpfoRule, Ruleset } from './models'

function checksumFor(rules: EpfoRule[]): string {
  const content = rules.map((r) => `${r.id}:${r.formulaDescription}:${r.minServiceMonths}`).join(';')
  return AuditCrypto.sha256(content)
}

function buildRuleset20260801(): Ruleset {
  const rules: EpfoRule[] = [
    {
      id: 'EDU_PARAM_68K_01',
      version: '2026.08.01',
      purpose: 'EDUCATION',
      epfoSection: 'Para 68K(1)(a) Employees\' Provident Funds Scheme, 1952',
      effectiveDate: '2026-08-01',
      minServiceMonths: 84,
      formulaDescription: 'MIN(Employee Share * 50%, Total Employee Share)',
      requiredDocuments: ['Admission offer letter / Fee schedule from recognized institute', 'Undertaking in Form 31'],
      statutorySource: 'Ministry of Labour and Employment, Notification G.S.R. 412(E)',
      maxCorpusPercent: 90,
    },
    {
      id: 'MARR_PARAM_68K_01',
      version: '2026.08.01',
      purpose: 'MARRIAGE',
      epfoSection: 'Para 68K(1)(b) Employees\' Provident Funds Scheme, 1952',
      effectiveDate: '2026-08-01',
      minServiceMonths: 84,
      formulaDescription: 'MIN(Employee Share * 50%, Total Employee Share)',
      requiredDocuments: ['Marriage invitation card', 'Self-declaration undertaking'],
      statutorySource: 'Ministry of Labour and Employment, Notification G.S.R. 412(E)',
      maxCorpusPercent: 90,
    },
    {
      id: 'MED_PARAM_68J_01',
      version: '2026.08.01',
      purpose: 'MEDICAL',
      epfoSection: 'Para 68J Employees\' Provident Funds Scheme, 1952',
      effectiveDate: '2026-08-01',
      minServiceMonths: 0,
      formulaDescription: 'MIN(Employee Share, Monthly Wage * 6)',
      requiredDocuments: ['Certificate of hospitalization/doctor prescription', 'Form 31 medical Annexure'],
      statutorySource: 'EPFO Central Board of Trustees Guideline 68J',
      maxCorpusPercent: 90,
    },
    {
      id: 'HOUSE_PARAM_68B_01',
      version: '2026.08.01',
      purpose: 'HOUSING',
      epfoSection: 'Para 68B Employees\' Provident Funds Scheme, 1952',
      effectiveDate: '2026-08-01',
      minServiceMonths: 60,
      formulaDescription: 'MIN((Employee Share + Employer Share) * 90%, Total Corpus)',
      requiredDocuments: ['Agreement for Sale / Allotment letter / Approved house plan', 'Bank loan sanction copy if applicable'],
      statutorySource: 'EPFO Operational Manual Chapter 8 - Housing',
      maxCorpusPercent: 90,
    },
    {
      id: 'RET_PARAM_69_01',
      version: '2026.08.01',
      purpose: 'RETIREMENT',
      epfoSection: 'Para 69 Employees\' Provident Funds Scheme, 1952',
      effectiveDate: '2026-08-01',
      minServiceMonths: 0,
      formulaDescription: 'MIN(Total Balance * 90%, Total Balance)',
      requiredDocuments: ['Age verification document (Birth cert/Passport/Aadhaar)', 'Employer service closure letter'],
      statutorySource: 'EPFO Notification on Pre-Retirement Benefit',
      maxCorpusPercent: 90,
    },
  ]

  return {
    version: 'EPFO_2026_08_01',
    releaseDate: '01-Aug-2026',
    signature: 'ED-EPFO-CENTRAL-SIG-20260801-VALID',
    sha256Checksum: checksumFor(rules),
    description: 'Official EPFO Deterministic Ruleset (v2026.08.01)',
    rules,
  }
}

function buildRuleset20260901(): Ruleset {
  const base = buildRuleset20260801()
  const updatedRules = base.rules.map((r) =>
    r.purpose === 'HOUSING'
      ? {
          ...r,
          id: 'HOUSE_PARAM_68B_02',
          version: '2026.09.01',
          formulaDescription: 'MIN((Employee Share + Employer Share) * 95%, Total Corpus)',
          maxCorpusPercent: 95,
        }
      : { ...r, version: '2026.09.01' },
  )
  return {
    version: 'EPFO_2026_09_01',
    releaseDate: '01-Sep-2026 (Preview)',
    signature: 'ED-EPFO-CENTRAL-SIG-20260901-VALID',
    sha256Checksum: checksumFor(updatedRules),
    description: 'EPFO Updated Ruleset with Expanded Housing Advance (v2026.09.01)',
    rules: updatedRules,
  }
}

export const RULESET_2026_08_01 = buildRuleset20260801()
export const RULESET_2026_09_01 = buildRuleset20260901()
export const ALL_RULESETS = [RULESET_2026_08_01, RULESET_2026_09_01]
