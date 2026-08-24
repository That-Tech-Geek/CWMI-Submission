import { useState } from 'react'
import { Languages, Moon, ShieldCheck, Sun } from 'lucide-react'
import { getStrings, LANGUAGES } from '../domain/i18n'
import { actions, useApp } from '../store'
import { HeaderTabs } from './BottomNav'
import { LanguageDialog } from './LanguageDialog'

export function Header() {
  const { isOnline, language, themeMode } = useApp()
  const [showLang, setShowLang] = useState(false)
  const s = getStrings(language)

  const isDark =
    themeMode === 'DARK' || (themeMode === 'SYSTEM' && window.matchMedia('(prefers-color-scheme: dark)').matches)

  return (
    <header className="app-header">
      <div className="app-header-inner">
        <div className="brand">
          <span className="brand-logo">
            <ShieldCheck size={24} color="#d97706" />
          </span>
          <div>
            <div className="brand-title">{s.appTitle}</div>
            <div className="brand-subtitle">{s.appSubtitle}</div>
          </div>
        </div>

        <HeaderTabs />

        <div className="header-actions">
          <button
            className="icon-chip round"
            onClick={() => actions.toggleThemeMode()}
            aria-label="Toggle theme"
            data-testid="theme_toggle_button"
          >
            {isDark ? <Moon size={16} color="#d97706" /> : <Sun size={16} />}
          </button>

          <button
            className="icon-chip"
            onClick={() => actions.toggleNetworkSimulation()}
            style={{
              borderColor: isOnline ? 'rgba(5,150,105,0.5)' : 'rgba(217,119,6,0.5)',
              background: isOnline ? 'rgba(5,150,105,0.12)' : 'rgba(217,119,6,0.15)',
              color: isOnline ? 'var(--green)' : 'var(--saffron)',
            }}
            data-testid="network_toggle_chip"
          >
            <span className="chip-dot" style={{ background: isOnline ? 'var(--green)' : 'var(--saffron)' }} />
            {isOnline ? s.statusOnline : s.statusOffline.slice(0, 7)}
          </button>

          <button
            className="icon-chip"
            onClick={() => setShowLang(true)}
            style={{ borderColor: 'rgba(15,44,89,0.3)' }}
            data-testid="language_toggle_button"
          >
            <Languages size={13} color="#0f2c59" />
            {LANGUAGES[language].nativeName.slice(0, 6)}
          </button>
        </div>
      </div>

      {showLang && <LanguageDialog onClose={() => setShowLang(false)} />}
    </header>
  )
}
