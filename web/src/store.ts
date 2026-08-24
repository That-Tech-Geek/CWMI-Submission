// Central store — ports MemberRepository, ClaimRepository, RulesetRepository,
// UploadQueueRepository and EpfoViewModel into one external store for React.
// Includes the robustness fixes validated during load testing:
// UUID claim IDs, enforced idempotency, bounded lists, nonce-based doc checksums.
import { useSyncExternalStore } from 'react'
import { AuditCrypto } from './domain/auditCrypto'
import { ALL_RULESETS, RULESET_2026_08_01 } from './domain/defaultRulesets'
import type { AppLanguage } from './domain/i18n'
import type {
  AuditRecord,
  Claim,
  ClaimDocument,
  ClaimStatus,
  ContributionRecord,
  Member,
  Ruleset,
  WithdrawalPurposeCode,
} from './domain/models'
import { CLAIM_STATUS_META, MoneyUtils, purposeByName } from './domain/models'
import { evaluate } from './domain/rulesEngine'

export type AppNavTab = 'WITHDRAW' | 'CHECK_PF' | 'TRACK_CLAIMS' | 'AUDIT_RULES'
export type ThemeMode = 'LIGHT' | 'DARK' | 'SYSTEM'
export type WithdrawFlowStep = 'ACTION_SELECT' | 'PURPOSE_SELECT' | 'AMOUNT_ENTRY' | 'RESULT' | 'CLAIM_REVIEW'

export interface WithdrawUiState {
  currentStep: WithdrawFlowStep
  selectedPurpose: WithdrawalPurposeCode | null
  enteredAmountRupees: string
  currentAuditRecord: AuditRecord | null
  isDetailsExpanded: boolean
  stagedDocuments: ClaimDocument[]
  newlyCreatedClaim: Claim | null
}

const MAX_CLAIMS_RETAINED = 500
const MAX_EVENTS_PER_CLAIM = 100
const MAX_PENDING_DOCUMENTS = 200
const MAX_AUDIT_RECORDS = 20

export interface AppState {
  member: Member
  isOnline: boolean
  contributions: ContributionRecord[]
  claims: Claim[]
  auditRecords: AuditRecord[]
  activeRuleset: Ruleset
  availableRulesets: Ruleset[]
  pendingDocuments: ClaimDocument[]
  activeTab: AppNavTab
  language: AppLanguage
  themeMode: ThemeMode
  withdraw: WithdrawUiState
}

const INITIAL_MEMBER: Member = {
  memberId: 'DEMO-001',
  name: 'Ramesh Kumar Sharma',
  uan: '101294829104',
  totalBalancePaise: 8_200_000, // ₹82,000
  employeeSharePaise: 4_100_000, // ₹41,000
  employerSharePaise: 2_700_000, // ₹27,000
  pensionSharePaise: 1_400_000, // ₹14,000
  monthlyBasicPlusDaPaise: 2_500_000, // ₹25,000
  membershipMonths: 96,
  kycStatus: 'VERIFIED',
  bankStatus: 'VERIFIED',
  aadharLinked: true,
  lastVerifiedAt: 'Today at 13:42 IST',
  freshness: 'FRESH',
  stateVersion: 17,
}

const INITIAL_CONTRIBUTIONS: ContributionRecord[] = [
  { id: 'CR-101', wageMonth: 'Jul 2026', employeeSharePaise: 180_000, employerSharePaise: 55_000, pensionFundPaise: 125_000, depositDate: '05-Aug-2026' },
  { id: 'CR-102', wageMonth: 'Jun 2026', employeeSharePaise: 180_000, employerSharePaise: 55_000, pensionFundPaise: 125_000, depositDate: '04-Jul-2026' },
  { id: 'CR-103', wageMonth: 'May 2026', employeeSharePaise: 180_000, employerSharePaise: 55_000, pensionFundPaise: 125_000, depositDate: '06-Jun-2026' },
  { id: 'CR-104', wageMonth: 'Apr 2026', employeeSharePaise: 180_000, employerSharePaise: 55_000, pensionFundPaise: 125_000, depositDate: '05-May-2026' },
  { id: 'CR-105', wageMonth: 'Mar 2026', employeeSharePaise: 180_000, employerSharePaise: 55_000, pensionFundPaise: 125_000, depositDate: '05-Apr-2026' },
  { id: 'CR-106', wageMonth: 'Feb 2026', employeeSharePaise: 180_000, employerSharePaise: 55_000, pensionFundPaise: 125_000, depositDate: '04-Mar-2026' },
  { id: 'CR-107', wageMonth: 'Jan 2026', employeeSharePaise: 180_000, employerSharePaise: 55_000, pensionFundPaise: 125_000, depositDate: '05-Feb-2026' },
]

