function size(value) {
  return typeof value === 'number' ? value + 'px' : value;
}

export default function Photo({ width, height, label = '' }) {
  return (
    <div className="ph" style={{ width: size(width), height: size(height) }}>
      <svg width="100%" height="100%" preserveAspectRatio="none" viewBox="0 0 100 100">
        <line x1="0" y1="0" x2="100" y2="100" stroke="#D2D2D2" strokeWidth="0.4" vectorEffect="non-scaling-stroke" />
        <line x1="100" y1="0" x2="0" y2="100" stroke="#D2D2D2" strokeWidth="0.4" vectorEffect="non-scaling-stroke" />
      </svg>
      <span>{label}</span>
    </div>
  );
}
