package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repositories.ClaimRepository
import com.example.data.repositories.MemberRepository
import com.example.data.repositories.RulesetRepository
import com.example.data.repositories.UploadQueueRepository
import com.example.domain.models.AuditRecord
import com.example.domain.models.Claim
import com.example.domain.models.ClaimDocument
import com.example.domain.models.DecisionOutcome
import com.example.domain.models.Member
import com.example.domain.models.MoneyUtils
import com.example.domain.models.Paise
import com.example.domain.models.Ruleset
import com.example.domain.models.WithdrawalPurpose
import com.example.domain.rules.RulesEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppNavTab {
  WITHDRAW,
  CHECK_PF,
  TRACK_CLAIMS,
  AUDIT_RULES
}

enum class WithdrawFlowStep {
  ACTION_SELECT,      // Tap 1: What do you want to do?
  PURPOSE_SELECT,     // Tap 2: What's the withdrawal for?
  AMOUNT_ENTRY,       // Tap 3: How much do you need?
  RESULT,             // Immediate Deterministic Result
  CLAIM_REVIEW        // Submit Claim & Local Queue
}

data class WithdrawUiState(
  val currentStep: WithdrawFlowStep = WithdrawFlowStep.ACTION_SELECT,
  val selectedPurpose: WithdrawalPurpose? = null,
  val enteredAmountRupees: String = "40000",
  val currentAuditRecord: AuditRecord? = null,
  val isCalculating: Boolean = false,
  val isDetailsExpanded: Boolean = true,
  val stagedDocuments: List<ClaimDocument> = emptyList(),
  val newlyCreatedClaim: Claim? = null,
  val showReplayDialog: Boolean = false
)

