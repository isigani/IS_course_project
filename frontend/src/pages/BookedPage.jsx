import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function BookedPage() {
  return (
    <>
      <Header active="catalog" />
      <div className="wrap pt32" style={{ width: '792px' }}>
        <div className="ava" style={{ width: '64px', height: '64px', borderRadius: '32px', background: '#111111', color: '#FFFFFF', fontSize: '28px', marginTop: '32px' }}>
          ✓
        </div>
        <h1 className="mt24">Бронь № 1241 оформлена</h1>
        <p className="mute mt8" style={{ fontSize: '18px', lineHeight: '28px' }}>
          Моющий пылесос Karcher SE 4 на 17–19 октября. Оплачено 4 800 ₽, из них 3 000 ₽ залог: он вернется после возврата и проверки.
        </p>
        <div className="box pad32 mt32">
          <h3>Что дальше</h3>
          <div className="col g24 mt24">
            <div className="row g16">
              <div className="ava" style={{ width: '32px', height: '32px', fontSize: '13px', background: '#111111', color: '#FFFFFF' }}>
                1
              </div>
              <div>
                <div className="b">16 октября</div>
                <div className="s mute mt4">Напомним о доставке и пришлем код получения</div>
              </div>
            </div>
            <div className="row g16">
              <div className="ava" style={{ width: '32px', height: '32px', fontSize: '13px' }}>2</div>
              <div>
                <div className="b">17 октября, 18:00–21:00</div>
                <div className="s mute mt4">
                  Курьер привезет пылесос. Назовите ему код получения, и аренда начнется
                </div>
              </div>
            </div>
            <div className="row g16">
              <div className="ava" style={{ width: '32px', height: '32px', fontSize: '13px' }}>3</div>
              <div>
                <div className="b">19 октября до 21:00</div>
                <div className="s mute mt4">Верните вещь курьеру или в любой пункт выдачи</div>
              </div>
            </div>
            <div className="row g16">
              <div className="ava" style={{ width: '32px', height: '32px', fontSize: '13px' }}>4</div>
              <div>
                <div className="b">После возврата</div>
                <div className="s mute mt4">Техник проверит пылесос, залог вернется в течение 3 дней</div>
              </div>
            </div>
          </div>
        </div>
        <div className="row g16 mt32">
          <Link className="btn p" to="/order-booking">Перейти к заказу</Link>
          <Link className="btn s2" to="/">Продолжить выбор</Link>
        </div>
      </div>
      <Footer />
    </>
  );
}
