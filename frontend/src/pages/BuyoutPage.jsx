import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function BuyoutPage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/rentals">Мои аренды</Link>
          /
          <Link to="/order-active-vr">Заказ № 1230</Link>
          /
          <b>Выкуп</b>
        </div>
        <h1>Выкуп: VR-шлем Meta Quest 3, 128 ГБ</h1>
        <p className="mute mt8">
          Шлем остается у вас в текущем состоянии, возвращать и проверять его не нужно
        </p>
        <div className="row g48 mt32">
          <div className="f1 col g24">
            <div className="box pad24">
              <h3>Как считается цена</h3>
              <div className="col g12 mt16">
                <div className="kv">
                  <span>Цена нового в магазине</span>
                  <span className="num">49 990 ₽</span>
                </div>
                <div className="kv">
                  <span>Цена с учетом износа (5 аренд, отличное состояние)</span>
                  <span className="num">34 000 ₽</span>
                </div>
                <div className="kv">
                  <span>Зачет 50% оплаченной аренды (3 000 ₽)</span>
                  <span className="num">−1 500 ₽</span>
                </div>
                <div className="hr" />
                <div className="kv tot">
                  <span>Цена выкупа</span>
                  <span className="num">32 500 ₽</span>
                </div>
              </div>
            </div>
            <div className="opt on">
              <div className="check on">✓</div>
              <div className="f1">
                <div className="row jb">
                  <span className="b">Зачесть залог в оплату</span>
                  <span className="b num">−6 000 ₽</span>
                </div>
                <div className="s mute mt4">
                  Залог сейчас заблокирован на карте •••• 4417. Если не зачитывать, он вернется на карту, а заплатить нужно будет 32 500 ₽.
                </div>
              </div>
            </div>
            <div>
              <h3>Способ оплаты</h3>
              <div className="col g12 mt16">
                <div className="opt on">
                  <div className="radio on" />
                  <div>
                    <div className="b">Карта Мир •••• 4417</div>
                  </div>
                </div>
                <div className="opt">
                  <div className="radio" />
                  <div>
                    <div className="b">СБП</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className="box pad24" style={{ width: '384px', alignSelf: 'flex-start' }}>
            <div className="row g16 ac">
              <Photo width={72} height={72} />
              <div>
                <div className="b">Meta Quest 3, 128 ГБ</div>
                <div className="s mute mt4">инв. № SH-0412</div>
              </div>
            </div>
            <div className="hr mt24" />
            <div className="col g12 mt24">
              <div className="kv">
                <span>Цена выкупа</span>
                <span className="num">32 500 ₽</span>
              </div>
              <div className="kv">
                <span>Зачет залога</span>
                <span className="num">−6 000 ₽</span>
              </div>
            </div>
            <div className="hr mt16" />
            <div className="kv tot mt16">
              <span>К доплате</span>
              <span className="num">26 500 ₽</span>
            </div>
            <div className="xs mute mt8">
              Гарантия Sharely 6 месяцев, чек и гарантийный талон придут в заказ
            </div>
            <Link className="btn p w" to="/buyout-done" style={{ marginTop: '24px' }}>Оплатить 26 500 ₽</Link>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
