import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import AuthHeader from '../components/AuthHeader';
import DateSelect from '../components/DateSelect';
import Footer from '../components/Footer';
import { useAuth } from '../auth';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: '', email: '', phone: '+7', password: '', birthDate: '', pdConsent: false,
  });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    if (!form.pdConsent) {
      setError('Нужно согласие на обработку персональных данных');
      return;
    }
    setBusy(true);
    setError('');
    try {
      await register({ ...form, phone: form.phone.replace(/[^\d+]/g, '') });
      navigate('/signup-code');
    } catch (err) {
      const fields = err.problem?.errors || err.problem?.fieldErrors;
      setError(fields ? Object.values(fields).join('. ') : err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <AuthHeader />
      <div className="wrap row g48 mt48">
        <form style={{ width: '588px' }} onSubmit={submit}>
          <h1>Регистрация</h1>
          <p className="mute mt8">После регистрации пришлем код подтверждения на e-mail</p>
          <div className="col g16 mt32">
            <div>
              <div className="lbl">Имя и фамилия</div>
              <input className="inp" required maxLength={150} value={form.fullName} onChange={set('fullName')}
                placeholder="Виктория Романова" />
            </div>
            <div>
              <div className="lbl">E-mail для чеков</div>
              <input className="inp" type="email" required value={form.email} onChange={set('email')}
                placeholder="vika@mail.ru" />
            </div>
            <div>
              <div className="lbl">Телефон</div>
              <input className="inp" required value={form.phone} onChange={set('phone')} placeholder="+79001234567" />
            </div>
            <div>
              <div className="lbl">Дата рождения</div>
              <DateSelect
                required
                value={form.birthDate}
                onChange={(v) => setForm({ ...form, birthDate: v })}
              />
            </div>
            <div>
              <div className="lbl">Пароль, не короче 8 символов</div>
              <input className="inp" type="password" required minLength={8} maxLength={72}
                autoComplete="new-password" value={form.password} onChange={set('password')} />
            </div>
            <label className="row ac g12 s" style={{ cursor: 'pointer' }}>
              <span className={form.pdConsent ? 'check on' : 'check'}>{form.pdConsent ? '✓' : ''}</span>
              <input type="checkbox" hidden checked={form.pdConsent}
                onChange={(e) => setForm({ ...form, pdConsent: e.target.checked })} />
              Согласен на обработку персональных данных
            </label>
            {error && <div className="err">{error}</div>}
          </div>
          <button className="btn p w" type="submit" disabled={busy} style={{ marginTop: '24px' }}>
            {busy ? 'Создаем…' : 'Создать аккаунт'}
          </button>
          <div className="s mute mt16">
            Уже есть аккаунт? <Link to="/login" className="b" style={{ textDecoration: 'underline' }}>Войти</Link>
          </div>
        </form>
        <div className="fill pad32 f1" style={{ alignSelf: 'flex-start' }}>
          <h3>Зачем регистрироваться</h3>
          <div className="col g16 mt24">
            <div>
              <div className="b">Бронировать вещи</div>
              <div className="s mute mt4">Выбирайте даты и оплачивайте онлайн</div>
            </div>
            <div>
              <div className="b">Видеть свой залог</div>
              <div className="s mute mt4">Сколько заблокировано и когда вернется</div>
            </div>
            <div>
              <div className="b">Растить рейтинг</div>
              <div className="s mute mt4">Чем он выше, тем меньше залог и дольше срок аренды</div>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
