import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function PaymentsPage() {
  return (
    <>
      <Header active="profile" />
      <div className="wrap pt32">
        <h1>Профиль</h1>
        <div className="row g48 mt32">
          <div className="side col g4" style={{ width: '282px' }}>
            <Link to="/profile">Личные данные</Link>
            <Link to="/profile-verify">Подтверждение личности</Link>
            <Link to="/trust">Уровень доверия</Link>
            <Link to="/payments" className="on">Платежи и залоги</Link>
            <Link to="/notifications">Уведомления</Link>
            <div className="hr mt16" />
            <a href="#" style={{ marginTop: '8px' }}>Выйти</a>
          </div>
          <div className="f1">
            <h2>Платежи и залоги</h2>
            <h3 className="mt24">Заблокированные залоги</h3>
            <div className="row g16 mt16">
              <Link className="box pad24 f1" to="/order-inspect">
                <div className="b" style={{ fontSize: '24px' }}>2 800 ₽</div>
                <div className="s mt8">Karcher SC 4 · № 1228</div>
                <div className="xs mute mt4">на осмотре</div>
              </Link>
              <Link className="box pad24 f1" to="/order-active-vr">
                <div className="b" style={{ fontSize: '24px' }}>6 000 ₽</div>
                <div className="s mt8">Meta Quest 3 · № 1230</div>
                <div className="xs mute mt4">аренда до 14 окт</div>
              </Link>
              <Link className="box pad24 f1" to="/order-booking">
                <div className="b" style={{ fontSize: '24px' }}>3 000 ₽</div>
                <div className="s mt8">Karcher SE 4 · № 1241</div>
                <div className="xs mute mt4">бронь на 17 окт</div>
              </Link>
            </div>
            <h3 className="mt40">Карты</h3>
            <div className="box pad16 row jb ac mt16">
              <div className="row g12 ac">
                <Photo width={48} height={32} />
                <div>
                  <div className="b">Мир •••• 4417</div>
                  <div className="xs mute">основная</div>
                </div>
              </div>
              <a className="s" href="#" style={{ textDecoration: 'underline' }}>Добавить карту</a>
            </div>
            <h3 className="mt40">История операций</h3>
            <table className="tbl mt16">
              <tbody>
                <tr>
                  <th>Дата</th>
                  <th>Операция</th>
                  <th>Заказ</th>
                  <th style={{ textAlign: 'right' }}>Сумма</th>
                </tr>
                <tr>
                  <td className="mute">13 окт</td>
                  <td>Оплата брони: аренда, доставка, залог</td>
                  <td className="mute">№ 1241</td>
                  <td className="num b" style={{ textAlign: 'right' }}>−4 800 ₽</td>
                </tr>
                <tr>
                  <td className="mute">10 окт</td>
                  <td>Оплата аренды и доставки</td>
                  <td className="mute">№ 1230</td>
                  <td className="num b" style={{ textAlign: 'right' }}>−3 300 ₽</td>
                </tr>
                <tr>
                  <td className="mute">10 окт</td>
                  <td>Блокировка залога</td>
                  <td className="mute">№ 1230</td>
                  <td className="num b" style={{ textAlign: 'right' }}>6 000 ₽</td>
                </tr>
                <tr>
                  <td className="mute">11 окт</td>
                  <td>Оплата аренды</td>
                  <td className="mute">№ 1228</td>
                  <td className="num b" style={{ textAlign: 'right' }}>−1 350 ₽</td>
                </tr>
                <tr>
                  <td className="mute">5 окт</td>
                  <td>Возврат залога</td>
                  <td className="mute">№ 1203</td>
                  <td className="num b" style={{ textAlign: 'right' }}>+2 100 ₽</td>
                </tr>
                <tr>
                  <td className="mute">12 сен</td>
                  <td>Выкуп проектора</td>
                  <td className="mute">№ 1187</td>
                  <td className="num b" style={{ textAlign: 'right' }}>−21 400 ₽</td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
