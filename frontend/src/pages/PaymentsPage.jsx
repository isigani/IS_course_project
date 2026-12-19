import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { ErrorBox, Loading } from '../components/ModelCard';
import { api, dateTime, rub } from '../api';

const TYPE = { RENT: 'Аренда', EXTENSION: 'Продление', BUYOUT: 'Выкуп', REFUND: 'Возврат' };
const STATUS = { PENDING: 'Ожидает оплаты', SUCCEEDED: 'Проведен', FAILED: 'Отклонен' };

export default function PaymentsPage() {
  const [items, setItems] = useState(null);
  const [error, setError] = useState(null);
  useEffect(() => { api.myPayments().then((p) => setItems(p.content)).catch(setError); }, []);

  return (
    <>
      <Header active="profile" />
      <div className="wrap pt32" style={{ maxWidth: '840px' }}>
        <Link className="s mute" to="/profile">‹ Профиль</Link>
        <h1 className="mt16">Платежи</h1>
        <ErrorBox error={error} />
        {!items && !error && <Loading />}
        {items?.length === 0 && <div className="fill pad24 mt24 s mute">Платежей пока нет</div>}
        <div className="col mt24">
          {items?.map((p) => (
            <div key={p.id} className="row ac jb pad16" style={{ borderBottom: '1px solid #EEEEEE' }}>
              <div>
                <div className="b">{TYPE[p.type] || p.type} · аренда №{p.rentalId}</div>
                <div className="xs light mt4">
                  {dateTime(p.createdAt)}{p.cardLast4 ? ` · карта •••• ${p.cardLast4}` : ''}
                </div>
              </div>
              <div className="row ac g16">
                <span className={p.status === 'SUCCEEDED' ? 'badge g' : 'badge f'}>{STATUS[p.status] || p.status}</span>
                <span className="b num">{p.type === 'REFUND' ? '+' : ''}{rub(p.amount)}</span>
                {p.status === 'PENDING' && p.type !== 'REFUND' && (
                  <Link className="btn p sm" to={`/checkout-pay?rental=${p.rentalId}&type=${p.type}`}>Оплатить</Link>
                )}
              </div>
            </div>
          ))}
        </div>
      </div>
      <Footer />
    </>
  );
}
