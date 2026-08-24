import {
  ArrowLeft,
  ArrowRight,
  Award,
  Calculator,
  CheckCircle,
  ChevronDown,
  ChevronUp,
  CircleAlert,
  CircleCheck,
  FileText,
  Fingerprint,
  GraduationCap,
  HeartPulse,
  Home,
  Lightbulb,
  Lock,
  ShieldAlert,
  Sparkles,
  TrendingUp,
  Wallet,
  Zap,
} from 'lucide-react'
import { getPurposeDesc, getPurposeTitle, getStrings } from '../domain/i18n'
import type { AuditRecord, CalculationStep, Member, WithdrawalPurposeCode } from '../domain/models'
import { MoneyUtils, purposeByName, WITHDRAWAL_PURPOSES } from '../domain/models'
import { actions, useApp } from '../store'
import { ExpandCollapse, IconWell } from '../components/ui'

const PURPOSE_ICONS: Record<WithdrawalPurposeCode, typeof GraduationCap> = {
  EDUCATION: GraduationCap,
  MARRIAGE: Award,
  MEDICAL: HeartPulse,
  HOUSING: Home,
  RETIREMENT: Award,
}

export function WithdrawalWizard() {
  const { withdraw: state, member, language, isOnline } = useApp()
  const s = getStrings(language)

  const onBack = () => {
    switch (state.currentStep) {
      case 'PURPOSE_SELECT':
        actions.resetFlow()
        break
      case 'AMOUNT_ENTRY':
        actions.startWithdrawFlow()
        break
      case 'RESULT':
        if (state.selectedPurpose) actions.selectPurpose(state.selectedPurpose)
        break
      case 'CLAIM_REVIEW':
        actions.calculateEligibility()
        break
      default:
        actions.resetFlow()
    }
  }

  const stepText = {
    PURPOSE_SELECT: s.step1Purpose,
    AMOUNT_ENTRY: s.step2Amount,
    RESULT: s.step3Review,
    CLAIM_REVIEW: s.step4Success,
  }[state.currentStep as string]

  return (
    <div className="stack" data-testid="withdrawal_wizard_screen">
      {state.currentStep !== 'ACTION_SELECT' && (
        <div className="row-between">
          <button className="btn btn-outline btn-sm" onClick={onBack} data-testid="back_button">
            <ArrowLeft size={16} /> {s.btnBack}
          </button>
          <span className="step-pill">{stepText}</span>
        </div>
      )}

      {state.currentStep === 'ACTION_SELECT' && <ActionSelectionStep />}

      {state.currentStep === 'PURPOSE_SELECT' && <PurposeSelectStep />}

      {state.currentStep === 'AMOUNT_ENTRY' && state.selectedPurpose && (
        <AmountEntryStep purpose={state.selectedPurpose} totalBalancePaise={member.totalBalancePaise} />
      )}

      {state.currentStep === 'RESULT' && state.currentAuditRecord && state.selectedPurpose && (
        <DeterministicResultCard audit={state.currentAuditRecord} purpose={state.selectedPurpose} />
      )}

      {state.currentStep === 'CLAIM_REVIEW' && state.currentAuditRecord && state.selectedPurpose && (
        <ClaimReviewStep audit={state.currentAuditRecord} purpose={state.selectedPurpose} member={member} isOnline={isOnline} />
      )}
    </div>
  )
}

// ---------------- STEP 1: What do you want to do? ----------------

