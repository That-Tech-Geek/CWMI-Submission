// Domain models — direct port of app/src/main/java/com/example/domain/models.

export type Paise = number

export const MoneyUtils = {
  formatInr(paise: Paise): string {
    const rupees = Math.floor(paise / 100)
    const formatted = inrFormatter.format(rupees)
    return formatted.startsWith('₹') ? formatted : '₹' + formatted.replace('INR', '').trim()
  },
  rupeesToPaise(rupees: number): Paise {
    return rupees * 100
  },
  paiseToRupees(paise: Paise): number {
    return Math.floor(paise / 100)
  },
}

const inrFormatter = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' })

export type CacheFreshness = 'FRESH' | 'STALE' | 'UNKNOWN'

export interface Member {
  memberId: string
  name: string
  uan: string
  totalBalancePaise: Paise
  employeeSharePaise: Paise
  employerSharePaise: Paise
  pensionSharePaise: Paise
  monthlyBasicPlusDaPaise: Paise
  membershipMonths: number
  kycStatus: string
  bankStatus: string
  aadharLinked: boolean
  lastVerifiedAt: string
  freshness: CacheFreshness
  stateVersion: number
}

export interface ContributionRecord {
  id: string
  wageMonth: string
  employeeSharePaise: Paise
  employerSharePaise: Paise
  pensionFundPaise: Paise
  depositDate: string
}

export type WithdrawalPurposeCode = 'EDUCATION' | 'MARRIAGE' | 'MEDICAL' | 'HOUSING' | 'RETIREMENT'

export interface WithdrawalPurposeMeta {
  name: WithdrawalPurposeCode
  code: string
  title: string
  titleHi: string
  epfoPara: string
  minServiceMonths: number
  description: string
  descriptionHi: string
  maxLimitText: string
}

export const WITHDRAWAL_PURPOSES: WithdrawalPurposeMeta[] = [
  {
    name: 'EDUCATION',
    code: 'education',
    title: 'Higher Education',
    titleHi: 'उच्च शिक्षा',
    epfoPara: 'EPF Para 68K',
    minServiceMonths: 84,
    description: 'Post-matriculation education of children / self',
    descriptionHi: 'बच्चों या स्वयं की उच्च शिक्षा के लिए',
    maxLimitText: 'Up to 50% of employee contribution',
  },
  {
    name: 'MARRIAGE',
    code: 'marriage',
    title: 'Marriage',
    titleHi: 'विवाह',
    epfoPara: 'EPF Para 68K',
    minServiceMonths: 84,
    description: 'Marriage of self, son, daughter, brother or sister',
    descriptionHi: 'स्वयं, बेटा, बेटी, भाई या बहन का विवाह',
    maxLimitText: 'Up to 50% of employee contribution',
  },
  {
    name: 'MEDICAL',
    code: 'medical',
    title: 'Medical Treatment',
    titleHi: 'चिकित्सा उपचार',
    epfoPara: 'EPF Para 68J',
    minServiceMonths: 0,
    description: 'Major illness / hospitalization for self or family',
    descriptionHi: 'स्वयं या परिवार के सदस्यों के गंभीर इलाज हेतु',
    maxLimitText: '6 months basic wages + DA, or total employee share',
  },
  {
    name: 'HOUSING',
    code: 'housing',
    title: 'Purchase / Construction of House',
    titleHi: 'मकान / प्लॉट क्रय या निर्माण',
    epfoPara: 'EPF Para 68B',
    minServiceMonths: 60,
    description: 'Purchase of dwelling house/flat or construction',
    descriptionHi: 'मकान, फ्लैट खरीदने अथवा निर्माण कार्य हेतु',
    maxLimitText: 'Up to 90% of total balance (Employee + Employer)',
  },
  {
    name: 'RETIREMENT',
    code: 'retirement',
    title: 'Pre-Retirement / Final Settlement',
    titleHi: 'सेवानिवृत्ति पूर्व / अंतिम निपटान',
    epfoPara: 'EPF Para 69',
    minServiceMonths: 0,
    description: 'After attaining age 54 years or on superannuation',
    descriptionHi: '54 वर्ष की आयु पूर्ण होने पर अथवा सेवानिवृत्ति पर',
    maxLimitText: 'Up to 90% of total balance',
  },
]

