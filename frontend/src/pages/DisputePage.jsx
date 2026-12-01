import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function DisputePage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap" style={{ width: '792px' }}>
        <div className="crumbs">
          <Link to="/rentals">Мои аренды</Link>
          /
          <Link to="/result-damage">Результат осмотра</Link>
          /
          <b>Спор</b>
        </div>
        <h1>Оспорить результат осмотра</h1>
        <p className="mute mt8">Заказ № 1228 · Трещина крышки бака · удержание 800 ₽</p>
        <div className="col g24 mt32">
          <div>
            <div className="lbl">Что произошло</div>
            <div className="ta" style={{ minHeight: '140px' }}>
              Трещина была уже при получении 11 октября, я заметила ее дома, но не написала сразу. Крышку не роняла, прибор работал нормально.
            </div>
          </div>
          <div>
            <div className="lbl">Фото, если есть</div>
            <div className="row g12">
              <Photo width={120} height={90} label="фото 1" />
              <Photo width={120} height={90} label="+ добавить" />
            </div>
          </div>
          <div className="fill pad24 s">
            Сотрудник сравнит ваши фото с фото при выдаче и ответит в течение 2 дней. Пока идет рассмотрение, 800 ₽ не удерживаются, а рейтинг не меняется.
          </div>
          <div className="row g16">
            <Link className="btn p" to="/dispute-sent">Отправить</Link>
            <Link className="btn s2" to="/result-damage">Отмена</Link>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