function ActionSelectionStep() {
  const { language } = useApp()
  const isHindi = language === 'HINDI'
  const s = getStrings(language)

  return (
    <div className="stack fade-in">
      <div className="hero">
        <span className="tag" style={{ background: 'rgba(217,119,6,0.2)', color: 'var(--saffron-light)', display: 'inline-flex', alignItems: 'center', gap: 4, padding: '4px 8px' }}>
          <Zap size={14} /> 3 Taps → Deterministic Answer
        </span>
        <h1 className="h-xl" style={{ color: '#fff', marginTop: 12 }}>
          {s.selectPurposeTitle}
        </h1>
        <p style={{ fontSize: 13, color: '#e2e8f0', margin: '6px 0 0' }}>
          {isHindi
            ? 'शून्य प्रतीक्षा समय। आपके डिवाइस पर तुरंत 100% सटीक गणना।'
            : 'No AI. No server round-trip latency. 100% exact on-device statutory rule calculations.'}
        </p>
      </div>

      <button className="action-card accent" onClick={() => actions.startWithdrawFlow()} data-testid="action_withdraw_pf">
        <IconWell size={54} iconSize={30} variant="saffron">
          <Calculator size={30} />
        </IconWell>
        <div className="flex-1">
          <div className="row gap-6">
            <span style={{ fontSize: 18, fontWeight: 700 }}>{s.tabWithdraw}</span>
            <span className="tag tag-green">⚡ Instant</span>
          </div>
          <div className="sub">{s.instantCalculationNotice}</div>
        </div>
        <ArrowRight color="var(--saffron)" />
      </button>

      <button className="action-card" onClick={() => actions.setTab('CHECK_PF')} data-testid="action_check_pf">
        <IconWell size={48} iconSize={26} variant="navy">
          <Wallet size={26} />
        </IconWell>
        <div className="flex-1">
          <div style={{ fontSize: 16, fontWeight: 700 }}>{s.tabPassbook}</div>
          <div className="sub">{`${s.lblEmployeeShare}, ${s.lblEmployerShare} & ${s.lblPensionFund}`}</div>
        </div>
        <ArrowRight color="var(--text-muted)" />
      </button>

      <button className="action-card" onClick={() => actions.setTab('TRACK_CLAIMS')} data-testid="action_track_claim">
        <IconWell size={48} iconSize={26} variant="green">
          <TrendingUp size={26} />
        </IconWell>
        <div className="flex-1">
          <div style={{ fontSize: 16, fontWeight: 700 }}>{s.tabClaims}</div>
          <div className="sub">
            {isHindi ? 'स्वीकृति और बैंक प्रेषण की लाइव स्थिति' : 'Live tracking from creation to bank disbursement'}
          </div>
        </div>
        <ArrowRight color="var(--text-muted)" />
      </button>

      <button className="action-card" onClick={() => actions.setTab('AUDIT_RULES')} data-testid="action_rules_guide">
        <IconWell size={52} iconSize={26} variant="dark">
          <ShieldAlert size={26} />
        </IconWell>
        <div className="flex-1">
          <div style={{ fontSize: 16, fontWeight: 700 }}>{s.tabRules}</div>
          <div className="sub">
            {isHindi ? 'कॉलेज, शादी, इलाज या मकान - आपकी स्थिति अनुसार नियम' : 'Search life situations (education, medical, home, marriage)'}
          </div>
        </div>
        <ArrowRight color="var(--text-muted)" />
      </button>
    </div>
  )
}

// ---------------- STEP 2: Purpose select ----------------

function PurposeSelectStep() {
  const { language, withdraw } = useApp()
  const isHindi = language === 'HINDI'
  const s = getStrings(language)

  return (
    <div className="stack fade-in">
      <div>
        <h1 className="h-lg">{s.step1Purpose}</h1>
        <p className="sub" style={{ marginTop: 4 }}>
          {isHindi
            ? 'उद्देश्य के आधार पर लागू ईपीएफ नियम निर्धारित होते हैं'
            : 'The selected purpose determines which statutory rule branch gets evaluated.'}
        </p>
      </div>

      {WITHDRAWAL_PURPOSES.map((purpose) => {
        const Icon = PURPOSE_ICONS[purpose.name]
        const isSelected = withdraw.selectedPurpose === purpose.name
        return (
          <button
            key={purpose.name}
            className={`action-card${isSelected ? ' selected' : ''}`}
            onClick={() => actions.selectPurpose(purpose.name)}
            data-testid={`purpose_card_${purpose.code}`}
          >
            <IconWell size={46} iconSize={24} variant="navy">
              <Icon size={24} />
            </IconWell>
            <div className="flex-1">
              <div className="row-between">
                <span style={{ fontSize: 16, fontWeight: 700 }}>{getPurposeTitle(purpose.name, language)}</span>
                <span className="tag tag-saffron" style={{ fontSize: 11 }}>{purpose.epfoPara}</span>
              </div>
              <div className="sub">{getPurposeDesc(purpose.name, language)}</div>
              <div style={{ fontSize: 11, fontWeight: 500, color: 'var(--navy-light)', marginTop: 4 }}>
                Limit: {purpose.maxLimitText}
              </div>
            </div>
          </button>
        )
      })}

      <button
        className="action-card"
        style={{ padding: 14, borderColor: 'rgba(15,44,89,0.2)', background: 'rgba(15,44,89,0.05)' }}
        onClick={() => actions.setTab('AUDIT_RULES')}
      >
        <Lightbulb size={20} color="var(--saffron)" />
        <div className="flex-1">
          <div style={{ fontSize: 12, fontWeight: 700, color: 'var(--navy-primary)' }}>
            {isHindi ? 'समझ नहीं आ रहा कौन सा नियम लागू होगा?' : 'Not sure which rule applies to you?'}
          </div>
          <div className="sub">{s.tabRules} →</div>
        </div>
        <ArrowRight size={16} color="var(--navy-primary)" />
      </button>
    </div>
  )
}