class EpfoViewModel(
  val memberRepo: MemberRepository = MemberRepository(),
  val claimRepo: ClaimRepository = ClaimRepository(),
  val rulesetRepo: RulesetRepository = RulesetRepository(),
  val uploadRepo: UploadQueueRepository = UploadQueueRepository()
) : ViewModel() {

  val member: StateFlow<Member> = memberRepo.member
  val isOnline: StateFlow<Boolean> = memberRepo.isOnline
  val activeRuleset: StateFlow<Ruleset> = rulesetRepo.activeRuleset
  val availableRulesets: StateFlow<List<Ruleset>> = rulesetRepo.availableRulesets
  val claims: StateFlow<List<Claim>> = claimRepo.claims
  val auditRecords: StateFlow<List<AuditRecord>> = claimRepo.auditRecords
  val contributions = memberRepo.contributions

  private val _activeTab = MutableStateFlow(AppNavTab.WITHDRAW)
  val activeTab: StateFlow<AppNavTab> = _activeTab.asStateFlow()

  private val _language = MutableStateFlow(com.example.domain.localization.AppLanguage.ENGLISH)
  val language: StateFlow<com.example.domain.localization.AppLanguage> = _language.asStateFlow()

  private val _isHindi = MutableStateFlow(false)
  val isHindi: StateFlow<Boolean> = _isHindi.asStateFlow()

  private val _themeMode = MutableStateFlow(com.example.ui.theme.ThemeMode.SYSTEM)
  val themeMode: StateFlow<com.example.ui.theme.ThemeMode> = _themeMode.asStateFlow()

  private val _withdrawState = MutableStateFlow(WithdrawUiState())
  val withdrawState: StateFlow<WithdrawUiState> = _withdrawState.asStateFlow()

  fun setTab(tab: AppNavTab) {
    _activeTab.value = tab
  }

  fun setLanguage(lang: com.example.domain.localization.AppLanguage) {
    _language.value = lang
    _isHindi.value = (lang == com.example.domain.localization.AppLanguage.HINDI)
  }

  fun toggleLanguage() {
    if (_language.value == com.example.domain.localization.AppLanguage.ENGLISH) {
      setLanguage(com.example.domain.localization.AppLanguage.HINDI)
    } else {
      setLanguage(com.example.domain.localization.AppLanguage.ENGLISH)
    }
  }

  fun setThemeMode(mode: com.example.ui.theme.ThemeMode) {
    _themeMode.value = mode
  }

  fun toggleThemeMode() {
    _themeMode.update { current ->
      when (current) {
        com.example.ui.theme.ThemeMode.LIGHT -> com.example.ui.theme.ThemeMode.DARK
        com.example.ui.theme.ThemeMode.DARK -> com.example.ui.theme.ThemeMode.SYSTEM
        com.example.ui.theme.ThemeMode.SYSTEM -> com.example.ui.theme.ThemeMode.DARK
      }
    }
  }

  fun toggleNetworkSimulation() {
    memberRepo.toggleNetworkSimulation()
  }

  // --- 3-Tap Withdraw Flow ---

  /**
   * Tap 1: Select "Withdraw PF"
   */
  fun startWithdrawFlow() {
    _withdrawState.update {
      it.copy(
        currentStep = WithdrawFlowStep.PURPOSE_SELECT,
        selectedPurpose = null,
        currentAuditRecord = null,
        newlyCreatedClaim = null
      )
    }
  }

  /**
   * Tap 2: Select Purpose (e.g. Education, Medical, Housing, Marriage, Retirement)
   */
  fun selectPurpose(purpose: WithdrawalPurpose) {
    // Default preset amount depending on purpose for instant convenience
    val defaultAmount = when (purpose) {
      WithdrawalPurpose.EDUCATION -> "40000"
      WithdrawalPurpose.MEDICAL -> "35000"
      WithdrawalPurpose.MARRIAGE -> "40000"
      WithdrawalPurpose.HOUSING -> "70000"
      WithdrawalPurpose.RETIREMENT -> "75000"
    }

    _withdrawState.update {
      it.copy(
        selectedPurpose = purpose,
        enteredAmountRupees = defaultAmount,
        currentStep = WithdrawFlowStep.AMOUNT_ENTRY
      )
    }
  }

  fun navigateToPurposeWithdrawal(purpose: WithdrawalPurpose, customAmount: String? = null) {
    selectPurpose(purpose)
    if (customAmount != null) {
      updateEnteredAmount(customAmount)
    }
    _activeTab.value = AppNavTab.WITHDRAW
  }

  fun updateEnteredAmount(amountRupees: String) {
    val clean = amountRupees.filter { it.isDigit() }
    _withdrawState.update { it.copy(enteredAmountRupees = clean) }
  }

  /**
   * Tap 3: Calculate Eligibility instantly on-device!
   */
  fun calculateEligibility() {
    val purpose = _withdrawState.value.selectedPurpose ?: WithdrawalPurpose.EDUCATION
    val rupees = _withdrawState.value.enteredAmountRupees.toLongOrNull() ?: 40_000L
    val paise: Paise = MoneyUtils.rupeesToPaise(rupees)

    val currentMember = member.value
    val ruleset = activeRuleset.value

    val auditRecord = RulesEngine.evaluate(
      member = currentMember,
      purpose = purpose,
      requestedAmountPaise = paise,
      ruleset = ruleset
    )

    claimRepo.recordAudit(auditRecord)

    _withdrawState.update {
      it.copy(
        currentAuditRecord = auditRecord,
        currentStep = WithdrawFlowStep.RESULT,
        isDetailsExpanded = true
      )
    }
  }

  /**
   * One-tap auto-fix: "Request ₹41,000 instead"
   */
  fun requestMaxEligibleInstead() {
    val audit = _withdrawState.value.currentAuditRecord ?: return
    val maxRupees = MoneyUtils.paiseToRupees(audit.maxEligibleAmountPaise)
    _withdrawState.update { it.copy(enteredAmountRupees = maxRupees.toString()) }
    calculateEligibility()
  }

  fun toggleDetailsExpansion() {
    _withdrawState.update { it.copy(isDetailsExpanded = !it.isDetailsExpanded) }
  }

  fun proceedToClaimReview() {
    val purpose = _withdrawState.value.selectedPurpose ?: WithdrawalPurpose.EDUCATION
    val audit = _withdrawState.value.currentAuditRecord ?: return

    // Auto stage statutory documents required for this purpose
    val rule = activeRuleset.value.rules.firstOrNull { it.purpose == purpose }
    uploadRepo.clearStaged()
    val doc1 = uploadRepo.stageDocument("${purpose.name}_Undertaking_Form_31.pdf", 148_200L)
    val doc2 = uploadRepo.stageDocument("${purpose.name}_Supporting_Proof.pdf", 284_100L)

    _withdrawState.update {
      it.copy(
        currentStep = WithdrawFlowStep.CLAIM_REVIEW,
        stagedDocuments = listOf(doc1, doc2)
      )
    }
  }

  fun submitClaim() {
    val audit = _withdrawState.value.currentAuditRecord ?: return
    val purpose = _withdrawState.value.selectedPurpose ?: WithdrawalPurpose.EDUCATION
    val currentMember = member.value
    val staged = uploadRepo.pendingDocuments.value
    val offline = !isOnline.value

    val claim = claimRepo.submitNewClaim(
      member = currentMember,
      audit = audit,
      purpose = purpose,
      requestedPaise = audit.requestedAmountPaise,
      eligiblePaise = audit.maxEligibleAmountPaise,
      documents = staged,
      isOffline = offline
    )

    uploadRepo.syncQueue(isOnline.value)

    _withdrawState.update {
      it.copy(
        newlyCreatedClaim = claim
      )
    }
  }

  fun resetFlow() {
    _withdrawState.value = WithdrawUiState()
  }

  fun advanceClaimStatus(claimId: String) {
    claimRepo.advanceClaimStatus(claimId)
  }

  fun switchRuleset(version: String) {
    rulesetRepo.setActiveRuleset(version)
    // If currently in result step, recompute immediately
    if (_withdrawState.value.currentStep == WithdrawFlowStep.RESULT) {
      calculateEligibility()
    }
  }

  fun updateDemoMemberBalance(rupees: Long, months: Int, kycOk: Boolean, bankOk: Boolean) {
    memberRepo.updateMemberProfile(rupees, months, kycOk, bankOk)
    if (_withdrawState.value.currentStep == WithdrawFlowStep.RESULT) {
      calculateEligibility()
    }
  }
}
