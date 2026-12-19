import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { ErrorBox, Loading } from '../components/ModelCard';
import { api, date, dateTime, rub } from '../api';

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function waitForPayment(rentalId, type = 'RENT') {
  for (let i = 0; i < 20; i += 1) {
    const page = await api.myPayments();
    const same = page.content.filter((x) => x.rentalId === rentalId && x.type === type);
    const p = same.find((x) => x.status === 'PENDING')
      || (type === 'RENT' ? same.find((x) => x.status === 'SUCCEEDED') : null);
    if (p) return p;
    if (same.some((x) => x.status === 'FAILED')) {
      throw new Error('Оплата по этой брони была отклонена или отменена. Оформите новую бронь.');
    }
    await sleep(800);
  }
  throw new Error('Платеж еще не создан. Обновите страницу через минуту.');
}

export default function CheckoutPayPage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const rentalId = Number(params.get('rental'));
  const type = params.get('type') || 'RENT';
  const isDebt = type === 'DEBT';
  const doneUrl = (paymentId) => (isDebt ? `/profile?payment=${paymentId}` : `/booked?id=${rentalId}`);

  const [booking, setBooking] = useState(null);
  const [payment, setPayment] = useState(null);
  const [gateway, setGateway] = useState(null);
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (!rentalId) return;
    let alive = true;
    (async () => {
      try {
        const [b, g] = await Promise.all([api.booking(rentalId), api.gateway()]);
        if (!alive) return;
        setBooking(b);
        setGateway(g);
        const p = await waitForPayment(rentalId, type);
        if (!alive) return;
        if (p.status === 'SUCCEEDED') {
          navigate(doneUrl(p.id), { replace: true });
          return;
        }
        setPayment(p);
      } catch (err) {
        if (alive) setError(err);
      }
    })();
    return () => { alive = false; };
  }, [rentalId, type, navigate]);

  async function payWithStripe() {
    setBusy(true);
    setError(null);
    try {
      const origin = window.location.origin;
      const back = `${origin}/checkout-pay?rental=${rentalId}${type !== 'RENT' ? `&type=${type}` : ''}`;
      const success = isDebt ? `${origin}/profile?payment=${payment.id}` : `${origin}/booked?id=${rentalId}&payment=${payment.id}`;
      const session = await api.checkoutSession(payment.id, success, back);
      window.location.assign(session.url);
    } catch (err) {
      setError(err);
      setBusy(false);
    }
  }

  async function payWithTestCard(card) {
    setBusy(true);
    setError(null);
    try {
      const res = await api.testConfirm(payment.id, card);
      if (res.status === 'SUCCEEDED') navigate(doneUrl(payment.id));
      else navigate(`/pay-error?rental=${rentalId}`);
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  }

  if (!rentalId) {
    return (
      <>
        <Header active="rentals" />
        <div className="wrap pt32"><h2>Не выбрана аренда для оплаты</h2><Link className="btn p mt24" to="/rentals">Мои аренды</Link></div>
      </>
    );
  }

  const stripeMode = gateway?.mode === 'stripe-test';

  return (
    <>
      <Header active="catalog" />
      <div className="wrap pt32">
        <Link className="s mute" to="/rentals">‹ Мои аренды</Link>
        <div className="row jb ac mt16">
          <h1>{isDebt ? 'Погашение задолженности' : 'Оплата'}</h1>
          {!isDebt && <div className="steps">
            <div className="st done"><div className="n">✓</div>Даты</div>
            <div className="ln" />
            <div className="st done"><div className="n">✓</div>Получение</div>
            <div className="ln" />
            <div className="st on"><div className="n">3</div>Оплата</div>
          </div>}
        </div>
        <div className="row g48 mt32">
          <div className="f1 col g24">
            <ErrorBox error={error} />
            {!payment && !error && <Loading />}
            {booking?.expiresAt && !isDebt && (
              <div className="alert">
                <div className="ic">!</div>
                <div className="s">Бронь держим до <b>{dateTime(booking.expiresAt)}</b>. Не успеете оплатить — она отменится.</div>
              </div>
            )}
            {payment && (
              <>
                <h3>{stripeMode ? 'Банковская карта' : 'Тестовая оплата'}</h3>
                {stripeMode && (
                  <>
                    <button type="button" className="btn p w" disabled={busy} onClick={payWithStripe}>
                      {busy ? 'Переходим в Stripe…' : `Оплатить ${rub(payment.amount)} через Stripe`}
                    </button>
                    <div className="xs mute">
                      Откроется страница оплаты Stripe (тестовый режим). Тестовая карта: 4242 4242 4242 4242,
                      любой будущий срок и любой CVC. После оплаты вернем вас обратно.
                    </div>
                  </>
                )}
                {!stripeMode && (
                  <div className="s mute">
                    Сервис платежей запущен без ключа Stripe и работает в режиме эмулятора. Выберите результат оплаты:
                  </div>
                )}
                <div className="row g12">
                  <button type="button" className={stripeMode ? 'btn s2 sm' : 'btn p'} disabled={busy}
                    onClick={() => payWithTestCard('pm_card_visa')}>
                    Оплатить тестовой картой Visa
                  </button>
                  <button type="button" className="btn s2 sm" disabled={busy}
                    onClick={() => payWithTestCard('pm_card_chargeDeclined')}>
                    Проверить отказ банка
                  </button>
                </div>
              </>
            )}
          </div>
          <div className="box pad24" style={{ width: '384px', alignSelf: 'flex-start', flex: 'none' }}>
            {!booking && <Loading />}
            {booking && (
              <>
                <div className="b">{booking.modelName}</div>
                <div className="s mute mt4">{date(booking.startDate)} – {date(booking.endDate)} · {booking.pointName}</div>
                {isDebt && <div className="s mt12">Задолженность по аренде №{rentalId}</div>}
                <div className="hr mt24" />
                {!isDebt && <div className="col g12 mt24">
                  <div className="kv"><span>Аренда</span><span className="num">{rub(booking.rentAmount)}</span></div>
                  <div className="kv"><span>Залог</span><span className="num">{rub(booking.depositAmount)}</span></div>
                </div>}
                {payment && (
                  <>
                    <div className="hr mt16" />
                    <div className="kv tot mt16"><span>К оплате</span><span className="num">{rub(payment.amount)}</span></div>
                  </>
                )}
              </>
            )}
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
