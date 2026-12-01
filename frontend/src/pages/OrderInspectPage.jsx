import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function OrderInspectPage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/rentals">Мои аренды</Link>
          /
          <b>Заказ № 1228</b>
        </div>
        <div className="row g24 ac">
          <Photo width={96} height={96} />
          <div className="f1">
            <div className="row ac g12">
              <span className="badge f">На осмотре</span>
              <span className="s mute">Заказ № 1228</span>
            </div>
            <h1 className="mt8" style={{ fontSize: '32px', lineHeight: '40px' }}>
              Пароочиститель Karcher SC 4 EasyFix
            </h1>
            <div className="mute mt4">11–13 октября · сдан 13 октября в 19:05, вовремя</div>
          </div>
        </div>
        <div className="box pad24 mt32">
          <div className="track">
            <div className="tp done">
              <div className="dt" />
              Оформлена
            </div>
            <div className="tp done">
              <div className="dt" />
              Получение
            </div>
            <div className="tp done">
              <div className="dt" />
              Аренда
            </div>
            <div className="tp done">
              <div className="dt" />
              Возврат
            </div>
            <div className="tp cur">
              <div className="dt" />
              Осмотр
            </div>
            <div className="tp">
              <div className="dt" />
              Завершена
            </div>
          </div>
        </div>
        <div className="row g24 mt24">
          <div className="f1 col g24">
            <div className="alert">
              <div className="ic">✓</div>
              <div className="f1">
                <div className="b">Результат осмотра готов</div>
                <div className="s mute mt4">14 октября, 11:30 · пункт «Петроградская»</div>
              </div>
              <Link className="btn p sm" to="/result-ok">Посмотреть</Link>
            </div>
            <div className="box pad24">
              <h3>Возврат</h3>
              <div className="mt16">
                <div className="col g12">
                  <div className="kv">
                    <span>Сдан</span>
                    <span className="num">13 октября, 19:05, вовремя</span>
                  </div>
                  <div className="kv">
                    <span>Пункт</span>
                    <span className="num">«Петроградская»</span>
                  </div>
                  <div className="kv">
                    <span>Принял</span>
                    <span className="num">Олег С.</span>
                  </div>
                </div>
              </div>
            </div>
            <div className="box pad24">
              <h3>Оплата и залог</h3>
              <div className="mt16">
                <div className="col g12">
                  <div className="kv">
                    <span>Аренда, 450 ₽ × 3 суток</span>
                    <span className="num">1 350 ₽</span>
                  </div>
                  <div className="kv">
                    <span>Залог</span>
                    <span className="num">2 800 ₽ · ждет результата осмотра</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className="col g16" style={{ width: '384px' }}>
            <div className="box pad24">
              <h4>Что происходит</h4>
              <div className="s mute mt8">
                Техник проверяет исправность, комплектность и чистоту. Обычно это занимает до суток.
              </div>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
