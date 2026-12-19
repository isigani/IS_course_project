import { useEffect, useState } from 'react';
import StaffHeader from '../components/StaffHeader';
import { ErrorBox, Loading } from '../components/ModelCard';
import { api, date, rub } from '../api';

const SEVERITY = { DIRT: 'Загрязнение', MINOR: 'Мелкое повреждение', MAJOR: 'Серьезное повреждение' };
const RESULT = { OK: 'Без замечаний', DAMAGED: 'Есть повреждения', REPAIR: 'Нужен ремонт' };

export default function StaffInspectPage() {
  const [queue, setQueue] = useState(null);
  const [prices, setPrices] = useState([]);
  const [current, setCurrent] = useState(null);
  const [inspection, setInspection] = useState(null);
  const [damage, setDamage] = useState({ damagePriceId: '', quantity: 1, photoUrl: '', comment: '' });
  const [finish, setFinish] = useState({ sanitized: false, sendToRepair: false, comment: '' });
  const [settlement, setSettlement] = useState(null);
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  const loadQueue = () => api.inspectionQueue().then(setQueue).catch(setError);
  useEffect(() => {
    loadQueue();
    api.damagePrices().then((p) => setPrices((p.content || p).filter((x) => x.active !== false))).catch(() => {});
  }, []);

  async function run(fn) {
    setBusy(true);
    setError(null);
    try {
      await fn();
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  }

  const start = (card) => run(async () => {
    setSettlement(null);
    setCurrent(card);
    setInspection(await api.startInspection(card.id));
  });

  const addDamage = () => run(async () => {
    setInspection(await api.addDamage(inspection.id, {
      damagePriceId: Number(damage.damagePriceId),
      quantity: Number(damage.quantity),
      photoUrl: damage.photoUrl.trim(),
      comment: damage.comment || null,
    }));
    setDamage({ damagePriceId: '', quantity: 1, photoUrl: '', comment: '' });
  });

  const complete = () => run(async () => {
    setSettlement(await api.finishInspection(inspection.id, { ...finish, comment: finish.comment || null }));
    setInspection(null);
    setCurrent(null);
    setFinish({ sanitized: false, sendToRepair: false, comment: '' });
    loadQueue();
  });

  return (
    <>
      <StaffHeader active="inspect" />
      <div className="wrap pt32 row g48">
        <div style={{ width: '384px', flex: 'none' }}>
          <h2>Очередь на техосмотр</h2>
          {!queue && !error && <Loading />}
          {queue?.length === 0 && <div className="s mute mt16">Очередь пуста</div>}
          <div className="col g8 mt16">
            {queue?.map((c) => (
              <div key={c.id} className={current?.id === c.id ? 'opt on' : 'opt'} onClick={() => start(c)}>
                <div>
                  <div className="b">{c.modelName}</div>
                  <div className="xs mute mt4">{c.unitNumber} · {c.clientName} · вернули {date(c.actualReturnAt)}</div>
                </div>
              </div>
            ))}
          </div>
        </div>
        <div className="f1">
          <ErrorBox error={error} />
          {settlement && (
            <div className="box pad24 col g8 mt24">
              <h3>Осмотр завершен · {RESULT[settlement.result] || settlement.result}</h3>
              <div className="kv"><span>Залог</span><span>{rub(settlement.deposit)}</span></div>
              <div className="kv"><span>Штраф за просрочку</span><span>{rub(settlement.penalty)}</span></div>
              <div className="kv"><span>Повреждения</span><span>{rub(settlement.damages)}</span></div>
              <div className="kv tot"><span>Вернем клиенту</span><span>{rub(settlement.refund)}</span></div>
              {Number(settlement.debt) > 0 && <div className="kv"><span>Долг клиента</span><span>{rub(settlement.debt)}</span></div>}
            </div>
          )}
          {!inspection && !settlement && <div className="fill pad24 s mute">Выберите вещь из очереди слева</div>}
          {inspection && current && (
            <div className="col g24">
              <h2>{current.modelName} · {current.unitNumber}</h2>
              <div className="box pad24 col g12">
                <h3>Повреждения</h3>
                {inspection.damages.length === 0 && <div className="s mute">Пока не добавлены</div>}
                {inspection.damages.map((d, i) => (
                  <div key={i} className="kv">
                    <span>{d.name} ({SEVERITY[d.severity] || d.severity}) × {d.quantity}</span>
                    <span>{rub(d.amount)}</span>
                  </div>
                ))}
                <div className="hr" />
                <div className="row g12">
                  <select className="inp s f1" value={damage.damagePriceId}
                    onChange={(e) => setDamage({ ...damage, damagePriceId: e.target.value })}>
                    <option value="">Выберите из прейскуранта</option>
                    {prices.map((p) => <option key={p.id} value={p.id}>{p.name} — {rub(p.amount)}</option>)}
                  </select>
                  <input className="inp s" type="number" min="1" max="100" style={{ width: '90px' }} value={damage.quantity}
                    onChange={(e) => setDamage({ ...damage, quantity: e.target.value })} />
                </div>
                <input className="inp s" placeholder="Ссылка на фото повреждения" value={damage.photoUrl}
                  onChange={(e) => setDamage({ ...damage, photoUrl: e.target.value })} />
                <input className="inp s" placeholder="Комментарий" value={damage.comment}
                  onChange={(e) => setDamage({ ...damage, comment: e.target.value })} />
                <button type="button" className="btn s2 sm" disabled={busy || !damage.damagePriceId || !damage.photoUrl.trim()}
                  onClick={addDamage}>Добавить повреждение</button>
              </div>
              <div className="box pad24 col g12">
                <h3>Завершить осмотр</h3>
                <label className="row ac g12 s" style={{ cursor: 'pointer' }}>
                  <span className={finish.sanitized ? 'check on' : 'check'}>{finish.sanitized ? '✓' : ''}</span>
                  <input type="checkbox" hidden checked={finish.sanitized}
                    onChange={(e) => setFinish({ ...finish, sanitized: e.target.checked })} />
                  Вещь очищена и продезинфицирована
                </label>
                <label className="row ac g12 s" style={{ cursor: 'pointer' }}>
                  <span className={finish.sendToRepair ? 'check on' : 'check'}>{finish.sendToRepair ? '✓' : ''}</span>
                  <input type="checkbox" hidden checked={finish.sendToRepair}
                    onChange={(e) => setFinish({ ...finish, sendToRepair: e.target.checked })} />
                  Отправить в ремонт
                </label>
                <textarea className="ta" placeholder="Комментарий" value={finish.comment}
                  onChange={(e) => setFinish({ ...finish, comment: e.target.value })} />
                <button type="button" className="btn p" disabled={busy || !finish.sanitized} onClick={complete}>
                  Завершить и рассчитать залог
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </>
  );
}
