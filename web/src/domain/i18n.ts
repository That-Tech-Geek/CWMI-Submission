// Port of domain/localization — 22 scheduled Indian languages + English.
// String tables are machine-extracted from LocalizationManager.kt (i18n-data.json).
import data from './i18n-data.json'
import type { WithdrawalPurposeCode } from './models'

export interface LanguageInfo {
  code: string
  nativeName: string
  englishName: string
  isRtl: boolean
}

export const LANGUAGES: Record<string, LanguageInfo> = {
  ENGLISH: { code: 'en', nativeName: 'English', englishName: 'English', isRtl: false },
  ASSAMESE: { code: 'as', nativeName: 'অসমীয়া', englishName: 'Assamese', isRtl: false },
  BENGALI: { code: 'bn', nativeName: 'বাংলা', englishName: 'Bengali', isRtl: false },
  BODO: { code: 'brx', nativeName: "बर'", englishName: 'Bodo', isRtl: false },
  DOGRI: { code: 'doi', nativeName: 'डोगरी', englishName: 'Dogri', isRtl: false },
  GUJARATI: { code: 'gu', nativeName: 'ગુજરાતી', englishName: 'Gujarati', isRtl: false },
  HINDI: { code: 'hi', nativeName: 'हिन्दी', englishName: 'Hindi', isRtl: false },
  KANNADA: { code: 'kn', nativeName: 'ಕನ್ನಡ', englishName: 'Kannada', isRtl: false },
  KASHMIRI: { code: 'ks', nativeName: 'کٲشُر / कॉशुर', englishName: 'Kashmiri', isRtl: true },
  KONKANI: { code: 'kok', nativeName: 'कोंकणी', englishName: 'Konkani', isRtl: false },
  MAITHILI: { code: 'mai', nativeName: 'मैथिली', englishName: 'Maithili', isRtl: false },
  MALAYALAM: { code: 'ml', nativeName: 'മലയാളം', englishName: 'Malayalam', isRtl: false },
  MANIPURI: { code: 'mni', nativeName: 'মৈতৈলোন্', englishName: 'Manipuri', isRtl: false },
  MARATHI: { code: 'mr', nativeName: 'मराठी', englishName: 'Marathi', isRtl: false },
  NEPALI: { code: 'ne', nativeName: 'नेपाली', englishName: 'Nepali', isRtl: false },
  ODIA: { code: 'or', nativeName: 'ଓଡ଼ିଆ', englishName: 'Odia (Oriya)', isRtl: false },
  PUNJABI: { code: 'pa', nativeName: 'ਪੰਜਾਬੀ', englishName: 'Punjabi', isRtl: false },
  SANSKRIT: { code: 'sa', nativeName: 'संस्कृतम्', englishName: 'Sanskrit', isRtl: false },
  SANTALI: { code: 'sat', nativeName: 'ᱥᱟᱱᱛᱟᱲᱤ', englishName: 'Santali', isRtl: false },
  SINDHI: { code: 'sd', nativeName: 'سنڌي / सिन्धी', englishName: 'Sindhi', isRtl: true },
  TAMIL: { code: 'ta', nativeName: 'தமிழ்', englishName: 'Tamil', isRtl: false },
  TELUGU: { code: 'te', nativeName: 'తెలుగు', englishName: 'Telugu', isRtl: false },
  URDU: { code: 'ur', nativeName: 'اردو', englishName: 'Urdu', isRtl: true },
}

export type AppLanguage = keyof typeof LANGUAGES

export const ALL_22_SCHEDULED_LANGUAGES: AppLanguage[] = [
  'ASSAMESE', 'BENGALI', 'BODO', 'DOGRI', 'GUJARATI', 'HINDI', 'KANNADA', 'KASHMIRI',
  'KONKANI', 'MAITHILI', 'MALAYALAM', 'MANIPURI', 'MARATHI', 'NEPALI', 'ODIA', 'PUNJABI',
  'SANSKRIT', 'SANTALI', 'SINDHI', 'TAMIL', 'TELUGU', 'URDU',
]

