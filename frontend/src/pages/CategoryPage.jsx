import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function CategoryPage() {
  return (
    <>
      <Header active="catalog" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/">Каталог</Link>
          /
          <Link to="/">Уборка</Link>
          /
          <b>Моющие пылесосы</b>
        </div>
        <div className="row ac g16">
          <h1>Моющие пылесосы</h1>
          <span className="mute" style={{ fontSize: '18px', marginTop: '8px' }}>12 моделей</span>
        </div>
        <div className="row g8 mt24">
          <Link className="chip on" to="/category">Моющие пылесосы</Link>
          <Link className="chip" to="/category">Пароочистители</Link>
          <Link className="chip" to="/category">Мойщики окон</Link>
          <Link className="chip" to="/category">Ковровые машины</Link>
        </div>
        <div className="row g24 mt32">
          <div className="col g32" style={{ width: '282px' }}>
            <div className="col g12">
              <h4>Подкатегория</h4>
              <div className="row ac g12 s">
                <div className="check on">✓</div>
                <span className="f1">Моющие пылесосы</span>
                <span className="light">12</span>
              </div>
              <div className="row ac g12 s">
                <div className="check" />
                <span className="f1">Пароочистители</span>
                <span className="light">9</span>
              </div>
              <div className="row ac g12 s">
                <div className="check" />
                <span className="f1">Мойщики окон</span>
                <span className="light">6</span>
              </div>
              <div className="row ac g12 s">
                <div className="check" />
                <span className="f1">Ковровые машины</span>
                <span className="light">4</span>
              </div>
            </div>
            <div className="hr" />
            <div className="col g12">
              <h4>Даты аренды</h4>
              <div className="inp s">17 – 19 октября</div>
              <div className="row ac g12 s">
                <div className="check on">✓</div>
                Только свободные на эти даты
              </div>
            </div>
            <div className="hr" />
            <div className="col g12">
              <h4>Цена за сутки, ₽</h4>
              <div className="row g8">
                <div className="inp s f1">от 300</div>
                <div className="inp s f1">до 900</div>
              </div>
            </div>
            <div className="col g12">
              <h4>Залог для вас, ₽</h4>
              <div className="row g8">
                <div className="inp s f1">от 0</div>
                <div className="inp s f1 ph2">до</div>
              </div>
            </div>
            <div className="hr" />
            <div className="col g12">
              <h4>Получение</h4>
              <div className="row ac g12 s">
                <div className="check" />
                <span className="f1">Доставка курьером</span>
              </div>
              <div className="row ac g12 s">
                <div className="check" />
                <span className="f1">В пункте выдачи</span>
              </div>
            </div>
            <div className="col g12">
              <h4>Дополнительно</h4>
              <div className="row ac g12 s">
                <div className="check" />
                <span className="f1">Доступно для моего уровня доверия</span>
              </div>
              <div className="row ac g12 s">
                <div className="check" />
                <span className="f1">Можно выкупить</span>
              </div>
            </div>
            <a className="btn s2 w" href="#">Сбросить фильтры</a>
          </div>
          <div className="f1">
            <div className="row jb ac">
              <span className="s mute">Свободны 17–19 октября: 6 из 12</span>
              <div className="row ac g8 s">
                <span className="mute">Сортировка:</span>
                <div className="inp s" style={{ height: '40px' }}>Сначала популярные ⌄</div>
              </div>
            </div>
            <div className="row wrapf g24 mt24" style={{ rowGap: '40px' }}>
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
                    <span className="xs mute">Моющие пылесосы</span>
                    <span className="s">
                      ★ 4,7{' '}
                      <span className="light">(89)</span>
                    </span>
                  </div>
                  <div className="ttl">Моющий пылесос Thomas Twin XT</div>
                </div>
                <div className="col g4">
                  <div className="row ac g8">
                    <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">450 ₽</span>
                    <span className="s mute">/ сутки</span>
                  </div>
                  <div className="s mute num">Залог для вас 2 240 ₽</div>
                </div>
                <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
              </Link>
              <Link className="mcard" to="/model">
                <Photo width={282} height={212} label="фото" />
                <div className="col g4">
                  <div className="row ac jb">
                    <span className="xs mute">Моющие пылесосы</span>
                    <span className="s">
                      ★ 4,8{' '}
                      <span className="light">(52)</span>
                    </span>
                  </div>
                  <div className="ttl">Моющий пылесос Thomas Aqua+ Multi Clean X10</div>
                </div>
                <div className="col g4">
                  <div className="row ac g8">
                    <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">550 ₽</span>
                    <span className="s mute">/ сутки</span>
                  </div>
                  <div className="s mute num">Залог для вас 3 220 ₽</div>
                </div>
                <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
              </Link>
              <Link className="mcard" to="/model">
                <Photo width={282} height={212} label="фото" />
                <div className="col g4">
                  <div className="row ac jb">
                    <span className="xs mute">Моющие пылесосы</span>
                    <span className="s">
                      ★ 4,6{' '}
                      <span className="light">(64)</span>
                    </span>
                  </div>
                  <div className="ttl">Пятновыводитель Bissell SpotClean Pro</div>
                </div>
                <div className="col g4">
                  <div className="row ac g8">
                    <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">400 ₽</span>
                    <span className="s mute">/ сутки</span>
                  </div>
                  <div className="s mute num">Залог для вас 2 030 ₽</div>
                </div>
                <div className="badge g" style={{ alignSelf: 'flex-start' }}>Свободна сегодня</div>
              </Link>
              <Link className="mcard" to="/model">
                <Photo width={282} height={212} label="фото" />
                <div className="col g4">
                  <div className="row ac jb">
                    <span className="xs mute">Моющие пылесосы</span>
                    <span className="s">
                      ★ 4,4{' '}
                      <span className="light">(37)</span>
                    </span>
                  </div>
                  <div className="ttl">Моющий пылесос Zelmer Aquawelt 919</div>
                </div>
                <div className="col g4">
                  <div className="row ac g8">
                    <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">350 ₽</span>
                    <span className="s mute">/ сутки</span>
                  </div>
                  <div className="s mute num">Залог для вас 1 750 ₽</div>
                </div>
                <div className="badge" style={{ alignSelf: 'flex-start' }}>Свободна с 16 октября</div>
              </Link>
              <Link className="mcard" to="/model">
                <Photo width={282} height={212} label="фото" />
                <div className="col g4">
                  <div className="row ac jb">
                    <span className="xs mute">Моющие пылесосы</span>
                    <span className="s">
                      ★ 4,9{' '}
                      <span className="light">(41)</span>
                    </span>
                  </div>
                  <div className="ttl">Моющий пылесос Karcher Puzzi 10/1, профессиональный</div>
                </div>
                <div className="col g4">
                  <div className="row ac g8">
                    <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">900 ₽</span>
                    <span className="s mute">/ сутки</span>
                  </div>
                  <div className="s mute num">Залог для вас 6 300 ₽</div>
                </div>
                <div className="badge g" style={{ alignSelf: 'flex-start' }}>Нужен уровень «Надежный»</div>
              </Link>
            </div>
            <div className="row ac g8 mt48" style={{ justifyContent: 'center' }}>
              <span className="chip on">1</span>
              <span className="chip">2</span>
              <span className="s mute" style={{ marginLeft: '8px' }}>Показано 6 из 12</span>
            </div>
          </div>
        </div>
      </div>
      <Footer />
    </>
  );
}
