import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function CancelPage() {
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
        <p className="mute mt8">Моющий пылесос Karcher SE 4 · 17–19 октября · до начала аренды 4 дня</p>
        <div className="row g48 mt32">
          <div className="f1 col g24">
            <div className="row g16">
              <div className="opt on f1">
                <div className="radio on" />
                <div>
                  <div className="b">Отменить бронь</div>
                  <div className="s mute mt4">Вернем деньги на карту</div>
                </div>
              </div>
              <Link className="opt f1" to="/reschedule">
                <div className="radio" />
                <div>
                  <div className="b">Перенести даты</div>
                  <div className="s mute mt4">Без доплаты, если цена не изменится</div>
                </div>
              </Link>
            </div>
            <div className="box pad24">
              <h3>Сколько вернется</h3>
              <div className="col g12 mt16">
                <div className="kv">
                  <span>Аренда</span>
                  <span className="num">1 500 ₽</span>
                </div>
                <div className="kv">
                  <span>Доставка</span>
                  <span className="num">300 ₽</span>
                </div>
                <div className="kv">
                  <span>Залог</span>
                  <span className="num">3 000 ₽</span>
                </div>
                <div className="hr" />
                <div className="kv tot">
                  <span>Вернем на карту •••• 4417</span>
                  <span className="num">4 800 ₽</span>
                </div>
              </div>
              <div className="s mute mt12">Деньги придут в течение 3 рабочих дней. Рейтинг не изменится.</div>
            </div>
            <div>
              <h4>
                Почему отменяете?{' '}
                <span className="mute" style={{ fontWeight: '400' }}>Необязательно</span>
              </h4>
              <div className="row g8 wrapf mt12">
                <span className="chip on">Планы изменились</span>
                <span className="chip">Нашел вещь в другом месте</span>
                <span className="chip">Выбрал не те даты</span>
                <span className="chip">Другое</span>
              </div>
            </div>
            <div className="row g16">
              <Link className="btn p" to="/cancel-done">Отменить бронь</Link>
              <Link className="btn s2" to="/order-booking">Оставить бронь</Link>
            </div>
          </div>
          <div className="fill pad24" style={{ width: '384px', alignSelf: 'flex-start' }}>
            <h4>Условия отмены</h4>
            <div className="col g16 mt16 s">
              <div>
                <div className="b">Больше суток до начала аренды</div>
                <div className="mute">Возвращаем всю сумму</div>
              </div>
              <div>
                <div className="b">Меньше суток</div>
                <div className="mute">Удерживаем 50% аренды и стоимость доставки, рейтинг −2</div>
              </div>
              <div>
                <div className="b">Вещь уже у курьера или выдана</div>
                <div className="mute">Отменить нельзя, можно вернуть раньше срока</div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
