import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function ProfileVerifyPage() {
  return (
    <>
      <Header active="profile" />
      <div className="wrap pt32">
        <h1>Профиль</h1>
        <div className="row g48 mt32">
          <div className="side col g4" style={{ width: '282px' }}>
            <Link to="/profile">Личные данные</Link>
            <Link to="/profile-verify" className="on">Подтверждение личности</Link>
            <Link to="/trust">Уровень доверия</Link>
            <Link to="/payments">Платежи и залоги</Link>
            <Link to="/notifications">Уведомления</Link>
            <div className="hr mt16" />
            <a href="#" style={{ marginTop: '8px' }}>Выйти</a>
          </div>
          <div className="f1">
            <h2>Подтверждение личности</h2>
            <div className="box pad24 mt24 row g16 ac">
              <div className="ava" style={{ background: '#111111', color: '#FFFFFF' }}>✓</div>
              <div className="f1">
                <div className="b">Личность подтверждена</div>
                <div className="s mute">9 сентября 2026 в пункте «Петроградская»</div>
              </div>
              <span className="badge f">подтверждена</span>
            </div>
            <div className="box pad24 mt16 col g12">
              <div className="kv">
                <span>ФИО</span>
                <span className="num">Румянцева Виктория Г.</span>
              </div>
              <div className="kv">
                <span>Дата рождения</span>
                <span className="num">••.••.20••</span>
              </div>
              <div className="kv">
                <span>Паспорт</span>
                <span className="num">•••• ••••45</span>
              </div>
            </div>
            <div className="fill pad24 mt24 s">
              Подтверждение дает уровень доверия «Подтвержденный»: залог −30%, все категории и доставка. Данные хранятся в зашифрованном виде и не передаются третьим лицам.
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
