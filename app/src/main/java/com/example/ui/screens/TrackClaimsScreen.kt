package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.localization.AppLanguage
import com.example.domain.localization.LocalizationManager
import com.example.domain.models.Claim
import com.example.domain.models.ClaimStatus
import com.example.domain.models.MoneyUtils
import com.example.ui.theme.EpfoGreen
import com.example.ui.theme.EpfoGreenContainer
import com.example.ui.theme.EpfoNavyDark
import com.example.ui.theme.EpfoNavyPrimary
import com.example.ui.theme.EpfoNavySecondary
import com.example.ui.theme.EpfoSaffron
import com.example.ui.theme.EpfoSaffronContainer
import com.example.ui.theme.SlateBorder
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.EpfoViewModel

@Composable
fun TrackClaimsScreen(
  viewModel: EpfoViewModel
) {
  val claims by viewModel.claims.collectAsState()
  val isHindi by viewModel.isHindi.collectAsState()
  val language by viewModel.language.collectAsState()
  val isOnline by viewModel.isOnline.collectAsState()
  val s = LocalizationManager.get(language)

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("track_claims_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = s.tabClaims,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = if (isHindi) "अपरिवर्तनीय घटना लॉग एवं डिजिटल स्वीकृति स्थिति" else "Immutable event log & live audit trail",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Surface(
          color = EpfoNavyPrimary.copy(alpha = 0.1f),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(
            text = "${claims.size} Claims",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = EpfoNavyPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
      }
    }

    if (claims.isEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(16.dp)
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              imageVector = Icons.Default.Timeline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = if (isHindi) "कोई दावा नहीं मिला" else "No Claims Yet",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = if (isHindi) "3 टैप में अपनी पात्रता जांचें और दावा दर्ज करें" else "Check eligibility and submit your 3-tap withdrawal claim.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
              onClick = { viewModel.setTab(AppNavTab.WITHDRAW) },
              colors = ButtonDefaults.buttonColors(containerColor = EpfoNavyPrimary)
            ) {
              Text(s.tabWithdraw)
            }
          }
        }
      }
    } else {
      items(claims) { claim ->
        ClaimCardItem(
          claim = claim,
          language = language,
          isOnline = isOnline,
          onAdvanceStep = { viewModel.advanceClaimStatus(claim.claimId) },
          onInspectRule = { viewModel.setTab(AppNavTab.AUDIT_RULES) }
        )
      }
    }
  }
}

@Composable
private fun ClaimCardItem(
  claim: Claim,
  language: AppLanguage = AppLanguage.ENGLISH,
  isOnline: Boolean,
  onAdvanceStep: () -> Unit,
  onInspectRule: () -> Unit
) {
  val s = LocalizationManager.get(language)
  val purposeTitle = LocalizationManager.getPurposeTitle(claim.purpose, language)
  var isExpanded by remember { mutableStateOf(true) }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("claim_item_${claim.claimId}"),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Header: Claim ID & Amount
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = claim.claimId,
              fontFamily = FontFamily.Monospace,
              fontSize = 15.sp,
              fontWeight = FontWeight.ExtraBold,
              color = EpfoNavyPrimary
            )
            if (claim.isOfflineSubmitted) {
              Spacer(modifier = Modifier.width(6.dp))
              Surface(
                color = EpfoSaffronContainer,
                shape = RoundedCornerShape(4.dp)
              ) {
                Row(modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.WifiOff, contentDescription = null, tint = EpfoSaffron, modifier = Modifier.size(10.dp))
                  Spacer(modifier = Modifier.width(2.dp))
                  Text("Queued Offline", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = EpfoSaffron)
                }
              }
            }
          }
          Text(
            text = "$purposeTitle (${claim.purpose.epfoPara})",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = MoneyUtils.formatInr(claim.requestedAmountPaise),
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = EpfoGreen
          )
          Text(
            text = claim.status.displayName,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = EpfoNavyPrimary
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 7-Stage Horizontal Step Indicator
      ClaimStepProgressBar(currentStatus = claim.status)

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = SlateBorder)
      Spacer(modifier = Modifier.height(8.dp))

      // Expandable Timeline & Hashes
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { isExpanded = !isExpanded },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (language == AppLanguage.HINDI) "घटना लॉग एवं ऑडिट हैश" else "Event History & Audit Trace",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = EpfoNavyPrimary
        )
        Icon(
          imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      AnimatedVisibility(visible = isExpanded) {
        Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          // Idempotency & Decision Hash
          Surface(
            color = EpfoNavyPrimary.copy(alpha = 0.05f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = "Idempotency: ${claim.idempotencyKey}",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Decision Hash: ${claim.decisionHash.take(32)}...",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          // Event list
          claim.events.forEach { event ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.Top
            ) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(EpfoNavyPrimary)
                  .padding(top = 4.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = event.status.displayName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = event.timestamp,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                Text(
                  text = event.description,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }

          // View Rule and Advance Demo Buttons
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = onInspectRule,
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(8.dp)
            ) {
              Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = s.tabRules,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
              )
            }

            if (claim.status != ClaimStatus.PAYMENT) {
              Button(
                onClick = onAdvanceStep,
                modifier = Modifier.weight(1.3f),
                colors = ButtonDefaults.buttonColors(containerColor = EpfoNavyPrimary),
                shape = RoundedCornerShape(8.dp)
              ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Next Step →",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ClaimStepProgressBar(currentStatus: ClaimStatus) {
  val allStatuses = ClaimStatus.values()
  val currentIdx = allStatuses.indexOf(currentStatus)

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    allStatuses.forEachIndexed { index, status ->
      val isReached = index <= currentIdx
      val isCurrent = index == currentIdx

      Box(
        modifier = Modifier
          .size(if (isCurrent) 22.dp else 16.dp)
          .clip(CircleShape)
          .background(
            if (isReached) EpfoNavyPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
          ),
        contentAlignment = Alignment.Center
      ) {
        if (isReached) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(if (isCurrent) 14.dp else 10.dp)
          )
        }
      }

      if (index < allStatuses.size - 1) {
        Box(
          modifier = Modifier
            .weight(1f)
            .height(3.dp)
            .background(
              if (index < currentIdx) EpfoNavyPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
        )
      }
    }
  }
}
