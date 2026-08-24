package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.localization.AppLanguage
import com.example.domain.localization.LocalizationManager
import com.example.domain.models.CalculationStep
import com.example.domain.models.DecisionOutcome
import com.example.domain.models.MoneyUtils
import com.example.domain.models.WithdrawalPurpose
import com.example.ui.theme.EpfoGreen
import com.example.ui.theme.EpfoGreenContainer
import com.example.ui.theme.EpfoNavyDark
import com.example.ui.theme.EpfoNavyLight
import com.example.ui.theme.EpfoNavyPrimary
import com.example.ui.theme.EpfoNavySecondary
import com.example.ui.theme.EpfoRed
import com.example.ui.theme.EpfoRedContainer
import com.example.ui.theme.EpfoSaffron
import com.example.ui.theme.EpfoSaffronContainer
import com.example.ui.theme.EpfoSaffronLight
import com.example.ui.theme.SlateBorder
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.EpfoViewModel
import com.example.ui.viewmodel.WithdrawFlowStep

@Composable
fun WithdrawalWizardScreen(
  viewModel: EpfoViewModel
) {
  val state by viewModel.withdrawState.collectAsState()
  val member by viewModel.member.collectAsState()
  val isHindi by viewModel.isHindi.collectAsState()
  val language by viewModel.language.collectAsState()
  val isOnline by viewModel.isOnline.collectAsState()
  val s = LocalizationManager.get(language)

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("withdrawal_wizard_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Step indicator & back button header (if not on first step)
    if (state.currentStep != WithdrawFlowStep.ACTION_SELECT) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          OutlinedButton(
            onClick = {
              when (state.currentStep) {
                WithdrawFlowStep.PURPOSE_SELECT -> viewModel.resetFlow()
                WithdrawFlowStep.AMOUNT_ENTRY -> viewModel.startWithdrawFlow()
                WithdrawFlowStep.RESULT -> {
                  state.selectedPurpose?.let { viewModel.selectPurpose(it) }
                }
                WithdrawFlowStep.CLAIM_REVIEW -> viewModel.calculateEligibility()
                else -> viewModel.resetFlow()
              }
            },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(s.btnBack, fontSize = 13.sp)
          }

          // Step Pill
          val stepText = when (state.currentStep) {
            WithdrawFlowStep.PURPOSE_SELECT -> s.step1Purpose
            WithdrawFlowStep.AMOUNT_ENTRY -> s.step2Amount
            WithdrawFlowStep.RESULT -> s.step3Review
            WithdrawFlowStep.CLAIM_REVIEW -> s.step4Success
            else -> ""
          }

          Surface(
            color = EpfoNavyPrimary.copy(alpha = 0.1f),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text(
              text = stepText,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = EpfoNavyPrimary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
        }
      }
    }

    when (state.currentStep) {
      WithdrawFlowStep.ACTION_SELECT -> {
        item {
          ActionSelectionStep(
            isHindi = isHindi,
            language = language,
            onWithdrawClick = { viewModel.startWithdrawFlow() },
            onCheckPfClick = { viewModel.setTab(AppNavTab.CHECK_PF) },
            onTrackClaimClick = { viewModel.setTab(AppNavTab.TRACK_CLAIMS) },
            onRulesGuideClick = { viewModel.setTab(AppNavTab.AUDIT_RULES) }
          )
        }
      }

      WithdrawFlowStep.PURPOSE_SELECT -> {
        item {
          Text(
            text = s.step1Purpose,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = if (isHindi) "उद्देश्य के आधार पर लागू ईपीएफ नियम निर्धारित होते हैं" else "The selected purpose determines which statutory rule branch gets evaluated.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
          )
        }

        items(WithdrawalPurpose.values().toList()) { purpose ->
          PurposeCard(
            purpose = purpose,
            isHindi = isHindi,
            language = language,
            isSelected = state.selectedPurpose == purpose,
            onClick = { viewModel.selectPurpose(purpose) }
          )
        }

        item {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { viewModel.setTab(AppNavTab.AUDIT_RULES) }
              .border(1.dp, EpfoNavyPrimary.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
            color = EpfoNavyPrimary.copy(alpha = 0.05f)
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(Icons.Default.Lightbulb, contentDescription = null, tint = EpfoSaffron, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (isHindi) "समझ नहीं आ रहा कौन सा नियम लागू होगा?" else "Not sure which rule applies to you?",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = EpfoNavyPrimary
                )
                Text(
                  text = s.tabRules + " →",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = EpfoNavyPrimary,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }

      WithdrawFlowStep.AMOUNT_ENTRY -> {
        item {
          state.selectedPurpose?.let { purpose ->
            AmountEntryStep(
              purpose = purpose,
              amountRupees = state.enteredAmountRupees,
              totalBalancePaise = member.totalBalancePaise,
              isHindi = isHindi,
              language = language,
              onAmountChanged = { viewModel.updateEnteredAmount(it) },
              onCalculate = { viewModel.calculateEligibility() }
            )
          }
        }
      }

      WithdrawFlowStep.RESULT -> {
        item {
          state.currentAuditRecord?.let { audit ->
            state.selectedPurpose?.let { purpose ->
              DeterministicResultCard(
                audit = audit,
                purpose = purpose,
                isExpanded = state.isDetailsExpanded,
                isHindi = isHindi,
                language = language,
                onToggleExpand = { viewModel.toggleDetailsExpansion() },
                onRequestMaxInstead = { viewModel.requestMaxEligibleInstead() },
                onProceed = { viewModel.proceedToClaimReview() },
                onAdjustAmount = { viewModel.selectPurpose(purpose) }
              )
            }
          }
        }
      }

      WithdrawFlowStep.CLAIM_REVIEW -> {
        item {
          state.currentAuditRecord?.let { audit ->
            state.selectedPurpose?.let { purpose ->
              ClaimReviewStep(
                audit = audit,
                purpose = purpose,
                member = member,
                isOnline = isOnline,
                isHindi = isHindi,
                language = language,
                newlyCreatedClaim = state.newlyCreatedClaim,
                onSubmit = { viewModel.submitClaim() },
                onViewClaims = { viewModel.setTab(AppNavTab.TRACK_CLAIMS) }
              )
            }
          }
        }
      }
    }
  }
}

// ----------------------------------------------------
// STEP 1: What do you want to do?
// ----------------------------------------------------
@Composable
private fun ActionSelectionStep(
  isHindi: Boolean = false,
  language: AppLanguage = if (isHindi) AppLanguage.HINDI else AppLanguage.ENGLISH,
  onWithdrawClick: () -> Unit,
  onCheckPfClick: () -> Unit,
  onTrackClaimClick: () -> Unit,
  onRulesGuideClick: () -> Unit
) {
  val s = LocalizationManager.get(language)

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    // Hero Banner Card
    Card(
      colors = CardDefaults.cardColors(containerColor = EpfoNavyPrimary),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(20.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            color = EpfoSaffron.copy(alpha = 0.2f),
            shape = RoundedCornerShape(8.dp)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.FlashOn,
                contentDescription = null,
                tint = EpfoSaffronLight,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "3 Taps → Deterministic Answer",
                color = EpfoSaffronLight,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = s.selectPurposeTitle,
          fontSize = 22.sp,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = if (isHindi)
            "शून्य प्रतीक्षा समय। आपके डिवाइस पर तुरंत 100% सटीक गणना।"
          else
            "No AI. No server round-trip latency. 100% exact on-device statutory rule calculations.",
          fontSize = 13.sp,
          color = Color(0xFFE2E8F0)
        )
      }
    }

    // 1. Withdraw PF Primary Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable { onWithdrawClick() }
        .border(2.dp, EpfoSaffron, RoundedCornerShape(16.dp))
        .testTag("action_withdraw_pf"),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(EpfoSaffronContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Calculate,
            contentDescription = "Withdraw PF",
            tint = EpfoSaffron,
            modifier = Modifier.size(30.dp)
          )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = s.tabWithdraw,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
              color = EpfoGreen.copy(alpha = 0.15f),
              shape = RoundedCornerShape(4.dp)
            ) {
              Text(
                text = "⚡ Instant",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = EpfoGreen,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
              )
            }
          }
          Text(
            text = s.instantCalculationNotice,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "Go",
          tint = EpfoSaffron
        )
      }
    }

    // 2. Check PF Passbook Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable { onCheckPfClick() }
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
        .testTag("action_check_pf"),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(EpfoNavyPrimary.copy(alpha = 0.1f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.AccountBalanceWallet,
            contentDescription = "Check PF",
            tint = EpfoNavyPrimary,
            modifier = Modifier.size(26.dp)
          )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = s.tabPassbook,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "${s.lblEmployeeShare}, ${s.lblEmployerShare} & ${s.lblPensionFund}",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "Go",
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    // 3. Track Claim Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable { onTrackClaimClick() }
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
        .testTag("action_track_claim"),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(EpfoGreen.copy(alpha = 0.1f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Timeline,
            contentDescription = "Track Claim",
            tint = EpfoGreen,
            modifier = Modifier.size(26.dp)
          )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = s.tabClaims,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = if (isHindi) "स्वीकृति और बैंक प्रेषण की लाइव स्थिति" else "Live tracking from creation to bank disbursement",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "Go",
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    // Card 4: Rules & Guide (Inclusive Situation Matcher)
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("action_rules_guide")
        .clip(RoundedCornerShape(16.dp))
        .clickable { onRulesGuideClick() },
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(EpfoNavyDark),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.FactCheck,
            contentDescription = "Rules & Guide",
            tint = EpfoSaffron,
            modifier = Modifier.size(26.dp)
          )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = s.tabRules,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = if (isHindi) "कॉलेज, शादी, इलाज या मकान - आपकी स्थिति अनुसार नियम" else "Search life situations (education, medical, home, marriage)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "Go",
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

// ----------------------------------------------------
// STEP 2: Purpose Card
// ----------------------------------------------------
@Composable
private fun PurposeCard(
  purpose: WithdrawalPurpose,
  isHindi: Boolean = false,
  language: AppLanguage = if (isHindi) AppLanguage.HINDI else AppLanguage.ENGLISH,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  val icon = when (purpose) {
    WithdrawalPurpose.EDUCATION -> Icons.Default.School
    WithdrawalPurpose.MARRIAGE -> Icons.Default.MilitaryTech
    WithdrawalPurpose.MEDICAL -> Icons.Default.LocalHospital
    WithdrawalPurpose.HOUSING -> Icons.Default.Home
    WithdrawalPurpose.RETIREMENT -> Icons.Default.WorkspacePremium
  }

  val title = LocalizationManager.getPurposeTitle(purpose, language)
  val desc = LocalizationManager.getPurposeDesc(purpose, language)

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onClick() }
      .border(
        width = if (isSelected) 2.dp else 1.dp,
        color = if (isSelected) EpfoNavyPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
        shape = RoundedCornerShape(16.dp)
      )
      .testTag("purpose_card_${purpose.code}"),
    colors = CardDefaults.cardColors(
      containerColor = if (isSelected) EpfoNavyPrimary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(CircleShape)
          .background(EpfoNavyPrimary.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = EpfoNavyPrimary,
          modifier = Modifier.size(24.dp)
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Surface(
            color = EpfoSaffron.copy(alpha = 0.15f),
            shape = RoundedCornerShape(4.dp)
          ) {
            Text(
              text = purpose.epfoPara,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = EpfoSaffron,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = desc,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = "Limit: ${purpose.maxLimitText}",
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = EpfoNavyLight
        )
      }
    }
  }
}

