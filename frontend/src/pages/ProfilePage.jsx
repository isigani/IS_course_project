import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function ProfilePage() {
  return (
    <>
      <Header active="profile" />
      <div className="wrap pt32">
        <h1>Профиль</h1>
        <div className="row g48 mt32">
          <div className="side col g4" style={{ width: '282px' }}>
            <Link to="/profile" className="on">Личные данные</Link>
            <Link to="/profile-verify">Подтверждение личности</Link>
            <Link to="/trust">Уровень доверия</Link>
            <Link to="/payments">Платежи и залоги</Link>
            <Link to="/notifications">Уведомления</Link>
            <div className="hr mt16" />
            <a href="#" style={{ marginTop: '8px' }}>Выйти</a>
          </div>
          <div className="f1">
            <h2>Личные данные</h2>
            <div className="row g24 mt24">
              <div className="f1">
                <div className="lbl">Имя</div>
                <div className="inp">Виктория</div>
              </div>
              <div className="f1">
                <div className="lbl">Фамилия</div>
                <div className="inp">Румянцева</div>
              </div>
            </div>
            <div className="row g24 mt16">
              <div className="f1">
                <div className="lbl">Телефон</div>
                <div className="inp">+7 900 123-45-67</div>
              </div>
              <div className="f1">
                <div className="lbl">E-mail</div>
                <div className="inp">vika@mail.ru</div>
              </div>
            </div>
            <h3 className="mt40">Адреса доставки</h3>
            <div className="col g12 mt16">
              <div className="box pad16 row jb ac">
                <div>
                  <div className="b">Дом</div>
                  <div className="s mute">Санкт-Петербург, ул. Кораблестроителей, 30, кв. 45</div>
                </div>
                <span className="badge g">основной</span>
              </div>
              <div className="box pad16 row jb ac">
                <div>
                  <div className="b">Дача</div>
                  <div className="s mute">Ленинградская обл., Всеволожский р-н, СНТ «Ручеек», уч. 112</div>
                </div>
                <a className="s" href="#" style={{ textDecoration: 'underline' }}>Изменить</a>
              </div>
              <a className="btn s2 sm" href="#" style={{ alignSelf: 'flex-start' }}>Добавить адрес</a>
            </div>
            <a className="btn p" href="#" style={{ marginTop: '40px' }}>Сохранить</a>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
