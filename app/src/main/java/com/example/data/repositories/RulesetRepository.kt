package com.example.data.repositories

import com.example.domain.audit.AuditCrypto
import com.example.domain.models.Ruleset
import com.example.domain.rules.DefaultRulesets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RulesetRepository {

  private val _activeRuleset = MutableStateFlow<Ruleset>(DefaultRulesets.RULESET_2026_08_01)
  val activeRuleset: StateFlow<Ruleset> = _activeRuleset.asStateFlow()

  private val _availableRulesets = MutableStateFlow<List<Ruleset>>(DefaultRulesets.ALL_RULESETS)
  val availableRulesets: StateFlow<List<Ruleset>> = _availableRulesets.asStateFlow()

  private val _isSignatureVerified = MutableStateFlow(true)
  val isSignatureVerified: StateFlow<Boolean> = _isSignatureVerified.asStateFlow()

  fun setActiveRuleset(version: String) {
    val target = _availableRulesets.value.firstOrNull { it.version == version }
    if (target != null) {
      _activeRuleset.value = target
    }
  }

  fun verifyActiveRulesetChecksum(): Boolean {
    val current = _activeRuleset.value
    val contentForHash = current.rules.joinToString(";") { "${it.id}:${it.formulaDescription}:${it.minServiceMonths}" }
    val calculated = AuditCrypto.sha256(contentForHash)
    val isValid = calculated == current.sha256Checksum
    _isSignatureVerified.value = isValid
    return isValid
  }
}