// ----------------------------------------------------
// STEP 3: Amount Entry
// ----------------------------------------------------
@Composable
private fun AmountEntryStep(
  purpose: WithdrawalPurpose,
  amountRupees: String,
  totalBalancePaise: Long,
  isHindi: Boolean = false,
  language: AppLanguage = if (isHindi) AppLanguage.HINDI else AppLanguage.ENGLISH,
  onAmountChanged: (String) -> Unit,
  onCalculate: () -> Unit
) {
  val s = LocalizationManager.get(language)
  val purposeTitle = LocalizationManager.getPurposeTitle(purpose, language)

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(20.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column {
          Text(
            text = s.step2Amount,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "$purposeTitle (${purpose.epfoPara})",
            fontSize = 13.sp,
            color = EpfoNavyPrimary,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      // Member balance context box
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = s.lblTotalBalance,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = MoneyUtils.formatInr(totalBalancePaise),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = EpfoNavyPrimary
          )
        }
      }

      // Input TextField with Rupee prefix
      OutlinedTextField(
        value = amountRupees,
        onValueChange = onAmountChanged,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("amount_input_field"),
        label = { Text(s.lblRequestedAmount + " (₹)") },
        leadingIcon = {
          Text(
            text = "₹",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = EpfoNavyPrimary,
            modifier = Modifier.padding(start = 12.dp, end = 4.dp)
          )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = EpfoNavyPrimary,
          focusedLabelColor = EpfoNavyPrimary
        )
      )

      // Quick Chips
      Text(
        text = if (isHindi) "त्वरित चयन:" else "Quick Presets:",
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf("25000", "40000", "50000").forEach { preset ->
          val formatted = "₹${preset.take(2)},000"
          Surface(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .clickable { onAmountChanged(preset) }
              .border(
                1.dp,
                if (amountRupees == preset) EpfoNavyPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                RoundedCornerShape(8.dp)
              )
              .testTag("preset_chip_$preset"),
            color = if (amountRupees == preset) EpfoNavyPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
          ) {
            Box(
              modifier = Modifier.padding(vertical = 10.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = formatted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (amountRupees == preset) EpfoNavyPrimary else MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Check Eligibility Primary Button
      Button(
        onClick = onCalculate,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("check_eligibility_button"),
        colors = ButtonDefaults.buttonColors(containerColor = EpfoNavyPrimary),
        shape = RoundedCornerShape(12.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Calculate,
          contentDescription = null,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = s.btnCheckEligibility,
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

// ----------------------------------------------------
// STEP 4: Deterministic Result Card
// ----------------------------------------------------
@Composable
private fun DeterministicResultCard(
  audit: com.example.domain.models.AuditRecord,
  purpose: WithdrawalPurpose,
  isExpanded: Boolean,
  isHindi: Boolean = false,
  language: AppLanguage = if (isHindi) AppLanguage.HINDI else AppLanguage.ENGLISH,
  onToggleExpand: () -> Unit,
  onRequestMaxInstead: () -> Unit,
  onProceed: () -> Unit,
  onAdjustAmount: () -> Unit
) {
  val s = LocalizationManager.get(language)
  val isEligible = audit.outcome == DecisionOutcome.ELIGIBLE
  val requestedStr = MoneyUtils.formatInr(audit.requestedAmountPaise)
  val maxStr = MoneyUtils.formatInr(audit.maxEligibleAmountPaise)

  Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    // Top Verdict Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("verdict_card"),
      colors = CardDefaults.cardColors(
        containerColor = if (isEligible) EpfoGreenContainer else EpfoRedContainer
      ),
      shape = RoundedCornerShape(20.dp),
      border = androidx.compose.foundation.BorderStroke(
        width = 2.dp,
        color = if (isEligible) EpfoGreen else EpfoRed
      )
    ) {
      Column(
        modifier = Modifier.padding(20.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (isEligible) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
              contentDescription = null,
              tint = if (isEligible) EpfoGreen else EpfoRed,
              modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = requestedStr,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isEligible) EpfoGreen else EpfoRed
              )
              Text(
                text = if (isEligible) s.verdictEligible else s.verdictIneligible,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (isEligible) EpfoGreen else EpfoRed
              )
            }
          }

          // Max eligible badge
          Surface(
            color = Color.White.copy(alpha = 0.8f),
            shape = RoundedCornerShape(10.dp)
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              horizontalAlignment = Alignment.End
            ) {
              Text(
                text = s.lblMaxEligible,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = SlateBorder.copy(alpha = 1f).let { EpfoNavyDark }
              )
              Text(
                text = maxStr,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = EpfoNavyPrimary
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = audit.summaryExplanation,
          fontSize = 14.sp,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.Medium
        )

        // If not eligible, show the "Request ₹41,000 instead" one-tap resolution button!
        if (!isEligible && audit.maxEligibleAmountPaise > 0) {
          Spacer(modifier = Modifier.height(14.dp))
          Button(
            onClick = onRequestMaxInstead,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("request_max_instead_button"),
            colors = ButtonDefaults.buttonColors(containerColor = EpfoGreen),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isHindi) "अधिकतम $maxStr का अनुरोध करें" else "Request $maxStr instead",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
          }
        }
      }
    }

    // Expandable "Why?" Mathematical Breakdown Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(16.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleExpand() }
            .testTag("why_expand_button"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Calculate,
              contentDescription = "Why",
              tint = EpfoNavyPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = s.cardWhyTitle,
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = EpfoNavyPrimary
            )
          }

          Icon(
            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = "Toggle",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        AnimatedVisibility(
          visible = isExpanded,
          enter = fadeIn() + expandVertically(),
          exit = fadeOut() + shrinkVertically()
        ) {
          Column(modifier = Modifier.padding(top = 12.dp)) {
            HorizontalDivider(color = SlateBorder)
            Spacer(modifier = Modifier.height(10.dp))

            audit.steps.forEach { step ->
              CalculationStepRow(step = step)
              Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Summary Math box
            Surface(
              color = EpfoNavyPrimary.copy(alpha = 0.05f),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = "Mathematical Summary:",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = EpfoNavyPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "${MoneyUtils.formatInr(audit.memberSnapshot.totalBalancePaise)} × 50% = $maxStr",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold
                )
                Text(
                  text = "Requested: $requestedStr",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 13.sp
                )
                Text(
                  text = if (isEligible) "$requestedStr ≤ $maxStr  ✓ Eligible" else "$requestedStr > $maxStr  ✗ Exceeds limit",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isEligible) EpfoGreen else EpfoRed
                )
              }
            }
          }
        }
      }
    }

    // Deterministic Cryptographic Audit Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
      shape = RoundedCornerShape(16.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Fingerprint,
              contentDescription = "SHA-256 Hash",
              tint = EpfoNavyPrimary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "SHA-256 Decision Hash",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = EpfoNavyPrimary
            )
          }

          Surface(
            color = EpfoNavyPrimary.copy(alpha = 0.1f),
            shape = RoundedCornerShape(6.dp)
          ) {
            Text(
              text = "v${audit.rulesetVersion}",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = EpfoNavyPrimary,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = audit.decisionHash,
          fontSize = 11.sp,
          fontFamily = FontFamily.Monospace,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = "Reproducibility Invariant: Same inputs + same ruleset = same decision hash.",
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    // Action Buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedButton(
        onClick = onAdjustAmount,
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(12.dp)
      ) {
        Text(s.btnAdjustAmount)
      }

      if (isEligible) {
        Button(
          onClick = onProceed,
          modifier = Modifier
            .weight(1.5f)
            .testTag("continue_claim_button"),
          colors = ButtonDefaults.buttonColors(containerColor = EpfoNavyPrimary),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(s.btnContinueClaim, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun CalculationStepRow(step: CalculationStep) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = step.label,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = step.expression,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontFamily = FontFamily.Monospace
      )
    }

    Surface(
      color = if (step.isPass) EpfoGreen.copy(alpha = 0.1f) else EpfoRed.copy(alpha = 0.1f),
      shape = RoundedCornerShape(6.dp)
    ) {
      Text(
        text = step.evaluatedValue,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = if (step.isPass) EpfoGreen else EpfoRed,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
      )
    }
  }
}

