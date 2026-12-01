import { Link } from 'react-router-dom';
import Footer from '../components/Footer';
import Header from '../components/Header';
import Photo from '../components/Photo';

export default function ModelBusyPage() {
  return (
    <>
      <Header active="catalog" />
      <div className="wrap">
        <div className="crumbs">
          <Link to="/">Каталог</Link>
          /
          <Link to="/">Уборка</Link>
          /
          <Link to="/category">Моющие пылесосы</Link>
          /
          <b>Karcher SE 4</b>
        </div>
        <div className="row g48">
          <div style={{ width: '696px' }}>
            <div className="row g16">
              <div className="col g12">
                <Photo width={96} height={96} />
                <Photo width={96} height={96} />
                <Photo width={96} height={96} />
                <Photo width={96} height={96} label="видео" />
              </div>
              <Photo width={584} height={420} label="основное фото" />
            </div>
            <div className="row g8 mt32">
              <a className="chip on" href="#about">Описание</a>
              <a className="chip" href="#spec">Характеристики</a>
              <a className="chip" href="#kit">Комплектация</a>
              <a className="chip" href="#guide">Инструкция</a>
              <a className="chip" href="#buy">Выкуп</a>
              <a className="chip" href="#reviews">Оценки · 126</a>
            </div>
            <h2 className="mt32" id="about">Описание</h2>
            <p className="mt16" style={{ maxWidth: '640px' }}>
              Моющий пылесос для чистки мягкой мебели, ковров, матрасов и салона машины. Распыляет воду с моющим средством и сразу всасывает ее вместе с грязью. Подходит для пятен от кофе, вина и следов от лап. Можно пылесосить и в сухом режиме.
            </p>
            <div className="row g8 mt16">
              <span className="badge g">отмыть диван</span>
              <span className="badge g">почистить ковер</span>
              <span className="badge g">почистить салон машины</span>
            </div>
            <h3 className="mt40" id="spec">Характеристики</h3>
            <div className="col g12 mt16" style={{ maxWidth: '640px' }}>
              <div className="kv">
                <span>Режимы</span>
                <span>влажная чистка, сухая уборка</span>
              </div>
              <div className="hr" />
              <div className="kv">
                <span>Бак для чистой воды</span>
                <span>4 л</span>
              </div>
              <div className="hr" />
              <div className="kv">
                <span>Бак для грязной воды</span>
                <span>4 л</span>
              </div>
              <div className="hr" />
              <div className="kv">
                <span>Мощность</span>
                <span>1 000 Вт</span>
              </div>
              <div className="hr" />
              <div className="kv">
                <span>Длина кабеля</span>
                <span>7,5 м</span>
              </div>
              <div className="hr" />
              <div className="kv">
                <span>Вес</span>
                <span>7,5 кг</span>
              </div>
              <div className="hr" />
            </div>
            <h3 className="mt40" id="kit">Комплектация</h3>
            <ul className="mt16" style={{ paddingLeft: '20px', lineHeight: '28px' }}>
              <li>Пылесос, шланг с ручкой, 2 удлинительные трубки</li>
              <li>Насадка для мебели, щелевая насадка, насадка для пола</li>
              <li>Моющее средство RM 519, 0,5 л (хватает на 1 диван и 1 ковер)</li>
            </ul>
            <h3 className="mt40" id="guide">Инструкция и видеогайд</h3>
            <div className="row g24 mt16">
              <Photo width={336} height={190} label="видео · 6 мин" />
              <div className="col g8 f1">
                <h4>Как отмыть диван за 40 минут</h4>
                <div className="s mute">
                  Пошаговая инструкция: как развести средство, в каком порядке чистить и как быстро высушить обивку.
                </div>
                <a className="s b mt8" href="#" style={{ textDecoration: 'underline' }}>Инструкция в PDF</a>
              </div>
            </div>
            <div className="fill pad24 mt40" id="buy">
              <h3>Можно выкупить</h3>
              <p className="s mute mt8">
                Понравится, оставьте пылесос себе. Половина оплаченной аренды зачтется в цену, а залог можно зачесть в оплату. Цена с учетом износа сейчас от 14 200 ₽ (новый в магазине 21 990 ₽).
              </p>
            </div>
            <div className="row jb ac mt40" id="reviews">
              <h3>Оценки и отзывы</h3>
              <span className="s">
                <b style={{ fontSize: '20px' }}>★ 4,8</b>
                {' '}
                <span className="mute">· 126 оценок</span>
              </span>
            </div>
            <div className="col g24 mt16">
              <div className="col g8">
                <div className="row ac g12">
                  <div className="ava">А</div>
                  <div>
                    <div className="b s">Анна</div>
                    <div className="xs light">10 октября</div>
                  </div>
                  <span className="stars" style={{ marginLeft: 'auto', fontSize: '15px' }}>★★★★★</span>
                </div>
                <p className="s">
                  Отмыла светлый диван после кота, пятна от кофе тоже ушли. Привезли чистым, в комплекте было средство.
                </p>
              </div>
              <div className="hr" />
              <div className="col g8">
                <div className="row ac g12">
                  <div className="ava">И</div>
                  <div>
                    <div className="b s">Игорь</div>
                    <div className="xs light">2 октября</div>
                  </div>
                  <span className="stars" style={{ marginLeft: 'auto', fontSize: '15px' }}>★★★★☆</span>
                </div>
                <p className="s">Хорошо чистит ковер, но тяжеловат. Шланг коротковат для лестницы.</p>
              </div>
            </div>
          </div>
          <div className="f1">
            <div className="row ac jb">
              <span className="xs mute">Моющие пылесосы</span>
              <span className="s">
                ★ 4,8{' '}
                <span className="light">(126)</span>
              </span>
            </div>
            <h1 className="mt8" style={{ fontSize: '32px', lineHeight: '40px' }}>
              Моющий пылесос Karcher SE 4
            </h1>
            <div className="box pad24 mt24">
              <div className="row ac g8">
                <span style={{ fontSize: '32px', lineHeight: '40px', fontWeight: '700' }} className="num">
                  500 ₽
                </span>
                <span className="mute">/ сутки</span>
              </div>
              <div className="row ac jb mt8 s">
                <span className="mute">Залог для вас</span>
                <span className="num">
                  <b>3 000 ₽</b>
                  {' '}
                  <span className="light" style={{ textDecoration: 'line-through' }}>4 300 ₽</span>
                </span>
              </div>
              <div className="xs mute mt4">
                Уровень доверия «Подтвержденный»: залог −30%.{' '}
                <Link to="/trust" style={{ textDecoration: 'underline' }}>Подробнее</Link>
              </div>
              <div className="hr mt24" />
              <h4 className="mt24">Даты аренды</h4>
              <div className="row g8 mt12">
                <div className="col f1">
                  <div className="lbl">С</div>
                  <div className="inp" style={{ borderColor: '#111111', borderWidth: '1.5px' }}>
                    13 октября
                  </div>
                </div>
                <div className="col f1">
                  <div className="lbl">По</div>
                  <div className="inp" style={{ borderColor: '#111111', borderWidth: '1.5px' }}>
                    15 октября
                  </div>
                </div>
              </div>
              <div className="mt16">
                <div className="row jb ac" style={{ marginBottom: '8px' }}>
                  <span className="b">Октябрь 2026</span>
                  <span className="mute">‹ &nbsp; ›</span>
                </div>
                <div className="cal">
                  <div className="dw">Пн</div>
                  <div className="dw">Вт</div>
                  <div className="dw">Ср</div>
                  <div className="dw">Чт</div>
                  <div className="dw">Пт</div>
                  <div className="dw">Сб</div>
                  <div className="dw">Вс</div>
                  <div />
                  <div />
                  <div />
                  <div className="d past">1</div>
                  <div className="d past">2</div>
                  <div className="d past">3</div>
                  <div className="d past">4</div>
                  <div className="d past">5</div>
                  <div className="d past">6</div>
                  <div className="d past">7</div>
                  <div className="d past">8</div>
                  <div className="d past">9</div>
                  <div className="d past">10</div>
                  <div className="d past">11</div>
                  <div className="d past">12</div>
                  <div className="d busy">13</div>
                  <div className="d busy">14</div>
                  <div className="d busy">15</div>
                  <div className="d">16</div>
                  <div className="d">17</div>
                  <div className="d">18</div>
                  <div className="d">19</div>
                  <div className="d">20</div>
                  <div className="d">21</div>
                  <div className="d busy">22</div>
                  <div className="d busy">23</div>
                  <div className="d busy">24</div>
                  <div className="d">25</div>
                  <div className="d">26</div>
                  <div className="d">27</div>
                  <div className="d">28</div>
                  <div className="d">29</div>
                  <div className="d">30</div>
                  <div className="d">31</div>
                </div>
              </div>
              <div className="alert mt24">
                <div className="ic">!</div>
                <div>
                  <div className="b">13–15 октября эта модель занята</div>
                  <div className="s mute mt4">Ближайшие свободные даты на 3 суток: 16–18 октября.</div>
                  <Link className="btn s2 sm mt12" to="/model">Выбрать 16–18 октября</Link>
                </div>
              </div>
              <h4 className="mt24">Свободны 13–15 октября</h4>
              <div className="col g12 mt12">
                <Link to="/model" className="row g12 ac">
                  <Photo width={64} height={64} />
                  <div className="f1">
                    <div className="b s">Thomas Twin XT</div>
                    <div className="xs mute">450 ₽ / сутки · залог 2 240 ₽</div>
                  </div>
                  <span>›</span>
                </Link>
                <Link to="/model" className="row g12 ac">
                  <Photo width={64} height={64} />
                  <div className="f1">
                    <div className="b s">Thomas Aqua+ Multi Clean X10</div>
                    <div className="xs mute">550 ₽ / сутки · залог 3 220 ₽</div>
                  </div>
                  <span>›</span>
                </Link>
              </div>
              <span className="btn d w mt24">Забронировать</span>
            </div>
            <div className="col g12 mt24 s">
              <div className="row g12 ac">
                <span className="b" style={{ width: '24px' }}>⌂</span>
                Доставка от 300 ₽ или бесплатно в пункте выдачи
              </div>
              <div className="row g12 ac">
                <span className="b" style={{ width: '24px' }}>✓</span>
                Проверен и очищен после прошлого клиента
              </div>
              <div className="row g12 ac">
                <span className="b" style={{ width: '24px' }}>↺</span>
                Отмена бесплатно, если до начала аренды больше суток
              </div>
            </div>
          </div>
        </div>
        <h2 className="mt64">Похожие модели</h2>
        <div className="row g24 mt24">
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
      </div>
      <Footer />
    </>
  );
}
