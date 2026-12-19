import { useEffect, useState } from 'react';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { ErrorBox, Loading } from '../components/ModelCard';
import { api, dateTime } from '../api';

export default function NotificationsPage() {
  const [items, setItems] = useState(null);
  const [error, setError] = useState(null);

  const load = () => api.notifications().then((p) => setItems(p.content)).catch(setError);
  useEffect(() => { load(); }, []);

  async function read(n) {
    if (n.readAt) return;
    await api.readNotification(n.id).catch(() => {});
    load();
  }

  async function readAll() {
    await api.readAll().catch(setError);
    load();
  }

  const unread = items?.filter((n) => !n.readAt).length ?? 0;

  return (
    <>
      <Header />
      <div className="wrap pt32" style={{ maxWidth: '840px' }}>
        <div className="row jb ac">
          <h1>Уведомления</h1>
          {unread > 0 && <button type="button" className="btn t" onClick={readAll}>Прочитать все ({unread})</button>}
        </div>
        <ErrorBox error={error} />
        {!items && !error && <Loading />}
        {items?.length === 0 && <div className="fill pad24 mt24 s mute">Уведомлений пока нет</div>}
        <div className="col mt24">
          {items?.map((n) => (
            <div key={n.id} onClick={() => read(n)} className="row g16 pad16"
              style={{ borderBottom: '1px solid #EEEEEE', cursor: n.readAt ? 'default' : 'pointer' }}>
              <div style={{ width: '10px', paddingTop: '8px' }}>
                {!n.readAt && <i style={{ display: 'block', width: '8px', height: '8px', borderRadius: '4px', background: '#111111' }} />}
              </div>
              <div className="f1">
                <div className="row jb">
                  <span className={n.readAt ? '' : 'b'}>{n.title}</span>
                  <span className="xs light">{dateTime(n.createdAt)}</span>
                </div>
                <div className="s mute mt4" style={{ whiteSpace: 'pre-line' }}>{n.body}</div>
              </div>
            </div>
          ))}
        </div>
      </div>
      <Footer />
    </>
  );
}
