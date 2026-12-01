import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function HelpArticlePage() {
  return (
    <>
      <Header active="help" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/help">Помощь</Link>
          /
          <b>Залог и уровень доверия</b>
        </div>
        <div className="row g48">
          <div style={{ width: '792px' }}>
            <h1>Залог и уровень доверия</h1>
            <div className="xs mute mt8">Обновлено 1 октября 2026</div>
            <h3 className="mt32">Что такое залог</h3>
            <p className="mt12">
              Это сумма, которую мы блокируем на карте на время аренды. Деньги не списываются. После возврата техник проверяет вещь, и если все в порядке, блокировка снимается в течение 3 дней.
            </p>
            <h3 className="mt32">Почему залог у всех разный</h3>
            <p className="mt12">
              Размер залога зависит от уровня доверия. Уровень растет, когда вы подтверждаете личность и возвращаете вещи вовремя и без повреждений.
            </p>
            <table className="tbl mt16">
              <tbody>
                <tr>
                  <th>Уровень</th>
                  <th>Залог</th>
                  <th>Срок аренды</th>
                </tr>
                <tr>
                  <td>Базовый</td>
                  <td>полный</td>
                  <td>до 3 дней</td>
                </tr>
                <tr>
                  <td>Подтвержденный</td>
                  <td>−30%</td>
                  <td>до 7 дней</td>
                </tr>
                <tr>
                  <td>Надежный</td>
                  <td>−50%</td>
                  <td>до 14 дней</td>
                </tr>
              </tbody>
            </table>
            <h3 className="mt32">Когда удерживаем часть залога</h3>
            <p className="mt12">
              Если при осмотре нашли повреждение или не хватает части комплекта, удерживаем стоимость по прайсу ремонта. Например, замена крышки бака пароочистителя стоит 800 ₽. С результатом можно не согласиться и оспорить его в карточке заказа.
            </p>
          </div>
          <div className="fill pad24" style={{ width: '360px', alignSelf: 'flex-start' }}>
            <h4>Другие статьи</h4>
            <div className="col g12 mt16 s">
              <Link to="/help-article">Как работает аренда</Link>
              <Link to="/help-article">Выкуп</Link>
              <Link to="/help-article">Отмена и возврат денег</Link>
              <Link to="/help-points">Пункты выдачи</Link>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
