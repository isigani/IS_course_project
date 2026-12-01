import { Link } from 'react-router-dom';
import AuthHeader from '../components/AuthHeader';
import Footer from '../components/Footer';

export default function VerifyConsentPage() {
  return (
    <>
      <AuthHeader />
      <div className="wrap row g48 mt48">
        <div style={{ width: '588px' }}>
          <Link className="s mute" to="/signup-done">‹ Назад</Link>
          <h1 className="mt16">Подтверждение личности</h1>
          <p className="mute mt8" style={{ fontSize: '18px', lineHeight: '28px' }}>
            Паспорт проверит сотрудник пункта выдачи, когда вы первый раз придете за вещью. Мы сохраним только эти данные:
          </p>
          <div className="box pad24 mt24 col g12">
            <div className="row g12 ac">
              <div className="check on">✓</div>
              ФИО
            </div>
            <div className="row g12 ac">
              <div className="check on">✓</div>
              Дата рождения
            </div>
            <div className="row g12 ac">
              <div className="check on">✓</div>
              Серия и номер паспорта
            </div>
          </div>
          <div className="fill pad24 mt24 s">
            Данные нужны, чтобы снизить залог и открыть доставку. Паспорт хранится в зашифрованном виде, копии и фотографии документа мы не делаем.
          </div>
          <Link className="btn p w" to="/verify-done" style={{ marginTop: '24px' }}>
            Даю согласие на обработку данных
          </Link>
          <div className="alert mt24" style={{ borderStyle: 'dashed' }}>
            <div className="ic">!</div>
            <div className="s">
              <b>Пока личность не подтверждена</b>
              , можно брать недорогие вещи и забирать их только в пункте выдачи.
            </div>
          </div>
        </div>
        <div className="fill pad32 f1" style={{ alignSelf: 'flex-start' }}>
          <h3>Как это проходит</h3>
          <div className="col g16 mt24">
            <div>
              <div className="b">1. Забронируйте вещь</div>
              <div className="s mute mt4">Выберите получение в пункте выдачи</div>
            </div>
            <div>
              <div className="b">2. Возьмите паспорт</div>
              <div className="s mute mt4">Покажите его сотруднику вместе с кодом получения</div>
            </div>
            <div>
              <div className="b">3. Сотрудник сверит данные</div>
              <div className="s mute mt4">Личность подтвердится сразу, рейтинг вырастет на 20</div>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
