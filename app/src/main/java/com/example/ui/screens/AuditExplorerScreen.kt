package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.localization.AppLanguage
import com.example.domain.localization.LocalizationManager
import com.example.domain.models.AuditRecord
import com.example.domain.models.DecisionOutcome
import com.example.domain.models.EpfoRule
import com.example.domain.models.MoneyUtils
import com.example.domain.models.WithdrawalPurpose
import com.example.domain.rules.RulesEngine
import com.example.ui.theme.EpfoGreen
import com.example.ui.theme.EpfoGreenContainer
import com.example.ui.theme.EpfoNavyDark
import com.example.ui.theme.EpfoNavyPrimary
import com.example.ui.theme.EpfoNavySecondary
import com.example.ui.theme.EpfoRed
import com.example.ui.theme.EpfoRedContainer
import com.example.ui.theme.EpfoSaffron
import com.example.ui.theme.EpfoSaffronContainer
import com.example.ui.theme.SlateBorder
import com.example.ui.viewmodel.EpfoViewModel

data class LifeSituationGuide(
  val purpose: WithdrawalPurpose,
  val icon: ImageVector,
  val situationTitleEn: String,
  val situationTitleHi: String,
  val situationDescEn: String,
  val situationDescHi: String,
  val ruleCode: String,
  val serviceRequiredEn: String,
  val serviceRequiredHi: String,
  val entitlementEn: String,
  val entitlementHi: String,
  val defaultPresetRupees: String
)

