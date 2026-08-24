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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.domain.models.CacheFreshness
import com.example.domain.models.ContributionRecord
import com.example.domain.models.MoneyUtils
import com.example.ui.theme.EpfoGreen
import com.example.ui.theme.EpfoNavyDark
import com.example.ui.theme.EpfoNavyPrimary
import com.example.ui.theme.EpfoNavySecondary
import com.example.ui.theme.EpfoRed
import com.example.ui.theme.EpfoSaffron
import com.example.ui.theme.EpfoSaffronLight
import com.example.ui.theme.SlateBorder
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.EpfoViewModel

@Composable
fun CheckPfScreen(
  viewModel: EpfoViewModel
) {
  val member by viewModel.member.collectAsState()
  val contributions by viewModel.contributions.collectAsState()
  val isHindi by viewModel.isHindi.collectAsState()
  val language by viewModel.language.collectAsState()
  val isOnline by viewModel.isOnline.collectAsState()
  val s = LocalizationManager.get(language)

  var showSandboxEditor by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("check_pf_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header & Sandbox Trigger
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = s.tabPassbook,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = if (isHindi) "स्थानीय कैश एवं लाइव प्राधिकरण स्थिति" else "Local cache with freshness metadata",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        OutlinedButton(
          onClick = { showSandboxEditor = !showSandboxEditor },
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier.testTag("edit_member_profile_button")
        ) {
          Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(if (showSandboxEditor) "Close" else "Simulate Edge Cases", fontSize = 11.sp)
        }
      }
    }

    // Sandbox Profile Adjuster
    if (showSandboxEditor) {
      item {
        MemberSandboxEditor(
          currentBalanceRupees = MoneyUtils.paiseToRupees(member.totalBalancePaise),
          currentMonths = member.membershipMonths,
          isKycVerified = member.kycStatus == "VERIFIED",
          isBankVerified = member.bankStatus == "VERIFIED",
          onApply = { balance, months, kyc, bank ->
            viewModel.updateDemoMemberBalance(balance, months, kyc, bank)
            showSandboxEditor = false
          }
        )
      }
    }

    // Member Identity Card with Freshness Tag
    item {
      MemberIdentityCard(
        name = member.name,
        uan = member.uan,
        memberId = member.memberId,
        kycStatus = member.kycStatus,
        bankStatus = member.bankStatus,
        lastVerifiedAt = member.lastVerifiedAt,
        freshness = member.freshness,
        isOnline = isOnline,
        language = language
      )
    }

    // Total Corpus Balance Card with 3-Way Split
    item {
      BalanceBreakdownCard(
        totalBalancePaise = member.totalBalancePaise,
        employeeSharePaise = member.employeeSharePaise,
        employerSharePaise = member.employerSharePaise,
        pensionSharePaise = member.pensionSharePaise,
        serviceMonths = member.membershipMonths,
        monthlyWagePaise = member.monthlyBasicPlusDaPaise,
        language = language
      )
    }

    // Quick Navigation Shortcut Cards
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Card(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable {
              viewModel.setTab(AppNavTab.WITHDRAW)
              viewModel.startWithdrawFlow()
            }
            .border(1.dp, EpfoSaffron.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
          colors = CardDefaults.cardColors(containerColor = EpfoSaffron.copy(alpha = 0.08f))
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Calculate, contentDescription = null, tint = EpfoSaffron, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = s.tabWithdraw,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = EpfoNavyPrimary
              )
              Text(
                text = "3-Tap Engine",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }

        Card(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable {
              viewModel.setTab(AppNavTab.AUDIT_RULES)
            }
            .border(1.dp, EpfoNavyPrimary.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.FactCheck, contentDescription = null, tint = EpfoNavyPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = s.tabRules,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = EpfoNavyPrimary
              )
              Text(
                text = if (isHindi) "परिस्थिति चुनें" else "Find by event",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }
    }

    // Monthly Contributions Passbook Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.History, contentDescription = null, tint = EpfoNavyPrimary, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isHindi) "मासिक अंशदान विवरण (Passbook)" else "Recent Monthly Contributions",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        Text(
          text = "${contributions.size} Months",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    // Monthly Contribution Items
    items(contributions) { item ->
      ContributionRowItem(item = item, language = language)
    }
  }
}

@Composable
private fun MemberIdentityCard(
  name: String,
  uan: String,
  memberId: String,
  kycStatus: String,
  bankStatus: String,
  lastVerifiedAt: String,
  freshness: CacheFreshness,
  isOnline: Boolean,
  language: AppLanguage
) {
  val s = LocalizationManager.get(language)

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(EpfoNavyPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = EpfoNavyPrimary)
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(text = name, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text(text = "UAN: $uan", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = FontFamily.Monospace)
          }
        }

        // Freshness Indicator Chip
        val (badgeColor, badgeText) = when (freshness) {
          CacheFreshness.FRESH -> EpfoGreen to "Fresh"
          CacheFreshness.STALE -> EpfoSaffron to "Stale Cache"
          CacheFreshness.UNKNOWN -> EpfoRed to "Unknown"
        }

        Surface(
          color = badgeColor.copy(alpha = 0.12f),
          shape = RoundedCornerShape(12.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f))
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(badgeColor)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = badgeText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = badgeColor)
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      HorizontalDivider(color = SlateBorder)
      Spacer(modifier = Modifier.height(10.dp))

      // Badges
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        StatusTag(label = "KYC", isOk = kycStatus == "VERIFIED", okText = "Aadhaar Linked", badText = "Pending KYC")
        StatusTag(label = "Bank", isOk = bankStatus == "VERIFIED", okText = "Active NACH", badText = "Unverified")
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Last verified: $lastVerifiedAt",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun StatusTag(
  label: String,
  isOk: Boolean,
  okText: String,
  badText: String
) {
  Surface(
    color = if (isOk) EpfoGreen.copy(alpha = 0.08f) else EpfoRed.copy(alpha = 0.08f),
    shape = RoundedCornerShape(8.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, if (isOk) EpfoGreen.copy(alpha = 0.3f) else EpfoRed.copy(alpha = 0.3f))
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = if (isOk) Icons.Default.CheckCircle else Icons.Default.Security,
        contentDescription = null,
        tint = if (isOk) EpfoGreen else EpfoRed,
        modifier = Modifier.size(12.dp)
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = "$label: ${if (isOk) okText else badText}",
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (isOk) EpfoGreen else EpfoRed
      )
    }
  }
}

