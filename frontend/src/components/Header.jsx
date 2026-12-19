import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, initials } from '../api';
import { useAuth } from '../auth';

export function useUnread() {
  const { user } = useAuth();
  const [count, setCount] = useState(0);
  useEffect(() => {
    if (!user) {
      setCount(0);
      return undefined;
    }
    let alive = true;
    const load = () => api.unread().then((r) => alive && setCount(r.count)).catch(() => {});
    load();
    const t = setInterval(load, 30000);
    return () => {
      alive = false;
      clearInterval(t);
    };
  }, [user]);
  return count;
}

export default function Header({ active }) {
  const { user } = useAuth();
  const unread = useUnread();
  return (
    <div className="hdr">
      <div className="wrap">
        <Link className="logo" to="/">Sharely</Link>
        <div className="nav">
          <Link to="/" className={active === 'catalog' ? 'on' : ''}>Каталог</Link>
          <Link to="/rentals" className={active === 'rentals' ? 'on' : ''}>Мои аренды</Link>
          <Link to="/help" className={active === 'help' ? 'on' : ''}>Помощь</Link>
        </div>
        <Link className="hsearch" to="/search">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#777777" strokeWidth="2" style={{ flex: 'none' }}>
            <circle cx="11" cy="11" r="7" />
            <line x1="16.5" y1="16.5" x2="21" y2="21" />
          </svg>
          <span>Поиск вещей или задачи, например «отмыть диван»</span>
        </Link>
        <Link className="bell hsearch-mob" to="/search" title="Поиск">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#111111" strokeWidth="2">
            <circle cx="11" cy="11" r="7" />
            <line x1="16.5" y1="16.5" x2="21" y2="21" />
          </svg>
        </Link>
        <Link className="bell" to="/notifications" title={unread ? `Непрочитанных: ${unread}` : 'Уведомления'}>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#111111" strokeWidth="2">
            <path d="M6 9a6 6 0 0 1 12 0c0 6 2.5 7.5 2.5 7.5h-17S6 15 6 9" />
            <path d="M10 20a2 2 0 0 0 4 0" />
          </svg>
          {unread > 0 && <i />}
        </Link>
        {user ? (
          <Link className={active === 'profile' ? 'prof on' : 'prof'} to="/profile">
            <div className="ava">{initials(user.fullName)}</div>
            <span className="prof-label">Профиль</span>
          </Link>
        ) : (
          <Link className="btn p sm" to="/login">Войти</Link>
        )}
      </div>
    </div>
  );
}
