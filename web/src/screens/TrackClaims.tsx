import { useState } from 'react'
import { Check, ChevronDown, ChevronUp, ClipboardCheck, Play, TrendingUp, WifiOff } from 'lucide-react'
import { getPurposeTitle, getStrings } from '../domain/i18n'
import type { Claim } from '../domain/models'
import { CLAIM_STATUS_META, CLAIM_STATUSES, MoneyUtils, purposeByName } from '../domain/models'
import { actions, useApp } from '../store'
import { ExpandCollapse } from '../components/ui'

export function TrackClaimsScreen() {
  const { claims, language, isOnline } = useApp()
  const isHindi = language === 'HINDI'
  const s = getStrings(language)

  return (
    <div className="stack fade-in" data-testid="track_claims_screen">
      <div className="row-between">
        <div>
          <h1 className="h-xl">{s.tabClaims}</h1>
          <p className="sub">{isHindi ? 'अपरिवर्तनीय घटना लॉग एवं डिजिटल स्वीकृति स्थिति' : 'Immutable event log & live audit trail'}</p>
        </div>
        <span className="step-pill">{claims.length} Claims</span>
      </div>

      {claims.length === 0 ? (
        <div className="card card-pad-lg" style={{ textAlign: 'center' }}>
          <TrendingUp size={48} color="var(--text-muted)" style={{ margin: '0 auto' }} />
          <div style={{ fontSize: 16, fontWeight: 700, marginTop: 10 }}>{isHindi ? 'कोई दावा नहीं मिला' : 'No Claims Yet'}</div>
          <p className="sub">{isHindi ? '3 टैप में अपनी पात्रता जांचें और दावा दर्ज करें' : 'Check eligibility and submit your 3-tap withdrawal claim.'}</p>
          <button className="btn btn-primary" style={{ marginTop: 16 }} onClick={() => actions.setTab('WITHDRAW')}>
            {s.tabWithdraw}
          </button>
        </div>
      ) : (
        claims.map((claim) => <ClaimCard key={claim.claimId} claim={claim} isOnline={isOnline} />)
      )}
    </div>
  )
}

function StepProgressBar({ current }: { current: Claim['status'] }) {
  const currentIdx = CLAIM_STATUSES.indexOf(current)
  return (
    <div className="steps-bar" aria-label={`Status: ${CLAIM_STATUS_META[current].displayName}`}>
      {CLAIM_STATUSES.map((st, i) => {
        const reached = i <= currentIdx
        const isCurrent = i === currentIdx
        return (
          <div key={st} style={{ display: 'contents' }}>
            <span className={`step-dot${reached ? ' reached' : ''}`} style={{ width: isCurrent ? 22 : 16, height: isCurrent ? 22 : 16 }}>
              {reached && <Check size={isCurrent ? 14 : 10} />}
            </span>
            {i < CLAIM_STATUSES.length - 1 && <span className={`step-line${i < currentIdx ? ' reached' : ''}`} />}
          </div>
        )
      })}
    </div>
  )
}

function ClaimCard({ claim, isOnline }: { claim: Claim; isOnline: boolean }) {
  const { language } = useApp()
  const s = getStrings(language)
  const [expanded, setExpanded] = useState(true)
  const purpose = purposeByName(claim.purpose)

  return (
    <div className="card bordered card-pad" data-testid={`claim_item_${claim.claimId}`}>
      <div className="row-between">
        <div>
          <div className="row gap-6">
            <span className="mono" style={{ fontSize: 15, fontWeight: 800, color: 'var(--navy-primary)' }}>{claim.claimId}</span>
            {claim.isOfflineSubmitted && (
              <span className="tag" style={{ background: 'var(--saffron-container)', color: 'var(--saffron)', display: 'inline-flex', alignItems: 'center', gap: 2, fontSize: 9 }}>
                <WifiOff size={10} /> Queued Offline
              </span>
            )}
          </div>
          <div className="sub">{getPurposeTitle(claim.purpose, language)} ({purpose.epfoPara})</div>
        </div>
        <div style={{ textAlign: 'right' }}>
          <div style={{ fontSize: 18, fontWeight: 900, color: 'var(--green)' }}>{MoneyUtils.formatInr(claim.requestedAmountPaise)}</div>
          <div style={{ fontSize: 11, fontWeight: 700, color: 'var(--navy-primary)' }}>{CLAIM_STATUS_META[claim.status].displayName}</div>
        </div>
      </div>

      <div style={{ margin: '14px 0 12px' }}>
        <StepProgressBar current={claim.status} />
      </div>

      <hr className="divider" style={{ marginBottom: 8 }} />

      <div className="row-between clickable" onClick={() => setExpanded(!expanded)}>
        <span style={{ fontSize: 12, fontWeight: 700, color: 'var(--navy-primary)' }}>
          {language === 'HINDI' ? 'घटना लॉग एवं ऑडिट हैश' : 'Event History & Audit Trace'}
        </span>
        {expanded ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
      </div>

      <ExpandCollapse open={expanded}>
        <div className="col gap-8" style={{ paddingTop: 8 }}>
          <div className="surface-tinted" style={{ padding: 10 }}>
            <div className="mono" style={{ fontSize: 10, fontWeight: 700 }}>Idempotency: {claim.idempotencyKey}</div>
            <div className="mono overflow-anywhere" style={{ fontSize: 10, color: 'var(--text-secondary)', marginTop: 2 }}>
              Decision Hash: {claim.decisionHash.slice(0, 32)}...
            </div>
          </div>

          {claim.events.map((ev) => (
            <div className="row gap-8" key={ev.eventId} style={{ alignItems: 'flex-start' }}>
              <span className="chip-dot" style={{ background: 'var(--navy-primary)', width: 8, height: 8, marginTop: 4 }} />
              <div className="flex-1">
                <div className="row-between">
                  <span style={{ fontSize: 12, fontWeight: 700 }}>{CLAIM_STATUS_META[ev.status].displayName}</span>
                  <span style={{ fontSize: 10, color: 'var(--text-muted)' }}>{ev.timestamp}</span>
                </div>
                <div style={{ fontSize: 11, color: 'var(--text-secondary)' }}>{ev.description}</div>
              </div>
            </div>
          ))}

          <div className="grid-2" style={{ gridTemplateColumns: claim.status !== 'PAYMENT' ? '1fr 1.3fr' : '1fr', marginTop: 4 }}>
            <button className="btn btn-outline btn-sm" onClick={() => actions.setTab('AUDIT_RULES')}>
              <ClipboardCheck size={14} /> {s.tabRules}
            </button>
            {claim.status !== 'PAYMENT' && (
              <button className="btn btn-primary btn-sm" onClick={() => actions.advanceClaimStatus(claim.claimId)}>
                <Play size={14} /> Next Step →
              </button>
            )}
          </div>
        </div>
      </ExpandCollapse>
    </div>
  )
}
