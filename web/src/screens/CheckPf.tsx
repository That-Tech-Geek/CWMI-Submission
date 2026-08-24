import { useState } from 'react'
import {
  Calculator,
  ClipboardCheck,
  Clock,
  CheckCircle,
  History,
  PersonStanding,
  ShieldCheck,
  SlidersHorizontal,
} from 'lucide-react'
import { getStrings } from '../domain/i18n'
import type { ContributionRecord } from '../domain/models'
import { MoneyUtils } from '../domain/models'
import { actions, useApp } from '../store'

export function CheckPfScreen() {
  const { member, contributions, language, isOnline } = useApp()
  const isHindi = language === 'HINDI'
  const s = getStrings(language)
  const [showSandbox, setShowSandbox] = useState(false)

  return (
    <div className="stack fade-in" data-testid="check_pf_screen">
      <div className="row-between">
        <div>
          <h1 className="h-xl">{s.tabPassbook}</h1>
          <p className="sub">{isHindi ? 'स्थानीय कैश एवं लाइव प्राधिकरण स्थिति' : 'Local cache with freshness metadata'}</p>
        </div>
        <button className="btn btn-outline btn-sm" style={{ borderRadius: 20 }} onClick={() => setShowSandbox(!showSandbox)} data-testid="edit_member_profile_button">
          <SlidersHorizontal size={14} /> {showSandbox ? 'Close' : 'Simulate Edge Cases'}
        </button>
      </div>

      {showSandbox && <SandboxEditor />}

      <MemberIdentityCard />

      <div className="hero-navy-dark">
        <div style={{ fontSize: 12, color: 'var(--saffron-light)', fontWeight: 600 }}>{s.lblTotalBalance}</div>
        <div style={{ fontSize: 32, fontWeight: 900, marginTop: 4 }}>{MoneyUtils.formatInr(member.totalBalancePaise)}</div>
        <div className="grid-3" style={{ marginTop: 16 }}>
          {[
            [s.lblEmployeeShare, member.employeeSharePaise],
            [s.lblEmployerShare, member.employerSharePaise],
            [s.lblPensionFund, member.pensionSharePaise],
          ].map(([title, amt]) => (
            <div key={title as string} style={{ background: 'rgba(255,255,255,0.08)', borderRadius: 10, padding: 8 }}>
              <div style={{ fontSize: 10, color: '#94a3b8', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{title}</div>
              <div style={{ fontSize: 12, fontWeight: 700, marginTop: 2 }}>{MoneyUtils.formatInr(amt as number)}</div>
            </div>
          ))}
        </div>
        <div className="row-between" style={{ marginTop: 14, fontSize: 11, color: '#cbd5e1' }}>
          <span>
            Service: {member.membershipMonths} months ({Math.floor(member.membershipMonths / 12)} yrs)
          </span>
          <span>Wage: {MoneyUtils.formatInr(member.monthlyBasicPlusDaPaise)}/mo</span>
        </div>
      </div>

      <div className="grid-2">
        <button
          className="action-card"
          style={{ padding: 12, borderColor: 'rgba(217,119,6,0.5)', background: 'rgba(217,119,6,0.08)' }}
          onClick={() => {
            actions.setTab('WITHDRAW')
            actions.startWithdrawFlow()
          }}
        >
          <Calculator size={20} color="var(--saffron)" />
          <div>
            <div style={{ fontWeight: 700, fontSize: 12, color: 'var(--navy-primary)' }}>{s.tabWithdraw}</div>
            <div style={{ fontSize: 10, color: 'var(--text-secondary)' }}>3-Tap Engine</div>
          </div>
        </button>
        <button className="action-card" style={{ padding: 12 }} onClick={() => actions.setTab('AUDIT_RULES')}>
          <ClipboardCheck size={20} color="var(--navy-primary)" />
          <div>
            <div style={{ fontWeight: 700, fontSize: 12, color: 'var(--navy-primary)' }}>{s.tabRules}</div>
            <div style={{ fontSize: 10, color: 'var(--text-secondary)' }}>{isHindi ? 'परिस्थिति चुनें' : 'Find by event'}</div>
          </div>
        </button>
      </div>

      <div className="row-between">
        <div className="row gap-6">
          <History size={18} color="var(--navy-primary)" />
          <span style={{ fontSize: 15, fontWeight: 700 }}>
            {isHindi ? 'मासिक अंशदान विवरण (Passbook)' : 'Recent Monthly Contributions'}
          </span>
        </div>
        <span className="sub">{contributions.length} Months</span>
      </div>

      {contributions.map((c) => (
        <ContributionRow key={c.id} item={c} />
      ))}
    </div>
  )
}

function MemberIdentityCard() {
  const { member, isOnline, language } = useApp()
  void language
  void isOnline

  const [badgeColor, badgeText] =
    member.freshness === 'FRESH'
      ? ['var(--green)', 'Fresh']
      : member.freshness === 'STALE'
        ? ['var(--saffron)', 'Stale Cache']
        : ['var(--red)', 'Unknown']

  return (
    <div className="card card-pad">
      <div className="row-between">
        <div className="row gap-12">
          <span className="icon-well well-navy" style={{ width: 42, height: 42 }}>
            <PersonStanding size={24} />
          </span>
          <div>
            <div style={{ fontSize: 16, fontWeight: 800 }}>{member.name}</div>
            <div className="mono" style={{ fontSize: 12, color: 'var(--text-secondary)' }}>UAN: {member.uan}</div>
          </div>
        </div>
        <span
          className="tag"
          style={{ background: `color-mix(in srgb, ${badgeColor} 12%, transparent)`, border: `1px solid ${badgeColor}`, color: badgeColor, display: 'inline-flex', alignItems: 'center', gap: 4 }}
        >
          <span className="chip-dot" style={{ background: badgeColor, width: 6, height: 6 }} />
          {badgeText}
        </span>
      </div>

      <hr className="divider" style={{ margin: '12px 0 10px' }} />

      <div className="row gap-8" style={{ flexWrap: 'wrap' }}>
        <StatusTag label="KYC" isOk={member.kycStatus === 'VERIFIED'} okText="Aadhaar Linked" badText="Pending KYC" />
        <StatusTag label="Bank" isOk={member.bankStatus === 'VERIFIED'} okText="Active NACH" badText="Unverified" />
      </div>

      <div className="row gap-4" style={{ marginTop: 8 }}>
        <Clock size={12} color="var(--text-muted)" />
        <span style={{ fontSize: 11, color: 'var(--text-muted)' }}>Last verified: {member.lastVerifiedAt}</span>
      </div>
    </div>
  )
}

function StatusTag({ label, isOk, okText, badText }: { label: string; isOk: boolean; okText: string; badText: string }) {
  const color = isOk ? 'var(--green)' : 'var(--red)'
  return (
    <span
      className="tag"
      style={{
        background: isOk ? 'rgba(5,150,105,0.08)' : 'rgba(220,38,38,0.08)',
        border: `1px solid ${isOk ? 'rgba(5,150,105,0.3)' : 'rgba(220,38,38,0.3)'}`,
        color,
        display: 'inline-flex',
        alignItems: 'center',
        gap: 4,
        fontSize: 11,
        padding: '4px 8px',
        borderRadius: 8,
      }}
    >
      {isOk ? <CheckCircle size={12} /> : <ShieldCheck size={12} />}
      {label}: {isOk ? okText : badText}
    </span>
  )
}

function ContributionRow({ item }: { item: ContributionRecord }) {
  return (
    <div className="card bordered card-pad row-between" style={{ padding: 14 }}>
      <div>
        <div style={{ fontSize: 14, fontWeight: 700 }}>{item.wageMonth}</div>
        <div style={{ fontSize: 11, color: 'var(--text-secondary)' }}>Deposited: {item.depositDate}</div>
      </div>
      <div style={{ textAlign: 'right' }}>
        <div style={{ fontSize: 14, fontWeight: 800, color: 'var(--green)' }}>
          +{MoneyUtils.formatInr(item.employeeSharePaise + item.employerSharePaise)}
        </div>
        <div style={{ fontSize: 10, color: 'var(--text-secondary)' }}>
          EE: {MoneyUtils.formatInr(item.employeeSharePaise)} | ER: {MoneyUtils.formatInr(item.employerSharePaise)}
        </div>
      </div>
    </div>
  )
}

function SandboxEditor() {
  const { member } = useApp()
  const [balance, setBalance] = useState(String(MoneyUtils.paiseToRupees(member.totalBalancePaise)))
  const [months, setMonths] = useState(String(member.membershipMonths))
  const [kycOk, setKycOk] = useState(member.kycStatus === 'VERIFIED')
  const [bankOk, setBankOk] = useState(member.bankStatus === 'VERIFIED')

  return (
    <div className="surface-variant fade-in" style={{ padding: 16, borderRadius: 16 }}>
      <div className="col gap-10">
        <div style={{ fontWeight: 700, fontSize: 14, color: 'var(--navy-primary)' }}>⚙️ Simulation Sandbox: Test Edge Cases</div>

        <div>
          <label className="input-label" htmlFor="sandbox_balance">Total Balance (₹)</label>
          <input
            id="sandbox_balance"
            className="input"
            inputMode="numeric"
            value={balance}
            onChange={(e) => setBalance(e.target.value.replace(/\D/g, ''))}
          />
        </div>

        <div>
          <label className="input-label" htmlFor="sandbox_months">Membership Service (Months) - e.g. 96=8yr, 36=3yr</label>
          <input
            id="sandbox_months"
            className="input"
            inputMode="numeric"
            value={months}
            onChange={(e) => setMonths(e.target.value.replace(/\D/g, ''))}
          />
        </div>

        <div className="row-between" style={{ fontSize: 13 }}>
          <span>KYC & Aadhaar Verified</span>
          <button
            role="switch"
            aria-checked={kycOk}
            className={`switch${kycOk ? ' on' : ''}`}
            onClick={() => setKycOk(!kycOk)}
            data-testid="sandbox_kyc_switch"
          />
        </div>

        <div className="row-between" style={{ fontSize: 13 }}>
          <span>Bank Active & NACH Verified</span>
          <button
            role="switch"
            aria-checked={bankOk}
            className={`switch${bankOk ? ' on' : ''}`}
            onClick={() => setBankOk(!bankOk)}
            data-testid="sandbox_bank_switch"
          />
        </div>

        <button
          className="btn btn-primary btn-block"
          onClick={() => {
            actions.updateDemoMemberBalance(parseInt(balance, 10) || MoneyUtils.paiseToRupees(member.totalBalancePaise), parseInt(months, 10) || member.membershipMonths, kycOk, bankOk)
          }}
        >
          Apply Simulated Member State
        </button>
      </div>
    </div>
  )
}
