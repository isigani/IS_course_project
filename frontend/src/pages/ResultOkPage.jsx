import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function ResultOkPage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/rentals">Мои аренды</Link>
          /
          <Link to="/order-inspect">Заказ № 1228</Link>
          /
          <b>Результат осмотра</b>
        </div>
        <div className="row g48">
          <div className="f1">
            <span className="badge f">Без замечаний</span>
            <h1 className="mt16">Все в порядке, спасибо!</h1>
            <p className="mute mt8" style={{ fontSize: '18px' }}>
              Пароочиститель Karcher SC 4 EasyFix · осмотр 14 октября, 11:30
            </p>
            <div className="box pad24 mt32 col g12">
              <div className="row g12 ac">
                <div className="check on">✓</div>
                <span className="b" style={{ width: '160px' }}>Исправность</span>
                <span className="mute">работает, нагрев и подача пара в норме</span>
              </div>
              <div className="row g12 ac">
                <div className="check on">✓</div>
                <span className="b" style={{ width: '160px' }}>Комплектность</span>
                <span className="mute">полный комплект</span>
              </div>
              <div className="row g12 ac">
                <div className="check on">✓</div>
                <span className="b" style={{ width: '160px' }}>Чистота</span>
                <span className="mute">чистый, вода слита</span>
              </div>
            </div>
            <div className="row g24 mt24">
              <div className="box pad24 f1">
                <div className="s mute">Залог</div>
                <div className="b mt4" style={{ fontSize: '24px' }}>2 800 ₽ вернется</div>
                <div className="s mute mt4">на карту •••• 4417 до 17 октября</div>
              </div>
              <div className="box pad24 f1">
                <div className="s mute">Рейтинг</div>
                <div className="b mt4" style={{ fontSize: '24px' }}>+3 · теперь 76</div>
                <div className="s mute mt4">возврат вовремя и без замечаний</div>
              </div>
            </div>
          </div>
          <div className="box pad32" style={{ width: '440px', alignSelf: 'flex-start' }}>
            <h3>Оцените вещь</h3>
            <div className="s mute mt8">Отзыв поможет другим выбрать</div>
            <div className="mt24">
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
            <div className="lbl mt24">Что понравилось или нет</div>
            <div className="ta">
              Отпарила шторы и почистила швы плитки в ванной. Прибор легкий, насадок хватает.
            </div>
            <div className="row g8 mt16">
              <Photo width={64} height={64} label="+" />
              <Photo width={64} height={64} label="+" />
            </div>
            <Link className="btn p w" to="/rentals-history" style={{ marginTop: '24px' }}>
              Отправить отзыв
            </Link>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
