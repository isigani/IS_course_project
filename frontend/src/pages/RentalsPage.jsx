import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function RentalsPage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap pt32">
        <h1>Мои аренды</h1>
        <div className="tabs mt24">
          <Link to="/rentals-bookings">
            Брони
            <span className="cnt">2</span>
          </Link>
          <Link to="/rentals" className="on">
            Активные
            <span className="cnt">2</span>
          </Link>
          <Link to="/rentals-history">
            История
            <span className="cnt">4</span>
          </Link>
        </div>
        <div className="col g16 mt24">
          <div className="box pad24 row g24 ac">
            <Photo width={120} height={120} label="фото" />
            <div className="f1 col g8">
              <div className="row ac g12">
                <span className="badge f">Вернуть сегодня до 21:00</span>
                <span className="xs mute">Заказ № 1228</span>
              </div>
              <h3>Пароочиститель Karcher SC 4 EasyFix</h3>
              <div className="s mute">11–13 октября · получен в пункте «Петроградская»</div>
              <div className="s">Залог 2 800 ₽ заблокирован</div>
            </div>
            <div className="col g8" style={{ width: '220px' }}>
              <Link className="btn p sm" to="/return" style={{ width: '100%' }}>Вернуть вещь</Link>
              <Link className="btn s2 sm" to="/order-active" style={{ width: '100%' }}>Открыть заказ</Link>
            </div>
          </div>
          <div className="box pad24 row g24 ac">
            <Photo width={120} height={120} label="фото" />
            <div className="f1 col g8">
              <div className="row ac g12">
                <span className="badge">Активна до 14 октября</span>
                <span className="xs mute">Заказ № 1230</span>
              </div>
              <h3>VR-шлем Meta Quest 3, 128 ГБ</h3>
              <div className="s mute">10–14 октября · доставка курьером</div>
              <div className="s">Залог 6 000 ₽ заблокирован · можно выкупить</div>
            </div>
            <div className="col g8" style={{ width: '220px' }}>
              <Link className="btn p sm" to="/order-active-vr" style={{ width: '100%' }}>Открыть заказ</Link>
              <Link className="btn s2 sm" to="/buyout" style={{ width: '100%' }}>Выкупить</Link>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
