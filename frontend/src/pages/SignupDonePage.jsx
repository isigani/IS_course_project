import { Link } from 'react-router-dom';
import AuthHeader from '../components/AuthHeader';
import Footer from '../components/Footer';

export default function SignupDonePage() {
  return (
    <>
      <AuthHeader />
      <div className="wrap row g48 mt48">
        <div style={{ width: '588px' }}>
          <div className="ava" style={{ width: '64px', height: '64px', borderRadius: '32px', background: '#111111', color: '#FFFFFF', fontSize: '28px' }}>
            ✓
          </div>
          <h1 className="mt24">Аккаунт создан</h1>
          <p className="mute mt8" style={{ fontSize: '18px', lineHeight: '28px' }}>
            Виктория, вам доступны недорогие вещи с полным залогом. Подтвердите личность, чтобы залог был меньше.
          </p>
          <div className="box pad24 mt32 col g12">
            <div className="kv">
              <span>Уровень доверия</span>
              <span className="num">Базовый</span>
            </div>
            <div className="kv">
              <span>Рейтинг</span>
              <span className="num">50 из 100</span>
            </div>
            <div className="kv">
              <span>Залог</span>
              <span className="num">полный</span>
            </div>
            <div className="kv">
              <span>Получение</span>
              <span className="num">только в пункте выдачи</span>
            </div>
          </div>
          <div className="row g16 mt32">
            <Link className="btn p" to="/verify-consent">Подтвердить личность</Link>
            <Link className="btn s2" to="/">Позже</Link>
          </div>
        </div>
        <div className="fill pad32 f1" style={{ alignSelf: 'flex-start' }}>
          <h3>Что даст подтверждение</h3>
          <div className="col g16 mt24">
            <div>
              <div className="b">Залог на 30% меньше</div>
              <div className="s mute mt4">Например, за моющий пылесос 3 000 ₽ вместо 4 300 ₽</div>
            </div>
            <div>
              <div className="b">Все категории</div>
              <div className="s mute mt4">Приставки, VR-шлемы и садовая техника</div>
            </div>
            <div>
              <div className="b">Доставка курьером</div>
              <div className="s mute mt4">Привезем домой в удобный интервал</div>
            </div>
            <div>
              <div className="b">Рейтинг +20</div>
              <div className="s mute mt4">Сразу станет 70 из 100</div>
            </div>
          </div>
          <div className="s mute mt24">Паспорт проверят в пункте выдачи при первом получении вещи</div>
        </div>
      </div>
      <Footer />
    </>
  );
}
