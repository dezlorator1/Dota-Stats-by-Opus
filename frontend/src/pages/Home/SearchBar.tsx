import { useState, useRef, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useSearchPlayers } from '../../hooks/useApi';
import { useRecentlyViewed } from '../../hooks/useRecentlyViewed';
import './SearchBar.css';

function SearchBar() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { addToRecentlyViewed } = useRecentlyViewed();
  const [query, setQuery] = useState('');
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [isOpen, setIsOpen] = useState(false);
  const wrapperRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const timer = setTimeout(() => setDebouncedQuery(query), 300);
    return () => clearTimeout(timer);
  }, [query]);

  useEffect(() => {
    function handleClickOutside(e: MouseEvent) {
      if (wrapperRef.current && !wrapperRef.current.contains(e.target as Node)) {
        setIsOpen(false);
      }
    }
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const { data: results, isLoading } = useSearchPlayers(debouncedQuery);

  const handleSelect = (accountId: number, personaName: string, avatarUrl: string) => {
    addToRecentlyViewed({ accountId, personaName, avatarUrl });
    setIsOpen(false);
    setQuery('');
    navigate(`/player/${accountId}`);
  };

  return (
    <div className="search-bar" ref={wrapperRef}>
      <span className="search-icon">&#128269;</span>
      <input
        type="text"
        placeholder={t('home.searchPlaceholder')}
        value={query}
        onChange={(e) => {
          setQuery(e.target.value);
          setIsOpen(true);
        }}
        onFocus={() => setIsOpen(true)}
      />
      {isOpen && debouncedQuery.length >= 2 && (
        <div className="search-dropdown">
          {isLoading && <div className="search-loading">{t('common.loading')}</div>}
          {results?.map((player) => (
            <div
              key={player.accountId}
              className="search-result-item"
              onClick={() => handleSelect(player.accountId, player.personaName, player.avatarUrl)}
            >
              <img src={player.avatarUrl} alt="" />
              <span>{player.personaName}</span>
            </div>
          ))}
          {!isLoading && results && results.length === 0 && (
            <div className="search-loading">{t('common.noData')}</div>
          )}
        </div>
      )}
    </div>
  );
}

export default SearchBar;
