import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function ReturnPage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/rentals">Мои аренды</Link>
          /
          <Link to="/order-active">Заказ № 1228</Link>
          /
          <b>Возврат</b>
        </div>
        <h1>Возврат: Пароочиститель Karcher SC 4 EasyFix</h1>
        <p className="mute mt8">Вернуть до 13 октября, 21:00 · залог 2 800 ₽</p>
        <div className="row g48 mt32">
          <div className="f1 col g24">
            <h3>Куда удобно сдать?</h3>
            <div className="col g12">
              <div className="opt on">
                <div className="radio on" />
                <div className="f1">
                  <div className="row jb">
                    <span className="b">Пункт «Петроградская»</span>
                    <span className="s mute">1,2 км</span>
                  </div>
                  <div className="s mt4">Большой пр. П.С., 37 · открыт сегодня до 22:00</div>
                </div>
              </div>
              <div className="opt">
                <div className="radio" />
                <div className="f1">
                  <div className="row jb">
                    <span className="b">Пункт «Ладожская»</span>
                    <span className="s mute">4,8 км</span>
                  </div>
                  <div className="s mt4">Заневский пр., 65 · открыт сегодня до 22:00</div>
                </div>
              </div>
              <div className="opt">
                <div className="radio" />
                <div className="f1">
                  <div className="row jb">
                    <span className="b">Пункт «Московская»</span>
                    <span className="s mute">9,1 км</span>
                  </div>
                  <div className="s mt4">Московский пр., 186 · открыт сегодня до 21:00</div>
                </div>
              </div>
            </div>
            <div>
              <div className="lbl">Когда придете</div>
              <div className="row g8">
                <span className="chip">до 17:00</span>
                <span className="chip">17:00–19:00</span>
                <span className="chip on">19:00–21:00</span>
              </div>
            </div>
            <Link className="btn p" to="/return-code" style={{ alignSelf: 'flex-start' }}>
              Получить код возврата
            </Link>
          </div>
          <div className="fill pad24" style={{ width: '384px', alignSelf: 'flex-start' }}>
            <h4>Перед возвратом проверьте</h4>
            <div className="col g12 mt16 s">
              <div className="row g12">
                <div className="check" />
                <span>Слита вода из бойлера, прибор остыл</span>
              </div>
              <div className="row g12">
                <div className="check" />
                <span>Насадки: ручная, для пола, 2 щетки, микрофибра</span>
              </div>
              <div className="row g12">
                <div className="check" />
                <span>Шланг, 2 удлинительные трубки, мерный стакан</span>
              </div>
              <div className="row g12">
                <div className="check" />
                <span>Прибор и насадки сухие и без грязи</span>
              </div>
            </div>
            <div className="xs mute mt16">Если чего-то не хватит, стоимость удержим из залога по прайсу.</div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
