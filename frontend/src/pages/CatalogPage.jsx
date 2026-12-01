import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function CatalogPage() {
  const [showSticky, setShowSticky] = useState(false);

  useEffect(() => {
    function onScroll() {
      setShowSticky(window.scrollY > 820);
    }
    window.addEventListener('scroll', onScroll);
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  return (
    <>
      <div id="sticky" style={{ display: showSticky ? 'block' : 'none' }}>
        <Header active="catalog" />
      </div>
      <div className="hero">
        <div className="hnav">
          <div className="wrap">
            <Link className="logo" to="/" style={{ color: '#FFFFFF' }}>Sharely</Link>
            <div className="nav">
              <Link to="/" className="on">Каталог</Link>
              <Link to="/rentals">Мои аренды</Link>
              <Link to="/help">Помощь</Link>
            </div>
            <div className="f1" />
            <Link className="ic" to="/search">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#FFFFFF" strokeWidth="2">
                <circle cx="11" cy="11" r="7" />
                <line x1="16.5" y1="16.5" x2="21" y2="21" />
              </svg>
            </Link>
            <Link className="ic" to="/notifications">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#FFFFFF" strokeWidth="2">
                <path d="M6 9a6 6 0 0 1 12 0c0 6 2.5 7.5 2.5 7.5h-17S6 15 6 9" />
                <path d="M10 20a2 2 0 0 0 4 0" />
              </svg>
            </Link>
            <Link className="prof" to="/profile" style={{ color: '#FFFFFF' }}>
              <div className="ava" style={{ background: '#333333', color: '#FFFFFF' }}>ВР</div>
              Профиль
            </Link>
          </div>
        </div>
        <div className="wrap row" style={{ paddingTop: '64px', gap: '56px' }}>
          <div style={{ width: '640px' }}>
            <div className="s" style={{ color: '#AAAAAA', letterSpacing: '1px', textTransform: 'uppercase' }}>
              Аренда вещей в Санкт-Петербурге
            </div>
            <div className="big mt16">Sharely</div>
            <div style={{ fontSize: '28px', lineHeight: '36px', fontWeight: '600' }} className="mt24">
              Шеринг вещей, которые нужны редко
            </div>
            <div className="task mt40">
              Мне нужно{' '}
              <u>отмыть диван</u>
            </div>
            <div className="dots mt16">
              <i className="on" />
              <i />
              <i />
              <i />
            </div>
            <Link to="/search" className="row ac g12 mt32" style={{ width: '600px', height: '56px', background: '#FFFFFF', borderRadius: '10px', padding: '0 8px 0 20px', color: '#111111' }}>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#777777" strokeWidth="2">
                <circle cx="11" cy="11" r="7" />
                <line x1="16.5" y1="16.5" x2="21" y2="21" />
              </svg>
              <span className="f1" style={{ fontSize: '17px', color: '#888888' }}>
                Опишите свою задачу или найдите вещь
              </span>
              <span className="btn p sm">Найти</span>
            </Link>
            <div className="row g16 mt24">
              <Link className="btn" to="/category" style={{ background: '#FFFFFF', color: '#111111' }}>
                Смотреть каталог
              </Link>
              <a className="btn" href="#how" style={{ border: '1.5px solid #FFFFFF', color: '#FFFFFF' }}>
                Как это работает
              </a>
            </div>
          </div>
          <div className="col g16 f1">
            <div className="anim" style={{ height: '470px' }}>
              <span style={{ fontSize: '14px', color: '#888888', textAlign: 'center', lineHeight: '22px' }}>
                вещь под задачу
                <br />
                <b style={{ color: '#FFFFFF', fontSize: '18px' }}>моющий пылесос Karcher SE 4</b>
                <br />
                500 ₽ / сутки
              </span>
            </div>
            <div className="note">
              <b style={{ color: '#FFFFFF' }}>Анимация (на этапе дизайна):</b>
              {' '}каждые 3 секунды меняется конец фразы «Мне нужно…»: отмыть диван → повесить полку → покосить газон → поиграть с друзьями. Справа синхронно меняется вещь: моющий пылесос → перфоратор → газонокосилка → приставка. Полоски под фразой показывают, какая задача сейчас.
            </div>
          </div>
        </div>
        <div className="facts">
          <div className="wrap">
            <div className="fx">
              <b>1 200 вещей</b>
              <span>в 3 пунктах выдачи</span>
            </div>
            <div className="fx">
              <b>Залог вернем за 3 дня</b>
              <span>после проверки вещи</span>
            </div>
            <div className="fx">
              <b>Доставка от 300 ₽</b>
              <span>или бесплатно в пункте</span>
            </div>
            <div className="fx" style={{ alignItems: 'center' }}>
              <b>↓</b>
              <span>Листайте</span>
            </div>
          </div>
        </div>
      </div>
      <div className="wrap">
        <div className="row jb ac mt64">
          <h2>Категории</h2>
        </div>
        <div className="row g24 mt24">
          <Link to="/category" className="col g12" style={{ width: '220px' }}>
            <Photo width={220} height={160} label="фото категории" />
            <div>
              <h3>Уборка</h3>
              <div className="s mute mt8" style={{ height: '40px' }}>
                Моющие пылесосы, пароочистители, мойщики окон
              </div>
              <div className="xs light mt8">48 моделей</div>
            </div>
          </Link>
          <Link to="/category" className="col g12" style={{ width: '220px' }}>
            <Photo width={220} height={160} label="фото категории" />
            <div>
              <h3>Ремонт</h3>
              <div className="s mute mt8" style={{ height: '40px' }}>
                Перфораторы, плиткорезы, лазерные уровни
              </div>
              <div className="xs light mt8">63 модели</div>
            </div>
          </Link>
          <Link to="/category" className="col g12" style={{ width: '220px' }}>
            <Photo width={220} height={160} label="фото категории" />
            <div>
              <h3>Сад и дача</h3>
              <div className="s mute mt8" style={{ height: '40px' }}>
                Газонокосилки, культиваторы, триммеры
              </div>
              <div className="xs light mt8">37 моделей</div>
            </div>
          </Link>
          <Link to="/category" className="col g12" style={{ width: '220px' }}>
            <Photo width={220} height={160} label="фото категории" />
            <div>
              <h3>Развлечения</h3>
              <div className="s mute mt8" style={{ height: '40px' }}>Приставки, VR-шлемы, проекторы</div>
              <div className="xs light mt8">29 моделей</div>
            </div>
          </Link>
          <Link to="/category" className="col g12" style={{ width: '220px' }}>
            <Photo width={220} height={160} label="фото категории" />
            <div>
              <h3>Туризм</h3>
              <div className="s mute mt8" style={{ height: '40px' }}>Палатки, SUP-доски, автобоксы</div>
              <div className="xs light mt8">41 модель</div>
            </div>
          </Link>
        </div>
        <div className="row jb ac mt64">
          <h2>Популярное в октябре</h2>
          <Link className="s b" to="/category" style={{ textDecoration: 'underline' }}>Смотреть все</Link>
        </div>
        <div className="row g24 mt24">
          <Link className="mcard" to="/model">
            <Photo width={282} height={212} label="фото" />
            <div className="col g4">
              <div className="row ac jb">
                <span className="xs mute">Моющие пылесосы</span>
                <span className="s">
                  ★ 4,8{' '}
                  <span className="light">(126)</span>
                </span>
              </div>
              <div className="ttl">Моющий пылесос Karcher SE 4</div>
            </div>
            <div className="col g4">
              <div className="row ac g8">
                <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">500 ₽</span>
                <span className="s mute">/ сутки</span>
              </div>
              <div className="s mute num">Залог для вас 3 000 ₽</div>
            </div>
            <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
          </Link>
          <Link className="mcard" to="/model">
            <Photo width={282} height={212} label="фото" />
            <div className="col g4">
              <div className="row ac jb">
                <span className="xs mute">Перфораторы</span>
                <span className="s">
                  ★ 4,9{' '}
                  <span className="light">(318)</span>
                </span>
              </div>
              <div className="ttl">Перфоратор Bosch GBH 2-26 DRE</div>
            </div>
            <div className="col g4">
              <div className="row ac g8">
                <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">350 ₽</span>
                <span className="s mute">/ сутки</span>
              </div>
              <div className="s mute num">Залог для вас 2 100 ₽</div>
            </div>
            <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
          </Link>
          <Link className="mcard" to="/model">
            <Photo width={282} height={212} label="фото" />
            <div className="col g4">
              <div className="row ac jb">
                <span className="xs mute">Игровые приставки</span>
                <span className="s">
                  ★ 4,9{' '}
                  <span className="light">(210)</span>
                </span>
              </div>
              <div className="ttl">Sony PlayStation 5 Slim + 2 геймпада</div>
            </div>
            <div className="col g4">
              <div className="row ac g8">
                <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">700 ₽</span>
                <span className="s mute">/ сутки</span>
              </div>
              <div className="s mute num">Залог для вас 3 500 ₽</div>
            </div>
            <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
          </Link>
          <Link className="mcard" to="/model">
            <Photo width={282} height={212} label="фото" />
            <div className="col g4">
              <div className="row ac jb">
                <span className="xs mute">Пароочистители</span>
                <span className="s">
                  ★ 4,8{' '}
                  <span className="light">(97)</span>
                </span>
              </div>
              <div className="ttl">Пароочиститель Karcher SC 4 EasyFix</div>
            </div>
            <div className="col g4">
              <div className="row ac g8">
                <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">450 ₽</span>
                <span className="s mute">/ сутки</span>
              </div>
              <div className="s mute num">Залог для вас 2 800 ₽</div>
            </div>
            <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
          </Link>
        </div>
        <h2 className="mt64" id="how">Как это работает</h2>
        <div className="row g24 mt24">
          <div className="box pad24" style={{ width: '282px' }}>
            <div className="ava" style={{ background: '#111111', color: '#FFFFFF' }}>1</div>
            <h4 className="mt16">Выберите вещь и даты</h4>
            <div className="s mute mt8">Цена, залог и свободные дни видны сразу</div>
          </div>
          <div className="box pad24" style={{ width: '282px' }}>
            <div className="ava" style={{ background: '#111111', color: '#FFFFFF' }}>2</div>
            <h4 className="mt16">Получите</h4>
            <div className="s mute mt8">Курьером домой или в пункте выдачи по коду</div>
          </div>
          <div className="box pad24" style={{ width: '282px' }}>
            <div className="ava" style={{ background: '#111111', color: '#FFFFFF' }}>3</div>
            <h4 className="mt16">Пользуйтесь</h4>
            <div className="s mute mt8">К каждой вещи есть инструкция и видеогайд</div>
          </div>
          <div className="box pad24" style={{ width: '282px' }}>
            <div className="ava" style={{ background: '#111111', color: '#FFFFFF' }}>4</div>
            <h4 className="mt16">Верните или выкупите</h4>
            <div className="s mute mt8">После проверки залог вернется в течение 3 дней</div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