@Composable
private fun BalanceBreakdownCard(
  totalBalancePaise: Long,
  employeeSharePaise: Long,
  employerSharePaise: Long,
  pensionSharePaise: Long,
  serviceMonths: Int,
  monthlyWagePaise: Long,
  language: AppLanguage
) {
  val s = LocalizationManager.get(language)

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = EpfoNavyDark),
    shape = RoundedCornerShape(20.dp)
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Text(
        text = s.lblTotalBalance,
        fontSize = 12.sp,
        color = EpfoSaffronLight,
        fontWeight = FontWeight.SemiBold
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = MoneyUtils.formatInr(totalBalancePaise),
        fontSize = 32.sp,
        fontWeight = FontWeight.Black,
        color = Color.White
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 3-Way Split Cards
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        SplitSubCard(
          title = s.lblEmployeeShare,
          amount = MoneyUtils.formatInr(employeeSharePaise),
          modifier = Modifier.weight(1f)
        )
        SplitSubCard(
          title = s.lblEmployerShare,
          amount = MoneyUtils.formatInr(employerSharePaise),
          modifier = Modifier.weight(1f)
        )
        SplitSubCard(
          title = s.lblPensionFund,
          amount = MoneyUtils.formatInr(pensionSharePaise),
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Service & Wage stats
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = "Service: $serviceMonths months (${serviceMonths / 12} yrs)",
          fontSize = 11.sp,
          color = Color(0xFFCBD5E1)
        )
        Text(
          text = "Wage: ${MoneyUtils.formatInr(monthlyWagePaise)}/mo",
          fontSize = 11.sp,
          color = Color(0xFFCBD5E1)
        )
      }
    }
  }
}

@Composable
private fun SplitSubCard(
  title: String,
  amount: String,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    color = Color.White.copy(alpha = 0.08f),
    shape = RoundedCornerShape(10.dp)
  ) {
    Column(modifier = Modifier.padding(8.dp)) {
      Text(text = title, fontSize = 10.sp, color = Color(0xFF94A3B8), maxLines = 1)
      Spacer(modifier = Modifier.height(2.dp))
      Text(text = amount, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
  }
}

@Composable
private fun ContributionRowItem(item: ContributionRecord, language: AppLanguage = AppLanguage.ENGLISH) {
  val s = LocalizationManager.get(language)
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(12.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(text = item.wageMonth, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text = "Deposited: ${item.depositDate}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "+${MoneyUtils.formatInr(item.employeeSharePaise + item.employerSharePaise)}",
          fontSize = 14.sp,
          fontWeight = FontWeight.ExtraBold,
          color = EpfoGreen
        )
        Text(
          text = "EE: ${MoneyUtils.formatInr(item.employeeSharePaise)} | ER: ${MoneyUtils.formatInr(item.employerSharePaise)}",
          fontSize = 10.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun MemberSandboxEditor(
  currentBalanceRupees: Long,
  currentMonths: Int,
  isKycVerified: Boolean,
  isBankVerified: Boolean,
  onApply: (Long, Int, Boolean, Boolean) -> Unit
) {
  var balanceInput by remember { mutableStateOf(currentBalanceRupees.toString()) }
  var monthsInput by remember { mutableStateOf(currentMonths.toString()) }
  var kycOk by remember { mutableStateOf(isKycVerified) }
  var bankOk by remember { mutableStateOf(isBankVerified) }

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    shape = RoundedCornerShape(16.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(
        text = "⚙️ Simulation Sandbox: Test Edge Cases",
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = EpfoNavyPrimary
      )

      OutlinedTextField(
        value = balanceInput,
        onValueChange = { balanceInput = it.filter { c -> c.isDigit() } },
        label = { Text("Total Balance (₹)") },
        modifier = Modifier.fillMaxWidth()
      )

      OutlinedTextField(
        value = monthsInput,
        onValueChange = { monthsInput = it.filter { c -> c.isDigit() } },
        label = { Text("Membership Service (Months) - e.g. 96=8yr, 36=3yr") },
        modifier = Modifier.fillMaxWidth()
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("KYC & Aadhaar Verified", fontSize = 13.sp)
        Switch(checked = kycOk, onCheckedChange = { kycOk = it })
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Bank Active & NACH Verified", fontSize = 13.sp)
        Switch(checked = bankOk, onCheckedChange = { bankOk = it })
      }

      Button(
        onClick = {
          val bal = balanceInput.toLongOrNull() ?: currentBalanceRupees
          val mos = monthsInput.toIntOrNull() ?: currentMonths
          onApply(bal, mos, kycOk, bankOk)
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = EpfoNavyPrimary)
      ) {
        Text("Apply Simulated Member State")
      }
    }
  }
}
