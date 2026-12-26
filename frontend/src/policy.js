// 화면 표시와 체험판에서 쓰는 복습 규칙. 실제 저장은 서버의 ReviewPolicy.java가 정한다.
const GAPS = [1, 2, 4, 7, 16];
export const STAGE_DAYS = [1, 3, 7, 14, 30];
const SOLVE_AGAIN = [3, 5];

export const parseDay = (text) => { const [y, m, d] = text.split('-').map(Number); return new Date(y, m - 1, d); };
export const formatDay = (date) =>
  [date.getFullYear(), String(date.getMonth() + 1).padStart(2, '0'), String(date.getDate()).padStart(2, '0')].join('-');
export const addDays = (text, days) => { const d = parseDay(text); d.setDate(d.getDate() + days); return formatDay(d); };
export const daysBetween = (from, to) => Math.round((parseDay(to) - parseDay(from)) / 86400000);
export const today = () => formatDay(new Date());

export const first = (method, solvedOn) => method === 'EASY'
  ? { stage: 3, nextReviewOn: addDays(solvedOn, 7) }
  : { stage: 1, nextReviewOn: addDays(solvedOn, 1) };

export function next(stage, result, day) {
  if (result === 'FAILED') return { stage: 1, nextReviewOn: addDays(day, GAPS[0]), status: 'ACTIVE' };
  if (result === 'HINT') return { stage, nextReviewOn: addDays(day, GAPS[stage - 1]), status: 'ACTIVE' };
  if (stage >= 5) return { stage: 5, nextReviewOn: null, status: 'GRADUATED' };
  return { stage: stage + 1, nextReviewOn: addDays(day, GAPS[stage]), status: 'ACTIVE' };
}

export const mode = (stage) => SOLVE_AGAIN.includes(stage)
  ? { name: '다시 풀기', guide: '처음 보는 문제처럼 코드를 끝까지 다시 써 보세요.' }
  : { name: '풀이 떠올리기', guide: '코드는 쓰지 말고 어떤 알고리즘을 왜 쓰는지, 시간 복잡도는 얼마인지 설명해 보세요.' };

const WEEK = '일월화수목금토';
export function niceDay(text, base = today()) {
  const diff = daysBetween(base, text);
  if (diff === 0) return '오늘';
  if (diff === 1) return '내일';
  if (diff === -1) return '어제';
  const d = parseDay(text);
  return `${d.getMonth() + 1}월 ${d.getDate()}일(${WEEK[d.getDay()]})`;
}