// ----------------------------------------------------
// STEP 5: Claim Review & Offline Queue Submission
// ----------------------------------------------------
@Composable
private fun ClaimReviewStep(
  audit: com.example.domain.models.AuditRecord,
  purpose: WithdrawalPurpose,
  member: com.example.domain.models.Member,
  isOnline: Boolean,
  isHindi: Boolean = false,
  language: AppLanguage = if (isHindi) AppLanguage.HINDI else AppLanguage.ENGLISH,
  newlyCreatedClaim: com.example.domain.models.Claim?,
  onSubmit: () -> Unit,
  onViewClaims: () -> Unit
) {
  val s = LocalizationManager.get(language)
  val purposeTitle = LocalizationManager.getPurposeTitle(purpose, language)

  if (newlyCreatedClaim != null) {
    // Success Confirmation
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("claim_success_card"),
      colors = CardDefaults.cardColors(containerColor = EpfoGreenContainer),
      shape = RoundedCornerShape(20.dp)
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = null,
          tint = EpfoGreen,
          modifier = Modifier.size(54.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = s.step4Success,
          fontSize = 20.sp,
          fontWeight = FontWeight.ExtraBold,
          color = EpfoGreen
        )
        Text(
          text = "Claim ID: ${newlyCreatedClaim.claimId}",
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = EpfoNavyPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
          color = Color.White.copy(alpha = 0.9f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = "Idempotency Key: ${newlyCreatedClaim.idempotencyKey}",
              fontFamily = FontFamily.Monospace,
              fontSize = 11.sp,
              color = EpfoNavySecondary
            )
            Text(
              text = if (isOnline) "Mode: Synchronized with EPFO Central" else "Mode: Persisted Locally (Will sync on reconnection)",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (isOnline) EpfoGreen else EpfoSaffron
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = onViewClaims,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("track_submitted_claim_button"),
          colors = ButtonDefaults.buttonColors(containerColor = EpfoNavyPrimary),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(s.tabClaims, fontWeight = FontWeight.Bold)
        }
      }
    }
  } else {
    // Review Form
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp)
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Text(
          text = s.step3Review,
          fontSize = 20.sp,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.onSurface
        )

        // Summary Rows
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Member Name:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(member.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("UAN:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(member.uan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Purpose:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(purposeTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(s.lblRequestedAmount + ":", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(
                MoneyUtils.formatInr(audit.requestedAmountPaise),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = EpfoNavyPrimary
              )
            }
          }
        }

        // Document Queue Staging Box
        Text(
          text = if (isHindi) "संलग्नक व दस्तावेज़ (स्थानीय रूप से एन्क्रिप्टेड):" else "Attached Documents (Encrypted & Hashed Locally):",
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = EpfoNavyPrimary
        )

        Surface(
          color = EpfoNavyPrimary.copy(alpha = 0.05f),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Description, contentDescription = null, tint = EpfoNavyPrimary, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("${purpose.name}_Undertaking_Form_31.pdf", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
              Spacer(modifier = Modifier.weight(1f))
              Icon(Icons.Default.Lock, contentDescription = "AES-256", tint = EpfoGreen, modifier = Modifier.size(14.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Description, contentDescription = null, tint = EpfoNavyPrimary, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("${purpose.name}_Supporting_Proof.pdf", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
              Spacer(modifier = Modifier.weight(1f))
              Icon(Icons.Default.Lock, contentDescription = "AES-256", tint = EpfoGreen, modifier = Modifier.size(14.dp))
            }
          }
        }

        // Offline / WorkManager indicator
        Surface(
          color = if (isOnline) EpfoGreen.copy(alpha = 0.1f) else EpfoSaffron.copy(alpha = 0.12f),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = if (isOnline) Icons.Default.CheckCircleOutline else Icons.Default.Warning,
              contentDescription = null,
              tint = if (isOnline) EpfoGreen else EpfoSaffron,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isOnline)
                "Ready for instant submission to Field Office."
              else
                "Offline Mode Active: Document queue & claim will persist in WorkManager queue.",
              fontSize = 11.sp,
              color = if (isOnline) EpfoGreen else EpfoSaffron,
              fontWeight = FontWeight.Medium
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Submit Button
        Button(
          onClick = onSubmit,
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("submit_claim_button"),
          colors = ButtonDefaults.buttonColors(containerColor = EpfoNavyPrimary),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = s.btnSubmitClaim,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }
}
