import { useTranslation } from 'react-i18next';
import './LanguageSwitcher.css';

function LanguageSwitcher() {
  const { i18n } = useTranslation();

  const handleLanguageChange = (lang: string) => {
    i18n.changeLanguage(lang);
  };

  return (
    <div className="language-switcher">
      <button
        className={`language-switcher-btn ${i18n.language === 'en' ? 'language-switcher-btn--active' : ''}`}
        onClick={() => handleLanguageChange('en')}
        aria-label="Switch to English"
      >
        EN
      </button>
      <button
        className={`language-switcher-btn ${i18n.language === 'ru' ? 'language-switcher-btn--active' : ''}`}
        onClick={() => handleLanguageChange('ru')}
        aria-label="Switch to Russian"
      >
        RU
      </button>
    </div>
  );
}

export default LanguageSwitcher;