// ---------------- STEP 3: Amount entry ----------------

function AmountEntryStep({
  purpose: purposeName,
  totalBalancePaise,
}: {
  purpose: WithdrawalPurposeCode
  totalBalancePaise: number
}) {
  const { language, withdraw } = useApp()
  const isHindi = language === 'HINDI'
  const s = getStrings(language)
  const purpose = purposeByName(purposeName)

  return (
    <div className="card card-pad-lg fade-in">
      <div className="stack">
        <div>
          <h1 className="h-lg">{s.step2Amount}</h1>
          <div style={{ fontSize: 13, color: 'var(--navy-primary)', fontWeight: 600 }}>
            {getPurposeTitle(purposeName, language)} ({purpose.epfoPara})
          </div>
        </div>

        <div className="surface-variant row-between" style={{ padding: 12 }}>
          <span style={{ fontSize: 13, color: 'var(--text-secondary)' }}>{s.lblTotalBalance}</span>
          <span style={{ fontSize: 15, fontWeight: 700, color: 'var(--navy-primary)' }}>
            {MoneyUtils.formatInr(totalBalancePaise)}
          </span>
        </div>

        <div>
          <label className="input-label" htmlFor="amount_input_field">
            {s.lblRequestedAmount} (₹)
          </label>
          <div className="input-wrap">
            <span className="input-prefix">₹</span>
            <input
              id="amount_input_field"
              className="input with-prefix"
              style={{ fontSize: 18, fontWeight: 700 }}
              inputMode="numeric"
              pattern="[0-9]*"
              value={withdraw.enteredAmountRupees}
              onChange={(e) => actions.updateEnteredAmount(e.target.value)}
              onKeyDown={(e) => e.key === 'Enter' && actions.calculateEligibility()}
              data-testid="amount_input_field"
            />
          </div>
        </div>

        <div style={{ fontSize: 12, fontWeight: 600, color: 'var(--text-secondary)' }}>
          {isHindi ? 'त्वरित चयन:' : 'Quick Presets:'}
        </div>
        <div className="grid-3">
          {['25000', '40000', '50000'].map((preset) => (
            <button
              key={preset}
              className={`preset-chip${withdraw.enteredAmountRupees === preset ? ' active' : ''}`}
              onClick={() => actions.updateEnteredAmount(preset)}
              data-testid={`preset_chip_${preset}`}
            >
              ₹{preset.slice(0, 2)},000
            </button>
          ))}
        </div>

        <button className="btn btn-primary btn-block btn-lg" onClick={() => actions.calculateEligibility()} data-testid="check_eligibility_button">
          <Calculator size={20} /> {s.btnCheckEligibility}
        </button>
      </div>
    </div>
  )
}

// ---------------- STEP 4: Deterministic result ----------------

function CalcStepRow({ step }: { step: CalculationStep }) {
  return (
    <div className="row-between" style={{ alignItems: 'center', gap: 8 }}>
      <div className="flex-1">
        <div style={{ fontSize: 12, fontWeight: 600 }}>{step.label}</div>
        <div className="mono" style={{ fontSize: 11, color: 'var(--text-secondary)' }}>{step.expression}</div>
      </div>
      <span className={`calc-step-value ${step.isPass ? 'pass' : 'fail'}`}>{step.evaluatedValue}</span>
    </div>
  )
}

