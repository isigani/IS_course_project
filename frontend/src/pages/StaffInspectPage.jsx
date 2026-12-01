import { Link } from 'react-router-dom';
import Photo from '../components/Photo';
import StaffHeader from '../components/StaffHeader';

export default function StaffInspectPage() {
  return (
    <>
      <StaffHeader active="inspect" />
      <div className="wrap pt32">
        <div className="row jb ac">
          <div>
            <h1>Техосмотр</h1>
            <p className="mute mt8">
              Karcher SC 4 EasyFix · инв. № SH-0187 · заказ № 1228 · принят 13 октября, 19:05
            </p>
          </div>
          <span className="badge f">На осмотре</span>
        </div>
        <div className="row g24 mt32">
          <div className="f1 col g24">
            <div className="box pad24">
              <h3>Проверка</h3>
              <div className="col g16 mt16">
                <div className="row ac g16">
                  <div className="f1">
                    <div className="b">Исправность</div>
                    <div className="s mute">Нагрев, подача пара, кнопки</div>
                  </div>
                  <span className="chip">в норме</span>
                  <span className="chip on">есть замечание</span>
                </div>
                <div className="hr" />
                <div className="row ac g16">
                  <div className="f1">
                    <div className="b">Комплектность</div>
                    <div className="s mute">Насадки ×4, шланг, 2 трубки, стакан</div>
                  </div>
                  <span className="chip on">в норме</span>
                  <span className="chip">есть замечание</span>
                </div>
                <div className="hr" />
                <div className="row ac g16">
                  <div className="f1">
                    <div className="b">Чистота</div>
                    <div className="s mute">Вода слита, насадки чистые</div>
                  </div>
                  <span className="chip on">в норме</span>
                  <span className="chip">есть замечание</span>
                </div>
              </div>
            </div>
            <div className="box pad24">
              <div className="row jb ac">
                <h3>Повреждения</h3>
                <a className="btn s2 sm" href="#">Добавить повреждение</a>
              </div>
              <div className="row g16 mt16 ac">
                <Photo width={120} height={90} label="фото" />
                <div className="f1">
                  <div className="b">Трещина крышки бака</div>
                  <div className="s mute">2 см у крепления, крышка не держит давление</div>
                </div>
                <div style={{ width: '300px' }}>
                  <div className="lbl">Позиция прайса</div>
                  <div className="inp s" style={{ whiteSpace: 'nowrap', justifyContent: 'space-between' }}>
                    Замена крышки бака · 800 ₽
                    <span>⌄</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className="box pad24" style={{ width: '384px', alignSelf: 'flex-start' }}>
            <h3>Итог для клиента</h3>
            <div className="col g12 mt16">
              <div className="kv">
                <span>Залог</span>
                <span className="num">2 800 ₽</span>
              </div>
              <div className="kv">
                <span>Удержать по прайсу</span>
                <span className="num">800 ₽</span>
              </div>
              <div className="kv">
                <span>Вернуть клиенту</span>
                <span className="num">2 000 ₽</span>
              </div>
              <div className="kv">
                <span>Рейтинг</span>
                <span className="num">−10</span>
              </div>
            </div>
            <div className="xs mute mt12">
              Сумма считается по прайсу автоматически. Клиент сможет оспорить результат.
            </div>
            <Link className="btn p w" to="/staff-items" style={{ marginTop: '24px' }}>Завершить осмотр</Link>
          </div>
        </div>
      </div>
    </>
  );
}
