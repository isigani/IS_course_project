import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { ErrorBox, Loading } from '../components/ModelCard';
import { api, date, rub, STATUS_LABEL } from '../api';

const TABS = {
  active: { title: 'Сейчас у меня', path: '/rentals', statuses: ['ACTIVE', 'OVERDUE', 'INSPECTION'] },
  bookings: { title: 'Брони', path: '/rentals-bookings', statuses: ['AWAITING_PAYMENT', 'CONFIRMED'] },
  history: { title: 'История', path: '/rentals-history', statuses: ['CLOSED', 'CANCELLED', 'NO_SHOW'] },
};

export default function RentalsPage({ tab = 'active' }) {
  const [items, setItems] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    api.bookings().then((p) => setItems(p.content)).catch(setError);
  }, []);

  const count = (t) => items?.filter((b) => TABS[t].statuses.includes(b.status)).length ?? 0;
  const list = items?.filter((b) => TABS[tab].statuses.includes(b.status)) || [];

  return (
    <>
      <Header active="rentals" />
      <div className="wrap pt32">
        <h1>Мои аренды</h1>
        <div className="tabs mt24">
          {Object.entries(TABS).map(([k, t]) => (
            <Link key={k} to={t.path} className={k === tab ? 'on' : ''}>
              {t.title}
              {items && <span className="cnt">{count(k)}</span>}
            </Link>
          ))}
        </div>
        <ErrorBox error={error} />
        {!items && !error && <Loading />}
        {items && list.length === 0 && (
          <div className="fill pad24 mt24">
            <h3>Здесь пока пусто</h3>
            <div className="s mute mt8">Выберите вещь в каталоге — бронь появится на этой странице.</div>
            <Link className="btn p mt16" to="/category">В каталог</Link>
          </div>
        )}
        <div className="col g16 mt24">
          {list.map((b) => (
            <Link key={b.id} to={`/order-booking?id=${b.id}`} className="box pad24 row ac jb">
              <div>
                <div className="row ac g12">
                  <span className="b" style={{ fontSize: '18px' }}>{b.modelName}</span>
                  <span className={b.status === 'OVERDUE' || b.status === 'AWAITING_PAYMENT' ? 'badge f' : 'badge g'}>
                    {STATUS_LABEL[b.status] || b.status}
                  </span>
                </div>
                <div className="s mute mt8">
                  №{b.id} · {date(b.startDate)} – {date(b.endDate)} ·{' '}
                  {b.deliveryType === 'COURIER' ? `доставка: ${b.deliveryAddress}` : b.pointName}
                </div>
              </div>
              <div style={{ textAlign: 'right' }}>
                <div className="b num">{rub(b.rentAmount)}</div>
                <div className="xs mute mt4">залог {rub(b.depositAmount)}</div>
              </div>
            </Link>
          ))}
        </div>
      </div>
      <Footer />
    </>
  );
}
