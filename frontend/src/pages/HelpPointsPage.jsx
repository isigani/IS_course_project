import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function HelpPointsPage() {
  return (
    <>
      <Header active="help" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/help">Помощь</Link>
          /
          <b>Пункты выдачи</b>
        </div>
        <h1>Пункты выдачи</h1>
        <p className="mute mt8">Забрать и вернуть вещь можно в любом пункте, не обязательно в том же</p>
        <div className="row g24 mt32">
          <div className="col g12" style={{ width: '480px' }}>
            <div className="box pad24">
              <h3>«Петроградская»</h3>
              <div className="mt8">Большой пр. П.С., 37</div>
              <div className="s mute mt4">ежедневно 10:00–22:00 · м. Петроградская, 5 минут пешком</div>
              <div className="s mt8">+7 812 409-11-22</div>
            </div>
            <div className="box pad24">
              <h3>«Ладожская»</h3>
              <div className="mt8">Заневский пр., 65</div>
              <div className="s mute mt4">ежедневно 10:00–22:00 · ТЦ «Заневский каскад», 1 этаж</div>
              <div className="s mt8">+7 812 409-11-22</div>
            </div>
            <div className="box pad24">
              <h3>«Московская»</h3>
              <div className="mt8">Московский пр., 186</div>
              <div className="s mute mt4">ежедневно 09:00–21:00 · м. Московская, выход к ул. Типанова</div>
              <div className="s mt8">+7 812 409-11-22</div>
            </div>
          </div>
          <Photo width={696} height={520} label="карта Санкт-Петербурга с пунктами" />
        </div>
      </div>
      <Footer />
    </>
  );
}
