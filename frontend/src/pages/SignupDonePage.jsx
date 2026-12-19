import { Link } from 'react-router-dom';
import AuthHeader from '../components/AuthHeader';
import Footer from '../components/Footer';
import { useAuth } from '../auth';

export default function SignupDonePage() {
  const { user } = useAuth();
  return (
    <>
      <AuthHeader />
      <div className="wrap mt48" style={{ maxWidth: '588px' }}>
        <div className="ava" style={{ background: '#111111', color: '#FFFFFF', width: '56px', height: '56px', fontSize: '24px' }}>✓</div>
        <h1 className="mt24">Готово, {user?.fullName?.split(' ')[0] || 'добро пожаловать'}!</h1>
        <p className="mute mt8">Аккаунт создан. Подтвердите паспорт — так залог будет меньше.</p>
        <div className="row g16 mt32">
          <Link className="btn p" to="/">Выбрать вещь</Link>
          <Link className="btn s2" to="/profile-verify">Указать паспорт</Link>
        </div>
      </div>
      <Footer />
    </>
  );
}
