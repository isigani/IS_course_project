import { Link } from 'react-router-dom';
import Photo from '../components/Photo';
import StaffHeader from '../components/StaffHeader';

export default function StaffAcceptPage() {
  return (
    <>
      <StaffHeader active="accept" />
      <div className="wrap pt32">
        <h1>Прием по коду</h1>
        <p className="mute mt8">Спросите у клиента код возврата</p>
        <div className="mt24">
          <div className="row g12 ac">
            <div className="inp num" style={{ width: '240px', fontSize: '24px', fontWeight: '600', letterSpacing: '8px' }}>
              7710
            </div>
            <a className="btn p" href="#">Найти заказ</a>
          </div>
        </div>
        <div className="row g24 mt32">
          <div className="box pad32 f1">
            <div className="row g24">
              <Photo width={160} height={160} label="фото" />
              <div className="f1 col g8">
                <span className="badge f" style={{ alignSelf: 'flex-start' }}>Возврат</span>
                <h2>Пароочиститель Karcher SC 4 EasyFix</h2>
                <div className="mute">Заказ № 1228 · инв. № SH-0187</div>
              </div>
            </div>
            <div className="hr mt24" />
            <div className="col g12 mt24">
              <div className="kv">
                <span>Клиент</span>
                <span className="num">Виктория Р.</span>
              </div>
              <div className="kv">
                <span>Срок возврата</span>
                <span className="num">13 октября, 21:00</span>
              </div>
              <div className="kv">
                <span>Сдано</span>
                <span className="num">13 октября, 19:05</span>
              </div>
              <div className="kv">
                <span>Просрочка</span>
                <span className="badge">нет, вовремя</span>
              </div>
            </div>
          </div>
          <div className="box pad32" style={{ width: '440px' }}>
            <h3>Что дальше</h3>
            <div className="s mute mt8">
              После приема вещь уйдет на техосмотр. Клиент получит уведомление, что вещь принята.
            </div>
            <Link className="btn p w" to="/staff-inspect" style={{ marginTop: '24px' }}>
              Принять и отправить на осмотр
            </Link>
          </div>
        </div>
      </div>
    </>
  );
}
