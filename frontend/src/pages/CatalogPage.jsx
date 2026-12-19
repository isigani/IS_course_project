import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header, { useUnread } from '../components/Header';
import ModelCard, { ErrorBox } from '../components/ModelCard';
import Photo from '../components/Photo';
import { api, initials, plural, rub } from '../api';
import { useAuth } from '../auth';

const HERO_SLIDES = [
  { task: 'отмыть диван', name: 'Моющий пылесос Karcher SE 4', price: '600 ₽ / сутки', photo: '/uploads/models/1-1.jpg', modelId: 1 },
  { task: 'повесить полку', name: 'Перфоратор Bosch GBH 2-26', price: '400 ₽ / сутки', photo: '/uploads/models/3-1.jpg', modelId: 3 },
  { task: 'покосить газон', name: 'Газонокосилка Husqvarna LC 140', price: '800 ₽ / сутки', photo: '/uploads/models/5-1.jpg', modelId: 5 },
  { task: 'поиграть с друзьями', name: 'Игровая приставка PlayStation 5', price: '900 ₽ / сутки', photo: '/uploads/models/7-1.jpg', modelId: 7 },
];

const CATEGORY_PHOTO = {
  1: '/uploads/models/1-1.jpg',
  2: '/uploads/models/3-1.jpg',
  3: '/uploads/models/5-1.jpg',
  4: '/uploads/models/7-1.jpg',
  5: '/uploads/models/10-1.jpg',
};

export default function CatalogPage() {
  const [showSticky, setShowSticky] = useState(false);
  const [slideIdx, setSlideIdx] = useState(0);
  const { user } = useAuth();
  const unread = useUnread();
  const [categories, setCategories] = useState([]);
  const [popular, setPopular] = useState([]);
  const [allModels, setAllModels] = useState({});
  const [points, setPoints] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    const timer = setInterval(() => setSlideIdx((i) => (i + 1) % HERO_SLIDES.length), 3000);
    return () => clearInterval(timer);
  }, []);

  const baseSlide = HERO_SLIDES[slideIdx];
  const liveModel = allModels[baseSlide.modelId];
  const slide = liveModel
    ? { ...baseSlide, name: liveModel.name, price: `${rub(liveModel.dailyRate)} / сутки`, photo: liveModel.photoUrl || baseSlide.photo }
    : baseSlide;

  useEffect(() => {
    api.categories().then(setCategories).catch(setError);
    api.models({ sort: 'RATING', size: 4 }).then((p) => setPopular(p.content)).catch(setError);
    api.models({ size: 50 }).then((p) => {
      setAllModels(Object.fromEntries((p.content || []).map((m) => [m.id, m])));
    }).catch(() => {});
    api.points().then(setPoints).catch(() => {});
  }, []);

  const totalModels = categories.reduce((sum, c) => sum + c.modelCount, 0);
  const catName = Object.fromEntries(categories.map((c) => [c.id, c.name]));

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
            {user ? (
              <Link className="prof" to="/profile" style={{ color: '#FFFFFF' }}>
                <div className="ava" style={{ background: '#333333', color: '#FFFFFF' }}>{initials(user.fullName)}</div>
                <span className="prof-label">Профиль{unread > 0 ? ` · ${unread}` : ''}</span>
              </Link>
            ) : (
              <Link className="btn sm" to="/login" style={{ background: '#FFFFFF', color: '#111111' }}>Войти</Link>
            )}
          </div>
        </div>
        <div className="wrap hero-grid">
          <div>
            <div className="s" style={{ color: '#AAAAAA', letterSpacing: '1px', textTransform: 'uppercase' }}>
              Аренда вещей в Санкт-Петербурге
            </div>
            <div className="big mt16">Sharely</div>
            <div style={{ fontSize: '28px', lineHeight: '36px', fontWeight: '600' }} className="mt24">
              Шеринг вещей, которые нужны редко
            </div>
            <div className="task mt40">
              Мне нужно{' '}
              <u>{slide.task}</u>
            </div>
            <div className="dots mt16">
              {HERO_SLIDES.map((s, idx) => (
                <i
                  key={s.modelId}
                  className={idx === slideIdx ? 'on' : ''}
                  style={{ cursor: 'pointer' }}
                  onClick={() => setSlideIdx(idx)}
                />
              ))}
            </div>
            <Link to="/search" className="row ac g12 mt32 hero-search" style={{ maxWidth: '600px', width: '100%', height: '56px', background: '#FFFFFF', borderRadius: '10px', padding: '0 8px 0 16px', color: '#111111' }}>
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#777777" strokeWidth="2" style={{ flex: 'none' }}>
                <circle cx="11" cy="11" r="7" />
                <line x1="16.5" y1="16.5" x2="21" y2="21" />
              </svg>
              <span className="f1" style={{ fontSize: '16px', color: '#888888', minWidth: 0, overflow: 'hidden', whiteSpace: 'nowrap', textOverflow: 'ellipsis' }}>
                Опишите задачу или найдите вещь
              </span>
              <span className="btn p sm" style={{ flex: 'none' }}>Найти</span>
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
          <div className="col g16">
            <Link to={`/model?id=${slide.modelId}`} className="anim" style={{ height: '460px', flexDirection: 'column', gap: '20px', padding: '20px', overflow: 'hidden' }}>
              <img
                src={slide.photo}
                alt={slide.name}
                style={{ width: '100%', height: '330px', objectFit: 'cover', borderRadius: '10px' }}
              />
              <span style={{ fontSize: '14px', color: '#AAAAAA', textAlign: 'center', lineHeight: '22px' }}>
                <b style={{ color: '#FFFFFF', fontSize: '18px' }}>{slide.name}</b>
                <br />
                {slide.price}
              </span>
            </Link>
          </div>
        </div>
        <div className="facts">
          <div className="wrap">
            <div className="fx">
              <b>{totalModels || '—'} {plural(totalModels, 'модель', 'модели', 'моделей')}</b>
              <span>в {points.length || '—'} {plural(points.length, 'пункте', 'пунктах', 'пунктах')} выдачи</span>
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
        <ErrorBox error={error} />
        <div className="grid5 mt24">
          {categories.map((c) => (
            <Link key={c.id} to={`/category?id=${c.id}`} className="cat-card">
              <Photo width="100%" height={160} label={c.name} src={CATEGORY_PHOTO[c.id]} />
              <div>
                <h3>{c.name}</h3>
                <div className="s mute mt8" style={{ minHeight: '40px' }}>{c.description}</div>
                <div className="xs light mt8">{c.modelCount} {plural(c.modelCount, 'модель', 'модели', 'моделей')}</div>
              </div>
            </Link>
          ))}
        </div>
        <div className="row jb ac mt64">
          <h2>Популярное</h2>
          <Link className="s b" to="/category" style={{ textDecoration: 'underline' }}>Смотреть все</Link>
        </div>
        <div className="grid4 mt24">
          {popular.map((m) => <ModelCard key={m.id} model={m} />)}
        </div>
        <h2 className="mt64" id="how">Как это работает</h2>
        <div className="grid4 mt24">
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