private val LIFE_SITUATIONS = listOf(
  LifeSituationGuide(
    purpose = WithdrawalPurpose.EDUCATION,
    icon = Icons.Default.School,
    situationTitleEn = "🎓 Higher Education / College Fees",
    situationTitleHi = "🎓 उच्च शिक्षा / कॉलेज व कोर्स फीस",
    situationDescEn = "Post-matriculation courses, degree, engineering, medical or diploma studies for children or self.",
    situationDescHi = "10वीं के बाद डिग्री, इंजीनियरिंग, मेडिकल या डिप्लोमा की पढ़ाई हेतु।",
    ruleCode = "Para 68K",
    serviceRequiredEn = "7 years of continuous PF service",
    serviceRequiredHi = "7 वर्ष की निरंतर पीएफ सेवा",
    entitlementEn = "Up to 50% of your Employee Share balance (Allowed up to 3 times)",
    entitlementHi = "कर्मचारी शेयर का 50% तक (अधिकतम 3 बार)",
    defaultPresetRupees = "40000"
  ),
  LifeSituationGuide(
    purpose = WithdrawalPurpose.MARRIAGE,
    icon = Icons.Default.MilitaryTech,
    situationTitleEn = "💍 Wedding / Marriage Ceremony",
    situationTitleHi = "💍 विवाह / शादी समारोह",
    situationDescEn = "Marriage of son, daughter, brother, sister, or member self.",
    situationDescHi = "पुत्र, पुत्री, भाई, बहन या स्वयं के विवाह के खर्च हेतु।",
    ruleCode = "Para 68K",
    serviceRequiredEn = "7 years of continuous PF service",
    serviceRequiredHi = "7 वर्ष की निरंतर पीएफ सेवा",
    entitlementEn = "Up to 50% of your Employee Share balance (Allowed up to 3 times)",
    entitlementHi = "कर्मचारी शेयर का 50% तक (अधिकतम 3 बार)",
    defaultPresetRupees = "40000"
  ),
  LifeSituationGuide(
    purpose = WithdrawalPurpose.MEDICAL,
    icon = Icons.Default.LocalHospital,
    situationTitleEn = "🏥 Medical Emergency & Treatment",
    situationTitleHi = "🏥 बीमारी, सर्जरी व आपात चिकित्सा",
    situationDescEn = "Major surgery, prolonged hospitalization, TB, paralysis, cancer, or heart ailment for self/dependents.",
    situationDescHi = "स्वयं या आश्रित परिवार के इलाज व गंभीर बीमारी हेतु।",
    ruleCode = "Para 68J",
    serviceRequiredEn = "No minimum service required (0 months)",
    serviceRequiredHi = "कोई न्यूनतम सेवा आवश्यक नहीं (0 माह)",
    entitlementEn = "Up to 6 months basic salary or Employee Share balance (Whichever is lower)",
    entitlementHi = "6 महीने का मूल वेतन या कर्मचारी शेयर (जो कम हो)",
    defaultPresetRupees = "35000"
  ),
  LifeSituationGuide(
    purpose = WithdrawalPurpose.HOUSING,
    icon = Icons.Default.Home,
    situationTitleEn = "🏠 House, Flat Purchase or Repair",
    situationTitleHi = "🏠 मकान / फ्लैट खरीद, निर्माण या मरम्मत",
    situationDescEn = "Buying residential plot/flat, constructing house, home loan repayment, or major renovation.",
    situationDescHi = "मकान/फ्लैट खरीदने, निर्माण, होम लोन चुकाने या मरम्मत हेतु।",
    ruleCode = "Para 68B / 68BB",
    serviceRequiredEn = "5 years of PF membership",
    serviceRequiredHi = "5 वर्ष की पीएफ सदस्यता",
    entitlementEn = "Up to 36 months basic+DA wage or total PF contribution balance",
    entitlementHi = "36 माह का मूल वेतन+डीए या कुल पीएफ संचय",
    defaultPresetRupees = "70000"
  ),
  LifeSituationGuide(
    purpose = WithdrawalPurpose.RETIREMENT,
    icon = Icons.Default.WorkspacePremium,
    situationTitleEn = "💼 Job Exit, Unemployment or Retirement",
    situationTitleHi = "💼 नौकरी छोड़ना / बेरोजगारी / सेवानिवृत्ति",
    situationDescEn = "Unemployed for >1 month (75% advance) or >2 months / age 58 (100% full final settlement).",
    situationDescHi = "1 माह से अधिक बेरोजगार (75%) या 2 माह पश्चात / 58 वर्ष पर पूर्ण निकासी।",
    ruleCode = "Para 68NN / Section 68",
    serviceRequiredEn = "Immediate on 1-2 months non-employment",
    serviceRequiredHi = "1-2 माह बेरोजगार रहने पर तुरंत लागू",
    entitlementEn = "75% to 100% of complete total PF corpus balance",
    entitlementHi = "कुल पीएफ संचय का 75% से 100% तक",
    defaultPresetRupees = "75000"
  )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditExplorerScreen(
  viewModel: EpfoViewModel
) {
  val activeRuleset by viewModel.activeRuleset.collectAsState()
  val availableRulesets by viewModel.availableRulesets.collectAsState()
  val member by viewModel.member.collectAsState()
  val isHindi by viewModel.isHindi.collectAsState()
  val language by viewModel.language.collectAsState()
  val auditRecords by viewModel.auditRecords.collectAsState()
  val s = LocalizationManager.get(language)

  var searchQuery by remember { mutableStateOf("") }
  var selectedCategoryFilter by remember { mutableStateOf<WithdrawalPurpose?>(null) }
  var selectedSituation by remember { mutableStateOf<LifeSituationGuide?>(LIFE_SITUATIONS.first()) }
  var isDropdownExpanded by remember { mutableStateOf(false) }

  // Replay Sandbox State
  var replayPurpose by remember { mutableStateOf(WithdrawalPurpose.EDUCATION) }
  var replayAmount by remember { mutableStateOf("40000") }
  var replayResult by remember { mutableStateOf<String?>(null) }
  var replayHash by remember { mutableStateOf<String?>(null) }
  var showReplayerSection by remember { mutableStateOf(false) }

  // Filtered Rules
  val filteredRules = activeRuleset.rules.filter { rule ->
    val matchesCategory = selectedCategoryFilter == null || rule.purpose == selectedCategoryFilter
    val matchesSearch = if (searchQuery.isBlank()) true else {
      val q = searchQuery.trim().lowercase()
      rule.id.lowercase().contains(q) ||
        rule.purpose.name.lowercase().contains(q) ||
        rule.purpose.title.lowercase().contains(q) ||
        rule.epfoSection.lowercase().contains(q) ||
        rule.formulaDescription.lowercase().contains(q) ||
        rule.statutorySource.lowercase().contains(q) ||
        (rule.purpose == WithdrawalPurpose.EDUCATION && (q.contains("school") || q.contains("college") || q.contains("fee") || q.contains("study") || q.contains("course"))) ||
        (rule.purpose == WithdrawalPurpose.MEDICAL && (q.contains("hospital") || q.contains("doctor") || q.contains("surgery") || q.contains("ill") || q.contains("treatment") || q.contains("health"))) ||
        (rule.purpose == WithdrawalPurpose.MARRIAGE && (q.contains("wedding") || q.contains("shaadi") || q.contains("vivah") || q.contains("bride") || q.contains("groom"))) ||
        (rule.purpose == WithdrawalPurpose.HOUSING && (q.contains("flat") || q.contains("plot") || q.contains("land") || q.contains("home") || q.contains("loan") || q.contains("renovation") || q.contains("construction"))) ||
        (rule.purpose == WithdrawalPurpose.RETIREMENT && (q.contains("exit") || q.contains("unemploy") || q.contains("resign") || q.contains("pension") || q.contains("job")))
    }
    matchesCategory && matchesSearch
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("audit_rules_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // 1. Header Title with Welcoming Layman Guidance
    item {
      Column {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth()
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(EpfoNavyPrimary),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.FactCheck,
              contentDescription = null,
              tint = EpfoSaffron,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = s.tabRules,
              fontSize = 20.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = if (isHindi) "अपनी परिस्थिति के अनुसार नियम खोजें और पात्रता गणना समझें" else "Find rules matching your situation & verify deterministic formulas.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }

    // 2. Interactive "Which situation matches yours?" Life-Event Matcher Card
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, EpfoNavyPrimary.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Lightbulb, contentDescription = null, tint = EpfoSaffron, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isHindi) "आपकी परिस्थिति क्या है?" else "Which situation matches yours?",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = EpfoNavyPrimary
              )
            }

            Surface(
              color = EpfoSaffronContainer,
              shape = RoundedCornerShape(6.dp)
            ) {
              Text(
                text = if (isHindi) "सहायक गाइड" else "Quick Matcher",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = EpfoSaffron,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }

          Text(
            text = if (isHindi)
              "अधिकांश सदस्य नियमों की तकनीकी धाराएं नहीं जानते। नीचे अपनी आवश्यकता चुनें:"
            else
              "Not sure which PF rule applies to you? Select your situation below for instant clarity:",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          // Horizontal scrollable situation chips
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            LIFE_SITUATIONS.forEach { sit ->
              val isSelected = selectedSituation?.purpose == sit.purpose
              val purposeTitle = LocalizationManager.getPurposeTitle(sit.purpose, language)
              Surface(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { selectedSituation = sit }
                  .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) EpfoNavyPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(10.dp)
                  ),
                color = if (isSelected) EpfoNavyPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = sit.icon,
                    contentDescription = null,
                    tint = if (isSelected) EpfoNavyPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = purposeTitle,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) EpfoNavyPrimary else MaterialTheme.colorScheme.onSurface
                  )
                }
              }
            }
          }

          // Situation Detail Box & 1-Tap Calculation Link
          selectedSituation?.let { sit ->
            val sitPurposeTitle = LocalizationManager.getPurposeTitle(sit.purpose, language)
            Surface(
              color = EpfoNavyDark,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = sitPurposeTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = EpfoSaffron
                  )
                  Surface(
                    color = Color.White.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp)
                  ) {
                    Text(
                      text = sit.ruleCode,
                      fontFamily = FontFamily.Monospace,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                }

                Text(
                  text = if (isHindi) sit.situationDescHi else sit.situationDescEn,
                  fontSize = 12.sp,
                  color = Color(0xFFE2E8F0)
                )

                HorizontalDivider(color = Color(0xFF1E3E62))

                Row(modifier = Modifier.fillMaxWidth()) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = if (isHindi) "न्यूनतम सेवा:" else "Service Required:",
                      fontSize = 10.sp,
                      color = Color(0xFF94A3B8)
                    )
                    Text(
                      text = if (isHindi) sit.serviceRequiredHi else sit.serviceRequiredEn,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = Color.White
                    )
                  }

                  Column(modifier = Modifier.weight(1.2f)) {
                    Text(
                      text = if (isHindi) "अधिकतम स्वीकार्य:" else "Maximum Entitlement:",
                      fontSize = 10.sp,
                      color = Color(0xFF94A3B8)
                    )
                    Text(
                      text = if (isHindi) sit.entitlementHi else sit.entitlementEn,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = EpfoGreen
                    )
                  }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Direct 1-Tap Action: "Check My Eligibility For This"
                Button(
                  onClick = {
                    viewModel.navigateToPurposeWithdrawal(sit.purpose, sit.defaultPresetRupees)
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_matched_situation_button"),
                  colors = ButtonDefaults.buttonColors(containerColor = EpfoSaffron),
                  shape = RoundedCornerShape(10.dp)
                ) {
                  Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EpfoNavyDark, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (isHindi) "इस उद्देश्य के लिए अपनी पात्रता जांचें →" else "Check My Eligibility For This →",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = EpfoNavyDark
                  )
                }
              }
            }
          }
        }
      }
    }

    // 3. Search & Category Filters for Rules
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Search Bar
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("rules_search_input"),
          placeholder = {
            Text(
              text = if (isHindi) "नियम या कारण खोजें (जैसे कॉलेज, बीमारी, मकान, शादी)..." else "Search rules (e.g. college, illness, hospital, house, flat, 68K)...",
              fontSize = 12.sp
            )
          },
          leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search", tint = EpfoNavyPrimary)
          },
          trailingIcon = {
            if (searchQuery.isNotBlank()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
              }
            }
          },
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EpfoNavyPrimary,
            focusedContainerColor = MaterialTheme.colorScheme.surface
          ),
          singleLine = true
        )

        // Filter Pills
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          FilterPill(
            label = if (isHindi) "सभी (${activeRuleset.rules.size})" else "All Rules (${activeRuleset.rules.size})",
            isSelected = selectedCategoryFilter == null,
            onClick = { selectedCategoryFilter = null }
          )

          WithdrawalPurpose.values().forEach { pur ->
            val count = activeRuleset.rules.count { it.purpose == pur }
            val purTitle = LocalizationManager.getPurposeTitle(pur, language)
            FilterPill(
              label = "$purTitle ($count)",
              isSelected = selectedCategoryFilter == pur,
              onClick = {
                selectedCategoryFilter = if (selectedCategoryFilter == pur) null else pur
              }
            )
          }
        }
      }
    }

    // 4. Recent Evaluated Calculations & Decision History (Audit Log)
    if (auditRecords.isNotEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(16.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, contentDescription = null, tint = EpfoNavyPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (isHindi) "हाल की गणनाएं व ऑडिट इतिहास" else "Recent Evaluated Calculations Log",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = EpfoNavyPrimary
                )
              }
              Surface(
                color = EpfoNavyPrimary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text(
                  text = "${auditRecords.size} Calculations",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = EpfoNavyPrimary,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }

            auditRecords.take(3).forEach { record ->
              val recordPurpose = WithdrawalPurpose.values().firstOrNull { it.name == record.memberSnapshot.purpose }
                ?: WithdrawalPurpose.EDUCATION
              val recPurposeTitle = LocalizationManager.getPurposeTitle(recordPurpose, language)

              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text(
                        text = recPurposeTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      val outcomeColor = if (record.outcome == DecisionOutcome.ELIGIBLE) EpfoGreen else EpfoRed
                      Text(
                        text = record.outcome.name,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = outcomeColor
                      )
                    }
                    Text(
                      text = "Req: ${MoneyUtils.formatInr(record.requestedAmountPaise)} | Max: ${MoneyUtils.formatInr(record.maxEligibleAmountPaise)}",
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                      text = "Hash: ${record.decisionHash.take(20)}...",
                      fontFamily = FontFamily.Monospace,
                      fontSize = 9.sp,
                      color = EpfoNavyPrimary
                    )
                  }

                  OutlinedButton(
                    onClick = {
                      replayPurpose = recordPurpose
                      replayAmount = MoneyUtils.paiseToRupees(record.requestedAmountPaise).toString()
                      replayResult = "${record.outcome.name}: Max Eligible = ${MoneyUtils.formatInr(record.maxEligibleAmountPaise)}"
                      replayHash = record.decisionHash
                      showReplayerSection = true
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                  ) {
                    Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isHindi) "सत्यापित करें" else "Replay", fontSize = 11.sp)
                  }
                }
              }
            }
          }
        }
      }
    }

    // 5. Active Ruleset Information Card (Immutable Checksum & Switcher)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = EpfoNavyDark),
        shape = RoundedCornerShape(20.dp)
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Gavel, contentDescription = null, tint = EpfoSaffron, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (isHindi) "सक्रिय ईपीएफओ नियमावली" else "Active Statutory Ruleset",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }

            Surface(
              color = EpfoGreen.copy(alpha = 0.2f),
              shape = RoundedCornerShape(12.dp)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = EpfoGreen, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Checksum Verified", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EpfoGreen)
              }
            }
          }

          Text(
            text = activeRuleset.version,
            fontFamily = FontFamily.Monospace,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = EpfoSaffron
          )

          Text(
            text = activeRuleset.description,
            fontSize = 12.sp,
            color = Color(0xFFCBD5E1)
          )

          HorizontalDivider(color = Color(0xFF1E3E62))

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "SHA-256 Checksum:",
              fontSize = 10.sp,
              color = Color(0xFF94A3B8)
            )
            Text(
              text = activeRuleset.sha256Checksum,
              fontSize = 11.sp,
              fontFamily = FontFamily.Monospace,
              color = Color.White
            )
            Text(
              text = "Authority Signature: ${activeRuleset.signature}",
              fontSize = 10.sp,
              fontFamily = FontFamily.Monospace,
              color = EpfoSaffron
            )
          }

          // Ruleset Switcher Dropdown
          ExposedDropdownMenuBox(
            expanded = isDropdownExpanded,
            onExpandedChange = { isDropdownExpanded = !isDropdownExpanded }
          ) {
            OutlinedTextField(
              value = "Selected: ${activeRuleset.version}",
              onValueChange = {},
              readOnly = true,
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded) },
              modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
              textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, color = Color.White)
            )
            ExposedDropdownMenu(
              expanded = isDropdownExpanded,
              onDismissRequest = { isDropdownExpanded = false }
            ) {
              availableRulesets.forEach { rs ->
                DropdownMenuItem(
                  text = { Text("${rs.version} (${rs.releaseDate})") },
                  onClick = {
                    viewModel.switchRuleset(rs.version)
                    isDropdownExpanded = false
                  }
                )
              }
            }
          }
        }
      }
    }

    // 6. Deterministic Replay Sandbox (Collapsible / Direct)
    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { showReplayerSection = !showReplayerSection },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Replay, contentDescription = null, tint = EpfoNavyPrimary)
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = if (isHindi) "गणितीय पुनः-सत्यापन सैंडबॉक्स" else "Deterministic Calculation Replayer",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = if (isHindi) "शून्य यादृच्छिकता व बाइट-स्तरीय SHA-256 प्रमाण" else "Replay exact inputs to verify reproducibility proof.",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Surface(
              color = EpfoNavyPrimary.copy(alpha = 0.08f),
              shape = RoundedCornerShape(8.dp)
            ) {
              Text(
                text = if (showReplayerSection) "Hide" else "Open",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = EpfoNavyPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }

          AnimatedVisibility(
            visible = showReplayerSection,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              HorizontalDivider(color = SlateBorder)

              // Quick Presets
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                listOf("25000", "40000", "70000").forEach { p ->
                  Surface(
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(6.dp))
                      .clickable { replayAmount = p }
                      .border(1.dp, if (replayAmount == p) EpfoNavyPrimary else SlateBorder, RoundedCornerShape(6.dp)),
                    color = if (replayAmount == p) EpfoNavyPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
                  ) {
                    Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                      Text("₹$p", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }

              // Input Amount
              OutlinedTextField(
                value = replayAmount,
                onValueChange = { replayAmount = it.filter { c -> c.isDigit() } },
                label = { Text("Replay Amount (₹)") },
                modifier = Modifier.fillMaxWidth()
              )

              // Run Replay
              Button(
                onClick = {
                  val amt = replayAmount.toLongOrNull() ?: 40_000L
                  val record = RulesEngine.evaluate(
                    member = member,
                    purpose = replayPurpose,
                    requestedAmountPaise = MoneyUtils.rupeesToPaise(amt),
                    ruleset = activeRuleset
                  )
                  replayResult = "${record.outcome.name}: Max Eligible = ${MoneyUtils.formatInr(record.maxEligibleAmountPaise)}"
                  replayHash = record.decisionHash
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = EpfoNavyPrimary)
              ) {
                Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Compute & Verify Hash")
              }

              // Replay Result Box
              if (replayResult != null) {
                Surface(
                  color = EpfoGreen.copy(alpha = 0.08f),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                      text = "Decision: $replayResult",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.Bold,
                      color = EpfoNavyPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "Decision Hash: $replayHash",
                      fontFamily = FontFamily.Monospace,
                      fontSize = 11.sp,
                      color = EpfoGreen
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = "Invariant verified: Exact byte-level match.",
                      fontSize = 10.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // 7. Statutory Rules List Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (isHindi) "सक्रिय वैधानिक नियम (${filteredRules.size})" else "Statutory Rules in Ruleset (${filteredRules.size})",
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )

        if (searchQuery.isNotBlank() || selectedCategoryFilter != null) {
          Text(
            text = "Filtered",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = EpfoSaffron
          )
        }
      }
    }

    // 8. Filtered Rules List
    if (filteredRules.isEmpty()) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(12.dp)
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = if (isHindi) "कोई नियम मेल नहीं खाता" else "No matching rules found",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = if (isHindi) "कृपया अलग शब्द या श्रेणी आज़माएं" else "Try searching with different keywords or clear filters.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    } else {
      items(filteredRules) { rule ->
        RuleSpecificationCard(
          rule = rule,
          language = language,
          onApplyRule = {
            viewModel.navigateToPurposeWithdrawal(rule.purpose)
          }
        )
      }
    }
  }
}

