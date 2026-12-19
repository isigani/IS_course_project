import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import AuthHeader from '../components/AuthHeader';
import Footer from '../components/Footer';
import { api } from '../api';
import { useAuth } from '../auth';

export default function SignupCodePage() {
  const { user, refresh } = useAuth();
  const navigate = useNavigate();
  const [code, setCode] = useState('');
  const [error, setError] = useState('');
  const [info, setInfo] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      await api.confirmEmail(code);
      await refresh();
      navigate('/signup-done');
    } catch (err) {
      setError(err.message + '. Проверьте код или отправьте новый.');
    } finally {
      setBusy(false);
    }
  }

  async function resend() {
    setError('');
    try {
      await api.resendEmail();
      setInfo('Отправили новый код');
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <>
      <AuthHeader />
      <div className="wrap row g48 mt48">
        <form style={{ width: '588px' }} onSubmit={submit}>
          <div className="steps">
            <div className="st done"><div className="n">✓</div>Аккаунт</div>
            <div className="ln" />
            <div className="st on"><div className="n">2</div>Код</div>
            <div className="ln" />
            <div className="st"><div className="n">3</div>Готово</div>
          </div>
          <h1 className="mt32">Введите код из письма</h1>
          <p className="mute mt8">Отправили код на {user?.email || 'ваш e-mail'}</p>
          <input className="inp mt32" inputMode="numeric" pattern="[0-9]{6}" maxLength={6} required
            value={code} onChange={(e) => setCode(e.target.value.replace(/\D/g, ''))}
            style={{ width: '240px', height: '72px', fontSize: '28px', fontWeight: '600', letterSpacing: '8px', textAlign: 'center' }} />
          <div className="s mute mt16">
            Не пришло?{' '}
            <a href="#" onClick={(e) => { e.preventDefault(); resend(); }} style={{ textDecoration: 'underline', color: '#111111' }}>
              Отправить код повторно
            </a>
          </div>
          {info && <div className="ok mt16">{info}</div>}
          {error && <div className="err mt16">{error}</div>}
          <button className="btn p w" type="submit" disabled={busy || code.length !== 6} style={{ marginTop: '24px' }}>
            Подтвердить
          </button>
          <button className="btn t mt16" type="button" onClick={() => navigate('/')}>Подтвердить позже</button>
        </form>
        <div className="fill pad32 f1" style={{ alignSelf: 'flex-start' }}>
          <h3>Зачем подтверждать e-mail</h3>
          <div className="s mute mt8">На него придут чеки, коды получения и напоминания о возврате.</div>
        </div>
      </div>
      <Footer />
    </>
  );
}
