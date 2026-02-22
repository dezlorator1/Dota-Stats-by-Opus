import { Link } from 'react-router-dom';
import LanguageSwitcher from '../LanguageSwitcher/LanguageSwitcher';
import './Header.css';

function Header() {
  return (
    <header className="header">
      <div className="header-content">
        <Link to="/" className="header-logo">
          <span className="header-logo-icon">&#9876;</span>
          <span className="header-logo-text">Dota Stats by Opus</span>
        </Link>
        <LanguageSwitcher />
      </div>
    </header>
  );
}

export default Header;