interface BaseStrings {
  appTitle: string
  appSubtitle: string
  tabWithdraw: string
  tabPassbook: string
  tabClaims: string
  tabRules: string
  statusOnline: string
  statusOffline: string
  themeLight: string
  themeDark: string
  themeSystem: string
  selectLanguageTitle: string
  selectLanguageSubtitle: string
  purposeEducationTitle: string
  purposeEducationDesc: string
  purposeMarriageTitle: string
  purposeMarriageDesc: string
  purposeMedicalTitle: string
  purposeMedicalDesc: string
  purposeHousingTitle: string
  purposeHousingDesc: string
  purposeRetirementTitle: string
  purposeRetirementDesc: string
  btnCheckWithdraw: string
  btnCalculate: string
  btnSubmitClaim: string
  btnNextStep: string
  btnReplay: string
  btnCheckMyEligibility: string
  btnDone: string
  btnTrackClaim: string
  btnBack: string
  btnChangePurpose: string
  step1Purpose: string
  step2Amount: string
  step3Review: string
  step4Success: string
  totalPfCorpus: string
  employeeShare: string
  employerShare: string
  pensionEps: string
  serviceYears: string
  activeMember: string
  monthlyPassbookTitle: string
  claimStatusSubmitted: string
  claimStatusFieldOffice: string
  claimStatusEmployer: string
  claimStatusSanctioned: string
  claimStatusDisbursed: string
  cryptographicProof: string
  verdictEligible: string
  verdictIneligible: string
  zeroPaperworkGuarantee: string
}

// Convenience aliases — same mapping as UiStrings in the Kotlin source.
export interface UiStrings extends BaseStrings {
  selectPurposeTitle: string
  instantCalculationNotice: string
  lblEmployeeShare: string
  lblEmployerShare: string
  lblPensionFund: string
  lblTotalBalance: string
  lblRequestedAmount: string
  btnCheckEligibility: string
  lblMaxEligible: string
  cardWhyTitle: string
  btnAdjustAmount: string
  btnContinueClaim: string
}

const LOCALES = data as unknown as Record<AppLanguage, BaseStrings>

const cache = new Map<AppLanguage, UiStrings>()

export function getStrings(language: AppLanguage): UiStrings {
  let s = cache.get(language)
  if (!s) {
    const b = LOCALES[language] ?? LOCALES.ENGLISH
    s = {
      ...b,
      selectPurposeTitle: b.step1Purpose,
      instantCalculationNotice: b.zeroPaperworkGuarantee,
      lblEmployeeShare: b.employeeShare,
      lblEmployerShare: b.employerShare,
      lblPensionFund: b.pensionEps,
      lblTotalBalance: b.totalPfCorpus,
      lblRequestedAmount: b.step2Amount,
      btnCheckEligibility: b.btnCalculate,
      lblMaxEligible: b.verdictEligible,
      cardWhyTitle: 'Rule & Entitlement Analysis',
      btnAdjustAmount: 'Adjust Amount',
      btnContinueClaim: b.btnNextStep,
    }
    cache.set(language, s)
  }
  return s
}

export function getPurposeTitle(purpose: WithdrawalPurposeCode, language: AppLanguage): string {
  const s = getStrings(language)
  switch (purpose) {
    case 'EDUCATION': return s.purposeEducationTitle
    case 'MARRIAGE': return s.purposeMarriageTitle
    case 'MEDICAL': return s.purposeMedicalTitle
    case 'HOUSING': return s.purposeHousingTitle
    case 'RETIREMENT': return s.purposeRetirementTitle
  }
}

export function getPurposeDesc(purpose: WithdrawalPurposeCode, language: AppLanguage): string {
  const s = getStrings(language)
  switch (purpose) {
    case 'EDUCATION': return s.purposeEducationDesc
    case 'MARRIAGE': return s.purposeMarriageDesc
    case 'MEDICAL': return s.purposeMedicalDesc
    case 'HOUSING': return s.purposeHousingDesc
    case 'RETIREMENT': return s.purposeRetirementDesc
  }
}
