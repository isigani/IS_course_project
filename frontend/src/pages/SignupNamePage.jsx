import { Link } from 'react-router-dom';
import AuthHeader from '../components/AuthHeader';
import Footer from '../components/Footer';

export default function SignupNamePage() {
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
            <div className="st done">
              <div className="n">✓</div>
              Код
            </div>
            <div className="ln" />
            <div className="st on">
              <div className="n">3</div>
              Имя и e-mail
            </div>
          </div>
          <h1 className="mt32">Как к вам обращаться?</h1>
          <p className="mute mt8">Номер +7 900 123-45-67 подтвержден</p>
          <div className="col g16 mt32">
            <div>
              <div className="lbl">Имя</div>
              <div className="inp">Виктория</div>
            </div>
            <div>
              <div className="lbl">E-mail для чеков</div>
              <div className="inp">vika@mail.ru</div>
            </div>
            <div className="row ac g12 s">
              <div className="check on">✓</div>
              Присылать напоминания о доставке и возврате
            </div>
          </div>
          <Link className="btn p w" to="/signup-done" style={{ marginTop: '24px' }}>Создать аккаунт</Link>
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
