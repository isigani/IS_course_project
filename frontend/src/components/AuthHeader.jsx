import { Link } from 'react-router-dom';

export default function AuthHeader({ mode = 'register' }) {
  return (
    <div className="authhdr">
      <div className="wrap">
        <Link className="logo" to="/">Sharely</Link>
        <div className="s mute">
          {mode === 'login' ? 'Нет аккаунта?' : 'Уже есть аккаунт?'}{' '}
          <Link to={mode === 'login' ? '/register' : '/login'}
            style={{ color: '#111111', textDecoration: 'underline', fontWeight: '600' }}>
            {mode === 'login' ? 'Зарегистрироваться' : 'Войти'}
          </Link>
        </div>
      </div>
    </div>
  );
}
