import { createI18n } from 'vue-i18n'
import en from './en'
import zh from './zh'

// Get saved locale or detect from browser
function getDefaultLocale() {
    const saved = localStorage.getItem('locale')
    if (saved) return saved

    const browserLang = navigator.language.toLowerCase()
    if (browserLang.startsWith('zh')) return 'zh'
    return 'en'
}

const i18n = createI18n({
    legacy: false,
    locale: getDefaultLocale(),
    fallbackLocale: 'en',
    messages: {
        en,
        zh
    }
})

export function setLocale(locale) {
    i18n.global.locale.value = locale
    localStorage.setItem('locale', locale)
    document.documentElement.setAttribute('lang', locale)
}

export function getLocale() {
    return i18n.global.locale.value
}

export default i18n
