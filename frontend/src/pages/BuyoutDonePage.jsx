import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function BuyoutDonePage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap pt32" style={{ width: '792px' }}>
        <div className="ava" style={{ width: '64px', height: '64px', borderRadius: '32px', background: '#111111', color: '#FFFFFF', fontSize: '28px', marginTop: '32px' }}>
          ✓
        </div>
        <h1 className="mt24">Meta Quest 3 теперь ваш</h1>
        <p className="mute mt8" style={{ fontSize: '18px', lineHeight: '28px' }}>
          Аренда № 1230 закрыта. Оплачено 26 500 ₽, залог 6 000 ₽ зачтен. Рейтинг +5, теперь 78.
        </p>
        <div className="box pad24 mt32 col g12">
          <h4>Документы</h4>
          <a className="s" href="#" style={{ textDecoration: 'underline' }}>Чек о покупке № В-1230</a>
          <a className="s" href="#" style={{ textDecoration: 'underline' }}>
            Гарантийный талон до 14 апреля 2027
          </a>
        </div>
        <div className="box pad24 mt24">
          <h3>Оцените шлем</h3>
          <div className="mt16">
            <div className="row g8">
              <div style={{ width: '40px', height: '40px', borderRadius: '8px', border: '1px solid #111111', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '20px' }}>
                ★
              </div>
              <div style={{ width: '40px', height: '40px', borderRadius: '8px', border: '1px solid #111111', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '20px' }}>
                ★
              </div>
              <div style={{ width: '40px', height: '40px', borderRadius: '8px', border: '1px solid #111111', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '20px' }}>
                ★
              </div>
              <div style={{ width: '40px', height: '40px', borderRadius: '8px', border: '1px solid #111111', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '20px' }}>
                ★
              </div>
              <div style={{ width: '40px', height: '40px', borderRadius: '8px', border: '1px solid #111111', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '20px' }}>
                ★
              </div>
            </div>
          </div>
          <div className="ta mt16">
            Взяла попробовать на выходные и не захотела возвращать. Зачет аренды очень удобно.
          </div>
          <Link className="btn p" to="/rentals-history" style={{ marginTop: '16px' }}>Отправить отзыв</Link>
        </div>
      </div>
      <Footer />
    </>
  );
}
