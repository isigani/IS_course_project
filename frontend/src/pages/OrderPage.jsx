import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { ErrorBox, Loading } from '../components/ModelCard';
import { api, date, dateTime, rub, STATUS_LABEL } from '../api';

export default function OrderPage({ action: initialAction = null }) {
  const [params] = useSearchParams();
  const id = Number(params.get('id') || params.get('rental'));
  const [b, setB] = useState(null);
  const [error, setError] = useState(null);
  const [action, setAction] = useState(initialAction);
  const [msg, setMsg] = useState(null);

  const reload = () => api.booking(id).then(setB).catch(setError);
  useEffect(() => { if (id) reload(); }, [id]);

  if (!id) {
    return (
      <>
        <Header active="rentals" />
        <div className="wrap pt32"><h2>Аренда не выбрана</h2><Link className="btn p mt24" to="/rentals">Мои аренды</Link></div>
      </>
    );
  }

  const active = b && ['ACTIVE', 'OVERDUE'].includes(b.status);
  const cancellable = b && ['AWAITING_PAYMENT', 'CONFIRMED'].includes(b.status);
  const closed = b?.status === 'CLOSED';

  const done = (text) => { setMsg(text); setAction(null); reload(); };

  return (
    <>
      <Header active="rentals" />
      <div className="wrap pt32">
        <Link className="s mute" to="/rentals">‹ Мои аренды</Link>
        <ErrorBox error={error} />
        {!b && !error && <Loading />}
        {b && (
          <div className="row g48 mt16">
            <div className="f1 col g24">
              <div className="row ac g16">
                <h1>{b.modelName}</h1>
                <span className={['OVERDUE', 'AWAITING_PAYMENT'].includes(b.status) ? 'badge f' : 'badge g'}>
                  {STATUS_LABEL[b.status] || b.status}
                </span>
              </div>
              <div className="s mute">Аренда №{b.id} · оформлена {dateTime(b.createdAt)}</div>
              {msg && <div className="ok">{msg}</div>}
              {b.status === 'AWAITING_PAYMENT' && (
                <div className="alert">
                  <div className="ic">!</div>
                  <div className="s f1">
                    Бронь ждет оплаты{b.expiresAt ? ` до ${dateTime(b.expiresAt)}` : ''}.
                    <div className="mt12"><Link className="btn p sm" to={`/checkout-pay?rental=${b.id}`}>Оплатить</Link></div>
                  </div>
                </div>
              )}
              {b.pickupCode && ['CONFIRMED'].includes(b.status) && (
                <div className="fill pad24">
                  <div className="s mute">Код получения — покажите сотруднику</div>
                  <div className="num mt8" style={{ fontSize: '40px', fontWeight: '700', letterSpacing: '6px' }}>{b.pickupCode}</div>
                </div>
              )}
              {b.status === 'OVERDUE' && (
                <div className="alert">
                  <div className="ic">!</div>
                  <div className="s">Срок аренды истек {date(b.endDate)}. Верните вещь как можно скорее — за просрочку начисляется штраф.</div>
                </div>
              )}

              <div className="row g8" style={{ flexWrap: 'wrap' }}>
                {cancellable && <button type="button" className={action === 'cancel' ? 'chip on' : 'chip'} onClick={() => setAction('cancel')}>Отменить бронь</button>}
                {active && <button type="button" className={action === 'extend' ? 'chip on' : 'chip'} onClick={() => setAction('extend')}>Продлить</button>}
                {active && <button type="button" className={action === 'buyout' ? 'chip on' : 'chip'} onClick={() => setAction('buyout')}>Выкупить</button>}
                {active && <button type="button" className={action === 'courier' ? 'chip on' : 'chip'} onClick={() => setAction('courier')}>Вернуть курьером</button>}
                {closed && <button type="button" className={action === 'review' ? 'chip on' : 'chip'} onClick={() => setAction('review')}>Оценить</button>}
                {closed && <button type="button" className={action === 'dispute' ? 'chip on' : 'chip'} onClick={() => setAction('dispute')}>Оспорить удержание залога</button>}
              </div>

              {action === 'cancel' && cancellable && <CancelPanel b={b} onDone={done} />}
              {action === 'extend' && active && <ExtendPanel b={b} onDone={done} />}
              {action === 'buyout' && active && <BuyoutPanel b={b} onDone={done} />}
              {action === 'courier' && active && <CourierPanel b={b} onDone={done} />}
              {action === 'review' && closed && <ReviewPanel b={b} onDone={done} />}
              {action === 'dispute' && closed && <DisputePanel b={b} onDone={done} />}
            </div>
            <div className="box pad24 col g12" style={{ width: '384px', alignSelf: 'flex-start', flex: 'none' }}>
              <div className="kv"><span>Даты</span><span>{date(b.startDate)} – {date(b.endDate)}</span></div>
              <div className="kv">
                <span>{b.deliveryType === 'COURIER' ? 'Доставка' : 'Пункт'}</span>
                <span style={{ textAlign: 'right' }}>{b.deliveryType === 'COURIER' ? b.deliveryAddress : b.pointName}</span>
              </div>
              {b.unitNumber && <div className="kv"><span>Инв. номер</span><span>{b.unitNumber}</span></div>}
              <div className="hr" />
              <div className="kv"><span>Аренда</span><span className="num">{rub(b.rentAmount)}</span></div>
              {b.discountPercent > 0 && <div className="kv"><span>Скидка</span><span>−{b.discountPercent}%</span></div>}
              <div className="kv"><span>Залог</span><span className="num">{rub(b.depositAmount)}</span></div>
              {Number(b.penaltyAmount) > 0 && <div className="kv"><span>Штраф</span><span className="num">{rub(b.penaltyAmount)}</span></div>}
            </div>
          </div>
        )}
      </div>
      <Footer />
    </>
  );
}

