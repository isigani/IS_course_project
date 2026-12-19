import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function MapPage() {
  return (
    <>
      <Header />
      <div className="wrap pt32">
        <h1>Sharely: карта прототипа</h1>
        <p className="mute mt8" style={{ fontSize: '18px', lineHeight: '28px', maxWidth: '792px' }}>
          Черно-белый прототип веб-сервиса, 1440 px. Экраны сгруппированы по сценариям второго этапа, структура совпадает со схемой информационной архитектуры третьего этапа. Стартовый экран для теста: Главная (Каталог). При прокрутке первый экран уезжает вверх, и сверху остается компактная шапка (кадр «Главная после прокрутки»).
        </p>
        <div className="col g40 mt40">
          <div>
            <h3>С1 · Регистрация и подтверждение личности</h3>
            <div className="row wrapf g12 mt16">
              <Link className="box pad16" style={{ width: '282px' }} to="/signup-phone">
                <div className="b s">01 Регистрация: телефон</div>
                <div className="xs mute mt4">signup-phone.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/signup-code">
                <div className="b s">02 Регистрация: код из СМС</div>
                <div className="xs mute mt4">signup-code.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/signup-name">
                <div className="b s">03 Регистрация: имя и e-mail</div>
                <div className="xs mute mt4">signup-name.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/signup-done">
                <div className="b s">04 Аккаунт создан</div>
                <div className="xs mute mt4">signup-done.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/verify-consent">
                <div className="b s">05 Подтверждение личности</div>
                <div className="xs mute mt4">verify-consent.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/verify-done">
                <div className="b s">06 Личность подтверждена</div>
                <div className="xs mute mt4">verify-done.html</div>
              </Link>
            </div>
          </div>
          <div>
            <h3>С2 · Аренда вещи</h3>
            <div className="row wrapf g12 mt16">
              <Link className="box pad16" style={{ width: '282px' }} to="/">
                <div className="b s">01 Главная (Каталог)</div>
                <div className="xs mute mt4">catalog.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/catalog-scrolled">
                <div className="b s">01a Главная после прокрутки</div>
                <div className="xs mute mt4">catalog-scrolled.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/category">
                <div className="b s">02 Категория</div>
                <div className="xs mute mt4">category.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/search">
                <div className="b s">03 Поиск по задаче</div>
                <div className="xs mute mt4">search.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/category">
                <div className="b s">04 Карточка модели</div>
                <div className="xs mute mt4">model.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/model-busy">
                <div className="b s">04a Карточка модели: даты заняты</div>
                <div className="xs mute mt4">model-busy.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/checkout-receive">
                <div className="b s">05 Оформление: получение (доставка)</div>
                <div className="xs mute mt4">checkout-receive.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/checkout-pickup">
                <div className="b s">05a Оформление: получение (пункт выдачи)</div>
                <div className="xs mute mt4">checkout-pickup.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/checkout-pay">
                <div className="b s">06 Оформление: оплата</div>
                <div className="xs mute mt4">checkout-pay.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/pay-error">
                <div className="b s">06a Оплата не прошла</div>
                <div className="xs mute mt4">pay-error.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/booked">
                <div className="b s">07 Бронь оформлена</div>
                <div className="xs mute mt4">booked.html</div>
              </Link>
            </div>
          </div>
          <div>
            <h3>С3 · Возврат и техосмотр</h3>
            <div className="row wrapf g12 mt16">
              <Link className="box pad16" style={{ width: '282px' }} to="/rentals">
                <div className="b s">01 Мои аренды: активные</div>
                <div className="xs mute mt4">rentals.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/order-active">
                <div className="b s">02 Карточка заказа: активная аренда</div>
                <div className="xs mute mt4">order-active.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/return">
                <div className="b s">03 Возврат вещи</div>
                <div className="xs mute mt4">return.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/return-code">
                <div className="b s">04 Код возврата</div>
                <div className="xs mute mt4">return-code.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/order-inspect">
                <div className="b s">05 Карточка заказа: на осмотре</div>
                <div className="xs mute mt4">order-inspect.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/result-ok">
                <div className="b s">06 Результат осмотра: без замечаний</div>
                <div className="xs mute mt4">result-ok.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/result-damage">
                <div className="b s">06a Результат осмотра: повреждение</div>
                <div className="xs mute mt4">result-damage.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/dispute">
                <div className="b s">07 Спор по результату осмотра</div>
                <div className="xs mute mt4">dispute.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/dispute-sent">
                <div className="b s">07a Спор отправлен</div>
                <div className="xs mute mt4">dispute-sent.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/rentals-history">
                <div className="b s">01b Мои аренды: история</div>
                <div className="xs mute mt4">rentals-history.html</div>
              </Link>
            </div>
          </div>
          <div>
            <h3>С4 · Выкуп</h3>
            <div className="row wrapf g12 mt16">
              <Link className="box pad16" style={{ width: '282px' }} to="/order-active-vr">
                <div className="b s">01 Карточка заказа: VR-шлем</div>
                <div className="xs mute mt4">order-active-vr.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/buyout">
                <div className="b s">02 Выкуп</div>
                <div className="xs mute mt4">buyout.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/buyout-done">
                <div className="b s">03 Вещь выкуплена</div>
                <div className="xs mute mt4">buyout-done.html</div>
              </Link>
            </div>
          </div>
          <div>
            <h3>С5 · Отмена или перенос брони</h3>
            <div className="row wrapf g12 mt16">
              <Link className="box pad16" style={{ width: '282px' }} to="/rentals-bookings">
                <div className="b s">01 Мои аренды: брони</div>
                <div className="xs mute mt4">rentals-bookings.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/order-booking">
                <div className="b s">02 Карточка брони</div>
                <div className="xs mute mt4">order-booking.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/cancel">
                <div className="b s">03 Отмена брони</div>
                <div className="xs mute mt4">cancel.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/reschedule">
                <div className="b s">03a Перенос дат</div>
                <div className="xs mute mt4">reschedule.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/cancel-done">
                <div className="b s">04 Бронь отменена</div>
                <div className="xs mute mt4">cancel-done.html</div>
              </Link>
            </div>
          </div>
          <div>
            <h3>Профиль</h3>
            <div className="row wrapf g12 mt16">
              <Link className="box pad16" style={{ width: '282px' }} to="/profile">
                <div className="b s">01 Личные данные</div>
                <div className="xs mute mt4">profile.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/profile-verify">
                <div className="b s">02 Подтверждение личности</div>
                <div className="xs mute mt4">profile-verify.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/trust">
                <div className="b s">03 Уровень доверия</div>
                <div className="xs mute mt4">trust.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/payments">
                <div className="b s">04 Платежи и залоги</div>
                <div className="xs mute mt4">payments.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/notifications">
                <div className="b s">05 Уведомления</div>
                <div className="xs mute mt4">notifications.html</div>
              </Link>
            </div>
          </div>
          <div>
            <h3>Помощь</h3>
            <div className="row wrapf g12 mt16">
              <Link className="box pad16" style={{ width: '282px' }} to="/help">
                <div className="b s">01 Главная помощи</div>
                <div className="xs mute mt4">help.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/help-points">
                <div className="b s">02 Пункты выдачи</div>
                <div className="xs mute mt4">help-points.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/help-article">
                <div className="b s">03 Статья: залог и уровень доверия</div>
                <div className="xs mute mt4">help-article.html</div>
              </Link>
            </div>
          </div>
          <div>
            <h3>Выдача и прием (сотрудник)</h3>
            <div className="row wrapf g12 mt16">
              <Link className="box pad16" style={{ width: '282px' }} to="/staff-issue">
                <div className="b s">01 Выдача по коду</div>
                <div className="xs mute mt4">staff-issue.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/staff-accept">
                <div className="b s">02 Прием по коду</div>
                <div className="xs mute mt4">staff-accept.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/staff-inspect">
                <div className="b s">03 Техосмотр</div>
                <div className="xs mute mt4">staff-inspect.html</div>
              </Link>
              <Link className="box pad16" style={{ width: '282px' }} to="/staff-items">
                <div className="b s">04 Вещи пункта</div>
                <div className="xs mute mt4">staff-items.html</div>
              </Link>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
