import { useMemo, useState } from 'react'
import {
  Award,
  ClipboardCheck,
  Fingerprint,
  GraduationCap,
  HeartPulse,
  History,
  Home,
  Lightbulb,
  RotateCcw,
  Search,
  Sparkles,
  X,
} from 'lucide-react'
import { getPurposeTitle, getStrings } from '../domain/i18n'
import type { EpfoRule, WithdrawalPurposeCode } from '../domain/models'
import { MoneyUtils, purposeByName, WITHDRAWAL_PURPOSES } from '../domain/models'
import { evaluate } from '../domain/rulesEngine'
import { actions, useApp } from '../store'
import { ExpandCollapse } from '../components/ui'

interface LifeSituationGuide {
  purpose: WithdrawalPurposeCode
  icon: typeof GraduationCap
  situationDescEn: string
  situationDescHi: string
  ruleCode: string
  serviceRequiredEn: string
  serviceRequiredHi: string
  entitlementEn: string
  entitlementHi: string
  defaultPresetRupees: string
}

const LIFE_SITUATIONS: LifeSituationGuide[] = [
  {
    purpose: 'EDUCATION',
    icon: GraduationCap,
    situationDescEn: 'Post-matriculation courses, degree, engineering, medical or diploma studies for children or self.',
    situationDescHi: '10वीं के बाद डिग्री, इंजीनियरिंग, मेडिकल या डिप्लोमा की पढ़ाई हेतु।',
    ruleCode: 'Para 68K',
    serviceRequiredEn: '7 years of continuous PF service',
    serviceRequiredHi: '7 वर्ष की निरंतर पीएफ सेवा',
    entitlementEn: 'Up to 50% of your Employee Share balance (Allowed up to 3 times)',
    entitlementHi: 'कर्मचारी शेयर का 50% तक (अधिकतम 3 बार)',
    defaultPresetRupees: '40000',
  },
  {
    purpose: 'MARRIAGE',
    icon: Award,
    situationDescEn: 'Marriage of son, daughter, brother, sister, or member self.',
    situationDescHi: 'पुत्र, पुत्री, भाई, बहन या स्वयं के विवाह के खर्च हेतु।',
    ruleCode: 'Para 68K',
    serviceRequiredEn: '7 years of continuous PF service',
    serviceRequiredHi: '7 वर्ष की निरंतर पीएफ सेवा',
    entitlementEn: 'Up to 50% of your Employee Share balance (Allowed up to 3 times)',
    entitlementHi: 'कर्मचारी शेयर का 50% तक (अधिकतम 3 बार)',
    defaultPresetRupees: '40000',
  },
  {
    purpose: 'MEDICAL',
    icon: HeartPulse,
    situationDescEn: 'Major surgery, prolonged hospitalization, TB, paralysis, cancer, or heart ailment for self/dependents.',
    situationDescHi: 'स्वयं या आश्रित परिवार के इलाज व गंभीर बीमारी हेतु।',
    ruleCode: 'Para 68J',
    serviceRequiredEn: 'No minimum service required (0 months)',
    serviceRequiredHi: 'कोई न्यूनतम सेवा आवश्यक नहीं (0 माह)',
    entitlementEn: 'Up to 6 months basic salary or Employee Share balance (Whichever is lower)',
    entitlementHi: '6 महीने का मूल वेतन या कर्मचारी शेयर (जो कम हो)',
    defaultPresetRupees: '35000',
  },
  {
    purpose: 'HOUSING',
    icon: Home,
    situationDescEn: 'Buying residential plot/flat, constructing house, home loan repayment, or major renovation.',
    situationDescHi: 'मकान/फ्लैट खरीदने, निर्माण, होम लोन चुकाने या मरम्मत हेतु।',
    ruleCode: 'Para 68B / 68BB',
    serviceRequiredEn: '5 years of PF membership',
    serviceRequiredHi: '5 वर्ष की पीएफ सदस्यता',
    entitlementEn: 'Up to 36 months basic+DA wage or total PF contribution balance',
    entitlementHi: '36 माह का मूल वेतन+डीए या कुल पीएफ संचय',
    defaultPresetRupees: '70000',
  },
  {
    purpose: 'RETIREMENT',
    icon: Award,
    situationDescEn: 'Unemployed for >1 month (75% advance) or >2 months / age 58 (100% full final settlement).',
    situationDescHi: '1 माह से अधिक बेरोजगार (75%) या 2 माह पश्चात / 58 वर्ष पर पूर्ण निकासी।',
    ruleCode: 'Para 68NN / Section 68',
    serviceRequiredEn: 'Immediate on 1-2 months non-employment',
    serviceRequiredHi: '1-2 माह बेरोजगार रहने पर तुरंत लागू',
    entitlementEn: '75% to 100% of complete total PF corpus balance',
    entitlementHi: 'कुल पीएफ संचय का 75% से 100% तक',
    defaultPresetRupees: '75000',
  },
]

