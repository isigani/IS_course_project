import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import DateSelect from '../components/DateSelect';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { api } from '../api';

export default function ProfileVerifyPage() {
  const [mine, setMine] = useState(null);
  const [form, setForm] = useState({ series: '', number: '', issueDate: '', birthDate: '' });
  const [error, setError] = useState('');
  const [ok, setOk] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => { api.passport().then(setMine).catch(() => {}); }, []);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value.trim() });

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError('');
    setOk('');
    try {
      const res = await api.savePassport(form);
      setMine(res);
      setOk('Паспорт сохранен и отправлен на проверку');
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <Header active="profile" />
      <div className="wrap pt32 row g48">
        <form style={{ width: '588px' }} onSubmit={submit}>
          <Link className="s mute" to="/profile">‹ Профиль</Link>
          <h1 className="mt16">Подтверждение личности</h1>
          <p className="mute mt8">С подтвержденным паспортом залог меньше, а срок аренды дольше.</p>
          {mine?.passport && (
            <div className="fill pad16 mt24 s">
              Сейчас: <b>{mine.passport}</b> · {mine.verification === 'VERIFIED' ? 'подтвержден' : mine.verification === 'PENDING' ? 'на проверке' : 'не подтвержден'}
              {mine.note && <div className="mute mt4">{mine.note}</div>}
            </div>
          )}
          <div className="col g16 mt32">
            <div className="row g16">
              <div className="f1">
                <div className="lbl">Серия</div>
                <input className="inp" required pattern="[0-9]{4}" maxLength={4} inputMode="numeric"
                  value={form.series} onChange={set('series')} placeholder="4012" />
              </div>
              <div className="f1">
                <div className="lbl">Номер</div>
                <input className="inp" required pattern="[0-9]{6}" maxLength={6} inputMode="numeric"
                  value={form.number} onChange={set('number')} placeholder="123456" />
              </div>
            </div>
            <div>
              <div className="lbl">Дата выдачи</div>
              <DateSelect
                required
                minYear={1991}
                maxYear={new Date().getFullYear()}
                value={form.issueDate}
                onChange={(v) => setForm({ ...form, issueDate: v })}
              />
            </div>
            <div>
              <div className="lbl">Дата рождения</div>
              <DateSelect
                required
                value={form.birthDate}
                onChange={(v) => setForm({ ...form, birthDate: v })}
              />
            </div>
            {error && <div className="err">{error}</div>}
            {ok && <div className="ok">{ok}</div>}
          </div>
          <button className="btn p w" type="submit" disabled={busy} style={{ marginTop: '24px' }}>Сохранить</button>
        </form>
        <div className="fill pad32 f1" style={{ alignSelf: 'flex-start' }}>
          <h3>Как мы храним паспорт</h3>
          <div className="s mute mt8">
            Данные шифруются. Сотрудник пункта видит их только при выдаче вещи, и каждый просмотр записывается в журнал.
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