function DeterministicResultCard({ audit, purpose: purposeName }: { audit: AuditRecord; purpose: WithdrawalPurposeCode }) {
  const { language, withdraw } = useApp()
  const isHindi = language === 'HINDI'
  const s = getStrings(language)
  const isEligible = audit.outcome === 'ELIGIBLE'
  const requestedStr = MoneyUtils.formatInr(audit.requestedAmountPaise)
  const maxStr = MoneyUtils.formatInr(audit.maxEligibleAmountPaise)

  return (
    <div className="stack fade-in">
      <div className={`verdict ${isEligible ? 'ok' : 'bad'}`} data-testid="verdict_card">
        <div className="row-between">
          <div className="row gap-10">
            {isEligible ? <CheckCircle size={32} color="var(--green)" /> : <CircleAlert size={32} color="var(--red)" />}
            <div>
              <div style={{ fontSize: 24, fontWeight: 800, color: isEligible ? 'var(--green)' : 'var(--red)' }}>
                {requestedStr}
              </div>
              <div style={{ fontSize: 16, fontWeight: 700, color: isEligible ? 'var(--green)' : 'var(--red)' }}>
                {isEligible ? s.verdictEligible : s.verdictIneligible}
              </div>
            </div>
          </div>
          <div style={{ background: 'rgba(255,255,255,0.8)', borderRadius: 10, padding: '6px 10px', textAlign: 'right' }}>
            <div style={{ fontSize: 10, fontWeight: 500, color: '#091a33' }}>{s.lblMaxEligible}</div>
            <div style={{ fontSize: 16, fontWeight: 800, color: 'var(--navy-primary)' }}>{maxStr}</div>
          </div>
        </div>

        <p style={{ fontSize: 14, fontWeight: 500, color: 'var(--text)', margin: '12px 0 0' }}>{audit.summaryExplanation}</p>

        {!isEligible && audit.maxEligibleAmountPaise > 0 && (
          <button className="btn btn-green btn-block" style={{ marginTop: 14 }} onClick={() => actions.requestMaxEligibleInstead()} data-testid="request_max_instead_button">
            <Sparkles size={18} />
            {isHindi ? `अधिकतम ${maxStr} का अनुरोध करें` : `Request ${maxStr} instead`}
          </button>
        )}
      </div>

      <div className="card card-pad">
        <div className="row-between clickable" onClick={() => actions.toggleDetailsExpansion()} data-testid="why_expand_button">
          <div className="row gap-8">
            <Calculator size={20} color="var(--navy-primary)" />
            <span style={{ fontSize: 15, fontWeight: 700, color: 'var(--navy-primary)' }}>{s.cardWhyTitle}</span>
          </div>
          {withdraw.isDetailsExpanded ? <ChevronUp size={18} /> : <ChevronDown size={18} />}
        </div>

        <ExpandCollapse open={withdraw.isDetailsExpanded}>
          <div className="col gap-8" style={{ paddingTop: 12 }}>
            <hr className="divider" />
            {audit.steps.map((step, i) => (
              <CalcStepRow key={i} step={step} />
            ))}
            <div className="surface-tinted" style={{ padding: 12 }}>
              <div style={{ fontSize: 12, fontWeight: 700, color: 'var(--navy-primary)' }}>Mathematical Summary:</div>
              <div className="mono" style={{ fontSize: 13, fontWeight: 600, marginTop: 4 }}>
                {MoneyUtils.formatInr(audit.memberSnapshot.totalBalancePaise)} × 50% = {maxStr}
              </div>
              <div className="mono" style={{ fontSize: 13 }}>Requested: {requestedStr}</div>
              <div className="mono" style={{ fontSize: 13, fontWeight: 700, color: isEligible ? 'var(--green)' : 'var(--red)' }}>
                {isEligible ? `${requestedStr} ≤ ${maxStr}  ✓ Eligible` : `${requestedStr} > ${maxStr}  ✗ Exceeds limit`}
              </div>
            </div>
          </div>
        </ExpandCollapse>
      </div>

      <div className="surface-variant" style={{ padding: 14, borderRadius: 16 }}>
        <div className="row-between">
          <div className="row gap-6">
            <Fingerprint size={18} color="var(--navy-primary)" />
            <span style={{ fontSize: 13, fontWeight: 700, color: 'var(--navy-primary)' }}>SHA-256 Decision Hash</span>
          </div>
          <span className="tag tag-navy">v{audit.rulesetVersion}</span>
        </div>
        <div className="mono overflow-anywhere" style={{ fontSize: 11, color: 'var(--text-secondary)', marginTop: 6 }}>
          {audit.decisionHash}
        </div>
        <div style={{ fontSize: 10, color: 'var(--text-muted)', marginTop: 4 }}>
          Reproducibility Invariant: Same inputs + same ruleset = same decision hash.
        </div>
      </div>

      <div className="grid-2" style={{ gridTemplateColumns: isEligible ? '1fr 1.5fr' : '1fr' }}>
        <button className="btn btn-outline" onClick={() => actions.selectPurpose(purposeName)}>
          {s.btnAdjustAmount}
        </button>
        {isEligible && (
          <button className="btn btn-primary" onClick={() => actions.proceedToClaimReview()} data-testid="continue_claim_button">
            {s.btnContinueClaim} <ArrowRight size={16} />
          </button>
        )}
      </div>
    </div>
  )
}

// ---------------- STEP 5: Claim review & submit ----------------

