import { useEffect, useState } from 'react';

const MONTHS = [
  'Январь', 'Февраль', 'Март', 'Апрель', 'Май', 'Июнь',
  'Июль', 'Август', 'Сентябрь', 'Октябрь', 'Ноябрь', 'Декабрь',
];

function daysInMonth(year, month) {
  if (!month) return 31;
  return new Date(year || 2000, month, 0).getDate();
}

function pad(n) {
  return String(n).padStart(2, '0');
}

export default function DateSelect({ value = '', onChange, minYear = 1940, maxYear = new Date().getFullYear() - 18, required = false }) {
  const parts = value ? value.split('-') : [];
  const [year, setYear] = useState(parts[0] ? Number(parts[0]) : '');
  const [month, setMonth] = useState(parts[1] ? Number(parts[1]) : '');
  const [day, setDay] = useState(parts[2] ? Number(parts[2]) : '');

  useEffect(() => {
    if (!value) return;
    const p = value.split('-');
    if (p.length === 3) {
      setYear(Number(p[0]));
      setMonth(Number(p[1]));
      setDay(Number(p[2]));
    }
  }, [value]);

  function emit(y, m, d) {
    const maxD = daysInMonth(y, m);
    const clampedD = d && d > maxD ? maxD : d;
    setYear(y);
    setMonth(m);
    setDay(clampedD);
    if (y && m && clampedD) {
      onChange(`${y}-${pad(m)}-${pad(clampedD)}`);
    } else {
      onChange('');
    }
  }

  const maxD = daysInMonth(year, month);
  const days = Array.from({ length: maxD }, (_, i) => i + 1);
  const years = Array.from({ length: maxYear - minYear + 1 }, (_, i) => maxYear - i);

  return (
    <div style={{ display: 'grid', gridTemplateColumns: '1fr 1.6fr 1.2fr', gap: '10px' }}>
      <select
        className="inp"
        required={required}
        value={day}
        onChange={(e) => emit(year, month, e.target.value ? Number(e.target.value) : '')}
        style={{ padding: '0 12px', color: day ? '#111111' : '#999999' }}
      >
        <option value="">День</option>
        {days.map((d) => <option key={d} value={d}>{d}</option>)}
      </select>
      <select
        className="inp"
        required={required}
        value={month}
        onChange={(e) => emit(year, e.target.value ? Number(e.target.value) : '', day)}
        style={{ padding: '0 12px', color: month ? '#111111' : '#999999' }}
      >
        <option value="">Месяц</option>
        {MONTHS.map((name, idx) => <option key={name} value={idx + 1}>{name}</option>)}
      </select>
      <select
        className="inp"
        required={required}
        value={year}
        onChange={(e) => emit(e.target.value ? Number(e.target.value) : '', month, day)}
        style={{ padding: '0 12px', color: year ? '#111111' : '#999999' }}
      >
        <option value="">Год</option>
        {years.map((y) => <option key={y} value={y}>{y}</option>)}
      </select>
    </div>
  );
}
