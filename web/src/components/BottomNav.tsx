import { Calculator, ClipboardCheck, TrendingUp, Wallet } from 'lucide-react'
import { getStrings } from '../domain/i18n'
import { actions, useApp, type AppNavTab } from '../store'

const TABS: { tab: AppNavTab; icon: typeof Calculator; label: (s: ReturnType<typeof getStrings>) => string; testid: string }[] = [
  { tab: 'WITHDRAW', icon: Calculator, label: (s) => s.tabWithdraw, testid: 'tab_withdraw' },
  { tab: 'CHECK_PF', icon: Wallet, label: (s) => s.tabPassbook.slice(0, 12), testid: 'tab_check_pf' },
  { tab: 'TRACK_CLAIMS', icon: TrendingUp, label: (s) => s.tabClaims, testid: 'tab_track_claims' },
  { tab: 'AUDIT_RULES', icon: ClipboardCheck, label: (s) => s.tabRules, testid: 'tab_audit_rules' },
]

export function BottomNav() {
  const { activeTab, language } = useApp()
  const s = getStrings(language)

  return (
    <nav className="bottom-nav" aria-label="Primary">
      {TABS.map(({ tab, icon: Icon, label, testid }) => (
        <button
          key={tab}
          className={`bottom-nav-item${activeTab === tab ? ' active' : ''}`}
          onClick={() => actions.setTab(tab)}
          data-testid={testid}
          aria-current={activeTab === tab ? 'page' : undefined}
        >
          <span className="nav-pill">
            <Icon size={20} />
          </span>
          {label(s)}
        </button>
      ))}
    </nav>
  )
}

/** Desktop tabs rendered inside the header on wide screens. */
export function HeaderTabs() {
  const { activeTab, language } = useApp()
  const s = getStrings(language)

  return (
    <div className="header-tabs" role="tablist">
      {TABS.map(({ tab, icon: Icon, label, testid }) => (
        <button
          key={tab}
          role="tab"
          aria-selected={activeTab === tab}
          className={`header-tab${activeTab === tab ? ' active' : ''}`}
          onClick={() => actions.setTab(tab)}
          data-testid={`desktop_${testid}`}
        >
          <Icon size={15} />
          {label(s)}
        </button>
      ))}
    </div>
  )
}
