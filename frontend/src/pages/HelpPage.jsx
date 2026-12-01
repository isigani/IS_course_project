import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

export default function HelpPage() {
  return (
    <>
      <Header active="help" />
      <div className="wrap pt32">
        <h1>Помощь</h1>
        <p className="mute mt8">Правила аренды, залога и выкупа и контакты поддержки</p>
        <div className="row wrapf g24 mt32">
          <Link className="box pad24" to="/help-article" style={{ width: '384px' }}>
            <h3>Как работает аренда</h3>
            <div className="s mute mt8">Бронь, получение, коды, сроки</div>
          </Link>
          <Link className="box pad24" to="/help-article" style={{ width: '384px' }}>
            <h3>Залог и уровень доверия</h3>
            <div className="s mute mt8">Сколько блокируем и когда возвращаем</div>
          </Link>
          <Link className="box pad24" to="/help-article" style={{ width: '384px' }}>
            <h3>Выкуп</h3>
            <div className="s mute mt8">Как оставить вещь себе с зачетом аренды</div>
          </Link>
          <Link className="box pad24" to="/help-article" style={{ width: '384px' }}>
            <h3>Отмена и возврат денег</h3>
            <div className="s mute mt8">Условия отмены и переноса брони</div>
          </Link>
          <Link className="box pad24" to="/help-points" style={{ width: '384px' }}>
            <h3>Пункты выдачи</h3>
            <div className="s mute mt8">Адреса и часы работы</div>
          </Link>
          <a className="box pad24" href="#" style={{ width: '384px' }}>
            <h3>Служба поддержки</h3>
            <div className="s mute mt8">Чат, телефон, почта</div>
          </a>
        </div>
        <h2 className="mt64">Частые вопросы</h2>
        <div className="col mt16" style={{ width: '792px' }}>
          <div className="row jb ac" style={{ padding: '18px 0', borderBottom: '1px solid #E3E3E3' }}>
            <span className="b">Что будет, если я верну вещь позже?</span>
            <span>+</span>
          </div>
          <div className="row jb ac" style={{ padding: '18px 0', borderBottom: '1px solid #E3E3E3' }}>
            <span className="b">Почему залог у меня меньше, чем у друга?</span>
            <span>+</span>
          </div>
          <div className="row jb ac" style={{ padding: '18px 0', borderBottom: '1px solid #E3E3E3' }}>
            <span className="b">Можно ли забрать вещь в одном пункте, а вернуть в другом?</span>
            <span>+</span>
          </div>
          <div className="row jb ac" style={{ padding: '18px 0', borderBottom: '1px solid #E3E3E3' }}>
            <span className="b">Что если вещь сломалась во время аренды?</span>
            <span>+</span>
          </div>
          <div className="row jb ac" style={{ padding: '18px 0', borderBottom: '1px solid #E3E3E3' }}>
            <span className="b">Нужен ли паспорт при получении?</span>
            <span>+</span>
          </div>
        </div>
        <div className="fill pad32 mt48 row jb ac">
          <div>
            <h3>Не нашли ответ?</h3>
            <div className="s mute mt8">Ежедневно 9:00–22:00 · 8 800 555-35-35 · help@sharely.ru</div>
          </div>
          <a className="btn p" href="#">Написать в чат</a>
        </div>
      </div>
      <Footer />
    </>
  );
}
