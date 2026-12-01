import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function ResultDamagePage() {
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
            <span className="badge f">Найдено повреждение</span>
            <h1 className="mt16">При осмотре нашли трещину</h1>
            <p className="mute mt8" style={{ fontSize: '18px' }}>
              Пароочиститель Karcher SC 4 EasyFix · осмотр 14 октября, 11:30
            </p>
            <div className="box pad24 mt32 row g24">
              <Photo width={200} height={150} label="фото повреждения" />
              <div className="f1 col g8">
                <h4>Трещина крышки бака</h4>
                <div className="s mute">
                  Трещина 2 см у крепления, крышка не держит давление. Комплект полный, прибор чистый.
                </div>
                <div className="kv mt8">
                  <span>По прайсу ремонта</span>
                  <span className="b">Замена крышки бака · 800 ₽</span>
                </div>
              </div>
            </div>
            <div className="box pad24 mt24 col g12">
              <div className="kv">
                <span>Залог</span>
                <span className="num">2 800 ₽</span>
              </div>
              <div className="kv">
                <span>Удержано за ремонт</span>
                <span className="num">−800 ₽</span>
              </div>
              <div className="hr" />
              <div className="kv tot">
                <span>Вернется на карту •••• 4417</span>
                <span className="num">2 000 ₽</span>
              </div>
              <div className="s mute">Рейтинг −10 · теперь 63</div>
            </div>
          </div>
          <div className="box pad32" style={{ width: '440px', alignSelf: 'flex-start' }}>
            <h3>Вы согласны с результатом?</h3>
            <div className="s mute mt8">
              Если трещина была при получении или вы считаете оценку неверной, оспорьте ее. Удержание приостановим до решения.
            </div>
            <div className="col g12 mt24">
              <Link className="btn p w" to="/rentals-history">Согласен</Link>
              <Link className="btn s2 w" to="/dispute">Не согласен, оспорить</Link>
            </div>
            <div className="xs mute mt16">
              <Link to="/help-article" style={{ textDecoration: 'underline' }}>Как считается удержание</Link>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