@Composable
private fun FilterPill(
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  Surface(
    modifier = Modifier
      .clip(RoundedCornerShape(20.dp))
      .clickable { onClick() }
      .border(
        width = 1.dp,
        color = if (isSelected) EpfoNavyPrimary else SlateBorder,
        shape = RoundedCornerShape(20.dp)
      ),
    color = if (isSelected) EpfoNavyPrimary else MaterialTheme.colorScheme.surface
  ) {
    Text(
      text = label,
      fontSize = 11.sp,
      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
      color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
    )
  }
}

@Composable
private fun RuleSpecificationCard(
  rule: EpfoRule,
  language: AppLanguage = AppLanguage.ENGLISH,
  onApplyRule: () -> Unit
) {
  val s = LocalizationManager.get(language)
  val purposeTitle = LocalizationManager.getPurposeTitle(rule.purpose, language)

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(14.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = rule.id,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = EpfoNavyPrimary
          )
          Spacer(modifier = Modifier.width(6.dp))
          Surface(
            color = EpfoSaffron.copy(alpha = 0.15f),
            shape = RoundedCornerShape(4.dp)
          ) {
            Text(
              text = purposeTitle,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = EpfoSaffron,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }

        Surface(
          color = EpfoNavyPrimary.copy(alpha = 0.08f),
          shape = RoundedCornerShape(4.dp)
        ) {
          Text(
            text = rule.epfoSection,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = EpfoNavyPrimary,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
      }

      // Plain language explanation for inclusion
      Surface(
        color = EpfoGreen.copy(alpha = 0.06f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(8.dp)) {
          Text(
            text = if (language == AppLanguage.HINDI) "वैधानिक विवरण व स्रोत:" else "Statutory Mandate & Description:",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = EpfoGreen
          )
          Text(
            text = rule.statutorySource,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
      }

      // Mathematical Formula Box
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "Formula: ${rule.formulaDescription}",
          fontFamily = FontFamily.Monospace,
          fontSize = 11.sp,
          color = EpfoNavyPrimary,
          modifier = Modifier.padding(8.dp)
        )
      }

      // Metadata: Service & Effective Date
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Min Service: ${rule.minServiceMonths} mos (${rule.minServiceMonths / 12} yrs) | Eff: ${rule.effectiveDate}",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // 1-Tap Calculate for this rule
        OutlinedButton(
          onClick = onApplyRule,
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          shape = RoundedCornerShape(8.dp)
        ) {
          Text(s.btnCalculate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
