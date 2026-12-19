import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <div className="ftr">
      <div className="wrap">
        <div>© {new Date().getFullYear()} Sharely · аренда вещей, которые нужны редко</div>
        <div className="links">
          <Link to="/help">Помощь</Link>
          <Link to="/help-points">Пункты выдачи</Link>
          <Link to="/help#support">Служба поддержки</Link>
          <Link to="/staff-issue">Для сотрудников</Link>
        </div>
      </div>
    </div>
  );
}
