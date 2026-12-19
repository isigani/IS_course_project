import { Link } from 'react-router-dom';
import { rub } from '../api';
import Photo from './Photo';

export default function ModelCard({ model, category, width = 282 }) {
  return (
    <Link className="mcard" to={`/model?id=${model.id}`} style={{ width: `${width}px` }}>
      <Photo width={width} height={Math.round(width * 0.75)} src={model.photoUrl} label="фото" />
      <div className="col g4">
        <div className="row ac jb">
          <span className="xs mute">{category || model.costClass || ''}</span>
          {model.avgScore != null && (
            <span className="s">★ {Number(model.avgScore).toLocaleString('ru-RU', { maximumFractionDigits: 1 })}</span>
          )}
        </div>
        <div className="ttl">{model.name}</div>
      </div>
      <div className="col g4">
        <div className="row ac g8">
          <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">{rub(model.dailyRate)}</span>
          <span className="s mute">/ сутки</span>
        </div>
      </div>
      <div className={model.freeCount > 0 ? 'badge g' : 'badge'} style={{ alignSelf: 'flex-start' }}>
        {model.freeCount > 0 ? `Свободно: ${model.freeCount}` : 'Все заняты'}
      </div>
    </Link>
  );
}

export function Loading() {
  return <div className="s mute mt24">Загрузка…</div>;
}

export function ErrorBox({ error }) {
  if (!error) return null;
  return <div className="err mt24">{error.message || String(error)}</div>;
}
