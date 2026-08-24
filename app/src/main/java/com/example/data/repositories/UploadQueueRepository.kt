package com.example.data.repositories

import com.example.domain.audit.AuditCrypto
import com.example.domain.models.ClaimDocument
import com.example.domain.models.UploadStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class UploadQueueRepository {

  private val _pendingDocuments = MutableStateFlow<List<ClaimDocument>>(emptyList())
  val pendingDocuments: StateFlow<List<ClaimDocument>> = _pendingDocuments.asStateFlow()

  fun stageDocument(fileName: String, sizeBytes: Long): ClaimDocument {
    val id = "DOC-" + UUID.randomUUID().toString().take(6).uppercase()
    val hash = AuditCrypto.sha256("$fileName:$sizeBytes:${System.currentTimeMillis()}").take(48)
    val doc = ClaimDocument(
      id = id,
      fileName = fileName,
      fileType = if (fileName.endsWith(".pdf", ignoreCase = true)) "application/pdf" else "image/jpeg",
      sizeBytes = sizeBytes,
      sha256Checksum = hash,
      isEncrypted = true,
      uploadStatus = UploadStatus.QUEUED,
      storagePath = "queue/staged/$id.enc"
    )
    _pendingDocuments.update { it + doc }
    return doc
  }

  fun removeDocument(docId: String) {
    _pendingDocuments.update { it.filter { d -> d.id != docId } }
  }

  fun syncQueue(isOnline: Boolean) {
    if (!isOnline) return
    _pendingDocuments.update { list ->
      list.map { it.copy(uploadStatus = UploadStatus.SYNCED) }
    }
  }

  fun clearStaged() {
    _pendingDocuments.value = emptyList()
  }
}
