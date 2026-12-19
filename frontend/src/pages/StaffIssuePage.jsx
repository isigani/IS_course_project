import { useState } from 'react';
import StaffHeader from '../components/StaffHeader';
import { api, date, rub, STATUS_LABEL } from '../api';

export default function StaffIssuePage({ mode = 'issue' }) {
  const [code, setCode] = useState('');
  const [cards, setCards] = useState(null);
  const [selected, setSelected] = useState(null);
  const [passport, setPassport] = useState(null);
  const [form, setForm] = useState({ completeness: 'Полный комплект', comment: '', passportChecked: false });
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  const issue = mode === 'issue';

  async function find(e) {
    e.preventDefault();
    setError(null);
    setResult(null);
    setSelected(null);
    setPassport(null);
    try {
      const list = await api.byCode(code.trim());
      setCards(list);
      if (list.length === 1) setSelected(list[0]);
    } catch (err) {
      setCards(null);
      setError(err);
    }
  }

  async function showPassport(full) {
    try {
      setPassport(full ? await api.revealPassport(selected.id) : await api.staffPassport(selected.id));
    } catch (err) {
      setError(err);
    }
  }

  async function submit() {
    setBusy(true);
    setError(null);
    try {
      const body = { completeness: form.completeness, comment: form.comment || null, photoUrls: [] };
      const res = issue
        ? await api.issue(selected.id, { ...body, clientCode: code.trim(), passportChecked: form.passportChecked })
        : await api.acceptReturn(selected.id, body);
      setResult(res);
      setSelected(null);
      setCards(null);
      setCode('');
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <StaffHeader active={issue ? 'issue' : 'accept'} />
      <div className="wrap pt32 row g48">
        <div style={{ width: '588px' }}>
          <h1>{issue ? 'Выдача по коду' : 'Прием по коду'}</h1>
          <p className="mute mt8">
            {issue ? 'Попросите клиента назвать шестизначный код из брони.' : 'Введите код аренды клиента, чтобы принять вещь.'}
          </p>
          <form className="row g12 mt24" onSubmit={find}>
            <input className="inp f1" value={code} onChange={(e) => setCode(e.target.value.replace(/\s/g, ''))}
              placeholder="Код" style={{ fontSize: '22px', letterSpacing: '4px' }} required />
            <button className="btn p" type="submit">Найти</button>
          </form>
          {error && <div className="err mt16">{error.message}</div>}
          {result && (
            <div className="ok mt16">
              {issue ? 'Вещь выдана' : 'Вещь принята'} · акт №{result.actId}
              {result.overdueDays > 0 && ` · просрочка ${result.overdueDays} дн., штраф ${rub(result.penalty)}`}
              {!issue && ' · аренда ушла на техосмотр'}
            </div>
          )}
          {cards && cards.length === 0 && <div className="fill pad16 mt16 s">По этому коду ничего не нашли</div>}
          {cards && cards.length > 1 && (
            <div className="col g8 mt16">
              {cards.map((c) => (
                <div key={c.id} className={selected?.id === c.id ? 'opt on' : 'opt'} onClick={() => setSelected(c)}>
                  <div className={selected?.id === c.id ? 'radio on' : 'radio'} />
                  <div>{c.modelName} · {c.clientName}</div>
                </div>
              ))}
            </div>
          )}
          {selected && (
            <div className="box pad24 mt24 col g12">
              <div className="row ac jb">
                <h3>{selected.modelName}</h3>
                <span className="badge g">{STATUS_LABEL[selected.status] || selected.status}</span>
              </div>
              <div className="kv"><span>Клиент</span><span>{selected.clientName}, {selected.clientPhone}</span></div>
              <div className="kv"><span>Инв. номер</span><span>{selected.unitNumber}</span></div>
              <div className="kv"><span>Даты</span><span>{date(selected.startDate)} – {date(selected.endDate)}</span></div>
              <div className="kv"><span>Залог</span><span>{rub(selected.depositAmount)}</span></div>
              {issue && (
                <>
                  <div className="kv"><span>Паспорт</span><span>{selected.verification === 'VERIFIED' ? 'подтвержден' : 'не подтвержден'}</span></div>
                  <div className="row g8">
                    <button type="button" className="btn s2 sm" onClick={() => showPassport(false)}>Показать паспорт</button>
                    <button type="button" className="btn t sm" onClick={() => showPassport(true)}>Полностью (пишется в журнал)</button>
                  </div>
                  {passport && (
                    <div className="fill pad16 s">
                      {passport.clientName} · {passport.passport || '—'} · д. р. {date(passport.birthDate, { day: 'numeric', month: 'numeric', year: 'numeric' })}
                    </div>
                  )}
                </>
              )}
              <div className="hr" />
              <div>
                <div className="lbl">Комплектность</div>
                <input className="inp" value={form.completeness} onChange={(e) => setForm({ ...form, completeness: e.target.value })} />
              </div>
              <div>
                <div className="lbl">Комментарий</div>
                <textarea className="ta" value={form.comment} onChange={(e) => setForm({ ...form, comment: e.target.value })} />
              </div>
              {issue && (
                <label className="row ac g12 s" style={{ cursor: 'pointer' }}>
                  <span className={form.passportChecked ? 'check on' : 'check'}>{form.passportChecked ? '✓' : ''}</span>
                  <input type="checkbox" hidden checked={form.passportChecked}
                    onChange={(e) => setForm({ ...form, passportChecked: e.target.checked })} />
                  Паспорт проверил
                </label>
              )}
              <button type="button" className="btn p w" disabled={busy || !form.completeness.trim()} onClick={submit}>
                {issue ? 'Выдать' : 'Принять'}
              </button>
            </div>
          )}
        </div>
      </div>
    </>
  );
}
