import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function OrderActiveVrPage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/rentals">Мои аренды</Link>
          /
          <b>Заказ № 1230</b>
        </div>
        <div className="row g24 ac">
          <Photo width={96} height={96} />
          <div className="f1">
            <div className="row ac g12">
              <span className="badge f">Активна</span>
              <span className="s mute">Заказ № 1230</span>
            </div>
            <h1 className="mt8" style={{ fontSize: '32px', lineHeight: '40px' }}>
              VR-шлем Meta Quest 3, 128 ГБ
            </h1>
            <div className="mute mt4">10–14 октября, 5 суток · инв. № SH-0412</div>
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
            <div className="tp cur">
              <div className="dt" />
              Аренда
            </div>
            <div className="tp">
              <div className="dt" />
              Возврат
            </div>
            <div className="tp">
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
            <div className="box pad24">
              <h3>Получение</h3>
              <div className="mt16">
                <div className="col g12">
                  <div className="kv">
                    <span>Получен</span>
                    <span className="num">10 октября, 19:20, курьер</span>
                  </div>
                  <div className="kv">
                    <span>Адрес</span>
                    <span className="num">ул. Кораблестроителей, 30, кв. 45</span>
                  </div>
                  <div className="kv">
                    <span>Вернуть до</span>
                    <span className="num">14 октября, 21:00</span>
                  </div>
                </div>
              </div>
            </div>
            <div className="box pad24">
              <h3>Инструкция и видеогайд</h3>
              <div className="mt16">
                <div className="row g16 ac">
                  <Photo width={160} height={90} label="видео" />
                  <div className="s f1">
                    <div className="b">Первый запуск Quest 3</div>
                    <div className="mute mt4">
                      Как настроить границы комнаты, подключить аккаунт и сбросить данные перед возвратом.
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div className="box pad24">
              <h3>Оплата и залог</h3>
              <div className="mt16">
                <div className="col g12">
                  <div className="kv">
                    <span>Аренда, 600 ₽ × 5 суток</span>
                    <span className="num">3 000 ₽</span>
                  </div>
                  <div className="kv">
                    <span>Доставка</span>
                    <span className="num">300 ₽</span>
                  </div>
                  <div className="kv">
                    <span>Залог (заблокирован на карте •••• 4417)</span>
                    <span className="num">6 000 ₽</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className="col g16" style={{ width: '384px' }}>
            <div className="box pad24">
              <h4>Понравился шлем?</h4>
              <div className="s mute mt8">
                Оставьте его себе. Половина оплаченной аренды и залог зачтутся в цену.
              </div>
              <div className="kv mt16">
                <span>Цена выкупа</span>
                <span className="b num">32 500 ₽</span>
              </div>
              <div className="kv mt4">
                <span>К доплате с залогом</span>
                <span className="b num">26 500 ₽</span>
              </div>
              <Link className="btn p w" to="/buyout" style={{ marginTop: '16px' }}>Выкупить</Link>
            </div>
            <div className="box pad24">
              <h4>Вернуть</h4>
              <div className="s mute mt8">До 14 октября, 21:00, курьеру или в пункт выдачи.</div>
              <Link className="btn s2 w" to="/return" style={{ marginTop: '16px' }}>Вернуть вещь</Link>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
