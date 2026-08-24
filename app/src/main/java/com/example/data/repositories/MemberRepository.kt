package com.example.data.repositories

import com.example.domain.models.CacheFreshness
import com.example.domain.models.ContributionRecord
import com.example.domain.models.Member
import com.example.domain.models.MoneyUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MemberRepository {

  private val _isOnline = MutableStateFlow(true)
  val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

  private val _member = MutableStateFlow(
    Member(
      memberId = "DEMO-001",
      name = "Ramesh Kumar Sharma",
      uan = "101294829104",
      totalBalancePaise = 8_200_000L,       // ₹82,000
      employeeSharePaise = 4_100_000L,     // ₹41,000
      employerSharePaise = 2_700_000L,     // ₹27,000
      pensionSharePaise = 1_400_000L,      // ₹14,000
      monthlyBasicPlusDaPaise = 2_500_000L,// ₹25,000
      membershipMonths = 96,                 // 8 years
      kycStatus = "VERIFIED",
      bankStatus = "VERIFIED",
      aadharLinked = true,
      lastVerifiedAt = "Today at 13:42 IST",
      freshness = CacheFreshness.FRESH,
      stateVersion = 17
    )
  )
  val member: StateFlow<Member> = _member.asStateFlow()

  private val _contributions = MutableStateFlow(
    listOf(
      ContributionRecord("CR-101", "Jul 2026", 1_800_00L, 550_00L, 1_250_00L, "05-Aug-2026"),
      ContributionRecord("CR-102", "Jun 2026", 1_800_00L, 550_00L, 1_250_00L, "04-Jul-2026"),
      ContributionRecord("CR-103", "May 2026", 1_800_00L, 550_00L, 1_250_00L, "06-Jun-2026"),
      ContributionRecord("CR-104", "Apr 2026", 1_800_00L, 550_00L, 1_250_00L, "05-May-2026"),
      ContributionRecord("CR-105", "Mar 2026", 1_800_00L, 550_00L, 1_250_00L, "05-Apr-2026"),
      ContributionRecord("CR-106", "Feb 2026", 1_800_00L, 550_00L, 1_250_00L, "04-Mar-2026"),
      ContributionRecord("CR-107", "Jan 2026", 1_800_00L, 550_00L, 1_250_00L, "05-Feb-2026")
    )
  )
  val contributions: StateFlow<List<ContributionRecord>> = _contributions.asStateFlow()

  fun toggleNetworkSimulation() {
    val newStatus = !_isOnline.value
    _isOnline.value = newStatus
    _member.update { current ->
      current.copy(
        freshness = if (newStatus) CacheFreshness.FRESH else CacheFreshness.STALE,
        lastVerifiedAt = if (newStatus) "Verified just now" else "Cached (Offline mode)"
      )
    }
  }

  fun updateMemberProfile(
    balanceRupees: Long,
    serviceMonths: Int,
    isKycOk: Boolean,
    isBankOk: Boolean
  ) {
    val totalPaise = MoneyUtils.rupeesToPaise(balanceRupees)
    val empPaise = totalPaise / 2
    val emprPaise = (totalPaise * 33) / 100
    val pensionPaise = totalPaise - empPaise - emprPaise

    _member.update {
      it.copy(
        totalBalancePaise = totalPaise,
        employeeSharePaise = empPaise,
        employerSharePaise = emprPaise,
        pensionSharePaise = pensionPaise,
        membershipMonths = serviceMonths,
        kycStatus = if (isKycOk) "VERIFIED" else "PENDING",
        bankStatus = if (isBankOk) "VERIFIED" else "PENDING",
        stateVersion = it.stateVersion + 1
      )
    }
  }
}
