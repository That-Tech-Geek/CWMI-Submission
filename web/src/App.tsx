import { useEffect } from 'react'
import { Header } from './components/Header'
import { BottomNav } from './components/BottomNav'
import { WithdrawalWizard } from './screens/WithdrawalWizard'
import { CheckPfScreen } from './screens/CheckPf'
import { TrackClaimsScreen } from './screens/TrackClaims'
import { AuditExplorerScreen } from './screens/AuditExplorer'
import { useApp } from './store'

function useTheme() {
  const { themeMode } = useApp()
  useEffect(() => {
    const mq = window.matchMedia('(prefers-color-scheme: dark)')
    const apply = () => {
      const dark = themeMode === 'DARK' || (themeMode === 'SYSTEM' && mq.matches)
      document.documentElement.dataset.theme = dark ? 'dark' : 'light'
    }
    apply()
    mq.addEventListener('change', apply)
    return () => mq.removeEventListener('change', apply)
  }, [themeMode])
}

export function App() {
  const { activeTab } = useApp()
  useTheme()

  return (
    <div className="app-shell">
      <Header />
      <main className="app-main">
        {activeTab === 'WITHDRAW' && <WithdrawalWizard />}
        {activeTab === 'CHECK_PF' && <CheckPfScreen />}
        {activeTab === 'TRACK_CLAIMS' && <TrackClaimsScreen />}
        {activeTab === 'AUDIT_RULES' && <AuditExplorerScreen />}
      </main>
      <BottomNav />
    </div>
  )
}
