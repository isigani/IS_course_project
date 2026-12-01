import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function CheckoutPickupPage() {
  return (
    <>
      <Header active="catalog" />
      <div className="wrap pt32">
        <Link className="s mute" to="/model">‹ Назад к модели</Link>
        <div className="row jb ac mt16">
          <h1>Оформление брони</h1>
          <div className="steps">
            <div className="st done">
              <div className="n">✓</div>
              Даты
            </div>
            <div className="ln" />
            <div className="st on">
              <div className="n">2</div>
              Получение
            </div>
            <div className="ln" />
            <div className="st">
              <div className="n">3</div>
              Оплата
            </div>
          </div>
        </div>
        <div className="row g48 mt32">
          <div className="f1 col g24">
            <div className="box pad24 row ac jb">
              <div>
                <div className="s mute">Даты аренды</div>
                <div className="b mt4" style={{ fontSize: '18px' }}>
                  17 октября (пт) – 19 октября (вс), 3 суток
                </div>
                <div className="s mute mt4">Вернуть до 19 октября, 21:00</div>
              </div>
              <Link className="btn t sm" to="/model">Изменить</Link>
            </div>
            <h3 className="mt8">Как получить вещь?</h3>
            <div className="row g16">
              <Link className="opt f1" to="/checkout-receive">
                <div className="radio" />
                <div>
                  <div className="b">Доставка курьером</div>
                  <div className="s mute mt4">300 ₽ · привезем в выбранный интервал</div>
                </div>
              </Link>
              <div className="opt on f1">
                <div className="radio on" />
                <div>
                  <div className="b">В пункте выдачи</div>
                  <div className="s mute mt4">Бесплатно · 3 пункта рядом с вами</div>
                </div>
              </div>
            </div>
            <div className="row g24">
              <div className="col g12 f1">
                <div className="opt on">
                  <div className="radio on" />
                  <div className="f1">
                    <div className="row jb">
                      <span className="b">Пункт «Петроградская»</span>
                      <span className="s mute">1,2 км</span>
                    </div>
                    <div className="s mt4">Большой пр. П.С., 37</div>
                    <div className="s mute">ежедневно 10:00–22:00</div>
                    <div className="badge mt8">Вещь будет готова 17 октября с 10:00</div>
                  </div>
                </div>
                <div className="opt">
                  <div className="radio" />
                  <div className="f1">
                    <div className="row jb">
                      <span className="b">Пункт «Ладожская»</span>
                      <span className="s mute">4,8 км</span>
                    </div>
                    <div className="s mt4">Заневский пр., 65</div>
                    <div className="s mute">ежедневно 10:00–22:00</div>
                  </div>
                </div>
                <div className="opt">
                  <div className="radio" />
                  <div className="f1">
                    <div className="row jb">
                      <span className="b">Пункт «Московская»</span>
                      <span className="s mute">9,1 км</span>
                    </div>
                    <div className="s mt4">Московский пр., 186</div>
                    <div className="s mute">ежедневно 09:00–21:00</div>
                  </div>
                </div>
              </div>
              <Photo width={300} height={388} label="карта пунктов" />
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
                <span>Получение в пункте</span>
                <span className="num">0 ₽</span>
              </div>
              <div className="kv">
                <span>Залог</span>
                <span className="num">3 000 ₽</span>
              </div>
            </div>
            <div className="hr mt16" />
            <div className="kv tot mt16">
              <span>Итого</span>
              <span className="num">4 500 ₽</span>
            </div>
            <div className="xs mute mt8">
              Залог 3 000 ₽ заблокируем на карте и вернем в течение 3 дней после проверки вещи.
            </div>
            <Link className="btn p w mt24" to="/checkout-pay">Далее: оплата</Link>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
