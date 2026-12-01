import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function CatalogScrolledPage() {
  return (
    <>
      <Header active="catalog" />
      <div className="wrap">
        <div className="row jb ac mt32">
          <h2>Категории</h2>
        </div>
        <div className="row g24 mt24">
          <Link to="/category" className="col g12" style={{ width: '220px' }}>
            <Photo width={220} height={160} label="фото категории" />
            <div>
              <h3>Уборка</h3>
              <div className="s mute mt8" style={{ height: '40px' }}>
                Моющие пылесосы, пароочистители, мойщики окон
              </div>
              <div className="xs light mt8">48 моделей</div>
            </div>
          </Link>
          <Link to="/category" className="col g12" style={{ width: '220px' }}>
            <Photo width={220} height={160} label="фото категории" />
            <div>
              <h3>Ремонт</h3>
              <div className="s mute mt8" style={{ height: '40px' }}>
                Перфораторы, плиткорезы, лазерные уровни
              </div>
              <div className="xs light mt8">63 модели</div>
            </div>
          </Link>
          <Link to="/category" className="col g12" style={{ width: '220px' }}>
            <Photo width={220} height={160} label="фото категории" />
            <div>
              <h3>Сад и дача</h3>
              <div className="s mute mt8" style={{ height: '40px' }}>
                Газонокосилки, культиваторы, триммеры
              </div>
              <div className="xs light mt8">37 моделей</div>
            </div>
          </Link>
          <Link to="/category" className="col g12" style={{ width: '220px' }}>
            <Photo width={220} height={160} label="фото категории" />
            <div>
              <h3>Развлечения</h3>
              <div className="s mute mt8" style={{ height: '40px' }}>Приставки, VR-шлемы, проекторы</div>
              <div className="xs light mt8">29 моделей</div>
            </div>
          </Link>
          <Link to="/category" className="col g12" style={{ width: '220px' }}>
            <Photo width={220} height={160} label="фото категории" />
            <div>
              <h3>Туризм</h3>
              <div className="s mute mt8" style={{ height: '40px' }}>Палатки, SUP-доски, автобоксы</div>
              <div className="xs light mt8">41 модель</div>
            </div>
          </Link>
        </div>
        <div className="row jb ac mt64">
          <h2>Популярное в октябре</h2>
          <Link className="s b" to="/category" style={{ textDecoration: 'underline' }}>Смотреть все</Link>
        </div>
        <div className="row g24 mt24">
          <Link className="mcard" to="/model">
            <Photo width={282} height={212} label="фото" />
            <div className="col g4">
              <div className="row ac jb">
                <span className="xs mute">Моющие пылесосы</span>
                <span className="s">
                  ★ 4,8{' '}
                  <span className="light">(126)</span>
                </span>
              </div>
              <div className="ttl">Моющий пылесос Karcher SE 4</div>
            </div>
            <div className="col g4">
              <div className="row ac g8">
                <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">500 ₽</span>
                <span className="s mute">/ сутки</span>
              </div>
              <div className="s mute num">Залог для вас 3 000 ₽</div>
            </div>
            <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
          </Link>
          <Link className="mcard" to="/model">
            <Photo width={282} height={212} label="фото" />
            <div className="col g4">
              <div className="row ac jb">
                <span className="xs mute">Перфораторы</span>
                <span className="s">
                  ★ 4,9{' '}
                  <span className="light">(318)</span>
                </span>
              </div>
              <div className="ttl">Перфоратор Bosch GBH 2-26 DRE</div>
            </div>
            <div className="col g4">
              <div className="row ac g8">
                <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">350 ₽</span>
                <span className="s mute">/ сутки</span>
              </div>
              <div className="s mute num">Залог для вас 2 100 ₽</div>
            </div>
            <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
          </Link>
          <Link className="mcard" to="/model">
            <Photo width={282} height={212} label="фото" />
            <div className="col g4">
              <div className="row ac jb">
                <span className="xs mute">Игровые приставки</span>
                <span className="s">
                  ★ 4,9{' '}
                  <span className="light">(210)</span>
                </span>
              </div>
              <div className="ttl">Sony PlayStation 5 Slim + 2 геймпада</div>
            </div>
            <div className="col g4">
              <div className="row ac g8">
                <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">700 ₽</span>
                <span className="s mute">/ сутки</span>
              </div>
              <div className="s mute num">Залог для вас 3 500 ₽</div>
            </div>
            <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
          </Link>
          <Link className="mcard" to="/model">
            <Photo width={282} height={212} label="фото" />
            <div className="col g4">
              <div className="row ac jb">
                <span className="xs mute">Пароочистители</span>
                <span className="s">
                  ★ 4,8{' '}
                  <span className="light">(97)</span>
                </span>
              </div>
              <div className="ttl">Пароочиститель Karcher SC 4 EasyFix</div>
            </div>
            <div className="col g4">
              <div className="row ac g8">
                <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">450 ₽</span>
                <span className="s mute">/ сутки</span>
              </div>
              <div className="s mute num">Залог для вас 2 800 ₽</div>
            </div>
            <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
          </Link>
        </div>
        <h2 className="mt64" id="how">Как это работает</h2>
        <div className="row g24 mt24">
          <div className="box pad24" style={{ width: '282px' }}>
            <div className="ava" style={{ background: '#111111', color: '#FFFFFF' }}>1</div>
            <h4 className="mt16">Выберите вещь и даты</h4>
            <div className="s mute mt8">Цена, залог и свободные дни видны сразу</div>
          </div>
          <div className="box pad24" style={{ width: '282px' }}>
            <div className="ava" style={{ background: '#111111', color: '#FFFFFF' }}>2</div>
            <h4 className="mt16">Получите</h4>
            <div className="s mute mt8">Курьером домой или в пункте выдачи по коду</div>
          </div>
          <div className="box pad24" style={{ width: '282px' }}>
            <div className="ava" style={{ background: '#111111', color: '#FFFFFF' }}>3</div>
            <h4 className="mt16">Пользуйтесь</h4>
            <div className="s mute mt8">К каждой вещи есть инструкция и видеогайд</div>
          </div>
          <div className="box pad24" style={{ width: '282px' }}>
            <div className="ava" style={{ background: '#111111', color: '#FFFFFF' }}>4</div>
            <h4 className="mt16">Верните или выкупите</h4>
            <div className="s mute mt8">После проверки залог вернется в течение 3 дней</div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
