import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function RentalsBookingsPage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap pt32">
        <h1>Мои аренды</h1>
        <div className="tabs mt24">
          <Link to="/rentals-bookings" className="on">
            Брони
            <span className="cnt">2</span>
          </Link>
          <Link to="/rentals">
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
                <span className="badge f">Бронь оформлена</span>
                <span className="xs mute">Заказ № 1241</span>
              </div>
              <h3>Моющий пылесос Karcher SE 4</h3>
              <div className="s mute">17–19 октября · доставка 17 октября, 18:00–21:00</div>
              <div className="s">Оплачено 4 800 ₽, из них залог 3 000 ₽</div>
            </div>
            <div className="col g8" style={{ width: '220px' }}>
              <Link className="btn p sm" to="/order-booking" style={{ width: '100%' }}>Открыть бронь</Link>
              <Link className="btn s2 sm" to="/cancel" style={{ width: '100%' }}>Отменить или перенести</Link>
            </div>
          </div>
          <div className="box pad24 row g24 ac">
            <Photo width={120} height={120} label="фото" />
            <div className="f1 col g8">
              <div className="row ac g12">
                <span className="badge">Бронь оформлена</span>
                <span className="xs mute">Заказ № 1235</span>
              </div>
              <h3>Sony PlayStation 5 Slim + 2 геймпада</h3>
              <div className="s mute">24–26 октября · пункт «Московская»</div>
              <div className="s">Оплачено 5 600 ₽, из них залог 3 500 ₽</div>
            </div>
            <div className="col g8" style={{ width: '220px' }}>
              <Link className="btn p sm" to="/order-booking" style={{ width: '100%' }}>Открыть бронь</Link>
              <Link className="btn s2 sm" to="/cancel" style={{ width: '100%' }}>Отменить или перенести</Link>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
