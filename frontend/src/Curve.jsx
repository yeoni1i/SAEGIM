import { STAGE_DAYS } from './policy.js';

const W = 560, H = 250, LEFT = 14, RIGHT = 30, TOP = 48, BASE = 200;
const x = (day) => LEFT + Math.sqrt(day / 34) * (W - LEFT - RIGHT);
const y = (memory) => BASE - memory * (BASE - TOP);

// 복습할 때마다 기억이 회복되고 더 천천히 잊는다. 이해를 돕는 단순화한 곡선이다.
const STARTS = [0, ...STAGE_DAYS];
const STRENGTH = [1.6, 3.6, 8, 16, 38, 90];
const recall = (i, day) => Math.exp(-(day - STARTS[i]) / STRENGTH[i]);

function curve(i, end) {
  return Array.from({ length: 25 }, (_, k) => {
    const day = STARTS[i] + ((end - STARTS[i]) * k) / 24;
    return `${x(day).toFixed(1)},${y(recall(i, day)).toFixed(1)}`;
  }).join(' ');
}

export default function Curve({ counts }) {
  const forgotten = curve(0, 34);
  return (
    <svg className="curve" viewBox={`0 0 ${W} ${H}`} role="img"
      aria-label={counts
        ? `단계별 문제 수: ${counts.map((n, i) => `${STAGE_DAYS[i]}일 ${n}개`).join(', ')}`
        : '복습할 때마다 기억이 회복되고 더 천천히 잊는 곡선'}>
      <line x1={LEFT} x2={W - 8} y1={BASE} y2={BASE} className="axis" />
      <polyline points={forgotten} className="forgotten" />
      <text x={x(18)} y={BASE - 12} textAnchor="middle" className="note">복습하지 않으면</text>
      {STARTS.map((start, i) => {
        const end = STARTS[i + 1] ?? 34;
        return (
          <g key={start}>
            <polyline points={curve(i, end)} className="memory" />
            {i < 5 && <line x1={x(end)} x2={x(end)} y1={y(recall(i, end))} y2={y(1)} className="lift" />}
          </g>
        );
      })}
      {STAGE_DAYS.map((day, i) => (
        <g key={day}>
          <circle cx={x(day)} cy={y(1)} r="7" className={!counts || counts[i] ? 'dot' : 'dot empty'} />
          {counts && <text x={x(day)} y={TOP - 18} textAnchor="middle" className="count">{counts[i]}개</text>}
          <text x={x(day)} y={BASE + 24} textAnchor="middle">{day}일</text>
        </g>
      ))}
    </svg>
  );
}
