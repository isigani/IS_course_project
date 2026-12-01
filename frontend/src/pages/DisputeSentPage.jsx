import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function DisputeSentPage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap pt32" style={{ width: '792px' }}>
        <div className="ava" style={{ width: '64px', height: '64px', borderRadius: '32px', background: '#111111', color: '#FFFFFF', fontSize: '28px', marginTop: '32px' }}>
          ✓
        </div>
        <h1 className="mt24">Заявка № С-0412 на рассмотрении</h1>
        <p className="mute mt8" style={{ fontSize: '18px', lineHeight: '28px' }}>
          Ответим до 16 октября. 2 000 ₽ из залога вернутся сразу, а решение по 800 ₽ придет в уведомлении.
        </p>
        <div className="row g16 mt32">
          <Link className="btn p" to="/rentals">Мои аренды</Link>
          <Link className="btn s2" to="/">В каталог</Link>
        </div>
      </div>
      <Footer />
    </>
  );
}