export const purposeByName = (name: WithdrawalPurposeCode): WithdrawalPurposeMeta =>
  WITHDRAWAL_PURPOSES.find((p) => p.name === name)!

export interface EpfoRule {
  id: string
  version: string
  purpose: WithdrawalPurposeCode
  epfoSection: string
  effectiveDate: string
  minServiceMonths: number
  formulaDescription: string
  requiredDocuments: string[]
  statutorySource: string
  // Corpus percentage cap for corpus-based advances (housing). Data-driven so a
  // ruleset re-issue under a new rule id cannot silently change the limit.
  maxCorpusPercent: number
}

export interface Ruleset {
  version: string
  releaseDate: string
  signature: string
  sha256Checksum: string
  description: string
  rules: EpfoRule[]
}

export type DecisionOutcome =
  | 'ELIGIBLE'
  | 'EXCEEDS_MAX_ELIGIBLE'
  | 'INSUFFICIENT_SERVICE'
  | 'KYC_INCOMPLETE'
  | 'BANK_NOT_VERIFIED'

export interface CalculationStep {
  label: string
  expression: string
  evaluatedValue: string
  isPass: boolean
}

export interface MemberSnapshot {
  memberId: string
  totalBalancePaise: Paise
  employeeSharePaise: Paise
  employerSharePaise: Paise
  monthlyBasicPlusDaPaise: Paise
  membershipMonths: number
  purpose: string
  requestedAmountPaise: Paise
}

export interface AuditRecord {
  decisionId: string
  outcome: DecisionOutcome
  requestedAmountPaise: Paise
  maxEligibleAmountPaise: Paise
  rulesetVersion: string
  engineVersion: string
  timestampEpochMs: number
  decisionHash: string
  memberSnapshot: MemberSnapshot
  steps: CalculationStep[]
  ruleApplied: string
  summaryExplanation: string
}

export const CLAIM_STATUSES = [
  'CREATED',
  'VALIDATED',
  'DOCUMENTS_READY',
  'SUBMITTED',
  'VERIFICATION',
  'SANCTION',
  'PAYMENT',
] as const

export type ClaimStatus = (typeof CLAIM_STATUSES)[number]

export const CLAIM_STATUS_META: Record<ClaimStatus, { displayName: string; stepNumber: number }> = {
  CREATED: { displayName: 'Draft Created', stepNumber: 1 },
  VALIDATED: { displayName: 'Rules Validated', stepNumber: 2 },
  DOCUMENTS_READY: { displayName: 'Documents Staged', stepNumber: 3 },
  SUBMITTED: { displayName: 'Submitted to Field Office', stepNumber: 4 },
  VERIFICATION: { displayName: 'Employer Verification', stepNumber: 5 },
  SANCTION: { displayName: 'Sanction Approved', stepNumber: 6 },
  PAYMENT: { displayName: 'Dispatched to Bank', stepNumber: 7 },
}

export type UploadStatus = 'QUEUED' | 'UPLOADING' | 'SYNCED' | 'FAILED_RETRYING'

export interface ClaimDocument {
  id: string
  fileName: string
  fileType: string
  sizeBytes: number
  sha256Checksum: string
  isEncrypted: boolean
  uploadStatus: UploadStatus
  storagePath: string
}

export interface ClaimTimelineEvent {
  eventId: string
  status: ClaimStatus
  timestamp: string
  description: string
  authority: string
}

export interface Claim {
  claimId: string
  idempotencyKey: string
  memberId: string
  memberName: string
  uan: string
  purpose: WithdrawalPurposeCode
  requestedAmountPaise: Paise
  eligibleAmountPaise: Paise
  status: ClaimStatus
  rulesetVersion: string
  engineVersion: string
  decisionHash: string
  documents: ClaimDocument[]
  events: ClaimTimelineEvent[]
  createdAt: string
  updatedAt: string
  isOfflineSubmitted: boolean
}
