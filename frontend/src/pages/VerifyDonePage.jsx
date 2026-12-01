import { Link } from 'react-router-dom';
import AuthHeader from '../components/AuthHeader';
import Footer from '../components/Footer';

export default function VerifyDonePage() {
  return (
    <>
      <AuthHeader />
      <div className="wrap row g48 mt48">
        <div style={{ width: '588px' }}>
          <div className="ava" style={{ width: '64px', height: '64px', borderRadius: '32px', background: '#111111', color: '#FFFFFF', fontSize: '28px' }}>
            ✓
          </div>
          <h1 className="mt24">Личность подтверждена</h1>
          <p className="mute mt8" style={{ fontSize: '18px', lineHeight: '28px' }}>
            Теперь залог на 30% меньше, открыты все категории и доставка.
          </p>
          <div className="box pad24 mt32">
            <div className="row jb ac">
              <div>
                <div className="s mute">Уровень доверия</div>
                <div className="b mt4" style={{ fontSize: '24px' }}>Подтвержденный</div>
              </div>
              <div style={{ textAlign: 'right' }}>
                <div className="s mute">Рейтинг</div>
                <div className="b mt4" style={{ fontSize: '24px' }}>
                  70{' '}
                  <span className="s mute" style={{ fontWeight: '400' }}>+20</span>
                </div>
              </div>
            </div>
            <div className="prog mt16">
              <i style={{ width: '70%' }} />
            </div>
            <div className="xs mute mt8">
              До уровня «Надежный» 15 баллов: возвращайте вещи вовремя и без повреждений
            </div>
          </div>
          <div className="row g16 mt32">
            <Link className="btn p" to="/">Перейти в каталог</Link>
            <Link className="btn s2" to="/trust">Что дает уровень</Link>
          </div>
        </div>
        <div className="fill pad32 f1" style={{ alignSelf: 'flex-start' }}>
          <h3>Ваши условия</h3>
          <div className="col g12 mt24">
            <div className="kv">
              <span>Залог</span>
              <span className="num">−30%</span>
            </div>
            <div className="kv">
              <span>Срок аренды</span>
              <span className="num">до 7 дней</span>
            </div>
            <div className="kv">
              <span>Категории</span>
              <span className="num">все</span>
            </div>
            <div className="kv">
              <span>Доставка</span>
              <span className="num">доступна</span>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