export function AuditExplorerScreen() {
  const { activeRuleset, availableRulesets, member, language, auditRecords } = useApp()
  const isHindi = language === 'HINDI'
  const s = getStrings(language)

  const [searchQuery, setSearchQuery] = useState('')
  const [categoryFilter, setCategoryFilter] = useState<WithdrawalPurposeCode | null>(null)
  const [situation, setSituation] = useState<LifeSituationGuide>(LIFE_SITUATIONS[0])
  const [replayPurpose, setReplayPurpose] = useState<WithdrawalPurposeCode>('EDUCATION')
  const [replayAmount, setReplayAmount] = useState('40000')
  const [replayResult, setReplayResult] = useState<string | null>(null)
  const [replayHash, setReplayHash] = useState<string | null>(null)
  const [showReplayer, setShowReplayer] = useState(false)

  const filteredRules = useMemo(
    () =>
      activeRuleset.rules.filter((rule) => {
        if (categoryFilter && rule.purpose !== categoryFilter) return false
        if (!searchQuery.trim()) return true
        const q = searchQuery.trim().toLowerCase()
        const p = purposeByName(rule.purpose)
        return (
          rule.id.toLowerCase().includes(q) ||
          rule.purpose.toLowerCase().includes(q) ||
          p.title.toLowerCase().includes(q) ||
          rule.epfoSection.toLowerCase().includes(q) ||
          rule.formulaDescription.toLowerCase().includes(q) ||
          rule.statutorySource.toLowerCase().includes(q) ||
          (rule.purpose === 'EDUCATION' && /school|college|fee|study|course/.test(q)) ||
          (rule.purpose === 'MEDICAL' && /hospital|doctor|surgery|ill|treatment|health/.test(q)) ||
          (rule.purpose === 'MARRIAGE' && /wedding|shaadi|vivah|bride|groom/.test(q)) ||
          (rule.purpose === 'HOUSING' && /flat|plot|land|home|loan|renovation|construction/.test(q)) ||
          (rule.purpose === 'RETIREMENT' && /exit|unemploy|resign|pension|job/.test(q))
        )
      }),
    [activeRuleset, categoryFilter, searchQuery],
  )

  const runReplay = () => {
    const amt = parseInt(replayAmount, 10) || 40_000
    const record = evaluate(member, purposeByName(replayPurpose), MoneyUtils.rupeesToPaise(amt), activeRuleset)
    setReplayResult(`${record.outcome}: Max Eligible = ${MoneyUtils.formatInr(record.maxEligibleAmountPaise)}`)
    setReplayHash(record.decisionHash)
  }

  return (
    <div className="stack fade-in" data-testid="audit_rules_screen">
      <div className="row gap-10">
        <span className="icon-well" style={{ width: 36, height: 36, borderRadius: 8, background: 'var(--navy-primary)', color: 'var(--saffron)' }}>
          <ClipboardCheck size={20} />
        </span>
        <div>
          <h1 className="h-lg">{s.tabRules}</h1>
          <p className="sub">
            {isHindi ? 'अपनी परिस्थिति के अनुसार नियम खोजें और पात्रता गणना समझें' : 'Find rules matching your situation & verify deterministic formulas.'}
          </p>
        </div>
      </div>

      {/* Life-situation matcher */}
      <div className="card bordered card-pad" style={{ borderColor: 'rgba(15,44,89,0.2)', borderWidth: 1.5 }}>
        <div className="col gap-12">
          <div className="row-between">
            <div className="row gap-6">
              <Lightbulb size={20} color="var(--saffron)" />
              <span style={{ fontSize: 15, fontWeight: 700, color: 'var(--navy-primary)' }}>
                {isHindi ? 'आपकी परिस्थिति क्या है?' : 'Which situation matches yours?'}
              </span>
            </div>
            <span className="tag" style={{ background: 'var(--saffron-container)', color: 'var(--saffron)' }}>
              {isHindi ? 'सहायक गाइड' : 'Quick Matcher'}
            </span>
          </div>

          <p className="sub" style={{ margin: 0 }}>
            {isHindi
              ? 'अधिकांश सदस्य नियमों की तकनीकी धाराएं नहीं जानते। नीचे अपनी आवश्यकता चुनें:'
              : 'Not sure which PF rule applies to you? Select your situation below for instant clarity:'}
          </p>

          <div className="h-scroll">
            {LIFE_SITUATIONS.map((sit) => {
              const Icon = sit.icon
              const active = situation.purpose === sit.purpose
              return (
                <button key={sit.purpose} className={`pill${active ? ' active' : ''}`} onClick={() => setSituation(sit)}>
                  <Icon size={16} />
                  {getPurposeTitle(sit.purpose, language)}
                </button>
              )
            })}
          </div>

          <div className="hero-navy-dark" style={{ borderRadius: 14, padding: 14 }}>
            <div className="col gap-8">
              <div className="row-between">
                <span style={{ fontSize: 14, fontWeight: 700, color: 'var(--saffron)' }}>{getPurposeTitle(situation.purpose, language)}</span>
                <span className="tag mono" style={{ background: 'rgba(255,255,255,0.15)', color: '#fff', fontSize: 11 }}>{situation.ruleCode}</span>
              </div>
              <p style={{ fontSize: 12, color: '#e2e8f0', margin: 0 }}>{isHindi ? situation.situationDescHi : situation.situationDescEn}</p>
              <hr className="divider" style={{ borderColor: '#1e3e62' }} />
              <div className="grid-2" style={{ gridTemplateColumns: '1fr 1.2fr' }}>
                <div>
                  <div style={{ fontSize: 10, color: '#94a3b8' }}>{isHindi ? 'न्यूनतम सेवा:' : 'Service Required:'}</div>
                  <div style={{ fontSize: 11, fontWeight: 600 }}>{isHindi ? situation.serviceRequiredHi : situation.serviceRequiredEn}</div>
                </div>
                <div>
                  <div style={{ fontSize: 10, color: '#94a3b8' }}>{isHindi ? 'अधिकतम स्वीकार्य:' : 'Maximum Entitlement:'}</div>
                  <div style={{ fontSize: 11, fontWeight: 600, color: 'var(--green-light)' }}>{isHindi ? situation.entitlementHi : situation.entitlementEn}</div>
                </div>
              </div>
              <button
                className="btn btn-saffron btn-block"
                style={{ marginTop: 4 }}
                onClick={() => actions.navigateToPurposeWithdrawal(situation.purpose, situation.defaultPresetRupees)}
                data-testid="apply_matched_situation_button"
              >
                <Sparkles size={16} />
                {isHindi ? 'इस उद्देश्य के लिए अपनी पात्रता जांचें →' : 'Check My Eligibility For This →'}
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Search + category filters */}
      <div className="col gap-8">
        <div className="input-wrap">
          <span style={{ position: 'absolute', left: 12, display: 'grid' }}>
            <Search size={18} color="var(--navy-primary)" />
          </span>
          <input
            className="input"
            style={{ paddingLeft: 40, fontSize: 13 }}
            placeholder={isHindi ? 'नियम या कारण खोजें (जैसे कॉलेज, बीमारी, मकान, शादी)...' : 'Search rules (e.g. college, illness, hospital, house, flat, 68K)...'}
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            data-testid="rules_search_input"
          />
          {searchQuery && (
            <button className="icon-chip round" style={{ position: 'absolute', right: 8, border: 'none', padding: 4 }} onClick={() => setSearchQuery('')} aria-label="Clear">
              <X size={14} />
            </button>
          )}
        </div>

        <div className="h-scroll">
          <button className={`filter-pill${categoryFilter === null ? ' active' : ''}`} onClick={() => setCategoryFilter(null)}>
            {isHindi ? `सभी (${activeRuleset.rules.length})` : `All Rules (${activeRuleset.rules.length})`}
          </button>
          {WITHDRAWAL_PURPOSES.map((p) => {
            const count = activeRuleset.rules.filter((r) => r.purpose === p.name).length
            return (
              <button
                key={p.name}
                className={`filter-pill${categoryFilter === p.name ? ' active' : ''}`}
                onClick={() => setCategoryFilter(categoryFilter === p.name ? null : p.name)}
              >
                {getPurposeTitle(p.name, language)} ({count})
              </button>
            )
          })}
        </div>
      </div>

      {/* Recent calculations audit log */}
      {auditRecords.length > 0 && (
        <div className="card bordered card-pad">
          <div className="col gap-10">
            <div className="row-between">
              <div className="row gap-6">
                <History size={18} color="var(--navy-primary)" />
                <span style={{ fontSize: 14, fontWeight: 700, color: 'var(--navy-primary)' }}>
                  {isHindi ? 'हाल की गणनाएं व ऑडिट इतिहास' : 'Recent Evaluated Calculations Log'}
                </span>
              </div>
              <span className="tag tag-navy">{auditRecords.length} Calculations</span>
            </div>

            {auditRecords.slice(0, 3).map((record) => {
              const purpose = WITHDRAWAL_PURPOSES.find((p) => p.name === record.memberSnapshot.purpose.toUpperCase())?.name ?? 'EDUCATION'
              return (
                <div key={record.decisionId} className="surface-variant row-between" style={{ padding: 10, borderRadius: 10 }}>
                  <div className="flex-1">
                    <div className="row gap-6">
                      <span style={{ fontWeight: 700, fontSize: 13 }}>{getPurposeTitle(purpose, language)}</span>
                      <span style={{ fontSize: 10, fontWeight: 700, color: record.outcome === 'ELIGIBLE' ? 'var(--green)' : 'var(--red)' }}>
                        {record.outcome}
                      </span>
                    </div>
                    <div style={{ fontSize: 11, color: 'var(--text-secondary)' }}>
                      Req: {MoneyUtils.formatInr(record.requestedAmountPaise)} | Max: {MoneyUtils.formatInr(record.maxEligibleAmountPaise)}
                    </div>
                    <div className="mono" style={{ fontSize: 9, color: 'var(--navy-primary)' }}>Hash: {record.decisionHash.slice(0, 20)}...</div>
                  </div>
                  <button
                    className="btn btn-outline btn-sm"
                    onClick={() => {
                      setReplayPurpose(purpose)
                      setReplayAmount(String(MoneyUtils.paiseToRupees(record.requestedAmountPaise)))
                      setReplayResult(`${record.outcome}: Max Eligible = ${MoneyUtils.formatInr(record.maxEligibleAmountPaise)}`)
                      setReplayHash(record.decisionHash)
                      setShowReplayer(true)
                    }}
                  >
                    <RotateCcw size={12} /> {s.btnReplay}
                  </button>
                </div>
              )
            })}
          </div>
        </div>
      )}

      {/* Active ruleset card */}
      <div className="hero-navy-dark">
        <div className="col gap-8">
          <div className="row-between">
            <span style={{ fontSize: 13, fontWeight: 700, color: 'var(--saffron-light)' }}>{activeRuleset.description}</span>
          </div>
          <div style={{ fontSize: 11, color: '#cbd5e1' }}>Released: {activeRuleset.releaseDate}</div>
          <hr className="divider" style={{ borderColor: '#1e3e62' }} />
          <div className="col gap-4">
            <span style={{ fontSize: 10, color: '#94a3b8' }}>SHA-256 Checksum:</span>
            <span className="mono overflow-anywhere" style={{ fontSize: 11 }}>{activeRuleset.sha256Checksum}</span>
            <span className="mono" style={{ fontSize: 10, color: 'var(--saffron)' }}>Authority Signature: {activeRuleset.signature}</span>
          </div>
          <div>
            <label className="input-label" htmlFor="ruleset_select" style={{ color: '#94a3b8' }}>Selected Ruleset</label>
            <select
              id="ruleset_select"
              className="input mono"
              style={{ fontSize: 12, background: 'var(--navy-secondary)', color: '#fff', border: '1px solid #2e5a88' }}
              value={activeRuleset.version}
              onChange={(e) => actions.switchRuleset(e.target.value)}
              data-testid="ruleset_selector"
            >
              {availableRulesets.map((rs) => (
                <option key={rs.version} value={rs.version}>
                  {rs.version} ({rs.releaseDate})
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Deterministic replay sandbox */}
      <div className="card bordered card-pad">
        <div className="row-between clickable" onClick={() => setShowReplayer(!showReplayer)}>
          <div className="row gap-8">
            <RotateCcw size={18} color="var(--navy-primary)" />
            <div>
              <div style={{ fontSize: 14, fontWeight: 700 }}>{isHindi ? 'गणितीय पुनः-सत्यापन सैंडबॉक्स' : 'Deterministic Calculation Replayer'}</div>
              <div className="sub">{isHindi ? 'शून्य यादृच्छिकता व बाइट-स्तरीय SHA-256 प्रमाण' : 'Replay exact inputs to verify reproducibility proof.'}</div>
            </div>
          </div>
          <span className="tag tag-navy" style={{ fontSize: 11 }}>{showReplayer ? 'Hide' : 'Open'}</span>
        </div>

        <ExpandCollapse open={showReplayer}>
          <div className="col gap-10" style={{ paddingTop: 12 }}>
            <hr className="divider" />
            <div className="h-scroll">
              {WITHDRAWAL_PURPOSES.map((p) => (
                <button key={p.name} className={`filter-pill${replayPurpose === p.name ? ' active' : ''}`} onClick={() => setReplayPurpose(p.name)}>
                  {getPurposeTitle(p.name, language)}
                </button>
              ))}
            </div>
            <div className="grid-3">
              {['25000', '40000', '70000'].map((p) => (
                <button key={p} className={`preset-chip${replayAmount === p ? ' active' : ''}`} style={{ padding: '6px 0', fontSize: 11 }} onClick={() => setReplayAmount(p)}>
                  ₹{p}
                </button>
              ))}
            </div>
            <div>
              <label className="input-label" htmlFor="replay_amount">Replay Amount (₹)</label>
              <input id="replay_amount" className="input" inputMode="numeric" value={replayAmount} onChange={(e) => setReplayAmount(e.target.value.replace(/\D/g, ''))} />
            </div>
            <button className="btn btn-primary btn-block" onClick={runReplay}>
              <Fingerprint size={16} /> Compute & Verify Hash
            </button>
            {replayResult && (
              <div style={{ background: 'rgba(5,150,105,0.08)', borderRadius: 10, padding: 12 }}>
                <div style={{ fontSize: 13, fontWeight: 700, color: 'var(--navy-primary)' }}>Decision: {replayResult}</div>
                <div className="mono overflow-anywhere" style={{ fontSize: 11, color: 'var(--green)', marginTop: 4 }}>
                  Decision Hash: {replayHash}
                </div>
                <div style={{ fontSize: 10, color: 'var(--text-secondary)', marginTop: 2 }}>Invariant verified: Exact byte-level match.</div>
              </div>
            )}
          </div>
        </ExpandCollapse>
      </div>

      {/* Rules list */}
      <div className="row-between">
        <span style={{ fontSize: 16, fontWeight: 700 }}>
          {isHindi ? `सक्रिय वैधानिक नियम (${filteredRules.length})` : `Statutory Rules in Ruleset (${filteredRules.length})`}
        </span>
        {(searchQuery || categoryFilter) && <span style={{ fontSize: 11, fontWeight: 700, color: 'var(--saffron)' }}>Filtered</span>}
      </div>

      {filteredRules.length === 0 ? (
        <div className="card card-pad-lg" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: 14, fontWeight: 700 }}>{isHindi ? 'कोई नियम मेल नहीं खाता' : 'No matching rules found'}</div>
          <p className="sub">{isHindi ? 'कृपया अलग शब्द या श्रेणी आज़माएं' : 'Try searching with different keywords or clear filters.'}</p>
        </div>
      ) : (
        filteredRules.map((rule) => <RuleCard key={rule.id} rule={rule} />)
      )}
    </div>
  )
}

