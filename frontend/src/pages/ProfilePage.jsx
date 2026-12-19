import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import { api, date, initials, rub } from '../api';
import { useAuth } from '../auth';

const VERIFICATION = {
  NONE: 'не подтвержден',
  PENDING: 'на проверке',
  VERIFIED: 'подтвержден',
  REJECTED: 'отклонен',
};

export default function ProfilePage() {
  const { user, logout, isStaff } = useAuth();
  const navigate = useNavigate();
  const [rating, setRating] = useState(null);
  const [passport, setPassport] = useState(null);
  const [debt, setDebt] = useState(null);
  const [debtError, setDebtError] = useState(null);
  const [paying, setPaying] = useState(false);
  const [params] = useSearchParams();
  const paidPayment = params.get('payment');

  useEffect(() => {
    if (isStaff) return;
    api.myRating().then(setRating).catch(() => {});
    api.passport().then(setPassport).catch(() => {});
    api.debt().then(setDebt).catch(() => {});
  }, [isStaff]);

  useEffect(() => {
    if (isStaff || !paidPayment) return undefined;
    api.syncPayment(paidPayment).catch(() => {});
    const timer = setInterval(() => api.debt().then(setDebt).catch(() => {}), 5000);
    return () => clearInterval(timer);
  }, [isStaff, paidPayment]);

  async function payDebt() {
    setPaying(true);
    setDebtError(null);
    try {
      const res = await api.payDebt();
      navigate(`/checkout-pay?rental=${res.rentalId}&type=DEBT`);
    } catch (err) {
      setDebtError(err);
      setPaying(false);
    }
  }

  if (!user) return null;

  return (
    <>
      <Header active="profile" />
      <div className="wrap pt32">
        <div className="row ac g24">
          <div className="ava" style={{ width: '72px', height: '72px', fontSize: '28px' }}>{initials(user.fullName)}</div>
          <div className="f1">
            <h1>{user.fullName}</h1>
            <div className="s mute mt4">{user.email} · {user.phone}</div>
          </div>
          <button type="button" className="btn s2" onClick={() => { logout(); navigate('/'); }}>Выйти</button>
        </div>
        {isStaff && (
          <div className="row g12 mt24 wrapf">
            <Link to="/staff-issue" className="btn p sm">Панель сотрудника</Link>
            <Link to="/staff-items" className="btn s2 sm">Вещи и каталог</Link>
          </div>
        )}
        {!user.emailVerified && (
          <div className="alert mt24">
            <div className="ic">!</div>
            <div className="s f1">
              E-mail не подтвержден.{' '}
              <Link to="/signup-code" style={{ textDecoration: 'underline' }}>Ввести код из письма</Link>
            </div>
          </div>
        )}
        {!isStaff && debt && Number(debt.debt) > 0 && (
          <div className="alert mt24">
            <div className="ic">!</div>
            <div className="s f1">
              Задолженность <b>{rub(debt.debt)}</b>. Пока она не погашена, новые брони недоступны.
              {paidPayment && <div className="mt4">Оплата получена — долг спишется в течение минуты.</div>}
              {debtError && <div className="err mt4">{debtError.message}</div>}
            </div>
            <button type="button" className="btn p sm" disabled={paying} onClick={payDebt}>
              {debt.paymentPending ? 'Продолжить оплату' : 'Погасить'}
            </button>
          </div>
        )}
        {!isStaff && paidPayment && debt && Number(debt.debt) === 0 && (
          <div className="alert mt24"><div className="ic">✓</div><div className="s f1">Задолженность погашена.</div></div>
        )}
        <div className="row g24 mt32" style={{ flexWrap: 'wrap' }}>
          {!isStaff && (
            <Link to="/trust" className="box pad24" style={{ width: '384px' }}>
              <div className="s mute">Рейтинг и уровень доверия</div>
              {rating ? (
                <>
                  <div className="b mt8" style={{ fontSize: '28px' }}>{rating.rating}</div>
                  <div className="s mt4">Уровень «{rating.level?.name}»</div>
                  {rating.bookingBlocked && <div className="err mt12">Бронирование временно недоступно</div>}
                </>
              ) : <div className="s mute mt8">—</div>}
            </Link>
          )}
          {!isStaff && (
            <Link to="/profile-verify" className="box pad24" style={{ width: '384px' }}>
              <div className="s mute">Паспорт</div>
              <div className="b mt8">{passport?.passport || 'не указан'}</div>
              <div className="s mt4">Статус: {VERIFICATION[passport?.verification] || passport?.verification || '—'}</div>
            </Link>
          )}
          <div className="box pad24 col g12" style={{ width: '384px' }}>
            <div className="s mute">Аккаунт</div>
            <div className="kv"><span>Роль</span><span>{user.role}</span></div>
            <div className="kv"><span>С нами с</span><span>{date(user.createdAt, { day: 'numeric', month: 'long', year: 'numeric' })}</span></div>
          </div>
        </div>
        <div className="row g16 mt32" style={{ flexWrap: 'wrap' }}>
          {!isStaff && <Link className="btn s2" to="/rentals">Мои аренды</Link>}
          {!isStaff && <Link className="btn s2" to="/payments">Платежи</Link>}
          <Link className="btn s2" to="/notifications">Уведомления</Link>
          {isStaff && <Link className="btn p" to="/staff-issue">Рабочее место сотрудника</Link>}
        </div>
      </div>
      <Footer />
    </>
  );
}
