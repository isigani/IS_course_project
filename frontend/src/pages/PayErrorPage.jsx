import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function PayErrorPage() {
  return (
    <>
      <Header active="catalog" />
      <div className="wrap pt32">
        <Link className="s mute" to="/checkout-receive">‹ Назад к получению</Link>
        <div className="row jb ac mt16">
          <h1>Оформление брони</h1>
          <div className="steps">
            <div className="st done">
              <div className="n">✓</div>
              Даты
            </div>
            <div className="ln" />
            <div className="st done">
              <div className="n">✓</div>
              Получение
            </div>
            <div className="ln" />
            <div className="st on">
              <div className="n">3</div>
              Оплата
            </div>
          </div>
        </div>
        <div className="row g48 mt32">
          <div className="f1 col g24">
            <div className="alert">
              <div className="ic">!</div>
              <div>
                <div className="b">Оплата не прошла</div>
                <div className="s mt4">
                  Банк отклонил операцию: недостаточно средств на карте •••• 4417. Деньги не списаны, бронь еще не оформлена. Попробуйте еще раз или выберите другой способ оплаты.
                </div>
              </div>
            </div>
            <div className="box pad24 col g16">
              <h3>Проверьте заказ</h3>
              <div className="kv">
                <span>Вещь</span>
                <span>Моющий пылесос Karcher SE 4</span>
              </div>
              <div className="kv">
                <span>Даты</span>
                <span>17–19 октября, 3 суток · вернуть до 19 октября, 21:00</span>
              </div>
              <div className="kv">
                <span>Получение</span>
                <span>Доставка 17 октября, 18:00–21:00</span>
              </div>
              <div className="kv">
                <span>Адрес</span>
                <span>ул. Кораблестроителей, 30, кв. 45</span>
              </div>
            </div>
            <h3 className="mt8">Способ оплаты</h3>
            <div className="col g12">
              <div className="opt">
                <div className="radio" />
                <div className="f1 row jb">
                  <div>
                    <div className="b">Карта Мир •••• 4417</div>
                    <div className="s mute">Сохраненная карта</div>
                  </div>
                  <span className="badge g">отклонена</span>
                </div>
              </div>
              <div className="opt on">
                <div className="radio on" />
                <div>
                  <div className="b">СБП</div>
                  <div className="s mute">Оплата через приложение банка</div>
                </div>
              </div>
              <div className="opt">
                <div className="radio" />
                <div>
                  <div className="b">Новая карта</div>
                </div>
              </div>
            </div>
            <div className="fill pad24 s">
              <b>Как работает залог.</b>
              {' '}3 000 ₽ не списываются, а блокируются на карте. После возврата вещь проверит техник, и если все в порядке, блокировка снимется в течение 3 дней. Если найдем повреждение, удержим стоимость ремонта по прайсу.
            </div>
            <div className="row ac g12 s">
              <div className="check on">✓</div>
              Принимаю{' '}
              <Link to="/help-article" style={{ textDecoration: 'underline' }}>условия аренды и залога</Link>
            </div>
          </div>
          <div className="box pad24" style={{ width: '384px', alignSelf: 'flex-start' }}>
            <div className="row g16 ac">
              <Photo width={72} height={72} />
              <div>
                <div className="b">Моющий пылесос Karcher SE 4</div>
                <div className="s mute mt4">17–19 октября · 3 суток</div>
              </div>
            </div>
            <div className="hr mt24" />
            <div className="col g12 mt24">
              <div className="kv">
                <span>Аренда, 500 ₽ × 3 суток</span>
                <span className="num">1 500 ₽</span>
              </div>
              <div className="kv">
                <span>Доставка 17 октября</span>
                <span className="num">300 ₽</span>
              </div>
              <div className="kv">
                <span>Залог</span>
                <span className="num">3 000 ₽</span>
              </div>
            </div>
            <div className="hr mt16" />
            <div className="kv tot mt16">
              <span>Итого</span>
              <span className="num">4 800 ₽</span>
            </div>
            <div className="xs mute mt8">
              Залог 3 000 ₽ заблокируем на карте и вернем в течение 3 дней после проверки вещи.
            </div>
            <Link className="btn p w mt24" to="/booked">Попробовать еще раз</Link>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
