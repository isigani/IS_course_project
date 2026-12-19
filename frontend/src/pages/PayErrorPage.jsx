import { Link, useSearchParams } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function PayErrorPage() {
  const [params] = useSearchParams();
  const rental = params.get('rental');
  return (
    <>
      <Header active="rentals" />
      <div className="wrap pt32" style={{ maxWidth: '720px' }}>
        <div className="col g24">
          <div className="ava" style={{ background: '#111111', color: '#FFFFFF', width: '56px', height: '56px', fontSize: '24px' }}>!</div>
          <h1>Платеж не прошел</h1>
          <p className="mute">
            Банк отклонил оплату. Деньги не списаны, бронь пока сохраняется — попробуйте другую карту.
          </p>
          <div className="row g16">
            {rental && <Link className="btn p" to={`/checkout-pay?rental=${rental}`}>Попробовать еще раз</Link>}
            <Link className="btn s2" to="/rentals">Мои аренды</Link>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
