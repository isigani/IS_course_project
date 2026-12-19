import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import Calendar from '../components/Calendar';
import Footer from '../components/Footer';
import Header from '../components/Header';
import ModelCard, { ErrorBox, Loading } from '../components/ModelCard';
import Photo from '../components/Photo';
import { api, date, isoDay, plural, rub } from '../api';
import { useAuth } from '../auth';

export default function ModelPage() {
  const [params] = useSearchParams();
  const id = params.get('id');
  const navigate = useNavigate();
  const { user } = useAuth();

  const [model, setModel] = useState(null);
  const [error, setError] = useState(null);
  const [reviews, setReviews] = useState(null);
  const [similar, setSimilar] = useState([]);
  const [photo, setPhoto] = useState(0);
  const [pointId, setPointId] = useState(params.get('pointId') || '');
  const [start, setStart] = useState(params.get('start') || '');
  const [end, setEnd] = useState(params.get('end') || '');
  const [busy, setBusy] = useState(new Set());
  const [quote, setQuote] = useState(null);
  const [quoteError, setQuoteError] = useState(null);

  useEffect(() => {
    if (!id) return;
    setModel(null);
    setError(null);
    api.model(id).then((m) => {
      setModel(m);
      if (!pointId && m.points?.length) {
        const free = m.points.find((p) => p.freeCount > 0) || m.points[0];
        setPointId(String(free.pointId));
      }
      if (m.category) {
        api.models({ categoryId: m.category.id, size: 5, sort: 'RATING' })
          .then((p) => setSimilar(p.content.filter((x) => x.id !== m.id).slice(0, 4)))
          .catch(() => {});
      }
    }).catch(setError);
    api.modelReviews(id).then(setReviews).catch(() => {});

  }, [id]);

  function loadCalendar(month = new Date()) {
    if (!pointId) return;
    const from = new Date(month.getFullYear(), month.getMonth(), 1);
    const to = new Date(month.getFullYear(), month.getMonth() + 1, 0);
    api.calendar(id, pointId, isoDay(from), isoDay(to))
      .then((days) => setBusy((prev) => {
        const next = new Set(prev);
        days.forEach((d) => (d.freeCount > 0 ? next.delete(d.date) : next.add(d.date)));
        return next;
      }))
      .catch(() => {});
  }

  useEffect(() => {
    setBusy(new Set());
    loadCalendar(start ? new Date(start) : new Date());

  }, [pointId]);

  useEffect(() => {
    setQuote(null);
    setQuoteError(null);
    if (!user || !start || !end || !pointId) return;
    api.quote({ modelId: Number(id), pointId: Number(pointId), startDate: start, endDate: end, deliveryType: 'PICKUP' })
      .then(setQuote)
      .catch(setQuoteError);
  }, [user, id, pointId, start, end]);

  const days = useMemo(() => {
    if (!start || !end) return 0;
    return Math.round((new Date(end) - new Date(start)) / 86400000) + 1;
  }, [start, end]);

  function book() {
    const q = new URLSearchParams({ model: id, point: pointId, start, end });
    const target = `/checkout-receive?${q}`;
    if (!user) navigate('/login', { state: { from: target } });
    else navigate(target);
  }

  if (!id) {
    return (
      <>
        <Header active="catalog" />
        <div className="wrap pt32"><h2>Модель не выбрана</h2><Link to="/category" className="btn p mt24">В каталог</Link></div>
      </>
    );
  }

  const specs = model?.specs ? Object.entries(model.specs) : [];
  const photos = model?.photos || [];

  return (
    <>
      <Header active="catalog" />
      <div className="wrap">
        <ErrorBox error={error} />
        {!model && !error && <Loading />}
        {model && (
          <>
            <div className="crumbs">
              <Link to="/">Каталог</Link>
              /
              {model.category && <Link to={`/category?id=${model.category.id}`}>{model.category.name}</Link>}
              /
              <b>{model.name}</b>
            </div>
            <div className="row g48">
              <div className="model-main">
                <div className="model-gallery">
                  <div className="model-thumbs">
                    {(photos.length ? photos : [null, null, null]).slice(0, 4).map((src, i) => (
                      <div key={i} onClick={() => setPhoto(i)} style={{ cursor: 'pointer', opacity: i === photo ? 1 : 0.7 }}>
                        <Photo width={96} height={96} src={src} />
                      </div>
                    ))}
                  </div>
                  <div className="model-photo-main">
                    <Photo width={584} height={420} src={photos[photo]} label="основное фото" />
                  </div>
                </div>
                <div className="row g8 mt32 wrapf">
                  <a className="chip on" href="#about">Описание</a>
                  {specs.length > 0 && <a className="chip" href="#spec">Характеристики</a>}
                  {model.checklist?.length > 0 && <a className="chip" href="#kit">Комплектация</a>}
                  {model.instructionUrl && <a className="chip" href="#guide">Инструкция</a>}
                  {model.buyoutAllowed && <a className="chip" href="#buy">Выкуп</a>}
                  <a className="chip" href="#reviews">Оценки · {model.reviewCount}</a>
                </div>
                <h2 className="mt32" id="about">Описание</h2>
                <p className="mt16" style={{ maxWidth: '640px' }}>{model.description}</p>
                {specs.length > 0 && (
                  <>
                    <h3 className="mt40" id="spec">Характеристики</h3>
                    <div className="col g12 mt16" style={{ maxWidth: '640px' }}>
                      {specs.map(([k, v]) => (
                        <div key={k}>
                          <div className="kv"><span>{k}</span><span>{String(v)}</span></div>
                          <div className="hr mt12" />
                        </div>
                      ))}
                    </div>
                  </>
                )}
                {model.checklist?.length > 0 && (
                  <>
                    <h3 className="mt40" id="kit">Комплектация</h3>
                    <ul className="mt16" style={{ paddingLeft: '20px', lineHeight: '28px' }}>
                      {model.checklist.map((c) => <li key={c}>{c}</li>)}
                    </ul>
                  </>
                )}
                {model.instructionUrl && (
                  <>
                    <h3 className="mt40" id="guide">Инструкция</h3>
                    <a className="s b mt16" href={model.instructionUrl} target="_blank" rel="noreferrer"
                      style={{ textDecoration: 'underline', display: 'inline-block' }}>Открыть инструкцию</a>
                  </>
                )}
                {model.buyoutAllowed && (
                  <div className="fill pad24 mt40" id="buy">
                    <h3>Можно выкупить</h3>
                    <p className="s mute mt8">
                      Понравится — оставьте вещь себе. Часть оплаченной аренды и залог зачтутся в цену выкупа.
                    </p>
                  </div>
                )}
                <div className="row jb ac mt40" id="reviews">
                  <h3>Оценки и отзывы</h3>
                  <span className="s">
                    <b style={{ fontSize: '20px' }}>
                      ★ {model.avgScore != null ? Number(model.avgScore).toLocaleString('ru-RU', { maximumFractionDigits: 1 }) : '—'}
                    </b>{' '}
                    <span className="mute">· {model.reviewCount} {plural(model.reviewCount, 'оценка', 'оценки', 'оценок')}</span>
                  </span>
                </div>
                <div className="col g24 mt16">
                  {reviews?.content.length === 0 && <div className="s mute">Пока нет отзывов</div>}
                  {reviews?.content.map((r) => (
                    <div key={r.id} className="col g8">
                      <div className="row ac g12">
                        <div className="xs light">{date(r.createdAt)}</div>
                        <span className="stars" style={{ marginLeft: 'auto', fontSize: '15px' }}>
                          {'★'.repeat(r.score)}{'☆'.repeat(5 - r.score)}
                        </span>
                      </div>
                      {r.text && <p className="s">{r.text}</p>}
                      <div className="hr" />
                    </div>
                  ))}
                </div>
              </div>
              <div className="f1">
                <div className="row ac jb">
                  <span className="xs mute">{model.category?.name}</span>
                  <span className="s">Класс стоимости {model.costClass}</span>
                </div>
                <h1 className="mt8" style={{ fontSize: '32px', lineHeight: '40px' }}>{model.name}</h1>
                <div className="box pad24 mt24">
                  <div className="row ac g8">
                    <span style={{ fontSize: '32px', lineHeight: '40px', fontWeight: '700' }} className="num">
                      {rub(model.dailyRate)}
                    </span>
                    <span className="mute">/ сутки</span>
                  </div>
                  <div className="row ac jb mt8 s">
                    <span className="mute">Залог</span>
                    <span className="num">
                      <b>{rub(quote?.depositAmount ?? model.baseDeposit)}</b>
                      {quote && Number(quote.depositAmount) < Number(model.baseDeposit) && (
                        <span className="light" style={{ textDecoration: 'line-through', marginLeft: '6px' }}>
                          {rub(model.baseDeposit)}
                        </span>
                      )}
                    </span>
                  </div>
                  <div className="xs mute mt4">
                    Залог зависит от уровня доверия. <Link to="/trust" style={{ textDecoration: 'underline' }}>Подробнее</Link>
                  </div>
                  <div className="hr mt24" />
                  <h4 className="mt24">Пункт выдачи</h4>
                  <select className="inp s mt12" value={pointId} onChange={(e) => setPointId(e.target.value)}>
                    {model.points.map((p) => (
                      <option key={p.pointId} value={p.pointId}>
                        {p.name} — свободно {p.freeCount}
                      </option>
                    ))}
                  </select>
                  <h4 className="mt24">Даты аренды</h4>
                  <div className="row g8 mt12">
                    <div className="col f1">
                      <div className="lbl">С</div>
                      <div className="inp">{start ? date(start) : 'выберите'}</div>
                    </div>
                    <div className="col f1">
                      <div className="lbl">По</div>
                      <div className="inp">{end ? date(end) : 'выберите'}</div>
                    </div>
                  </div>
                  <div className="mt16">
                    <Calendar start={start} end={end} busy={busy}
                      onChange={(s, e) => { setStart(s); setEnd(e || ''); }}
                      onMonthChange={loadCalendar} />
                  </div>
                  <div className="row g16 xs mute mt12">
                    <span className="row ac g4">
                      <i style={{ width: '12px', height: '12px', background: '#EEEEEE', borderRadius: '3px', display: 'inline-block' }} />
                      занято
                    </span>
                    <span className="row ac g4">
                      <i style={{ width: '12px', height: '12px', background: '#111111', borderRadius: '3px', display: 'inline-block' }} />
                      ваши даты
                    </span>
                  </div>
                  <div className="hr mt24" />
                  {quote && (
                    <div className="col g8 mt24">
                      <div className="kv">
                        <span>{rub(quote.dailyRate)} × {quote.days} {plural(quote.days, 'сутки', 'суток', 'суток')}</span>
                        <span className="num">{rub(quote.rentAmount)}</span>
                      </div>
                      {quote.discountPercent > 0 && (
                        <div className="kv"><span>Скидка</span><span className="num">−{quote.discountPercent}%</span></div>
                      )}
                      <div className="kv">
                        <span>Залог, вернется после проверки</span>
                        <span className="num">{rub(quote.depositAmount)}</span>
                      </div>
                      <div className="kv tot mt8"><span>Итого</span><span className="num">{rub(quote.total)}</span></div>
                    </div>
                  )}
                  {!user && start && end && (
                    <div className="s mute mt24">Войдите, чтобы увидеть итоговую цену и залог для вас.</div>
                  )}
                  {quoteError && <div className="err mt16">{quoteError.message}</div>}
                  <button type="button" className="btn p w mt24" disabled={!start || !end || !pointId || !!quoteError}
                    onClick={book}>
                    {start && end
                      ? `Забронировать на ${days} ${plural(days, 'день', 'дня', 'дней')}`
                      : 'Выберите даты'}
                  </button>
                  <div className="xs mute mt12" style={{ textAlign: 'center' }}>
                    Способ получения выберете на следующем шаге
                  </div>
                </div>
                <div className="col g12 mt24 s">
                  <div className="row g12 ac"><span className="b" style={{ width: '24px' }}>⌂</span>Доставка курьером или бесплатно в пункте выдачи</div>
                  <div className="row g12 ac"><span className="b" style={{ width: '24px' }}>✓</span>Проверен и очищен после прошлого клиента</div>
                  <div className="row g12 ac"><span className="b" style={{ width: '24px' }}>↺</span>Отмена бесплатно, если до начала аренды больше суток</div>
                </div>
              </div>
            </div>
            {similar.length > 0 && (
              <>
                <h2 className="mt64">Похожие модели</h2>
                <div className="grid4 mt24">
                  {similar.map((m) => <ModelCard key={m.id} model={m} category={model.category?.name} />)}
                </div>
              </>
            )}
          </>
        )}
      </div>
      <Footer />
    </>
  );
}
