import { Link } from 'react-router-dom';
import Photo from '../components/Photo';
import StaffHeader from '../components/StaffHeader';

export default function StaffIssuePage() {
  return (
    <>
      <StaffHeader active="issue" />
      <div className="wrap pt32">
        <h1>Выдача по коду</h1>
        <p className="mute mt8">Спросите у клиента код получения</p>
        <div className="mt24">
          <div className="row g12 ac">
            <div className="inp num" style={{ width: '240px', fontSize: '24px', fontWeight: '600', letterSpacing: '8px' }}>
              5521
            </div>
            <a className="btn p" href="#">Найти заказ</a>
          </div>
        </div>
        <div className="row g24 mt32">
          <div className="box pad32 f1">
            <div className="row g24">
              <Photo width={160} height={160} label="фото" />
              <div className="f1 col g8">
                <span className="badge f" style={{ alignSelf: 'flex-start' }}>Ожидает получения</span>
                <h2>Пароочиститель Karcher SC 4 EasyFix</h2>
                <div className="mute">Заказ № 1228 · инв. № SH-0187 · полка B-14</div>
              </div>
            </div>
            <div className="hr mt24" />
            <div className="col g12 mt24">
              <div className="kv">
                <span>Клиент</span>
                <span className="num">Виктория Р., +7 900 ***-45-67</span>
              </div>
              <div className="kv">
                <span>Аренда</span>
                <span className="num">11–13 октября, вернуть до 13 октября, 21:00</span>
              </div>
              <div className="kv">
                <span>Залог</span>
                <span className="num">2 800 ₽ заблокирован</span>
              </div>
            </div>
          </div>
          <div className="box pad32" style={{ width: '440px' }}>
            <h3>Перед выдачей</h3>
            <div className="col g12 mt16 s">
              <div className="row g12 ac">
                <div className="check on">✓</div>
                Насадки: ручная, для пола, 2 щетки, микрофибра
              </div>
              <div className="row g12 ac">
                <div className="check on">✓</div>
                Шланг, 2 трубки, мерный стакан
              </div>
              <div className="row g12 ac">
                <div className="check on">✓</div>
                Включить и показать подачу пара
              </div>
              <div className="row g12 ac">
                <div className="check on">✓</div>
                Напомнить клиенту срок возврата
              </div>
            </div>
            <Link className="btn p w" to="/staff-items" style={{ marginTop: '24px' }}>Выдать клиенту</Link>
          </div>
        </div>
      </div>
    </>
  );
}
