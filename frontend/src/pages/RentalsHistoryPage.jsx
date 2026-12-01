import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function RentalsHistoryPage() {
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
          <Link to="/rentals">
            Активные
            <span className="cnt">2</span>
          </Link>
          <Link to="/rentals-history" className="on">
            История
            <span className="cnt">4</span>
          </Link>
        </div>
        <div className="col g16 mt24">
          <div className="box pad24 row g24 ac">
            <Photo width={120} height={120} label="фото" />
            <div className="f1 col g8">
              <div className="row ac g12">
                <span className="badge">Завершена</span>
                <span className="xs mute">Заказ № 1203</span>
              </div>
              <h3>Перфоратор Bosch GBH 2-26 DRE</h3>
              <div className="s mute">2–3 октября</div>
              <div className="s">Залог 2 100 ₽ возвращен 5 октября · вы оценили ★★★★★</div>
            </div>
            <div className="col g8" style={{ width: '220px' }}>
              <Link className="btn p sm" to="/model" style={{ width: '100%' }}>Взять снова</Link>
              <a className="btn s2 sm" href="#" style={{ width: '100%' }}>Документы</a>
            </div>
          </div>
          <div className="box pad24 row g24 ac">
            <Photo width={120} height={120} label="фото" />
            <div className="f1 col g8">
              <div className="row ac g12">
                <span className="badge">Выкуплена</span>
                <span className="xs mute">Заказ № 1187</span>
              </div>
              <h3>Проектор XGIMI MoGo 2</h3>
              <div className="s mute">8–12 сентября · выкуплен 12 сентября</div>
              <div className="s">Чек и гарантия до 12 марта 2027</div>
            </div>
            <div className="col g8" style={{ width: '220px' }}>
              <a className="btn p sm" href="#" style={{ width: '100%' }}>Документы</a>
            </div>
          </div>
          <div className="box pad24 row g24 ac">
            <Photo width={120} height={120} label="фото" />
            <div className="f1 col g8">
              <div className="row ac g12">
                <span className="badge">Завершена</span>
                <span className="xs mute">Заказ № 1152</span>
              </div>
              <h3>Палатка Tramp Lite Camp 4</h3>
              <div className="s mute">5–7 сентября</div>
              <div className="s">Залог 1 900 ₽ возвращен 9 сентября</div>
            </div>
            <div className="col g8" style={{ width: '220px' }}>
              <Link className="btn p sm" to="/model" style={{ width: '100%' }}>Взять снова</Link>
              <Link className="btn s2 sm" to="/result-ok" style={{ width: '100%' }}>Оценить вещь</Link>
            </div>
          </div>
          <div className="box pad24 row g24 ac">
            <Photo width={120} height={120} label="фото" />
            <div className="f1 col g8">
              <div className="row ac g12">
                <span className="badge">Отменена</span>
                <span className="xs mute">Заказ № 1149</span>
              </div>
              <h3>Газонокосилка Greenworks 40V</h3>
              <div className="s mute">30–31 августа</div>
              <div className="s">4 100 ₽ возвращены 28 августа</div>
            </div>
            <div className="col g8" style={{ width: '220px' }}>
              <Link className="btn p sm" to="/model" style={{ width: '100%' }}>Взять снова</Link>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
