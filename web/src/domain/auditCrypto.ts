// Port of domain/audit/AuditCrypto.kt — hashes are byte-identical to the JVM build.
import { sha256Hex } from './sha256'
import type { MemberSnapshot, Paise } from './models'

export const AuditCrypto = {
  sha256(input: string): string {
    return sha256Hex(input)
  },

  generateDecisionHash(
    snapshot: MemberSnapshot,
    rulesetVersion: string,
    engineVersion: string,
    outcome: string,
    maxEligibleAmountPaise: Paise,
  ): string {
    const canonicalPayload =
      `memberId=${snapshot.memberId}|` +
      `totalBalance=${snapshot.totalBalancePaise}|` +
      `employeeShare=${snapshot.employeeSharePaise}|` +
      `employerShare=${snapshot.employerSharePaise}|` +
      `monthlyWage=${snapshot.monthlyBasicPlusDaPaise}|` +
      `membershipMonths=${snapshot.membershipMonths}|` +
      `purpose=${snapshot.purpose}|` +
      `requestedAmount=${snapshot.requestedAmountPaise}|` +
      `maxEligible=${maxEligibleAmountPaise}|` +
      `outcome=${outcome}|` +
      `ruleset=${rulesetVersion}|` +
      `engine=${engineVersion}`
    return sha256Hex(canonicalPayload)
  },

  generateIdempotencyKey(memberId: string, purpose: string, amountPaise: Paise, timestampEpoch: number): string {
    const payload = `${memberId}:${purpose}:${amountPaise}:${Math.floor(timestampEpoch / 60000)}`
    return 'IDEM-' + sha256Hex(payload).slice(0, 16).toUpperCase()
  },
}
