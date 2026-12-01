import StaffHeader from '../components/StaffHeader';

export default function StaffItemsPage() {
  return (
    <>
      <StaffHeader active="items" />
      <div className="wrap pt32">
        <div className="row jb ac">
          <h1>Вещи пункта</h1>
          <div className="row g8">
            <span className="chip on">Все · 214</span>
            <span className="chip">Свободны · 131</span>
            <span className="chip">В аренде · 68</span>
            <span className="chip">На осмотре · 6</span>
            <span className="chip">В ремонте · 9</span>
          </div>
        </div>
        <div className="inp ph2 mt24" style={{ width: '480px' }}>⌕ Инвентарный номер или модель</div>
        <table className="tbl mt24">
          <tbody>
            <tr>
              <th>Инв. №</th>
              <th>Модель</th>
              <th>Статус</th>
              <th>Где сейчас</th>
              <th>Износ</th>
            </tr>
            <tr>
              <td className="num b">SH-0187</td>
              <td>Пароочиститель Karcher SC 4 EasyFix</td>
              <td>
                <span className="badge">В ремонте</span>
              </td>
              <td className="mute">замена крышки бака, до 16 окт</td>
              <td className="num">18%</td>
            </tr>
            <tr>
              <td className="num b">SH-0412</td>
              <td>VR-шлем Meta Quest 3, 128 ГБ</td>
              <td>
                <span className="badge">В аренде</span>
              </td>
              <td className="mute">заказ № 1230, до 14 окт</td>
              <td className="num">12%</td>
            </tr>
            <tr>
              <td className="num b">SH-0233</td>
              <td>Моющий пылесос Karcher SE 4</td>
              <td>
                <span className="badge">Забронирован</span>
              </td>
              <td className="mute">заказ № 1241, выдача 17 окт</td>
              <td className="num">22%</td>
            </tr>
            <tr>
              <td className="num b">SH-0098</td>
              <td>Перфоратор Bosch GBH 2-26 DRE</td>
              <td>
                <span className="badge g">Свободен</span>
              </td>
              <td className="mute">полка A-03</td>
              <td className="num">35%</td>
            </tr>
            <tr>
              <td className="num b">SH-0301</td>
              <td>Sony PlayStation 5 Slim</td>
              <td>
                <span className="badge">На осмотре</span>
              </td>
              <td className="mute">принят 13 окт, 16:20</td>
              <td className="num">9%</td>
            </tr>
            <tr>
              <td className="num b">SH-0145</td>
              <td>Газонокосилка Greenworks 40V</td>
              <td>
                <span className="badge g">Свободен</span>
              </td>
              <td className="mute">склад, секция C</td>
              <td className="num">27%</td>
            </tr>
          </tbody>
        </table>
      </div>
    </>
  );
}
