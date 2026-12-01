import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function CancelDonePage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap pt32" style={{ width: '792px' }}>
        <div className="ava" style={{ width: '64px', height: '64px', borderRadius: '32px', background: '#111111', color: '#FFFFFF', fontSize: '28px', marginTop: '32px' }}>
          ✓
        </div>
        <h1 className="mt24">Бронь № 1241 отменена</h1>
        <p className="mute mt8" style={{ fontSize: '18px', lineHeight: '28px' }}>
          4 800 ₽ вернутся на карту •••• 4417 до 16 октября. Мы пришлем уведомление, когда деньги придут.
        </p>
        <div className="row g16 mt32">
          <Link className="btn p" to="/">Вернуться в каталог</Link>
          <Link className="btn s2" to="/rentals-bookings">Мои аренды</Link>
        </div>
      </div>
      <Footer />
    </>
  );
}
