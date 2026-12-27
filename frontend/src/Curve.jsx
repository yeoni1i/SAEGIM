import { useId } from 'react';
import { STAGE_DAYS } from './policy.js';

const W = 560;
const H = 240;
const LEFT = 38;
const RIGHT = 28;
const TOP = 48;
const BASE = 201;
const END = 34;

// 가독성을 위한 비선형 시간 간격의 설명용 개념도.
// 실제 기억 유지율이나 학습자의 측정 데이터가 아니다.
const STARTS = [0, ...STAGE_DAYS];
const LOWS = [0.53, 0.69, 0.79, 0.85, 0.90, 0.96];
const x = (day) => LEFT + Math.sqrt(day / END) * (W - LEFT - RIGHT);
const y = (memory) => BASE - memory * (BASE - TOP);
const f = (n) => n.toFixed(2);

function segment(start, end, low) {
  return Array.from({ length: 33 }, (_, i) => {
    const t = i / 32;
    const progress = (1 - Math.exp(-2.8 * t)) / (1 - Math.exp(-2.8));
    const memory = 1 - (1 - low) * progress;
    return [
      x(start) + (x(end) - x(start)) * t,
      y(memory),
    ];
  });
}

const repeatPoints = STARTS.flatMap((start, i) =>
  segment(start, STARTS[i + 1] ?? END, LOWS[i])
);

const repeatPath = repeatPoints.map(([px, py], i) =>
  `${i === 0 ? 'M' : 'L'}${f(px)} ${f(py)}`
).join(' ');

const areaPath = `${repeatPath} L${f(x(END))} ${BASE} L${LEFT} ${BASE} Z`;

const forgottenPath = Array.from({ length: 81 }, (_, i) => {
  const t = i / 80;
  return `${i === 0 ? 'M' : 'L'}${f(LEFT + (x(END) - LEFT) * t)} ${f(y(Math.exp(-5.8 * t)))}`;
}).join(' ');

export default function Curve({ counts }) {
  const gradientId = `retention-fill-${useId().replace(/[^a-zA-Z0-9_-]/g, '')}`;
  const description = counts
    ? `기억 변화 개념도. 단계별 문제 수: ${counts.map((n, i) => `${STAGE_DAYS[i]}일 ${n}개`).join(', ')}`
    : '간격 반복 복습과 복습하지 않을 때의 기억 변화 비교 개념도.';

  return (
    <svg className="retention-curve" viewBox={`0 0 ${W} ${H}`}
         role="img" aria-label={description}>
      <defs>
        <linearGradient id={gradientId} x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" className="retention-fill-top" />
          <stop offset="100%" className="retention-fill-bottom" />
        </linearGradient>
      </defs>

      {/* 축 제목과 범례 */}
      <text x={LEFT} y="15" className="retention-caption">기억 정도</text>
      <line x1="309" x2="327" y1="11" y2="11" className="retention-memory" />
      <text x="333" y="15" className="retention-caption">복습할 때</text>
      <line x1="412" x2="430" y1="11" y2="11" className="retention-forgotten" />
      <text x="436" y="15" className="retention-caption">복습하지 않을 때</text>

      {/* 가이드 라인과 음영 */}
      {[0.25, 0.5, 0.75, 1].map((level) => (
        <line key={level} x1={LEFT} x2={x(END)}
              y1={y(level)} y2={y(level)} className="retention-grid" />
      ))}
      {STAGE_DAYS.map((day) => (
        <line key={day} x1={x(day)} x2={x(day)}
              y1={TOP} y2={BASE} className="retention-grid" />
      ))}
      <path d={areaPath} fill={`url(#${gradientId})`} />
      <path d={forgottenPath} className="retention-forgotten" />
      <path d={repeatPath} className="retention-memory" />
      <line x1={LEFT} x2={x(END)} y1={BASE} y2={BASE} className="retention-axis" />

      <text x={LEFT - 8} y={TOP + 4} textAnchor="end" className="retention-caption">높음</text>
      <text x={LEFT - 8} y={BASE} textAnchor="end" className="retention-caption">낮음</text>

      {/* 기존 단계별 문제 수는 대시보드에서 그대로 표시 */}
      {STAGE_DAYS.map((day, i) => (
        <g key={day}>
          <circle cx={x(day)} cy={TOP} r="4.8"
                  className={counts && !counts[i] ? 'retention-dot empty' : 'retention-dot'} />
          {counts && (
            <text x={x(day)} y={TOP - 13} textAnchor="middle" className="retention-count">
              {counts[i] ?? 0}개
            </text>
          )}
          <text x={x(day)} y={BASE + 19} textAnchor="middle" className="retention-day">
            {day}일
          </text>
        </g>
      ))}
      <text x={x(END)} y="238" textAnchor="end" className="retention-note">개념도</text>
    </svg>
  );
}
