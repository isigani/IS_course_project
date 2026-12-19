import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { ErrorBox, Loading } from '../components/ModelCard';
import { api } from '../api';

export default function HelpPointsPage() {
  const [points, setPoints] = useState(null);
  const [error, setError] = useState(null);
  useEffect(() => { api.points().then(setPoints).catch(setError); }, []);
  return (
    <>
      <Header active="help" />
      <div className="wrap pt32">
        <Link className="s mute" to="/help">‹ Помощь</Link>
        <h1 className="mt16">Пункты выдачи</h1>
        <ErrorBox error={error} />
        {!points && !error && <Loading />}
        <div className="row g24 mt24" style={{ flexWrap: 'wrap' }}>
          {points?.map((p) => (
            <Link key={p.pointId} to={`/category?pointId=${p.pointId}`} className="box pad24" style={{ width: '384px' }}>
              <h3>{p.name}</h3>
              <div className="s mute mt8">{p.address}</div>
              {p.workHours && <div className="s mt8">{p.workHours}</div>}
              <div className="xs light mt8">Свободно вещей: {p.freeCount}</div>
            </Link>
          ))}
        </div>
      </div>
      <Footer />
    </>
  );
}
