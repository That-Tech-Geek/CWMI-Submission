package com.example.data.repositories

import com.example.domain.audit.AuditCrypto
import com.example.domain.models.AuditRecord
import com.example.domain.models.Claim
import com.example.domain.models.ClaimDocument
import com.example.domain.models.ClaimStatus
import com.example.domain.models.ClaimTimelineEvent
import com.example.domain.models.Member
import com.example.domain.models.UploadStatus
import com.example.domain.models.WithdrawalPurpose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class ClaimRepository {

  private val _claims = MutableStateFlow<List<Claim>>(emptyList())
  val claims: StateFlow<List<Claim>> = _claims.asStateFlow()

  private val _auditRecords = MutableStateFlow<List<AuditRecord>>(emptyList())
  val auditRecords: StateFlow<List<AuditRecord>> = _auditRecords.asStateFlow()

  init {
    // Populate an initial historical claim for demonstration
    val initialClaim = Claim(
      claimId = "CLM-2026-88412",
      idempotencyKey = "IDEM-7F2A190B82",
      memberId = "DEMO-001",
      memberName = "Ramesh Kumar Sharma",
      uan = "101294829104",
      purpose = WithdrawalPurpose.EDUCATION,
      requestedAmountPaise = 4_000_000L, // ₹40,000
      eligibleAmountPaise = 4_100_000L,  // ₹41,000
      status = ClaimStatus.SANCTION,
      rulesetVersion = "EPFO_2026_08_01",
      engineVersion = "1.0.0",
      decisionHash = "8f91c7a2b9e403d156fc2a781b490f238ad8291f09c8491bb40219cba294c2a7",
      documents = listOf(
        ClaimDocument(
          id = "DOC-01",
          fileName = "College_Fee_Structure.pdf",
          fileType = "application/pdf",
          sizeBytes = 245_120L,
          sha256Checksum = "4a5c68b209e912f718293e0b49c81a6291b582910fae1903",
          isEncrypted = true,
          uploadStatus = UploadStatus.SYNCED,
          storagePath = "claims/CLM-2026-88412/documents/doc_01.enc"
        ),
        ClaimDocument(
          id = "DOC-02",
          fileName = "Declaration_Form_31.pdf",
          fileType = "application/pdf",
          sizeBytes = 118_400L,
          sha256Checksum = "91a84f00192e48bb9281a82c40192ea019284ba10291a4b9",
          isEncrypted = true,
          uploadStatus = UploadStatus.SYNCED,
          storagePath = "claims/CLM-2026-88412/documents/doc_02.enc"
        )
      ),
      events = listOf(
        ClaimTimelineEvent("EV-1", ClaimStatus.CREATED, "18-Aug-2026 10:14", "Claim draft initiated with local decision hash"),
        ClaimTimelineEvent("EV-2", ClaimStatus.VALIDATED, "18-Aug-2026 10:14", "Deterministic rules validation passed"),
        ClaimTimelineEvent("EV-3", ClaimStatus.DOCUMENTS_READY, "18-Aug-2026 10:15", "Encrypted document hashes staged locally"),
        ClaimTimelineEvent("EV-4", ClaimStatus.SUBMITTED, "18-Aug-2026 10:16", "Uploaded via WorkManager queue to Field Office Delhi South"),
        ClaimTimelineEvent("EV-5", ClaimStatus.VERIFICATION, "19-Aug-2026 14:30", "Digital signature verification completed"),
        ClaimTimelineEvent("EV-6", ClaimStatus.SANCTION, "21-Aug-2026 16:45", "Claim approved for ₹40,000. NEFT mandate queued")
      ),
      createdAt = "18-Aug-2026 10:14 IST",
      updatedAt = "21-Aug-2026 16:45 IST"
    )
    _claims.value = listOf(initialClaim)
  }

  fun recordAudit(audit: AuditRecord) {
    _auditRecords.update { listOf(audit) + it.take(19) }
  }

  fun submitNewClaim(
    member: Member,
    audit: AuditRecord,
    purpose: WithdrawalPurpose,
    requestedPaise: Long,
    eligiblePaise: Long,
    documents: List<ClaimDocument>,
    isOffline: Boolean
  ): Claim {
    val dateStr = SimpleDateFormat("dd-MMM-yyyy HH:mm", Locale.ENGLISH).format(Date())
    val claimNum = (10000..99999).random()
    val claimId = "CLM-2026-$claimNum"
    val idemKey = AuditCrypto.generateIdempotencyKey(member.memberId, purpose.code, requestedPaise, System.currentTimeMillis())

    val initialEvents = mutableListOf(
      ClaimTimelineEvent("EV-" + UUID.randomUUID().toString().take(4), ClaimStatus.CREATED, "$dateStr IST", "Claim draft initiated"),
      ClaimTimelineEvent("EV-" + UUID.randomUUID().toString().take(4), ClaimStatus.VALIDATED, "$dateStr IST", "Calculated on-device: ${audit.rulesetVersion}"),
      ClaimTimelineEvent("EV-" + UUID.randomUUID().toString().take(4), ClaimStatus.DOCUMENTS_READY, "$dateStr IST", "${documents.size} documents staged & hashed locally")
    )

    if (!isOffline) {
      initialEvents.add(
        ClaimTimelineEvent("EV-" + UUID.randomUUID().toString().take(4), ClaimStatus.SUBMITTED, "$dateStr IST", "Transmitted to EPFO Regional Server")
      )
    }

    val claim = Claim(
      claimId = claimId,
      idempotencyKey = idemKey,
      memberId = member.memberId,
      memberName = member.name,
      uan = member.uan,
      purpose = purpose,
      requestedAmountPaise = requestedPaise,
      eligibleAmountPaise = eligiblePaise,
      status = if (isOffline) ClaimStatus.DOCUMENTS_READY else ClaimStatus.SUBMITTED,
      rulesetVersion = audit.rulesetVersion,
      engineVersion = audit.engineVersion,
      decisionHash = audit.decisionHash,
      documents = documents,
      events = initialEvents,
      createdAt = "$dateStr IST",
      updatedAt = "$dateStr IST",
      isOfflineSubmitted = isOffline
    )

    _claims.update { listOf(claim) + it }
    return claim
  }

  fun advanceClaimStatus(claimId: String) {
    _claims.update { list ->
      list.map { claim ->
        if (claim.claimId == claimId) {
          val nextStatus = when (claim.status) {
            ClaimStatus.CREATED -> ClaimStatus.VALIDATED
            ClaimStatus.VALIDATED -> ClaimStatus.DOCUMENTS_READY
            ClaimStatus.DOCUMENTS_READY -> ClaimStatus.SUBMITTED
            ClaimStatus.SUBMITTED -> ClaimStatus.VERIFICATION
            ClaimStatus.VERIFICATION -> ClaimStatus.SANCTION
            ClaimStatus.SANCTION -> ClaimStatus.PAYMENT
            ClaimStatus.PAYMENT -> ClaimStatus.PAYMENT
          }
          val dateStr = SimpleDateFormat("dd-MMM-yyyy HH:mm", Locale.ENGLISH).format(Date())
          val newEvent = ClaimTimelineEvent(
            eventId = "EV-" + UUID.randomUUID().toString().take(4),
            status = nextStatus,
            timestamp = "$dateStr IST",
            description = "State transition: ${nextStatus.displayName}"
          )
          claim.copy(
            status = nextStatus,
            events = claim.events + newEvent,
            updatedAt = "$dateStr IST",
            isOfflineSubmitted = false
          )
        } else claim
      }
    }
  }
}
