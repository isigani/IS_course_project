import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { ErrorBox, Loading } from '../components/ModelCard';
import { api, date } from '../api';

export default function BookedPage() {
  const [params] = useSearchParams();
  const id = Number(params.get('id'));
  const paymentId = params.get('payment');
  const [booking, setBooking] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    let alive = true;
    let tries = 0;
    const load = () => api.booking(id).then((b) => {
      if (!alive) return;
      setBooking(b);
      if (b.status === 'AWAITING_PAYMENT' && tries < 10) {
        tries += 1;
        setTimeout(load, 1500);
      }
    }).catch((e) => alive && setError(e));

    if (id && paymentId) api.syncPayment(paymentId).catch(() => {}).finally(load);
    else if (id) load();
    return () => { alive = false; };
  }, [id, paymentId]);

  return (
    <>
      <Header active="rentals" />
      <div className="wrap pt32" style={{ maxWidth: '720px' }}>
        <ErrorBox error={error} />
        {!booking && !error && <Loading />}
        {booking && (
          <div className="col g24">
            <div className="ava" style={{ background: '#111111', color: '#FFFFFF', width: '56px', height: '56px', fontSize: '24px' }}>✓</div>
            <h1>{booking.status === 'AWAITING_PAYMENT' ? 'Ждем подтверждения оплаты…' : 'Бронь оплачена'}</h1>
            <div className="box pad24 col g12">
              <div className="b" style={{ fontSize: '18px' }}>{booking.modelName}</div>
              <div className="kv"><span>Даты</span><span>{date(booking.startDate)} – {date(booking.endDate)}</span></div>
              <div className="kv">
                <span>{booking.deliveryType === 'COURIER' ? 'Доставка' : 'Пункт выдачи'}</span>
                <span>{booking.deliveryType === 'COURIER' ? booking.deliveryAddress : booking.pointName}</span>
              </div>
              {booking.pickupCode && (
                <div className="kv tot mt8"><span>Код получения</span><span className="num">{booking.pickupCode}</span></div>
              )}
            </div>
            <div className="row g16">
              <Link className="btn p" to={`/order-booking?id=${booking.id}`}>Открыть бронь</Link>
              <Link className="btn s2" to="/">В каталог</Link>
            </div>
          </div>
        )}
      </div>
      <Footer />
    </>
  );
}
