import { Link } from 'react-router-dom';
import AuthHeader from '../components/AuthHeader';
import Footer from '../components/Footer';

export default function SignupCodePage() {
  return (
    <>
      <AuthHeader />
      <div className="wrap row g48 mt48">
        <div style={{ width: '588px' }}>
          <div className="steps">
            <div className="st done">
              <div className="n">✓</div>
              Телефон
            </div>
            <div className="ln" />
            <div className="st on">
              <div className="n">2</div>
              Код
            </div>
            <div className="ln" />
            <div className="st">
              <div className="n">3</div>
              Имя и e-mail
            </div>
          </div>
          <h1 className="mt32">Введите код</h1>
          <p className="mute mt8">
            Отправили СМС на +7 900 123-45-67.{' '}
            <Link to="/signup-phone" style={{ textDecoration: 'underline', color: '#111111' }}>
              Изменить номер
            </Link>
          </p>
          <div className="row g12 mt32">
            <div className="inp" style={{ width: '64px', height: '72px', justifyContent: 'center', fontSize: '28px', fontWeight: '600' }}>
              4
            </div>
            <div className="inp" style={{ width: '64px', height: '72px', justifyContent: 'center', fontSize: '28px', fontWeight: '600' }}>
              8
            </div>
            <div className="inp" style={{ width: '64px', height: '72px', justifyContent: 'center', fontSize: '28px', fontWeight: '600' }}>
              2
            </div>
            <div className="inp" style={{ width: '64px', height: '72px', justifyContent: 'center', fontSize: '28px', fontWeight: '600' }}>
              1
            </div>
          </div>
          <div className="s mute mt16">Отправить код повторно через 0:45</div>
          <div className="alert mt24" style={{ borderStyle: 'dashed' }}>
            <div className="ic">!</div>
            <div className="s">
              <b>Если код неверный</b>
              , система сообщит об ошибке и предложит отправить новый код
            </div>
          </div>
          <Link className="btn p w" to="/signup-name" style={{ marginTop: '24px' }}>Подтвердить</Link>
        </div>
        <div className="fill pad32 f1" style={{ alignSelf: 'flex-start' }}>
          <h3>Зачем регистрироваться</h3>
          <div className="col g16 mt24">
            <div>
              <div className="b">Бронировать вещи</div>
              <div className="s mute mt4">Выбирайте даты и оплачивайте онлайн</div>
            </div>
            <div>
              <div className="b">Видеть свой залог</div>
              <div className="s mute mt4">Сколько заблокировано и когда вернется</div>
            </div>
            <div>
              <div className="b">Растить рейтинг</div>
              <div className="s mute mt4">Чем он выше, тем меньше залог и дольше срок аренды</div>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