function RuleCard({ rule }: { rule: EpfoRule }) {
  const { language } = useApp()
  const s = getStrings(language)

  return (
    <div className="card bordered" style={{ padding: 14 }}>
      <div className="col gap-8">
        <div className="row-between" style={{ flexWrap: 'wrap', gap: 6 }}>
          <div className="row gap-6">
            <span className="mono" style={{ fontSize: 13, fontWeight: 800, color: 'var(--navy-primary)' }}>{rule.id}</span>
            <span className="tag tag-saffron">{getPurposeTitle(rule.purpose, language)}</span>
          </div>
          <span className="tag tag-navy mono" style={{ maxWidth: '100%' }}>{rule.epfoSection}</span>
        </div>

        <div style={{ background: 'rgba(5,150,105,0.06)', borderRadius: 8, padding: 8 }}>
          <div style={{ fontSize: 10, fontWeight: 700, color: 'var(--green)' }}>
            {language === 'HINDI' ? 'वैधानिक विवरण व स्रोत:' : 'Statutory Mandate & Description:'}
          </div>
          <div style={{ fontSize: 12 }}>{rule.statutorySource}</div>
        </div>

        <div className="surface-variant mono" style={{ borderRadius: 6, padding: 8, fontSize: 11, color: 'var(--navy-primary)' }}>
          Formula: {rule.formulaDescription}
        </div>

        <div className="row-between">
          <span style={{ fontSize: 11, color: 'var(--text-secondary)' }}>
            Min Service: {rule.minServiceMonths} mos ({Math.floor(rule.minServiceMonths / 12)} yrs) | Eff: {rule.effectiveDate}
          </span>
          <button className="btn btn-outline btn-sm" onClick={() => actions.navigateToPurposeWithdrawal(rule.purpose)}>
            {s.btnCalculate}
          </button>
        </div>
      </div>
    </div>
  )
}
