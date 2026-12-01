import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function OrderBookingPage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/rentals">Мои аренды</Link>
          /
          <b>Заказ № 1241</b>
        </div>
        <div className="row g24 ac">
          <Photo width={96} height={96} />
          <div className="f1">
            <div className="row ac g12">
              <span className="badge f">Бронь оформлена</span>
              <span className="s mute">Заказ № 1241</span>
            </div>
            <h1 className="mt8" style={{ fontSize: '32px', lineHeight: '40px' }}>
              Моющий пылесос Karcher SE 4
            </h1>
            <div className="mute mt4">17–19 октября, 3 суток · вернуть до 19 октября, 21:00</div>
          </div>
        </div>
        <div className="box pad24 mt32">
          <div className="track">
            <div className="tp done">
              <div className="dt" />
              Оформлена
            </div>
            <div className="tp cur">
              <div className="dt" />
              Получение
            </div>
            <div className="tp">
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
                    <span>Способ</span>
                    <span className="num">Доставка курьером</span>
                  </div>
                  <div className="kv">
                    <span>Когда</span>
                    <span className="num">17 октября, 18:00–21:00</span>
                  </div>
                  <div className="kv">
                    <span>Адрес</span>
                    <span className="num">ул. Кораблестроителей, 30, кв. 45</span>
                  </div>
                  <div className="kv">
                    <span>Код получения</span>
                    <span className="num">появится 16 октября</span>
                  </div>
                </div>
              </div>
            </div>
            <div className="box pad24">
              <h3>Оплата и залог</h3>
              <div className="mt16">
                <div className="col g12">
                  <div className="kv">
                    <span>Аренда, 500 ₽ × 3 суток</span>
                    <span className="num">1 500 ₽</span>
                  </div>
                  <div className="kv">
                    <span>Доставка</span>
                    <span className="num">300 ₽</span>
                  </div>
                  <div className="kv">
                    <span>Залог (заблокирован на карте •••• 4417)</span>
                    <span className="num">3 000 ₽</span>
                  </div>
                  <div className="hr" />
                  <div className="kv tot">
                    <span>Оплачено</span>
                    <span className="num">4 800 ₽</span>
                  </div>
                </div>
              </div>
            </div>
            <div className="box pad24">
              <h3>Инструкция к вещи</h3>
              <div className="mt16">
                <div className="row g16 ac">
                  <Photo width={160} height={90} label="видео" />
                  <div className="s mute f1">
                    Посмотрите заранее, как подготовить диван и развести средство. Инструкция в PDF и видео на 6 минут.
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className="col g16" style={{ width: '384px' }}>
            <div className="box pad24">
              <h4>Планы изменились?</h4>
              <div className="s mute mt8">
                До начала аренды больше суток: отмена бесплатна, деньги вернутся полностью.
              </div>
              <Link className="btn s2 w" to="/cancel" style={{ marginTop: '16px' }}>
                Отменить или перенести
              </Link>
            </div>
            <div className="box pad24">
              <h4>Документы</h4>
              <div className="s mt8">
                <a href="#" style={{ textDecoration: 'underline' }}>Чек об оплате № 1241</a>
              </div>
              <div className="s mt4">
                <Link to="/help-article" style={{ textDecoration: 'underline' }}>
                  Условия аренды и залога
                </Link>
              </div>
            </div>
            <div className="box pad24 s mute">
              <b style={{ color: '#111111' }}>Нужна помощь?</b>
              <br />
              Служба поддержки: 8 800 555-35-35, ежедневно 9:00–22:00
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
