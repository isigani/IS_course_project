import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import AuthHeader from '../components/AuthHeader';
import Footer from '../components/Footer';
import { STAFF_ROLES } from '../api';
import { useAuth } from '../auth';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      const user = await login(email.trim(), password);
      const from = location.state?.from;
      if (from) navigate(from, { replace: true });
      else navigate(STAFF_ROLES.includes(user.role) ? '/staff-issue' : '/', { replace: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <AuthHeader mode="login" />
      <div className="wrap row g48 mt48">
        <form style={{ width: '588px' }} onSubmit={submit}>
          <h1>Вход в Sharely</h1>
          <p className="mute mt8">Войдите, чтобы бронировать вещи и следить за арендами</p>
          <div className="col g16 mt32">
            <div>
              <div className="lbl">E-mail</div>
              <input className="inp" type="email" required autoComplete="email" value={email}
                onChange={(e) => setEmail(e.target.value)} placeholder="vika@mail.ru" />
            </div>
            <div>
              <div className="lbl">Пароль</div>
              <input className="inp" type="password" required autoComplete="current-password" value={password}
                onChange={(e) => setPassword(e.target.value)} />
            </div>
            {error && <div className="err">{error}</div>}
          </div>
          <button className="btn p w" type="submit" disabled={busy} style={{ marginTop: '24px' }}>
            {busy ? 'Входим…' : 'Войти'}
          </button>
          <div className="s mute mt16">
            Нет аккаунта? <Link to="/register" className="b" style={{ textDecoration: 'underline' }}>Зарегистрироваться</Link>
          </div>
        </form>
        <div className="fill pad32 f1" style={{ alignSelf: 'flex-start' }}>
          <h3>Для сотрудников</h3>
          <div className="s mute mt8">
            Сотрудники пункта выдачи входят под своей учетной записью — после входа откроется рабочее место выдачи.
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