function Panel({ title, children }) {
  return (
    <div className="box pad24 col g16">
      <h3>{title}</h3>
      {children}
    </div>
  );
}

function useRun() {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const run = async (fn) => {
    setBusy(true);
    setError(null);
    try {
      await fn();
    } catch (e) {
      setError(e);
    } finally {
      setBusy(false);
    }
  };
  return { busy, error, run };
}

function CancelPanel({ b, onDone }) {
  const { busy, error, run } = useRun();
  return (
    <Panel title="Отменить бронь?">
      <div className="s mute">Если до начала аренды больше суток, вернем деньги полностью. Иначе может удержаться часть суммы.</div>
      {error && <div className="err">{error.message}</div>}
      <button type="button" className="btn p" disabled={busy}
        onClick={() => run(async () => {
          const r = await api.cancelBooking(b.id);
          onDone(`Бронь отменена. Вернем ${rub(r.refund)}${r.lateCancel ? ' (поздняя отмена)' : ''}.`);
        })}>
        Да, отменить
      </button>
    </Panel>
  );
}

function ExtendPanel({ b, onDone }) {
  const [newEnd, setNewEnd] = useState('');
  const [quote, setQuote] = useState(null);
  const { busy, error, run } = useRun();
  return (
    <Panel title="Продлить аренду">
      <div className="row g16 ac">
        <div className="f1">
          <div className="lbl">Новая дата возврата</div>
          <input className="inp" type="date" min={b.endDate} value={newEnd}
            onChange={(e) => { setNewEnd(e.target.value); setQuote(null); }} />
        </div>
        <button type="button" className="btn s2" style={{ marginTop: '26px' }} disabled={!newEnd || busy}
          onClick={() => run(async () => setQuote(await api.extensionQuote(b.id, newEnd)))}>Рассчитать</button>
      </div>
      {quote && (
        <div className="col g8">
          <div className="kv"><span>Дополнительно дней</span><span>{quote.extraDays}</span></div>
          <div className="kv tot"><span>Доплата</span><span className="num">{rub(quote.amount)}</span></div>
          <button type="button" className="btn p" disabled={busy}
            onClick={() => run(async () => {
              await api.extend(b.id, newEnd);
              onDone(`Продлили до ${date(newEnd)}. Доплату ${rub(quote.amount)} можно внести на странице оплаты.`);
            })}>
            Продлить
          </button>
          <Link className="s" style={{ textDecoration: 'underline' }} to={`/checkout-pay?rental=${b.id}&type=EXTENSION`}>
            Перейти к оплате продления
          </Link>
        </div>
      )}
      {error && <div className="err">{error.message}</div>}
    </Panel>
  );
}

