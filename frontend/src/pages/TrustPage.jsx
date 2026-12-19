import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { ErrorBox, Loading } from '../components/ModelCard';
import { api, dateTime } from '../api';

export default function TrustPage() {
  const [me, setMe] = useState(null);
  const [history, setHistory] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    api.myRating().then(setMe).catch(setError);
    api.myRatingHistory().then((p) => setHistory(p.content)).catch(() => setHistory([]));
  }, []);

  const lvl = me?.level;
  const progress = me && me.nextLevel
    ? Math.max(0, Math.min(100, ((me.rating - lvl.minRating) / (me.nextLevel.minRating - lvl.minRating)) * 100))
    : 100;

  return (
    <>
      <Header active="profile" />
      <div className="wrap pt32" style={{ maxWidth: '840px' }}>
        <Link className="s mute" to="/profile">‹ Профиль</Link>
        <h1 className="mt16">Рейтинг и уровень доверия</h1>
        <ErrorBox error={error} />
        {!me && !error && <Loading />}
        {me && (
          <>
            <div className="box pad24 mt24">
              <div className="row ac jb">
                <div>
                  <div className="s mute">Ваш рейтинг</div>
                  <div className="b" style={{ fontSize: '40px' }}>{me.rating}</div>
                </div>
                <div style={{ textAlign: 'right' }}>
                  <div className="s mute">Уровень</div>
                  <div className="b" style={{ fontSize: '22px' }}>{lvl?.name}</div>
                </div>
              </div>
              {me.nextLevel && (
                <>
                  <div className="prog mt16"><i style={{ width: `${progress}%` }} /></div>
                  <div className="s mute mt8">До уровня «{me.nextLevel.name}» — {me.pointsToNextLevel} баллов</div>
                </>
              )}
              {me.bookingBlocked && <div className="err mt16">Из-за низкого рейтинга бронирование временно недоступно</div>}
            </div>
            {lvl && (
              <div className="box pad24 mt24 col g12">
                <h3>Что дает уровень «{lvl.name}»</h3>
                <div className="kv"><span>Коэффициент залога</span><span>× {lvl.depositCoef}</span></div>
                <div className="kv"><span>Максимальный срок аренды</span><span>{lvl.maxDays} дн.</span></div>
                <div className="kv"><span>Аренд одновременно</span><span>{lvl.maxActiveRentals}</span></div>
                <div className="kv"><span>Доступный класс вещей</span><span>до {lvl.maxCostClass}</span></div>
                <div className="kv"><span>Скидка на аренду</span><span>{lvl.discountPercent}%</span></div>
              </div>
            )}
            <h3 className="mt40">История начислений</h3>
            <div className="col mt16">
              {history?.length === 0 && <div className="s mute">Пока пусто</div>}
              {history?.map((h) => (
                <div key={h.id} className="row jb pad16" style={{ borderBottom: '1px solid #EEEEEE' }}>
                  <div>
                    <div className="s">{h.comment || h.eventType}</div>
                    <div className="xs light mt4">{dateTime(h.createdAt)}</div>
                  </div>
                  <div className="b num">{h.delta > 0 ? `+${h.delta}` : h.delta}</div>
                </div>
              ))}
            </div>
          </>
        )}
      </div>
      <Footer />
    </>
  );
}
