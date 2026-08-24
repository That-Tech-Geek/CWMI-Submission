package com.example.domain.audit

import com.example.domain.models.MemberSnapshot
import java.security.MessageDigest

object AuditCrypto {

  fun sha256(input: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))
    val result = StringBuilder()
    for (b in bytes) {
      result.append(String.format("%02x", b))
    }
    return result.toString()
  }

  fun generateDecisionHash(
    snapshot: MemberSnapshot,
    rulesetVersion: String,
    engineVersion: String,
    outcome: String,
    maxEligibleAmountPaise: Long
  ): String {
    // Canonical deterministic serialization string
    val canonicalPayload = buildString {
      append("memberId=").append(snapshot.memberId).append("|")
      append("totalBalance=").append(snapshot.totalBalancePaise).append("|")
      append("employeeShare=").append(snapshot.employeeSharePaise).append("|")
      append("employerShare=").append(snapshot.employerSharePaise).append("|")
      append("monthlyWage=").append(snapshot.monthlyBasicPlusDaPaise).append("|")
      append("membershipMonths=").append(snapshot.membershipMonths).append("|")
      append("purpose=").append(snapshot.purpose).append("|")
      append("requestedAmount=").append(snapshot.requestedAmountPaise).append("|")
      append("maxEligible=").append(maxEligibleAmountPaise).append("|")
      append("outcome=").append(outcome).append("|")
      append("ruleset=").append(rulesetVersion).append("|")
      append("engine=").append(engineVersion)
    }
    return sha256(canonicalPayload)
  }

  fun generateIdempotencyKey(memberId: String, purpose: String, amountPaise: Long, timestampEpoch: Long): String {
    val payload = "$memberId:$purpose:$amountPaise:${timestampEpoch / 60000}" // minute bucket for idempotency demo
    return "IDEM-" + sha256(payload).take(16).uppercase()
  }
}
