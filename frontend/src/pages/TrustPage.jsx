import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function TrustPage() {
  return (
    <>
      <Header active="profile" />
      <div className="wrap pt32">
        <h1>Профиль</h1>
        <div className="row g48 mt32">
          <div className="side col g4" style={{ width: '282px' }}>
            <Link to="/profile">Личные данные</Link>
            <Link to="/profile-verify">Подтверждение личности</Link>
            <Link to="/trust" className="on">Уровень доверия</Link>
            <Link to="/payments">Платежи и залоги</Link>
            <Link to="/notifications">Уведомления</Link>
            <div className="hr mt16" />
            <a href="#" style={{ marginTop: '8px' }}>Выйти</a>
          </div>
          <div className="f1">
            <h2>Уровень доверия</h2>
            <div className="box pad32 mt24">
              <div className="row jb ac">
                <div>
                  <div className="s mute">Ваш уровень</div>
                  <div className="b mt4" style={{ fontSize: '28px', lineHeight: '36px' }}>Подтвержденный</div>
                </div>
                <div style={{ textAlign: 'right' }}>
                  <div className="s mute">Рейтинг</div>
                  <div className="b mt4" style={{ fontSize: '28px', lineHeight: '36px' }}>
                    73{' '}
                    <span className="mute" style={{ fontSize: '16px', fontWeight: '400' }}>из 100</span>
                  </div>
                </div>
              </div>
              <div className="prog mt24">
                <i style={{ width: '73%' }} />
              </div>
              <div className="row jb xs mute mt8">
                <span>0</span>
                <span>Надежный с 85</span>
                <span>100</span>
              </div>
              <div className="s mt16">
                До уровня «Надежный» 12 баллов. Каждый возврат вовремя и без замечаний дает +3.
              </div>
            </div>
            <h3 className="mt40">Что дает каждый уровень</h3>
            <table className="tbl mt16">
              <tbody>
                <tr>
                  <th>Уровень</th>
                  <th>Когда</th>
                  <th>Залог</th>
                  <th>Срок аренды</th>
                  <th>Доступно</th>
                </tr>
                <tr>
                  <td>Базовый</td>
                  <td>личность не подтверждена</td>
                  <td>полный</td>
                  <td>до 3 дней</td>
                  <td>недорогие вещи, только пункт выдачи</td>
                </tr>
                <tr style={{ background: '#F4F4F4' }}>
                  <td>
                    <b>Подтвержденный</b>
                    {' '}· вы
                  </td>
                  <td>личность подтверждена</td>
                  <td>−30%</td>
                  <td>до 7 дней</td>
                  <td>все категории, доставка</td>
                </tr>
                <tr>
                  <td>Надежный</td>
                  <td>подтверждена и рейтинг от 85</td>
                  <td>−50%</td>
                  <td>до 14 дней</td>
                  <td>все категории, доставка, продление</td>
                </tr>
              </tbody>
            </table>
            <h3 className="mt40">История рейтинга</h3>
            <table className="tbl mt16">
              <tbody>
                <tr>
                  <th>Дата</th>
                  <th>Причина</th>
                  <th>Изменение</th>
                  <th>Рейтинг</th>
                </tr>
                <tr>
                  <td className="mute">5 октября</td>
                  <td>Возврат без замечаний · Перфоратор Bosch GBH 2-26</td>
                  <td className="b">+3</td>
                  <td className="num">73</td>
                </tr>
                <tr>
                  <td className="mute">12 сентября</td>
                  <td>Выкуп · Проектор XGIMI MoGo 2</td>
                  <td className="b">+5</td>
                  <td className="num">70</td>
                </tr>
                <tr>
                  <td className="mute">9 сентября</td>
                  <td>Подтверждение личности</td>
                  <td className="b">+20</td>
                  <td className="num">65</td>
                </tr>
                <tr>
                  <td className="mute">7 сентября</td>
                  <td>Возврат с опозданием 2 часа · Палатка Tramp Lite Camp 4</td>
                  <td className="b">−5</td>
                  <td className="num">45</td>
                </tr>
                <tr>
                  <td className="mute">1 сентября</td>
                  <td>Регистрация</td>
                  <td className="b" />
                  <td className="num">50</td>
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
