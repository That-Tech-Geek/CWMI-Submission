package com.example.domain.models

enum class ClaimStatus(val displayName: String, val stepNumber: Int) {
  CREATED("Draft Created", 1),
  VALIDATED("Rules Validated", 2),
  DOCUMENTS_READY("Documents Staged", 3),
  SUBMITTED("Submitted to Field Office", 4),
  VERIFICATION("Employer Verification", 5),
  SANCTION("Sanction Approved", 6),
  PAYMENT("Dispatched to Bank", 7)
}

enum class UploadStatus {
  QUEUED,
  UPLOADING,
  SYNCED,
  FAILED_RETRYING
}

data class ClaimDocument(
  val id: String,
  val fileName: String,
  val fileType: String,
  val sizeBytes: Long,
  val sha256Checksum: String,
  val isEncrypted: Boolean = true,
  val uploadStatus: UploadStatus = UploadStatus.QUEUED,
  val storagePath: String = ""
)

data class ClaimTimelineEvent(
  val eventId: String,
  val status: ClaimStatus,
  val timestamp: String,
  val description: String,
  val authority: String = "EPFO Local System"
)

data class Claim(
  val claimId: String,
  val idempotencyKey: String,
  val memberId: String,
  val memberName: String,
  val uan: String,
  val purpose: WithdrawalPurpose,
  val requestedAmountPaise: Paise,
  val eligibleAmountPaise: Paise,
  val status: ClaimStatus,
  val rulesetVersion: String,
  val engineVersion: String,
  val decisionHash: String,
  val documents: List<ClaimDocument>,
  val events: List<ClaimTimelineEvent>,
  val createdAt: String,
  val updatedAt: String,
  val isOfflineSubmitted: Boolean = false
)