function BuyoutPanel({ b, onDone }) {
  const [quote, setQuote] = useState(null);
  const { busy, error, run } = useRun();
  useEffect(() => { run(async () => setQuote(await api.buyoutQuote(b.id))); }, [b.id]);
  return (
    <Panel title="Выкупить вещь">
      {!quote && !error && <Loading />}
      {quote && (
        <div className="col g8">
          <div className="kv"><span>Цена с учетом износа</span><span className="num">{rub(quote.price)}</span></div>
          <div className="kv"><span>Зачтем из аренды</span><span className="num">−{rub(quote.rentCredit)}</span></div>
          <div className="kv"><span>Зачтем из залога</span><span className="num">−{rub(quote.depositCredit)}</span></div>
          <div className="kv tot mt8"><span>Доплатить</span><span className="num">{rub(quote.toPay)}</span></div>
          {Number(quote.toRefund) > 0 && <div className="kv"><span>Вернем</span><span className="num">{rub(quote.toRefund)}</span></div>}
          <div className="row g12 mt8">
            <button type="button" className="btn p" disabled={busy}
              onClick={() => run(async () => {
                await api.buyout(b.id);
                onDone('Заявка на выкуп создана. Оплатите доплату — и вещь ваша.');
              })}>
              Выкупить
            </button>
            <Link className="btn s2" to={`/checkout-pay?rental=${b.id}&type=BUYOUT`}>К оплате выкупа</Link>
            <button type="button" className="btn t" disabled={busy}
              onClick={() => run(async () => { await api.cancelBuyout(b.id); onDone('Выкуп отменен.'); })}>
              Отменить выкуп
            </button>
          </div>
        </div>
      )}
      {error && <div className="err">{error.message}</div>}
    </Panel>
  );
}

function CourierPanel({ b, onDone }) {
  const [address, setAddress] = useState(b.deliveryAddress || '');
  const { busy, error, run } = useRun();
  return (
    <Panel title="Вернуть курьером">
      <div>
        <div className="lbl">Откуда забрать</div>
        <input className="inp" maxLength={300} value={address} onChange={(e) => setAddress(e.target.value)} />
      </div>
      {error && <div className="err">{error.message}</div>}
      <button type="button" className="btn p" disabled={busy || !address.trim()}
        onClick={() => run(async () => {
          await api.courierReturn(b.id, address.trim());
          onDone('Курьер заберет вещь — сотрудники пункта уже получили заявку.');
        })}>
        Вызвать курьера
      </button>
    </Panel>
  );
}

function ReviewPanel({ b, onDone }) {
  const [score, setScore] = useState(5);
  const [text, setText] = useState('');
  const { busy, error, run } = useRun();
  return (
    <Panel title="Оцените вещь">
      <div className="row g8" style={{ fontSize: '28px', cursor: 'pointer' }}>
        {[1, 2, 3, 4, 5].map((n) => <span key={n} onClick={() => setScore(n)}>{n <= score ? '★' : '☆'}</span>)}
      </div>
      <textarea className="ta" maxLength={2000} value={text} onChange={(e) => setText(e.target.value)}
        placeholder="Что понравилось, что нет" />
      {error && <div className="err">{error.message}</div>}
      <button type="button" className="btn p" disabled={busy}
        onClick={() => run(async () => { await api.leaveReview(b.id, score, text || null); onDone('Спасибо за отзыв!'); })}>
        Отправить
      </button>
    </Panel>
  );
}

function DisputePanel({ b, onDone }) {
  const [existing, setExisting] = useState(undefined);
  const [amount, setAmount] = useState('');
  const [reason, setReason] = useState('');
  const { busy, error, run } = useRun();
  useEffect(() => { api.dispute(b.id).then(setExisting).catch(() => setExisting(null)); }, [b.id]);

  if (existing === undefined) return <Panel title="Спор по залогу"><Loading /></Panel>;
  if (existing) {
    return (
      <Panel title={`Спор №${existing.id}`}>
        <div className="kv"><span>Статус</span><span>{{ OPEN: 'На рассмотрении', ACCEPTED: 'Удовлетворен', REJECTED: 'Отклонен' }[existing.status]}</span></div>
        <div className="kv"><span>Удержано из залога</span><span>{rub(existing.deduction)}</span></div>
        <div className="kv"><span>Вы просите вернуть</span><span>{rub(existing.claimedAmount)}</span></div>
        {existing.resolution && <div className="s mt8">{existing.resolution}</div>}
      </Panel>
    );
  }
  return (
    <Panel title="Оспорить удержание залога">
      <div>
        <div className="lbl">Какую сумму вернуть, ₽</div>
        <input className="inp" type="number" min="0.01" step="0.01" value={amount} onChange={(e) => setAmount(e.target.value)} />
      </div>
      <div>
        <div className="lbl">Почему вы не согласны</div>
        <textarea className="ta" maxLength={2000} value={reason} onChange={(e) => setReason(e.target.value)} />
      </div>
      {error && <div className="err">{error.message}</div>}
      <button type="button" className="btn p" disabled={busy || !amount || !reason.trim()}
        onClick={() => run(async () => {
          await api.openDispute(b.id, { claimedAmount: Number(amount), reason: reason.trim() });
          onDone('Спор отправлен менеджеру. Ответ придет в уведомления.');
        })}>
        Отправить спор
      </button>
    </Panel>
  );
}
