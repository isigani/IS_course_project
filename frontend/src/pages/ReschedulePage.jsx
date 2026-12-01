import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function ReschedulePage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/rentals-bookings">Мои аренды</Link>
          /
          <Link to="/order-booking">Заказ № 1241</Link>
          /
          <b>Отмена или перенос</b>
        </div>
        <h1>Отменить или перенести бронь № 1241?</h1>
        <p className="mute mt8">Моющий пылесос Karcher SE 4 · сейчас 17–19 октября</p>
        <div className="row g48 mt32">
          <div className="f1 col g24">
            <div className="row g16">
              <Link className="opt f1" to="/cancel">
                <div className="radio" />
                <div>
                  <div className="b">Отменить бронь</div>
                  <div className="s mute mt4">Вернем деньги на карту</div>
                </div>
              </Link>
              <div className="opt on f1">
                <div className="radio on" />
                <div>
                  <div className="b">Перенести даты</div>
                  <div className="s mute mt4">Без доплаты, если цена не изменится</div>
                </div>
              </div>
            </div>
            <div className="row g24">
              <div className="box pad24" style={{ width: '380px' }}>
                <div className="row jb ac" style={{ marginBottom: '8px' }}>
                  <span className="b">Октябрь 2026</span>
                  <span className="mute">‹ &nbsp; ›</span>
                </div>
                <div className="cal">
                  <div className="dw">Пн</div>
                  <div className="dw">Вт</div>
                  <div className="dw">Ср</div>
                  <div className="dw">Чт</div>
                  <div className="dw">Пт</div>
                  <div className="dw">Сб</div>
                  <div className="dw">Вс</div>
                  <div />
                  <div />
                  <div />
                  <div className="d past">1</div>
                  <div className="d past">2</div>
                  <div className="d past">3</div>
                  <div className="d past">4</div>
                  <div className="d past">5</div>
                  <div className="d past">6</div>
                  <div className="d past">7</div>
                  <div className="d past">8</div>
                  <div className="d past">9</div>
                  <div className="d past">10</div>
                  <div className="d past">11</div>
                  <div className="d past">12</div>
                  <div className="d busy">13</div>
                  <div className="d busy">14</div>
                  <div className="d busy">15</div>
                  <div className="d">16</div>
                  <div className="d">17</div>
                  <div className="d">18</div>
                  <div className="d">19</div>
                  <div className="d">20</div>
                  <div className="d">21</div>
                  <div className="d busy">22</div>
                  <div className="d busy">23</div>
                  <div className="d busy">24</div>
                  <div className="d sel">25</div>
                  <div className="d mid">26</div>
                  <div className="d sel">27</div>
                  <div className="d">28</div>
                  <div className="d">29</div>
                  <div className="d">30</div>
                  <div className="d">31</div>
                </div>
              </div>
              <div className="f1 col g16">
                <div>
                  <div className="lbl">Новые даты</div>
                  <div className="inp">25–27 октября, 3 суток</div>
                </div>
                <div>
                  <div className="lbl">Доставка</div>
                  <div className="inp">25 октября, 18:00–21:00</div>
                </div>
                <div className="box pad16 col g8">
                  <div className="kv">
                    <span>Было</span>
                    <span className="num">17–19 октября</span>
                  </div>
                  <div className="kv">
                    <span>Стало</span>
                    <span className="num">25–27 октября</span>
                  </div>
                  <div className="kv">
                    <span>Доплата</span>
                    <span className="num">0 ₽</span>
                  </div>
                </div>
              </div>
            </div>
            <div className="row g16">
              <Link className="btn p" to="/order-booking">Перенести на 25–27 октября</Link>
              <Link className="btn s2" to="/order-booking">Оставить как было</Link>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
