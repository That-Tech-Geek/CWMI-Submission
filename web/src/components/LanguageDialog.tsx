import { useMemo, useState } from 'react'
import { Check, Languages, Search, X } from 'lucide-react'
import { ALL_22_SCHEDULED_LANGUAGES, getStrings, LANGUAGES, type AppLanguage } from '../domain/i18n'
import { actions, useApp } from '../store'

const ALL: AppLanguage[] = ['ENGLISH', ...ALL_22_SCHEDULED_LANGUAGES]

export function LanguageDialog({ onClose }: { onClose: () => void }) {
  const { language } = useApp()
  const [query, setQuery] = useState('')
  const s = getStrings(language)

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase()
    if (!q) return ALL
    return ALL.filter(
      (l) =>
        LANGUAGES[l].englishName.toLowerCase().includes(q) ||
        LANGUAGES[l].nativeName.toLowerCase().includes(q) ||
        LANGUAGES[l].code.toLowerCase().includes(q),
    )
  }, [query])

  return (
    <div className="dialog-backdrop" onClick={onClose}>
      <div className="dialog fade-in" onClick={(e) => e.stopPropagation()} data-testid="language_selection_dialog">
        <div className="row-between">
          <div className="row gap-12">
            <span className="icon-well well-navy" style={{ width: 40, height: 40 }}>
              <Languages size={24} />
            </span>
            <div>
              <div style={{ fontSize: 18, fontWeight: 700 }}>{s.selectLanguageTitle}</div>
              <div className="sub">22 Scheduled Languages + English</div>
            </div>
          </div>
          <button className="icon-chip round" onClick={onClose} aria-label="Close" data-testid="close_language_dialog_button">
            <X size={16} />
          </button>
        </div>

        <div className="input-wrap" style={{ marginTop: 14 }}>
          <span style={{ position: 'absolute', left: 12, color: 'var(--text-muted)', display: 'grid' }}>
            <Search size={18} />
          </span>
          <input
            className="input"
            style={{ paddingLeft: 38 }}
            placeholder="Search language (e.g. Tamil, বাংলা, हिन्दी, Urdu)..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            autoFocus
          />
          {query && (
            <button
              className="icon-chip round"
              style={{ position: 'absolute', right: 8, border: 'none', padding: 4 }}
              onClick={() => setQuery('')}
              aria-label="Clear"
            >
              <X size={14} />
            </button>
          )}
        </div>

        <div className="sub" style={{ marginTop: 10 }}>{s.selectLanguageSubtitle}</div>

        <div className="lang-grid" style={{ marginTop: 10 }}>
          {filtered.map((l) => (
            <button
              key={l}
              className={`lang-cell${l === language ? ' active' : ''}`}
              onClick={() => {
                actions.setLanguage(l)
                onClose()
              }}
              dir={LANGUAGES[l].isRtl ? 'rtl' : 'ltr'}
            >
              <span className="row gap-6" style={{ fontWeight: 700, fontSize: 13 }}>
                {l === language && <Check size={14} color="var(--green)" />}
                {LANGUAGES[l].nativeName}
              </span>
              <span style={{ fontSize: 11, color: 'var(--text-muted)' }}>{LANGUAGES[l].englishName}</span>
            </button>
          ))}
        </div>
      </div>
    </div>
  )
}
