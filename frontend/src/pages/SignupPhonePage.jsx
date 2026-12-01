import { Link } from 'react-router-dom';
import AuthHeader from '../components/AuthHeader';
import Footer from '../components/Footer';

export default function SignupPhonePage() {
  return (
    <>
      <AuthHeader />
      <div className="wrap row g48 mt48">
        <div style={{ width: '588px' }}>
          <div className="steps">
            <div className="st on">
              <div className="n">1</div>
              Телефон
            </div>
            <div className="ln" />
            <div className="st">
              <div className="n">2</div>
              Код
            </div>
            <div className="ln" />
            <div className="st">
              <div className="n">3</div>
              Имя и e-mail
            </div>
          </div>
          <h1 className="mt32">Регистрация</h1>
          <p className="mute mt8">Пришлем код в СМС, чтобы подтвердить номер</p>
          <div className="mt32">
            <div className="lbl">Номер телефона</div>
            <div className="inp" style={{ fontSize: '18px' }}>+7 900 123-45-67</div>
          </div>
          <Link className="btn p w" to="/signup-code" style={{ marginTop: '24px' }}>Получить код</Link>
          <div className="xs mute mt16">
            Нажимая «Получить код», вы соглашаетесь с{' '}
            <Link to="/help-article" style={{ textDecoration: 'underline' }}>условиями сервиса</Link>
            {' '}и обработкой персональных данных
          </div>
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
