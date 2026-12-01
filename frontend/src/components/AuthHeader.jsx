import { Link } from 'react-router-dom';

export default function AuthHeader() {
  return (
    <div className="authhdr">
      <div className="wrap">
        <Link className="logo" to="/">Sharely</Link>
        <div className="s mute">
          Уже есть аккаунт?{' '}
          <a href="#" style={{ color: '#111111', textDecoration: 'underline', fontWeight: '600' }}>Войти</a>
        </div>
      </div>
    </div>
  );
}
