import { useEffect, useState } from 'react';
import StaffHeader from '../components/StaffHeader';
import { ErrorBox, Loading } from '../components/ModelCard';
import { api, request } from '../api';
import { useAuth } from '../auth';

const STATUS = {
  READY: 'Готова к выдаче', RENTED: 'У клиента', INSPECTION: 'На осмотре', REPAIR: 'В ремонте',
  TRANSFER_RESERVED: 'Ждет перемещения', IN_TRANSIT: 'В пути', WRITTEN_OFF: 'Списана', SOLD: 'Выкуплена',
};

export default function StaffItemsPage() {
  const { user } = useAuth();
  const canManage = user?.role === 'ADMIN' || user?.role === 'MANAGER';

  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [categories, setCategories] = useState([]);
  const [modelsList, setModelsList] = useState([]);
  const [pointsList, setPointsList] = useState([]);
  const [filter, setFilter] = useState('');
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState('');
  const [panel, setPanel] = useState('');
  const [saving, setSaving] = useState(false);

  const [modelForm, setModelForm] = useState({
    categoryId: '', name: '', description: '', dailyRate: '', baseDeposit: '',
    costClass: 'A', buyoutAllowed: true, photoUrl: '',
  });
  const [unitForm, setUnitForm] = useState({
    modelId: '', pointId: '', inventoryNumber: '', buyoutPrice: '',
  });

  function loadRefs() {
    api.categories().then((list) => {
      setCategories(list || []);
      if (list?.length) setModelForm((f) => (f.categoryId ? f : { ...f, categoryId: String(list[0].id) }));
    }).catch(() => {});
    request('GET', '/api/models', { params: { size: 200 } }).then((p) => {
      const list = p?.content || [];
      setModelsList(list);
      if (list.length) setUnitForm((f) => (f.modelId ? f : { ...f, modelId: String(list[0].id) }));
    }).catch(() => {
      api.models({ size: 200 }).then((p) => {
        const list = p?.content || [];
        setModelsList(list);
        if (list.length) setUnitForm((f) => (f.modelId ? f : { ...f, modelId: String(list[0].id) }));
      }).catch(() => {});
    });
    api.points().then((list) => {
      setPointsList(list || []);
      if (list?.length) setUnitForm((f) => (f.pointId ? f : { ...f, pointId: String(list[0].pointId) }));
    }).catch(() => {});
  }

  function loadUnits(p = page) {
    setData(null);
    request('GET', '/api/units', { params: { page: p, size: 50, sort: 'inventoryNumber' } })
      .then(setData).catch(setError);
  }

  useEffect(() => {
    loadRefs();
  }, []);

  useEffect(() => {
    loadUnits(page);
  }, [page]);

  async function submitModel(e) {
    e.preventDefault();
    setSaving(true);
    setError(null);
    setSuccess('');
    try {
      const created = await request('POST', '/api/models', {
        body: {
          categoryId: Number(modelForm.categoryId),
          name: modelForm.name.trim(),
          description: modelForm.description.trim() || null,
          specs: {},
          dailyRate: Number(modelForm.dailyRate),
          baseDeposit: Number(modelForm.baseDeposit),
          costClass: modelForm.costClass,
          buyoutAllowed: modelForm.buyoutAllowed,
          published: true,
        },
      });
      if (modelForm.photoUrl.trim()) {
        await request('POST', '/api/model-photos', {
          body: { modelId: created.id, url: modelForm.photoUrl.trim(), sortOrder: 1 },
        });
      }
      setModelForm((f) => ({ ...f, name: '', description: '', dailyRate: '', baseDeposit: '', photoUrl: '' }));
      setUnitForm((f) => ({ ...f, modelId: String(created.id) }));
      setSuccess(`Модель «${created.name}» добавлена. Теперь можно добавить экземпляр в пункт выдачи.`);
      setPanel('unit');
      loadRefs();
    } catch (err) {
      setError(err);
    } finally {
      setSaving(false);
    }
  }

  async function submitUnit(e) {
    e.preventDefault();
    setSaving(true);
    setError(null);
    setSuccess('');
    try {
      const created = await request('POST', '/api/units', {
        body: {
          modelId: Number(unitForm.modelId),
          pointId: Number(unitForm.pointId),
          inventoryNumber: unitForm.inventoryNumber.trim(),
          status: 'READY',
          buyoutPrice: unitForm.buyoutPrice ? Number(unitForm.buyoutPrice) : null,
        },
      });
      setUnitForm((f) => ({ ...f, inventoryNumber: '', buyoutPrice: '' }));
      setSuccess(`Экземпляр ${created.inventoryNumber} добавлен в пункт и готов к выдаче.`);
      setPanel('');
      loadUnits(page);
    } catch (err) {
      setError(err);
    } finally {
      setSaving(false);
    }
  }

  const models = Object.fromEntries(modelsList.map((m) => [m.id, m.name]));
  const points = Object.fromEntries(pointsList.map((p) => [p.pointId, p.name]));
  const rows = data?.content.filter((u) => !filter || u.status === filter) || [];
  const totalPages = data?.page?.totalPages ?? data?.totalPages ?? 1;

  return (
    <>
      <StaffHeader active="items" />
      <div className="wrap pt32">
        <div className="row jb ac g16 wrapf">
          <h1>Вещи пункта</h1>
          <div className="row ac g12 wrapf">
            {canManage && (
              <>
                <button type="button" className={panel === 'model' ? 'btn p sm' : 'btn s2 sm'}
                  onClick={() => { setPanel(panel === 'model' ? '' : 'model'); setError(null); }}>
                  + Модель
                </button>
                <button type="button" className={panel === 'unit' ? 'btn p sm' : 'btn s2 sm'}
                  onClick={() => { setPanel(panel === 'unit' ? '' : 'unit'); setError(null); }}>
                  + Экземпляр
                </button>
              </>
            )}
            <select className="inp s" style={{ width: '220px' }} value={filter} onChange={(e) => setFilter(e.target.value)}>
              <option value="">Все статусы</option>
              {Object.entries(STATUS).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
            </select>
          </div>
        </div>

        <ErrorBox error={error} />
        {success && <div className="ok mt16">{success}</div>}

        {canManage && panel === 'model' && (
          <form className="box pad24 col g16 mt24" onSubmit={submitModel} style={{ maxWidth: '640px' }}>
            <h3>Новая модель оборудования</h3>
            <div className="row g16">
              <div className="col f1">
                <div className="lbl">Категория</div>
                <select className="inp s" required value={modelForm.categoryId}
                  onChange={(e) => setModelForm({ ...modelForm, categoryId: e.target.value })}>
                  {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
              </div>
              <div className="col f1">
                <div className="lbl">Класс стоимости</div>
                <select className="inp s" value={modelForm.costClass}
                  onChange={(e) => setModelForm({ ...modelForm, costClass: e.target.value })}>
                  <option value="A">A — базовый</option>
                  <option value="B">B — дорогой (нужен паспорт)</option>
                  <option value="C">C — премиум (нужен паспорт)</option>
                </select>
              </div>
            </div>
            <div className="col">
              <div className="lbl">Название модели</div>
              <input className="inp s" required maxLength={150} placeholder="Например, Насос электрический Intex"
                value={modelForm.name} onChange={(e) => setModelForm({ ...modelForm, name: e.target.value })} />
            </div>
            <div className="col">
              <div className="lbl">Описание</div>
              <textarea className="ta s" placeholder="Подробное описание и комплектация"
                value={modelForm.description} onChange={(e) => setModelForm({ ...modelForm, description: e.target.value })} />
            </div>
            <div className="row g16">
              <div className="col f1">
                <div className="lbl">Цена за сутки, ₽</div>
                <input className="inp s" type="number" min="1" step="1" required placeholder="450"
                  value={modelForm.dailyRate} onChange={(e) => setModelForm({ ...modelForm, dailyRate: e.target.value })} />
              </div>
              <div className="col f1">
                <div className="lbl">Базовый залог, ₽</div>
                <input className="inp s" type="number" min="1" step="1" required placeholder="3000"
                  value={modelForm.baseDeposit} onChange={(e) => setModelForm({ ...modelForm, baseDeposit: e.target.value })} />
              </div>
            </div>
            <div className="col">
              <div className="lbl">URL фото (необязательно)</div>
              <input className="inp s" type="url" placeholder="https://..."
                value={modelForm.photoUrl} onChange={(e) => setModelForm({ ...modelForm, photoUrl: e.target.value })} />
            </div>
            <label className="row ac g12 s" style={{ cursor: 'pointer' }}>
              <span className={modelForm.buyoutAllowed ? 'check on' : 'check'}>{modelForm.buyoutAllowed ? '✓' : ''}</span>
              <input type="checkbox" hidden checked={modelForm.buyoutAllowed}
                onChange={(e) => setModelForm({ ...modelForm, buyoutAllowed: e.target.checked })} />
              Разрешить выкуп вещи клиентом
            </label>
            <div className="row g12">
              <button type="submit" className="btn p sm" disabled={saving}>{saving ? 'Сохраняем...' : 'Создать модель'}</button>
              <button type="button" className="btn s2 sm" onClick={() => setPanel('')}>Отмена</button>
            </div>
          </form>
        )}

        {canManage && panel === 'unit' && (
          <form className="box pad24 col g16 mt24" onSubmit={submitUnit} style={{ maxWidth: '640px' }}>
            <h3>Новый экземпляр в пункт выдачи</h3>
            <div className="col">
              <div className="lbl">Модель</div>
              <select className="inp s" required value={unitForm.modelId}
                onChange={(e) => setUnitForm({ ...unitForm, modelId: e.target.value })}>
                {modelsList.map((m) => <option key={m.id} value={m.id}>{m.name}</option>)}
              </select>
            </div>
            <div className="row g16">
              <div className="col f1">
                <div className="lbl">Пункт выдачи</div>
                <select className="inp s" required value={unitForm.pointId}
                  onChange={(e) => setUnitForm({ ...unitForm, pointId: e.target.value })}>
                  {pointsList.map((p) => <option key={p.pointId} value={p.pointId}>{p.name}</option>)}
                </select>
              </div>
              <div className="col f1">
                <div className="lbl">Инвентарный номер</div>
                <input className="inp s" required maxLength={30} placeholder="SH-2026-101"
                  value={unitForm.inventoryNumber} onChange={(e) => setUnitForm({ ...unitForm, inventoryNumber: e.target.value })} />
              </div>
            </div>
            <div className="col">
              <div className="lbl">Цена выкупа, ₽ (необязательно)</div>
              <input className="inp s" type="number" min="1" step="1" placeholder="12000"
                value={unitForm.buyoutPrice} onChange={(e) => setUnitForm({ ...unitForm, buyoutPrice: e.target.value })} />
            </div>
            <div className="row g12">
              <button type="submit" className="btn p sm" disabled={saving}>{saving ? 'Сохраняем...' : 'Добавить экземпляр'}</button>
              <button type="button" className="btn s2 sm" onClick={() => setPanel('')}>Отмена</button>
            </div>
          </form>
        )}

        {!data && !error && <Loading />}
        {data && (
          <table className="tbl mt24" style={{ width: '100%' }}>
            <thead>
              <tr><th style={{ textAlign: 'left' }}>Инв. номер</th><th style={{ textAlign: 'left' }}>Модель</th><th style={{ textAlign: 'left' }}>Пункт</th><th style={{ textAlign: 'left' }}>Статус</th></tr>
            </thead>
            <tbody>
              {rows.map((u) => (
                <tr key={u.id}>
                  <td>{u.inventoryNumber}</td>
                  <td>{models[u.modelId] || `#${u.modelId}`}</td>
                  <td>{points[u.pointId] || `#${u.pointId}`}</td>
                  <td>{STATUS[u.status] || u.status}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
        {data && totalPages > 1 && (
          <div className="row ac g8 mt24">
            <button type="button" className="btn s2 sm" disabled={page <= 0} onClick={() => setPage(page - 1)}>← Назад</button>
            <span className="s mute">Страница {page + 1} из {totalPages}</span>
            <button type="button" className="btn s2 sm" disabled={page + 1 >= totalPages} onClick={() => setPage(page + 1)}>Дальше →</button>
          </div>
        )}
      </div>
    </>
  );
}
