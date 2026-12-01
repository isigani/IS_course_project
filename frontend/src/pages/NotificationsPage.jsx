import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function NotificationsPage() {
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
            <Link to="/payments">Платежи и залоги</Link>
            <Link to="/notifications" className="on">Уведомления</Link>
            <div className="hr mt16" />
            <a href="#" style={{ marginTop: '8px' }}>Выйти</a>
          </div>
          <div className="f1">
            <div className="row jb ac">
              <h2>Уведомления</h2>
              <a className="s" href="#" style={{ textDecoration: 'underline' }}>Отметить все прочитанными</a>
            </div>
            <div className="col mt24">
              <Link to="/result-ok" className="row g16" style={{ padding: '20px 0', borderBottom: '1px solid #EEEEEE' }}>
                <div style={{ width: '10px', height: '10px', borderRadius: '5px', marginTop: '7px', background: '#111111' }} />
                <div className="f1">
                  <div className="row jb">
                    <span className="b">Результат осмотра готов</span>
                    <span className="xs mute">14 окт, 11:30</span>
                  </div>
                  <div className="s mute mt4">
                    Karcher SC 4 EasyFix: без замечаний. Залог 2 800 ₽ вернется до 17 октября.
                  </div>
                </div>
              </Link>
              <Link to="/order-active-vr" className="row g16" style={{ padding: '20px 0', borderBottom: '1px solid #EEEEEE' }}>
                <div style={{ width: '10px', height: '10px', borderRadius: '5px', marginTop: '7px', background: '#111111' }} />
                <div className="f1">
                  <div className="row jb">
                    <span className="b">Завтра заканчивается аренда</span>
                    <span className="xs mute">13 окт, 21:00</span>
                  </div>
                  <div className="s mute mt4">
                    Meta Quest 3: вернуть до 14 октября, 21:00, или выкупить с зачетом аренды.
                  </div>
                </div>
              </Link>
              <Link to="/order-inspect" className="row g16" style={{ padding: '20px 0', borderBottom: '1px solid #EEEEEE' }}>
                <div style={{ width: '10px', height: '10px', borderRadius: '5px', marginTop: '7px', background: '#FFFFFF' }} />
                <div className="f1">
                  <div className="row jb">
                    <span className="b">Вещь принята</span>
                    <span className="xs mute">13 окт, 19:05</span>
                  </div>
                  <div className="s mute mt4">
                    Karcher SC 4 EasyFix принят в пункте «Петроградская», идет техосмотр.
                  </div>
                </div>
              </Link>
              <Link to="/return" className="row g16" style={{ padding: '20px 0', borderBottom: '1px solid #EEEEEE' }}>
                <div style={{ width: '10px', height: '10px', borderRadius: '5px', marginTop: '7px', background: '#FFFFFF' }} />
                <div className="f1">
                  <div className="row jb">
                    <span className="b">Сегодня вернуть вещь</span>
                    <span className="xs mute">13 окт, 09:00</span>
                  </div>
                  <div className="s mute mt4">Karcher SC 4 EasyFix: до 21:00 в любой пункт выдачи.</div>
                </div>
              </Link>
              <Link to="/payments" className="row g16" style={{ padding: '20px 0', borderBottom: '1px solid #EEEEEE' }}>
                <div style={{ width: '10px', height: '10px', borderRadius: '5px', marginTop: '7px', background: '#FFFFFF' }} />
                <div className="f1">
                  <div className="row jb">
                    <span className="b">Залог вернулся</span>
                    <span className="xs mute">5 окт, 14:10</span>
                  </div>
                  <div className="s mute mt4">
                    2 100 ₽ за перфоратор Bosch GBH 2-26 вернулись на карту •••• 4417.
                  </div>
                </div>
              </Link>
            </div>
            <h3 className="mt40">Как присылать</h3>
            <div className="col g12 mt16 s">
              <div className="row g12 ac">
                <div className="check on">✓</div>
                Push и e-mail о доставке и возврате
              </div>
              <div className="row g12 ac">
                <div className="check on">✓</div>
                СМС с кодом получения
              </div>
              <div className="row g12 ac">
                <div className="check" />
                Новости и подборки вещей
              </div>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