function ClaimReviewStep({
  audit,
  purpose: purposeName,
  member,
  isOnline,
}: {
  audit: AuditRecord
  purpose: WithdrawalPurposeCode
  member: Member
  isOnline: boolean
}) {
  const { language, withdraw } = useApp()
  const isHindi = language === 'HINDI'
  const s = getStrings(language)
  const purposeTitle = getPurposeTitle(purposeName, language)
  const claim = withdraw.newlyCreatedClaim

  if (claim) {
    return (
      <div className="verdict ok fade-in" data-testid="claim_success_card" style={{ textAlign: 'center' }}>
        <div className="col" style={{ alignItems: 'center' }}>
          <CheckCircle size={54} color="var(--green)" />
          <h1 className="h-lg text-green" style={{ marginTop: 10 }}>{s.step4Success}</h1>
          <div className="mono" style={{ fontWeight: 700, fontSize: 14, color: 'var(--navy-primary)' }}>
            Claim ID: {claim.claimId}
          </div>
          <div style={{ background: 'rgba(255,255,255,0.9)', borderRadius: 10, padding: 12, marginTop: 10, width: '100%', textAlign: 'left' }}>
            <div className="mono" style={{ fontSize: 11, color: 'var(--navy-secondary)' }}>
              Idempotency Key: {claim.idempotencyKey}
            </div>
            <div style={{ fontSize: 11, fontWeight: 600, color: isOnline ? 'var(--green)' : 'var(--saffron)' }}>
              {isOnline ? 'Mode: Synchronized with EPFO Central' : 'Mode: Persisted Locally (Will sync on reconnection)'}
            </div>
          </div>
          <button className="btn btn-primary btn-block" style={{ marginTop: 16 }} onClick={() => actions.setTab('TRACK_CLAIMS')} data-testid="track_submitted_claim_button">
            {s.tabClaims}
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="card card-pad-lg fade-in">
      <div className="stack" style={{ gap: 14 }}>
        <h1 className="h-lg">{s.step3Review}</h1>

        <div className="surface-variant" style={{ padding: 14 }}>
          <div className="col gap-8">
            <div className="row-between" style={{ fontSize: 13 }}>
              <span className="text-muted">Member Name:</span>
              <strong>{member.name}</strong>
            </div>
            <div className="row-between" style={{ fontSize: 13 }}>
              <span className="text-muted">UAN:</span>
              <strong className="mono">{member.uan}</strong>
            </div>
            <div className="row-between" style={{ fontSize: 13 }}>
              <span className="text-muted">Purpose:</span>
              <strong>{purposeTitle}</strong>
            </div>
            <div className="row-between" style={{ fontSize: 13 }}>
              <span className="text-muted">{s.lblRequestedAmount}:</span>
              <strong style={{ fontSize: 15, color: 'var(--navy-primary)' }}>{MoneyUtils.formatInr(audit.requestedAmountPaise)}</strong>
            </div>
          </div>
        </div>

        <div style={{ fontSize: 13, fontWeight: 700, color: 'var(--navy-primary)' }}>
          {isHindi ? 'संलग्नक व दस्तावेज़ (स्थानीय रूप से एन्क्रिप्टेड):' : 'Attached Documents (Encrypted & Hashed Locally):'}
        </div>

        <div className="surface-tinted" style={{ padding: 12 }}>
          <div className="col gap-6">
            {[`${purposeName}_Undertaking_Form_31.pdf`, `${purposeName}_Supporting_Proof.pdf`].map((f) => (
              <div className="row gap-6" key={f}>
                <FileText size={16} color="var(--navy-primary)" />
                <span style={{ fontSize: 12, fontWeight: 600 }} className="flex-1">{f}</span>
                <Lock size={14} color="var(--green)" aria-label="AES-256" />
              </div>
            ))}
          </div>
        </div>

        <div
          style={{
            background: isOnline ? 'rgba(5,150,105,0.1)' : 'rgba(217,119,6,0.12)',
            borderRadius: 10,
            padding: 10,
            display: 'flex',
            alignItems: 'center',
            gap: 8,
          }}
        >
          {isOnline ? <CircleCheck size={16} color="var(--green)" /> : <CircleAlert size={16} color="var(--saffron)" />}
          <span style={{ fontSize: 11, fontWeight: 500, color: isOnline ? 'var(--green)' : 'var(--saffron)' }}>
            {isOnline
              ? 'Ready for instant submission to Field Office.'
              : 'Offline Mode Active: Document queue & claim will persist in WorkManager queue.'}
          </span>
        </div>

        <button className="btn btn-primary btn-block btn-lg" onClick={() => actions.submitClaim()} data-testid="submit_claim_button">
          <Fingerprint size={20} /> {s.btnSubmitClaim}
        </button>
      </div>
    </div>
  )
}
