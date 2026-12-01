import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function SearchPage() {
  return (
    <>
      <Header active="catalog" />
      <div className="wrap">
        <div className="row ac g12 mt32" style={{ height: '56px', border: '1.5px solid #111111', borderRadius: '10px', padding: '0 8px 0 20px' }}>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#777777" strokeWidth="2">
            <circle cx="11" cy="11" r="7" />
            <line x1="16.5" y1="16.5" x2="21" y2="21" />
          </svg>
          <span className="f1" style={{ fontSize: '17px' }}>отмыть диван</span>
          <span className="mute s">✕</span>
          <span className="btn p sm">Найти</span>
        </div>
        <div className="row ac g16 mt32">
          <h1>Нашли 7 моделей</h1>
          <span className="mute" style={{ fontSize: '18px', marginTop: '8px' }}>
            по задаче «отмыть диван»
          </span>
        </div>
        <div className="row g8 mt16 ac">
          <span className="s mute">Уточнить:</span>
          <a className="chip on" href="#">Все</a>
          <Link className="chip" to="/category">Моющие пылесосы · 4</Link>
          <Link className="chip" to="/category">Пароочистители · 3</Link>
          <div className="f1" />
          <div className="inp s" style={{ height: '40px' }}>Даты: 17 – 19 октября</div>
          <div className="inp s" style={{ height: '40px' }}>По оценке ⌄</div>
        </div>
        <h3 className="mt40">
          Моющие пылесосы{' '}
          <span className="mute" style={{ fontWeight: '400' }}>· чистят обивку водой с моющим средством</span>
        </h3>
        <div className="row g24 mt16">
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
        </div>
        <h3 className="mt48">
          Пароочистители{' '}
          <span className="mute" style={{ fontWeight: '400' }}>· освежают ткань паром без химии</span>
        </h3>
        <div className="row g24 mt16">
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
          <Link className="mcard" to="/model">
            <Photo width={282} height={212} label="фото" />
            <div className="col g4">
              <div className="row ac jb">
                <span className="xs mute">Пароочистители</span>
                <span className="s">
                  ★ 4,5{' '}
                  <span className="light">(44)</span>
                </span>
              </div>
              <div className="ttl">Пароочиститель Karcher SC 2 Deluxe</div>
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
                <span className="xs mute">Пароочистители</span>
                <span className="s">
                  ★ 4,3{' '}
                  <span className="light">(18)</span>
                </span>
              </div>
              <div className="ttl">Отпариватель-пароочиститель Polaris PSS 7510K</div>
            </div>
            <div className="col g4">
              <div className="row ac g8">
                <span style={{ fontSize: '20px', fontWeight: '700' }} className="num">300 ₽</span>
                <span className="s mute">/ сутки</span>
              </div>
              <div className="s mute num">Залог для вас 1 400 ₽</div>
            </div>
            <div className="badge" style={{ alignSelf: 'flex-start' }}>Свободна с 15 октября</div>
          </Link>
        </div>
        <div className="fill pad24 mt48 row ac jb">
          <div>
            <h4>Не нашли подходящее?</h4>
            <div className="s mute mt4">
              Похожие задачи: почистить ковер, убрать после ремонта, почистить салон машины
            </div>
          </div>
          <Link className="btn s2" to="/">Все категории</Link>
        </div>
      </div>
      <Footer />
    </>
  );
}
