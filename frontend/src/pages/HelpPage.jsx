import { useState } from 'react';
import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';

const FAQ = [
  {
    q: 'Что будет, если я верну вещь позже?',
    a: 'Если не успеваете вернуть вещь в срок, продлите аренду в разделе «Мои аренды» до окончания последнего дня. При просрочке без продления начисляется штраф за каждый день задержки — он списывается из залога после возврата и влияет на рейтинг.',
  },
  {
    q: 'Почему залог у меня меньше, чем у друга?',
    a: 'Размер залога зависит от вашего уровня доверия. После подтверждения паспорта и своевременных возвратов без повреждений рейтинг растёт: залог снижается, появляется скидка на аренду и открывается возможность выкупа вещей.',
  },
  {
    q: 'Можно ли забрать вещь в одном пункте, а вернуть в другом?',
    a: 'Возврат осуществляется в тот же пункт выдачи, где вы забирали вещь. Если ехать в пункт неудобно, в карточке активной аренды можно оформить курьерский возврат по удобному адресу в Санкт-Петербурге.',
  },
  {
    q: 'Что если вещь сломалась во время аренды?',
    a: 'Не пытайтесь чинить оборудование самостоятельно — свяжитесь с поддержкой и сдайте вещь в пункт выдачи. Техник проведёт осмотр, зафиксирует состояние по прайсу повреждений, а если вы не согласны с удержанием, в течение 14 дней можно открыть спор в личном кабинете.',
  },
  {
    q: 'Нужен ли паспорт при получении?',
    a: 'Да, при первой выдаче сотрудник сверит оригинал паспорта с данными в профиле. После подтверждения личности статус сохраняется, и для следующих аренд достаточно показать код получения. Паспортные данные хранятся в зашифрованном виде.',
  },
];

export default function HelpPage() {
  const [openIdx, setOpenIdx] = useState(0);

  return (
    <>
      <Header active="help" />
      <div className="wrap pt32">
        <h1>Помощь</h1>
        <p className="mute mt8">Правила аренды, залога и выкупа и контакты поддержки</p>
        <div className="grid3 mt32">
          <Link className="box pad24" to="/help-article?topic=rent">
            <h3>Как работает аренда</h3>
            <div className="s mute mt8">Бронь, получение, коды, сроки</div>
          </Link>
          <Link className="box pad24" to="/help-article?topic=deposit">
            <h3>Залог и уровень доверия</h3>
            <div className="s mute mt8">Сколько блокируем и когда возвращаем</div>
          </Link>
          <Link className="box pad24" to="/help-article?topic=buyout">
            <h3>Выкуп</h3>
            <div className="s mute mt8">Как оставить вещь себе с зачетом аренды</div>
          </Link>
          <Link className="box pad24" to="/help-article?topic=cancel">
            <h3>Отмена и возврат денег</h3>
            <div className="s mute mt8">Условия отмены и переноса брони</div>
          </Link>
          <Link className="box pad24" to="/help-points">
            <h3>Пункты выдачи</h3>
            <div className="s mute mt8">Адреса и часы работы</div>
          </Link>
          <a className="box pad24" href="#support">
            <h3>Служба поддержки</h3>
            <div className="s mute mt8">Телефон и почта</div>
          </a>
        </div>
        <h2 className="mt64">Частые вопросы</h2>
        <div className="col mt16" style={{ maxWidth: '792px', width: '100%' }}>
          {FAQ.map((item, idx) => {
            const isOpen = openIdx === idx;
            return (
              <div key={item.q} style={{ borderBottom: '1px solid #E3E3E3' }}>
                <button
                  type="button"
                  onClick={() => setOpenIdx(isOpen ? -1 : idx)}
                  className="row jb ac"
                  style={{
                    width: '100%',
                    padding: '18px 0',
                    background: 'none',
                    border: 'none',
                    cursor: 'pointer',
                    textAlign: 'left',
                    font: 'inherit',
                    color: '#111111',
                  }}
                >
                  <span className="b">{item.q}</span>
                  <span style={{ fontSize: '20px', lineHeight: '20px', marginLeft: '16px' }}>
                    {isOpen ? '−' : '+'}
                  </span>
                </button>
                {isOpen && (
                  <div className="s mute" style={{ paddingBottom: '18px', lineHeight: '22px' }}>
                    {item.a}
                  </div>
                )}
              </div>
            );
          })}
        </div>
        <div id="support" className="fill pad32 mt48 row jb ac" style={{ gap: '24px', flexWrap: 'wrap' }}>
          <div>
            <h3>Не нашли ответ?</h3>
            <div className="s mute mt8">
              Ежедневно 9:00–22:00 ·{' '}
              <a href="tel:+79117883188" className="b" style={{ color: '#111111' }}>+7 911 788-31-88</a>
              {' '}·{' '}
              <a href="mailto:vladimirugol66@gmail.com" className="b" style={{ color: '#111111' }}>vladimirugol66@gmail.com</a>
            </div>
          </div>
          <div className="row g12">
            <a className="btn s2" href="tel:+79117883188">Позвонить</a>
            <a className="btn p" href="mailto:vladimirugol66@gmail.com?subject=Поддержка%20Sharely">Написать на почту</a>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