const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']

export function formatTimestamp(d = new Date()): string {
  const dd = String(d.getDate()).padStart(2, '0')
  const hh = String(d.getHours()).padStart(2, '0')
  const mm = String(d.getMinutes()).padStart(2, '0')
  return `${dd}-${MONTHS[d.getMonth()]}-${d.getFullYear()} ${hh}:${mm}`
}

function initialClaim(): Claim {
  return {
    claimId: 'CLM-2026-88412',
    idempotencyKey: 'IDEM-7F2A190B82',
    memberId: 'DEMO-001',
    memberName: 'Ramesh Kumar Sharma',
    uan: '101294829104',
    purpose: 'EDUCATION',
    requestedAmountPaise: 4_000_000, // ₹40,000
    eligibleAmountPaise: 4_100_000, // ₹41,000
    status: 'SANCTION',
    rulesetVersion: 'EPFO_2026_08_01',
    engineVersion: '1.0.0',
    decisionHash: '8f91c7a2b9e403d156fc2a781b490f238ad8291f09c8491bb40219cba294c2a7',
    documents: [
      {
        id: 'DOC-01',
        fileName: 'College_Fee_Structure.pdf',
        fileType: 'application/pdf',
        sizeBytes: 245_120,
        sha256Checksum: '4a5c68b209e912f718293e0b49c81a6291b582910fae1903',
        isEncrypted: true,
        uploadStatus: 'SYNCED',
        storagePath: 'claims/CLM-2026-88412/documents/doc_01.enc',
      },
      {
        id: 'DOC-02',
        fileName: 'Declaration_Form_31.pdf',
        fileType: 'application/pdf',
        sizeBytes: 118_400,
        sha256Checksum: '91a84f00192e48bb9281a82c40192ea019284ba10291a4b9',
        isEncrypted: true,
        uploadStatus: 'SYNCED',
        storagePath: 'claims/CLM-2026-88412/documents/doc_02.enc',
      },
    ],
    events: [
      { eventId: 'EV-1', status: 'CREATED', timestamp: '18-Aug-2026 10:14', description: 'Claim draft initiated with local decision hash', authority: 'EPFO Local System' },
      { eventId: 'EV-2', status: 'VALIDATED', timestamp: '18-Aug-2026 10:14', description: 'Deterministic rules validation passed', authority: 'EPFO Local System' },
      { eventId: 'EV-3', status: 'DOCUMENTS_READY', timestamp: '18-Aug-2026 10:15', description: 'Encrypted document hashes staged locally', authority: 'EPFO Local System' },
      { eventId: 'EV-4', status: 'SUBMITTED', timestamp: '18-Aug-2026 10:16', description: 'Uploaded via WorkManager queue to Field Office Delhi South', authority: 'EPFO Local System' },
      { eventId: 'EV-5', status: 'VERIFICATION', timestamp: '19-Aug-2026 14:30', description: 'Digital signature verification completed', authority: 'EPFO Local System' },
      { eventId: 'EV-6', status: 'SANCTION', timestamp: '21-Aug-2026 16:45', description: 'Claim approved for ₹40,000. NEFT mandate queued', authority: 'EPFO Local System' },
    ],
    createdAt: '18-Aug-2026 10:14 IST',
    updatedAt: '21-Aug-2026 16:45 IST',
    isOfflineSubmitted: false,
  }
}

