import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import ModelCard, { ErrorBox, Loading } from '../components/ModelCard';
import { api, plural } from '../api';

const SORTS = [
  ['PRICE_ASC', 'Сначала дешевле'],
  ['PRICE_DESC', 'Сначала дороже'],
  ['RATING', 'По рейтингу'],
  ['AVAILABILITY', 'Больше свободных'],
];

export default function CategoryPage({ title }) {
  const [params, setParams] = useSearchParams();
  const [categories, setCategories] = useState([]);
  const [points, setPoints] = useState([]);
  const [page, setPage] = useState(null);
  const [error, setError] = useState(null);
  const [text, setText] = useState(params.get('text') || '');
  const [maxRateInput, setMaxRateInput] = useState(params.get('maxRate') || '');

  const filter = {
    categoryId: params.get('id') || undefined,
    pointId: params.get('pointId') || undefined,
    start: params.get('start') || undefined,
    end: params.get('end') || undefined,
    maxRate: params.get('maxRate') || undefined,
    text: params.get('text') || undefined,
    onlyAvailable: params.get('onlyAvailable') === 'true',
    sort: params.get('sort') || 'PRICE_ASC',
    page: Number(params.get('page') || 0),
    size: 12,
  };
  const key = params.toString();

  useEffect(() => {
    api.categories().then(setCategories).catch(() => {});
    api.points().then(setPoints).catch(() => {});
  }, []);

  useEffect(() => {
    setMaxRateInput(params.get('maxRate') || '');
  }, [params.get('maxRate')]);

  useEffect(() => {
    const current = params.get('maxRate') || '';
    if (maxRateInput === current) return;
    const t = setTimeout(() => update({ maxRate: maxRateInput }), 450);
    return () => clearTimeout(t);
  }, [maxRateInput]);

  useEffect(() => {
    setPage(null);
    setError(null);
    api.models(filter).then(setPage).catch(setError);
  }, [key]);

  function update(changes) {
    const next = new URLSearchParams(params);
    Object.entries(changes).forEach(([k, v]) => {
      if (v === undefined || v === null || v === '' || v === false) next.delete(k);
      else next.set(k, v);
    });
    if (!('page' in changes)) next.delete('page');
    setParams(next);
  }

  const category = categories.find((c) => String(c.id) === String(filter.categoryId));
  const heading = title || category?.name || (filter.text ? `Поиск: «${filter.text}»` : 'Все вещи');
  const total = page?.page?.totalElements ?? page?.totalElements ?? page?.content?.length ?? 0;
  const totalPages = page?.page?.totalPages ?? page?.totalPages ?? 1;

  return (
    <>
      <Header active="catalog" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/">Каталог</Link>
          /
          <b>{heading}</b>
        </div>
        <div className="row ac g16">
          <h1>{heading}</h1>
          {page && (
            <span className="mute" style={{ fontSize: '18px', marginTop: '8px' }}>
              {total} {plural(total, 'модель', 'модели', 'моделей')}
            </span>
          )}
        </div>
        <div className="row g8 mt24" style={{ flexWrap: 'wrap' }}>
          <button type="button" className={!filter.categoryId ? 'chip on' : 'chip'} onClick={() => update({ id: '' })}>
            Все
          </button>
          {categories.map((c) => (
            <button type="button" key={c.id} className={String(c.id) === String(filter.categoryId) ? 'chip on' : 'chip'}
              onClick={() => update({ id: c.id })}>
              {c.name}
            </button>
          ))}
        </div>
        <div className="row g24 mt32">
          <div className="col g32 cat-sidebar" style={{ width: '282px', flex: 'none' }}>
            <form className="col g12" onSubmit={(e) => { e.preventDefault(); update({ text: text.trim() }); }}>
              <h4>Поиск</h4>
              <input className="inp s" value={text} onChange={(e) => setText(e.target.value)}
                placeholder="например, пылесос" />
            </form>
            <div className="hr" />
            <div className="col g12">
              <h4>Даты аренды</h4>
              <div className="col g8">
                <div>
                  <div className="xs mute" style={{ marginBottom: '4px' }}>Начало</div>
                  <input className="inp s" type="date" value={filter.start || ''}
                    onChange={(e) => update({ start: e.target.value })} />
                </div>
                <div>
                  <div className="xs mute" style={{ marginBottom: '4px' }}>Возврат</div>
                  <input className="inp s" type="date" min={filter.start || undefined} value={filter.end || ''}
                    onChange={(e) => update({ end: e.target.value })} />
                </div>
              </div>
              <label className="row ac g12 s" style={{ cursor: 'pointer' }}>
                <span className={filter.onlyAvailable ? 'check on' : 'check'}>{filter.onlyAvailable ? '✓' : ''}</span>
                <input type="checkbox" hidden checked={filter.onlyAvailable}
                  onChange={(e) => update({ onlyAvailable: e.target.checked ? 'true' : '' })} />
                Только свободные на эти даты
              </label>
            </div>
            <div className="hr" />
            <div className="col g12">
              <h4>Цена за сутки, ₽</h4>
              <input className="inp s" type="number" min="0" step="100" placeholder="до, например 1000" value={maxRateInput}
                onChange={(e) => setMaxRateInput(e.target.value)} />
            </div>
            <div className="hr" />
            <div className="col g12">
              <h4>Пункт выдачи</h4>
              <select className="inp s" value={filter.pointId || ''} onChange={(e) => update({ pointId: e.target.value })}>
                <option value="">Любой</option>
                {points.map((p) => <option key={p.pointId} value={p.pointId}>{p.name}</option>)}
              </select>
            </div>
          </div>
          <div className="f1">
            <div className="row ac jb">
              <span className="s mute">Сортировка</span>
              <select className="inp s" style={{ width: '240px' }} value={filter.sort}
                onChange={(e) => update({ sort: e.target.value })}>
                {SORTS.map(([v, l]) => <option key={v} value={v}>{l}</option>)}
              </select>
            </div>
            <ErrorBox error={error} />
            {!page && !error && <Loading />}
            {page && page.content.length === 0 && (
              <div className="fill pad24 mt24">
                <h3>Ничего не нашли</h3>
                <div className="s mute mt8">Попробуйте другие даты или уберите часть фильтров.</div>
              </div>
            )}
            <div className="grid3 mt24">
              {page?.content.map((m) => (
                <ModelCard key={m.id} model={m} category={category?.name} />
              ))}
            </div>
            {page && totalPages > 1 && (
              <div className="row ac g8 mt32">
                <button type="button" className="btn s2 sm" disabled={filter.page <= 0}
                  onClick={() => update({ page: filter.page - 1 })}>← Назад</button>
                <span className="s mute">Страница {filter.page + 1} из {totalPages}</span>
                <button type="button" className="btn s2 sm" disabled={filter.page + 1 >= totalPages}
                  onClick={() => update({ page: filter.page + 1 })}>Дальше →</button>
              </div>
            )}
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
