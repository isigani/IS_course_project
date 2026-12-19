import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { ErrorBox, Loading } from '../components/ModelCard';
import Photo from '../components/Photo';
import { api, date, plural, rub } from '../api';

const SPB_ADDRESSES = [
  'Санкт-Петербург, Невский пр., 100',
  'Санкт-Петербург, ул. Бухарестская, 74',
  'Санкт-Петербург, Московский пр., 189',
  'Санкт-Петербург, Большой пр. П.С., 58',
  'Санкт-Петербург, Комендантский пр., 12',
  'Санкт-Петербург, пр. Просвещения, 45',
  'Санкт-Петербург, ул. Савушкина, 126',
  'Санкт-Петербург, Ленинский пр., 128',
];

export default function CheckoutReceivePage({ initialDelivery = 'PICKUP' }) {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const modelId = Number(params.get('model'));
  const pointId = Number(params.get('point'));
  const startDate = params.get('start');
  const endDate = params.get('end');

  const [model, setModel] = useState(null);
  const [delivery, setDelivery] = useState(initialDelivery);
  const [address, setAddress] = useState('');
  const [quote, setQuote] = useState(null);
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  const back = `/model?id=${modelId}&pointId=${pointId}&start=${startDate}&end=${endDate}`;

  useEffect(() => {
    if (!modelId) return;
    api.model(modelId, startDate, endDate).then(setModel).catch(setError);
  }, [modelId, startDate, endDate]);

  useEffect(() => {
    if (!modelId || !pointId || !startDate || !endDate) return;
    const deliveryAddress = delivery === 'COURIER' ? (address.trim() || null) : null;
    const delay = delivery === 'COURIER' ? 350 : 0;
    const timer = setTimeout(() => {
      setQuote(null);
      api.quote({ modelId, pointId, startDate, endDate, deliveryType: delivery, deliveryAddress })
        .then((q) => { setQuote(q); setError(null); })
        .catch(setError);
    }, delay);
    return () => clearTimeout(timer);
  }, [modelId, pointId, startDate, endDate, delivery, address]);

  async function submit() {
    if (delivery === 'COURIER' && !address.trim()) {
      setError(new Error('Укажите адрес доставки'));
      return;
    }
    setBusy(true);
    setError(null);
    try {
      const created = await api.book({
        modelId, pointId, startDate, endDate, deliveryType: delivery,
        deliveryAddress: delivery === 'COURIER' ? address.trim() : null,
      });
      navigate(`/checkout-pay?rental=${created.booking.id}`);
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  }

  if (!modelId || !startDate || !endDate) {
    return (
      <>
        <Header active="catalog" />
        <div className="wrap pt32">
          <h2>Сначала выберите вещь и даты</h2>
          <Link className="btn p mt24" to="/category">В каталог</Link>
        </div>
      </>
    );
  }

  const point = model?.points?.find((p) => p.pointId === pointId);

  return (
    <>
      <Header active="catalog" />
      <div className="wrap pt32">
        <Link className="s mute" to={back}>‹ Назад к модели</Link>
        <div className="row jb ac mt16">
          <h1>Оформление брони</h1>
          <div className="steps">
            <div className="st done"><div className="n">✓</div>Даты</div>
            <div className="ln" />
            <div className="st on"><div className="n">2</div>Получение</div>
            <div className="ln" />
            <div className="st"><div className="n">3</div>Оплата</div>
          </div>
        </div>
        <div className="row g48 mt32">
          <div className="f1 col g24">
            <div className="box pad24 row ac jb">
              <div>
                <div className="s mute">Даты аренды</div>
                <div className="b mt4" style={{ fontSize: '18px' }}>
                  {date(startDate, { day: 'numeric', month: 'long', weekday: 'short' })} –{' '}
                  {date(endDate, { day: 'numeric', month: 'long', weekday: 'short' })}
                  {quote && `, ${quote.days} ${plural(quote.days, 'сутки', 'суток', 'суток')}`}
                </div>
                <div className="s mute mt4">Вернуть до {date(endDate)}</div>
              </div>
              <Link className="btn t sm" to={back}>Изменить</Link>
            </div>
            <h3 className="mt8">Как получить вещь?</h3>
            <div className="row g16">
              <div className={delivery === 'COURIER' ? 'opt on f1' : 'opt f1'} onClick={() => setDelivery('COURIER')}>
                <div className={delivery === 'COURIER' ? 'radio on' : 'radio'} />
                <div>
                  <div className="b">Доставка курьером</div>
                  <div className="s mute mt4">Привезем по адресу, стоимость посчитаем сразу</div>
                </div>
              </div>
              <div className={delivery === 'PICKUP' ? 'opt on f1' : 'opt f1'} onClick={() => setDelivery('PICKUP')}>
                <div className={delivery === 'PICKUP' ? 'radio on' : 'radio'} />
                <div>
                  <div className="b">В пункте выдачи</div>
                  <div className="s mute mt4">Бесплатно · {point ? point.name : 'выбранный пункт'}</div>
                </div>
              </div>
            </div>
            {delivery === 'COURIER' ? (
              <div>
                <div className="lbl">Адрес доставки</div>
                <input className="inp" list="spb-addresses" maxLength={300} value={address}
                  onChange={(e) => setAddress(e.target.value)}
                  placeholder="Санкт-Петербург, улица, дом, квартира" />
                <datalist id="spb-addresses">
                  {SPB_ADDRESSES.map((a) => <option key={a} value={a} />)}
                </datalist>
                <div className="row g8 mt8" style={{ flexWrap: 'wrap' }}>
                  {SPB_ADDRESSES.slice(0, 4).map((a) => (
                    <button type="button" key={a} className={address === a ? 'chip on' : 'chip'}
                      style={{ height: '30px', fontSize: '12px' }}
                      onClick={() => setAddress(a)}>
                      {a.replace('Санкт-Петербург, ', '')}
                    </button>
                  ))}
                </div>
              </div>
            ) : point && (
              <div className="fill pad24">
                <div className="b">{point.name}</div>
                <div className="s mute mt4">{point.address}</div>
                {point.workHours && <div className="s mute mt4">Часы работы: {point.workHours}</div>}
                <div className="s mt8">Покажите код получения сотруднику — он появится после оплаты.</div>
              </div>
            )}
            <ErrorBox error={error} />
          </div>
          <div className="box pad24" style={{ width: '384px', alignSelf: 'flex-start', flex: 'none' }}>
            {!model && <Loading />}
            {model && (
              <div className="row g16 ac">
                <Photo width={72} height={72} src={model.photos?.[0]} />
                <div>
                  <div className="b">{model.name}</div>
                  <div className="s mute mt4">{date(startDate)} – {date(endDate)}</div>
                </div>
              </div>
            )}
            <div className="hr mt24" />
            {quote ? (
              <>
                <div className="col g12 mt24">
                  <div className="kv">
                    <span>Аренда, {rub(quote.dailyRate)} × {quote.days}</span>
                    <span className="num">{rub(quote.rentAmount)}</span>
                  </div>
                  {quote.discountPercent > 0 && (
                    <div className="kv"><span>Скидка за уровень доверия</span><span className="num">−{quote.discountPercent}%</span></div>
                  )}
                  {Number(quote.deliveryCost) > 0 && (
                    <div className="kv"><span>Доставка</span><span className="num">{rub(quote.deliveryCost)}</span></div>
                  )}
                  <div className="kv"><span>Залог</span><span className="num">{rub(quote.depositAmount)}</span></div>
                </div>
                <div className="hr mt16" />
                <div className="kv tot mt16"><span>Итого</span><span className="num">{rub(quote.total)}</span></div>
                <div className="xs mute mt8">
                  Залог {rub(quote.depositAmount)} вернем после проверки вещи.
                </div>
              </>
            ) : !error && <Loading />}
            <button type="button" className="btn p w mt24" disabled={busy || !quote} onClick={submit}>
              {busy ? 'Бронируем…' : 'Далее: оплата'}
            </button>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
