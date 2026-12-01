import { Link } from 'react-router-dom';

export default function StaffHeader({ active }) {
  return (
    <div className="staffhdr">
      <div className="wrap">
        <div className="logo" style={{ width: 'auto' }}>
          Sharely{' '}
          <span style={{ fontWeight: '400', color: '#AAAAAA', fontSize: '16px' }}>· Выдача и прием</span>
        </div>
        <div className="nav">
          <Link to="/staff-issue" className={active === 'issue' ? 'on' : ''}>Выдача по коду</Link>
          <Link to="/staff-accept" className={active === 'accept' ? 'on' : ''}>Прием по коду</Link>
          <Link to="/staff-inspect" className={active === 'inspect' ? 'on' : ''}>Техосмотр</Link>
          <Link to="/staff-items" className={active === 'items' ? 'on' : ''}>Вещи пункта</Link>
        </div>
        <div className="f1" />
        <div className="row ac g12" style={{ color: '#CCCCCC', fontSize: '14px' }}>
          <div style={{ textAlign: 'right', lineHeight: '18px' }}>
            <div style={{ color: '#FFFFFF', fontWeight: '600' }}>Олег Смирнов</div>
            Пункт «Петроградская»
          </div>
          <div className="ava">ОС</div>
        </div>
      </div>
    </div>
  );
}
