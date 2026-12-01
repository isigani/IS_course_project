import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function OrderActivePage() {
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
              <span className="badge f">Активна</span>
              <span className="s mute">Заказ № 1228</span>
            </div>
            <h1 className="mt8" style={{ fontSize: '32px', lineHeight: '40px' }}>
              Пароочиститель Karcher SC 4 EasyFix
            </h1>
            <div className="mute mt4">11–13 октября, 3 суток · инв. № SH-0187</div>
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
            <div className="alert">
              <div className="ic">!</div>
              <div>
                <div className="b">Вернуть сегодня, 13 октября, до 21:00</div>
                <div className="s mute mt4">
                  Осталось 7 часов. Если опоздаете, за каждые начатые сутки удержим 450 ₽ из залога.
                </div>
              </div>
            </div>
            <div className="box pad24">
              <h3>Получение</h3>
              <div className="mt16">
                <div className="col g12">
                  <div className="kv">
                    <span>Получен</span>
                    <span className="num">11 октября, 12:40</span>
                  </div>
                  <div className="kv">
                    <span>Где</span>
                    <span className="num">Пункт «Петроградская», Большой пр. П.С., 37</span>
                  </div>
                  <div className="kv">
                    <span>Код получения</span>
                    <span className="num">5521 · использован</span>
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
                    <div className="b">Как отпарить шторы и обработать плитку</div>
                    <div className="mute mt4">
                      Видео 5 минут и инструкция в PDF. Перед возвратом слейте воду и протрите насадки.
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
                    <span>Аренда, 450 ₽ × 3 суток</span>
                    <span className="num">1 350 ₽</span>
                  </div>
                  <div className="kv">
                    <span>Залог (заблокирован на карте •••• 4417)</span>
                    <span className="num">2 800 ₽</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className="col g16" style={{ width: '384px' }}>
            <div className="box pad24">
              <h4>Аренда заканчивается сегодня</h4>
              <div className="s mute mt8">
                Сдайте вещь в любой пункт выдачи. Залог вернется после проверки.
              </div>
              <Link className="btn p w" to="/return" style={{ marginTop: '16px' }}>Вернуть вещь</Link>
            </div>
            <div className="box pad24">
              <h4>Выкуп</h4>
              <div className="s mute mt8">
                Эту модель нельзя выкупить: она нужна другим клиентам. Можно купить новую у партнеров.
              </div>
              <span className="btn d w" style={{ marginTop: '16px' }}>Выкуп недоступен</span>
            </div>
            <div className="box pad24">
              <h4>Продлить аренду</h4>
              <div className="s mute mt8">Скоро появится</div>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