const initialWithdraw: WithdrawUiState = {
  currentStep: 'ACTION_SELECT',
  selectedPurpose: null,
  enteredAmountRupees: '40000',
  currentAuditRecord: null,
  isDetailsExpanded: true,
  stagedDocuments: [],
  newlyCreatedClaim: null,
}

function createInitialState(): AppState {
  return {
    member: INITIAL_MEMBER,
    isOnline: true,
    contributions: INITIAL_CONTRIBUTIONS,
    claims: [initialClaim()],
    auditRecords: [],
    activeRuleset: RULESET_2026_08_01,
    availableRulesets: ALL_RULESETS,
    pendingDocuments: [],
    activeTab: 'WITHDRAW',
    language: 'ENGLISH',
    themeMode: 'SYSTEM',
    withdraw: initialWithdraw,
  }
}

let state: AppState = createInitialState()
const listeners = new Set<() => void>()

function setState(partial: Partial<AppState>) {
  state = { ...state, ...partial }
  listeners.forEach((l) => l())
}

export function useApp(): AppState {
  return useSyncExternalStore(
    (cb) => {
      listeners.add(cb)
      return () => listeners.delete(cb)
    },
    () => state,
  )
}

// ---------------- repositories / view-model actions ----------------

export const actions = {
  setTab(tab: AppNavTab) {
    setState({ activeTab: tab })
    if (tab === 'WITHDRAW') actions.resetFlow()
  },

  setLanguage(lang: AppLanguage) {
    setState({ language: lang })
  },

  toggleLanguage() {
    setState({ language: state.language === 'ENGLISH' ? 'HINDI' : 'ENGLISH' })
  },

  toggleThemeMode() {
    const next: ThemeMode =
      state.themeMode === 'LIGHT' ? 'DARK' : state.themeMode === 'DARK' ? 'SYSTEM' : 'DARK'
    setState({ themeMode: next })
  },

  toggleNetworkSimulation() {
    const isOnline = !state.isOnline
    setState({
      isOnline,
      member: {
        ...state.member,
        freshness: isOnline ? 'FRESH' : 'STALE',
        lastVerifiedAt: isOnline ? 'Verified just now' : 'Cached (Offline mode)',
      },
    })
  },

  updateDemoMemberBalance(rupees: number, months: number, kycOk: boolean, bankOk: boolean) {
    const totalPaise = MoneyUtils.rupeesToPaise(rupees)
    const empPaise = Math.floor(totalPaise / 2)
    const emprPaise = Math.floor((totalPaise * 33) / 100)
    setState({
      member: {
        ...state.member,
        totalBalancePaise: totalPaise,
        employeeSharePaise: empPaise,
        employerSharePaise: emprPaise,
        pensionSharePaise: totalPaise - empPaise - emprPaise,
        membershipMonths: months,
        kycStatus: kycOk ? 'VERIFIED' : 'PENDING',
        bankStatus: bankOk ? 'VERIFIED' : 'PENDING',
        stateVersion: state.member.stateVersion + 1,
      },
    })
    if (state.withdraw.currentStep === 'RESULT') actions.calculateEligibility()
  },

  // --- 3-Tap Withdraw Flow ---

  startWithdrawFlow() {
    setState({
      withdraw: {
        ...state.withdraw,
        currentStep: 'PURPOSE_SELECT',
        selectedPurpose: null,
        currentAuditRecord: null,
        newlyCreatedClaim: null,
      },
    })
  },

  selectPurpose(purpose: WithdrawalPurposeCode) {
    const defaultAmount = {
      EDUCATION: '40000',
      MEDICAL: '35000',
      MARRIAGE: '40000',
      HOUSING: '70000',
      RETIREMENT: '75000',
    }[purpose]
    setState({
      withdraw: { ...state.withdraw, selectedPurpose: purpose, enteredAmountRupees: defaultAmount, currentStep: 'AMOUNT_ENTRY' },
    })
  },

  navigateToPurposeWithdrawal(purpose: WithdrawalPurposeCode, customAmount?: string) {
    actions.selectPurpose(purpose)
    if (customAmount != null) actions.updateEnteredAmount(customAmount)
    setState({ activeTab: 'WITHDRAW' })
  },

  updateEnteredAmount(amountRupees: string) {
    setState({ withdraw: { ...state.withdraw, enteredAmountRupees: amountRupees.replace(/\D/g, '') } })
  },

  calculateEligibility() {
    const purpose = purposeByName(state.withdraw.selectedPurpose ?? 'EDUCATION')
    const rupees = parseInt(state.withdraw.enteredAmountRupees, 10) || 40_000
    const paise = MoneyUtils.rupeesToPaise(rupees)
    const auditRecord = evaluate(state.member, purpose, paise, state.activeRuleset)
    setState({
      auditRecords: [auditRecord, ...state.auditRecords].slice(0, MAX_AUDIT_RECORDS),
      withdraw: { ...state.withdraw, currentAuditRecord: auditRecord, currentStep: 'RESULT', isDetailsExpanded: true },
    })
  },

  requestMaxEligibleInstead() {
    const audit = state.withdraw.currentAuditRecord
    if (!audit) return
    setState({
      withdraw: { ...state.withdraw, enteredAmountRupees: String(MoneyUtils.paiseToRupees(audit.maxEligibleAmountPaise)) },
    })
    actions.calculateEligibility()
  },

  toggleDetailsExpansion() {
    setState({ withdraw: { ...state.withdraw, isDetailsExpanded: !state.withdraw.isDetailsExpanded } })
  },

  stageDocument(fileName: string, sizeBytes: number): ClaimDocument {
    const id = 'DOC-' + crypto.randomUUID().slice(0, 12).toUpperCase()
    const nonce = crypto.randomUUID()
    const doc: ClaimDocument = {
      id,
      fileName,
      fileType: fileName.toLowerCase().endsWith('.pdf') ? 'application/pdf' : 'image/jpeg',
      sizeBytes,
      sha256Checksum: AuditCrypto.sha256(`${fileName}:${sizeBytes}:${nonce}`).slice(0, 48),
      isEncrypted: true,
      uploadStatus: 'QUEUED',
      storagePath: `queue/staged/${id}.enc`,
    }
    setState({ pendingDocuments: [...state.pendingDocuments, doc].slice(-MAX_PENDING_DOCUMENTS) })
    return doc
  },

  proceedToClaimReview() {
    const purpose = state.withdraw.selectedPurpose ?? 'EDUCATION'
    setState({ pendingDocuments: [] })
    const doc1 = actions.stageDocument(`${purpose}_Undertaking_Form_31.pdf`, 148_200)
    const doc2 = actions.stageDocument(`${purpose}_Supporting_Proof.pdf`, 284_100)
    setState({
      withdraw: { ...state.withdraw, currentStep: 'CLAIM_REVIEW', stagedDocuments: [doc1, doc2] },
    })
  },

  submitClaim() {
    const audit = state.withdraw.currentAuditRecord
    if (!audit) return
    const purpose = state.withdraw.selectedPurpose ?? 'EDUCATION'
    const currentMember = state.member
    const staged = state.pendingDocuments
    const offline = !state.isOnline

    const dateStr = formatTimestamp()
    const claimId = 'CLM-2026-' + crypto.randomUUID().slice(0, 12).toUpperCase()
    const idemKey = AuditCrypto.generateIdempotencyKey(currentMember.memberId, purposeByName(purpose).code, audit.requestedAmountPaise, Date.now())

    // Idempotency: a retry of the same request within the key's time bucket
    // returns the already-created claim instead of creating a duplicate.
    const existing = state.claims.find((c) => c.idempotencyKey === idemKey)
    if (existing) {
      setState({ withdraw: { ...state.withdraw, newlyCreatedClaim: existing } })
      return
    }

    const events: Claim['events'] = [
      { eventId: 'EV-' + crypto.randomUUID().slice(0, 4), status: 'CREATED', timestamp: `${dateStr} IST`, description: 'Claim draft initiated', authority: 'EPFO Local System' },
      { eventId: 'EV-' + crypto.randomUUID().slice(0, 4), status: 'VALIDATED', timestamp: `${dateStr} IST`, description: `Calculated on-device: ${audit.rulesetVersion}`, authority: 'EPFO Local System' },
      { eventId: 'EV-' + crypto.randomUUID().slice(0, 4), status: 'DOCUMENTS_READY', timestamp: `${dateStr} IST`, description: `${staged.length} documents staged & hashed locally`, authority: 'EPFO Local System' },
    ]
    if (!offline) {
      events.push({ eventId: 'EV-' + crypto.randomUUID().slice(0, 4), status: 'SUBMITTED', timestamp: `${dateStr} IST`, description: 'Transmitted to EPFO Regional Server', authority: 'EPFO Local System' })
    }

    const claim: Claim = {
      claimId,
      idempotencyKey: idemKey,
      memberId: currentMember.memberId,
      memberName: currentMember.name,
      uan: currentMember.uan,
      purpose,
      requestedAmountPaise: audit.requestedAmountPaise,
      eligibleAmountPaise: audit.maxEligibleAmountPaise,
      status: offline ? 'DOCUMENTS_READY' : 'SUBMITTED',
      rulesetVersion: audit.rulesetVersion,
      engineVersion: audit.engineVersion,
      decisionHash: audit.decisionHash,
      documents: staged,
      events,
      createdAt: `${dateStr} IST`,
      updatedAt: `${dateStr} IST`,
      isOfflineSubmitted: offline,
    }

    const syncedDocs = state.isOnline ? state.pendingDocuments.map((d) => ({ ...d, uploadStatus: 'SYNCED' as const })) : state.pendingDocuments
    setState({
      claims: [claim, ...state.claims].slice(0, MAX_CLAIMS_RETAINED),
      pendingDocuments: syncedDocs,
      withdraw: { ...state.withdraw, newlyCreatedClaim: claim },
    })
  },

  resetFlow() {
    setState({ withdraw: initialWithdraw })
  },

  advanceClaimStatus(claimId: string) {
    const nextOf: Record<ClaimStatus, ClaimStatus> = {
      CREATED: 'VALIDATED',
      VALIDATED: 'DOCUMENTS_READY',
      DOCUMENTS_READY: 'SUBMITTED',
      SUBMITTED: 'VERIFICATION',
      VERIFICATION: 'SANCTION',
      SANCTION: 'PAYMENT',
      PAYMENT: 'PAYMENT',
    }
    const dateStr = formatTimestamp()
    setState({
      claims: state.claims.map((claim) => {
        if (claim.claimId !== claimId) return claim
        const nextStatus = nextOf[claim.status]
        return {
          ...claim,
          status: nextStatus,
          events: [
            ...claim.events,
            {
              eventId: 'EV-' + crypto.randomUUID().slice(0, 4),
              status: nextStatus,
              timestamp: `${dateStr} IST`,
              description: `State transition: ${CLAIM_STATUS_META[nextStatus].displayName}`,
              authority: 'EPFO Local System',
            },
          ].slice(-MAX_EVENTS_PER_CLAIM),
          updatedAt: `${dateStr} IST`,
          isOfflineSubmitted: false,
        }
      }),
    })
  },

  switchRuleset(version: string) {
    const target = state.availableRulesets.find((r) => r.version === version)
    if (!target) return
    // Refuse incomplete rulesets so a malformed one can never crash an evaluation.
    const covered = new Set(target.rules.map((r) => r.purpose))
    if (!['EDUCATION', 'MARRIAGE', 'MEDICAL', 'HOUSING', 'RETIREMENT'].every((p) => covered.has(p as WithdrawalPurposeCode))) return
    setState({ activeRuleset: target })
    if (state.withdraw.currentStep === 'RESULT') actions.calculateEligibility()
  },

  verifyActiveRulesetChecksum(): boolean {
    const current = state.activeRuleset
    const content = current.rules.map((r) => `${r.id}:${r.formulaDescription}:${r.minServiceMonths}`).join(';')
    return AuditCrypto.sha256(content) === current.sha256Checksum
  },
}
