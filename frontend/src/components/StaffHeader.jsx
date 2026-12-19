import { Link } from 'react-router-dom';
import { initials } from '../api';
import { useAuth } from '../auth';

const ROLE = { EMPLOYEE: 'Сотрудник пункта', TECHNICIAN: 'Техник', MANAGER: 'Менеджер', ADMIN: 'Администратор' };

export default function StaffHeader({ active }) {
  const { user } = useAuth();
  return (
    <div className="staffhdr">
      <div className="wrap">
        <Link className="logo" to="/" style={{ width: 'auto' }}>
          Sharely
          <span className="staff-sub" style={{ fontWeight: '400', color: '#AAAAAA', fontSize: '16px' }}> · Выдача и прием</span>
        </Link>
        <div className="nav">
          <Link to="/staff-issue" className={active === 'issue' ? 'on' : ''}>Выдача</Link>
          <Link to="/staff-accept" className={active === 'accept' ? 'on' : ''}>Прием</Link>
          <Link to="/staff-inspect" className={active === 'inspect' ? 'on' : ''}>Техосмотр</Link>
          <Link to="/staff-items" className={active === 'items' ? 'on' : ''}>Вещи</Link>
        </div>
        <div className="f1 staff-spacer" />
        <Link to="/profile" className="row ac g12 staff-user" title="Профиль" style={{ color: '#CCCCCC', fontSize: '14px' }}>
          <div style={{ textAlign: 'right', lineHeight: '18px' }}>
            <div style={{ color: '#FFFFFF', fontWeight: '600' }}>{user?.fullName}</div>
            {ROLE[user?.role] || user?.role}
          </div>
          <div className="ava" style={{ flex: 'none' }}>{initials(user?.fullName)}</div>
        </Link>
      </div>
    </div>
  );
}
