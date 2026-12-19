import { useMemo, useState } from 'react';
import { isoDay } from '../api';

const MONTHS = ['Январь', 'Февраль', 'Март', 'Апрель', 'Май', 'Июнь', 'Июль', 'Август', 'Сентябрь',
  'Октябрь', 'Ноябрь', 'Декабрь'];

export default function Calendar({ start, end, busy = new Set(), onChange, onMonthChange }) {
  const today = isoDay(new Date());
  const [month, setMonth] = useState(() => {
    const d = start ? new Date(start) : new Date();
    return new Date(d.getFullYear(), d.getMonth(), 1);
  });

  const cells = useMemo(() => {
    const first = new Date(month);
    const offset = (first.getDay() + 6) % 7;
    const days = new Date(month.getFullYear(), month.getMonth() + 1, 0).getDate();
    const out = Array(offset).fill(null);
    for (let i = 1; i <= days; i += 1) out.push(isoDay(new Date(month.getFullYear(), month.getMonth(), i)));
    return out;
  }, [month]);

  function shift(n) {
    const m = new Date(month.getFullYear(), month.getMonth() + n, 1);
    setMonth(m);
    onMonthChange?.(m);
  }

  function pick(day) {
    if (day < today || busy.has(day)) return;
    if (!start || (start && end) || day < start) onChange(day, null);
    else onChange(start, day);
  }

  return (
    <div>
      <div className="row jb ac" style={{ marginBottom: '8px' }}>
        <span className="b">{MONTHS[month.getMonth()]} {month.getFullYear()}</span>
        <span className="mute">
          <a href="#" onClick={(e) => { e.preventDefault(); shift(-1); }}>‹</a>
          &nbsp; &nbsp;
          <a href="#" onClick={(e) => { e.preventDefault(); shift(1); }}>›</a>
        </span>
      </div>
      <div className="cal">
        {['Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб', 'Вс'].map((d) => <div key={d} className="dw">{d}</div>)}
        {cells.map((day, i) => {
          if (!day) return <div key={`e${i}`} />;
          let cls = 'd';
          if (day < today) cls += ' past';
          else if (busy.has(day)) cls += ' busy';
          if (day === start || day === end) cls += ' sel';
          else if (start && end && day > start && day < end) cls += ' mid';
          if (day === today) cls += ' today';
          return (
            <div key={day} className={cls} onClick={() => pick(day)}
              style={{ cursor: day < today || busy.has(day) ? 'default' : 'pointer' }}>
              {Number(day.slice(8))}
            </div>
          );
        })}
      </div>
    </div>
  );
}
