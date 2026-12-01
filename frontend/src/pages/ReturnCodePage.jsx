import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function ReturnCodePage() {
  return (
    <>
      <Header active="rentals" />
      <div className="wrap pt32" style={{ width: '792px' }}>
        <div className="crumbs" style={{ paddingTop: '0' }}>
          <Link to="/rentals">Мои аренды</Link>
          /
          <Link to="/order-active">Заказ № 1228</Link>
          /
          <b>Возврат</b>
        </div>
        <h1>Код возврата</h1>
        <p className="mute mt8" style={{ fontSize: '18px' }}>
          Назовите его сотруднику, когда будете сдавать пароочиститель
        </p>
        <div className="box mt32" style={{ padding: '40px', textAlign: 'center' }}>
          <div className="code num">7710</div>
          <div className="s mute mt12">Действует до 13 октября, 21:00</div>
        </div>
        <div className="box pad24 mt24 col g12">
          <div className="kv">
            <span>Пункт</span>
            <span className="num">«Петроградская», Большой пр. П.С., 37</span>
          </div>
          <div className="kv">
            <span>Часы работы</span>
            <span className="num">сегодня до 22:00</span>
          </div>
          <div className="kv">
            <span>Вы придете</span>
            <span className="num">19:00–21:00</span>
          </div>
        </div>
        <div className="fill pad24 mt24 s">
          Сотрудник примет вещь и отметит время. Техосмотр займет до суток: результат придет в уведомлении, а залог вернется в течение 3 дней после проверки.
        </div>
        <div className="row g16 mt32">
          <Link className="btn p" to="/order-inspect">Готово</Link>
          <Link className="btn s2" to="/return">Выбрать другой пункт</Link>
        </div>
      </div>
      <Footer />
    </>
  );
}
