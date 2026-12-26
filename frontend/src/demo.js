// 서버 없이 화면을 써 보는 체험판. 데이터는 이 브라우저에만 남는다.
import { addDays, daysBetween, first, next, today } from './policy.js';
import { siteOf } from './sites.js';

const KEY = 'cote-review-demo-v1';

class DemoError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}

function sample() {
  const day = today();
  const P = 'https://school.programmers.co.kr/learn/courses/30/lessons/';
  const rows = [
    // 링크, 제목, 유형, 메모, 며칠 전에 풀었나, 풀이 방식, 단계, 며칠 뒤 복습인가
    [`${P}42586`, '기능개발', '스택/큐', '남은 일수를 올림해서 구하고, 앞 작업보다 늦게 끝나는 지점에서 끊는다.', 9, 'HINT', 3, -2],
    [`${P}43162`, '네트워크', 'DFS/BFS', '방문하지 않은 정점에서 탐색을 시작한 횟수가 답.', 1, 'ANSWER', 1, 0],
    ['https://leetcode.com/problems/two-sum/', 'Two Sum', '해시', '값 → 인덱스를 해시맵에 넣으면서 한 번만 훑는다.', 14, 'HINT', 4, 0],
    [`${P}42626`, '더 맵게', '힙', '최소 힙에서 두 개를 꺼내 섞고 다시 넣는다.', 3, 'HINT', 2, 1],
    [`${P}43105`, '정수 삼각형', 'DP', null, 5, 'EASY', 3, 2],
    ['https://leetcode.com/problems/number-of-islands/', 'Number of Islands', 'DFS/BFS', null, 20, 'HINT', 5, 10],
    [`${P}42839`, '소수 찾기', '완전 탐색', null, 45, 'HINT', 5, null],
  ];
  return {
    signedIn: true,
    seq: 100,
    settings: { name: '체험 사용자', email: 'demo@example.com', timezone: 'Asia/Seoul', morningTime: '08:00',
      eveningTime: '20:00', dailyLimit: 5, emailEnabled: true, vapidPublicKey: null },
    cards: rows.map(([url, title, category, memo, ago, solveMethod, stage, due], i) => ({
      id: i + 1, ...siteOf(url), url, title, category, memo, solvedOn: addDays(day, -ago), solveMethod, stage,
      nextReviewOn: due === null ? null : addDays(day, due), status: due === null ? 'GRADUATED' : 'ACTIVE',
    })),
    logs: [
      { cardId: 1, reviewedOn: addDays(day, -8), stage: 1, result: 'SOLVED' },
      { cardId: 1, reviewedOn: addDays(day, -6), stage: 2, result: 'SOLVED' },
      { cardId: 3, reviewedOn: addDays(day, -13), stage: 1, result: 'HINT' },
      { cardId: 3, reviewedOn: addDays(day, -11), stage: 2, result: 'SOLVED' },
      { cardId: 3, reviewedOn: addDays(day, -7), stage: 3, result: 'SOLVED' },
      { cardId: 4, reviewedOn: addDays(day, -2), stage: 1, result: 'SOLVED' },
    ],
  };
}

let db;
try { db = JSON.parse(localStorage.getItem(KEY)); } catch { /* 저장소를 못 쓰는 브라우저 */ }
if (!db?.cards) db = sample();
const save = () => { try { localStorage.setItem(KEY, JSON.stringify(db)); } catch { /* 이번 방문에만 유지 */ } };

const view = ({ externalId, ...card }) => card;
const blank = (text) => text?.trim() || null;
const find = (id) => {
  const card = db.cards.find((c) => c.id === Number(id));
  if (!card) throw new DemoError(404, '문제를 찾을 수 없어요.');
  return card;
};
const due = () => db.cards
  .filter((c) => c.status === 'ACTIVE' && c.nextReviewOn <= today())
  .sort((a, b) => a.nextReviewOn.localeCompare(b.nextReviewOn) || a.id - b.id);
const longOverdue = () => due().filter((c) => daysBetween(c.nextReviewOn, today()) >= 14);

const routes = [
  ['GET', /^\/api\/auth\/options$/, () => ({ providers: [], localLogin: true })],
  ['POST', /^\/api\/auth\/local-login$/, () => { db.signedIn = true; return null; }],
  ['POST', /^\/api\/auth\/logout$/, () => { db.signedIn = false; return null; }],
  ['GET', /^\/api\/me$/, () => db.settings],
  ['DELETE', /^\/api\/me$/, () => { db = sample(); db.signedIn = false; return null; }],
  ['PATCH', /^\/api\/settings$/, (_, body) => Object.assign(db.settings, body)],
  ['GET', /^\/api\/reviews\/today$/, () => {
    const cards = due();
    const done = db.logs.filter((l) => l.reviewedOn === today()).length;
    const show = cards.slice(0, Math.max(0, db.settings.dailyLimit - done));
    return { today: today(), cards: show.map(view), done, waiting: cards.length - show.length,
      longOverdue: longOverdue().length,
      stageCounts: [1, 2, 3, 4, 5].map((s) => db.cards.filter((c) => c.status === 'ACTIVE' && c.stage === s).length) };
  }],
  ['POST', /^\/api\/reviews\/pause-overdue$/, () => {
    const old = longOverdue();
    old.forEach((c) => { c.status = 'PAUSED'; });
    return { paused: old.length };
  }],
  ['GET', /^\/api\/cards$/, (_, __, query) => {
    const text = (query.get('q') ?? '').trim().toLowerCase();
    return db.cards.filter((c) =>
      (!text || `${c.title}\n${c.category ?? ''}`.toLowerCase().includes(text))
      && (!query.get('site') || c.site === query.get('site'))
      && (!query.get('stage') || c.stage === Number(query.get('stage')))
      && (!query.get('status') || c.status === query.get('status')))
      .sort((a, b) => b.id - a.id).map(view);
  }],
  ['POST', /^\/api\/cards$/, (_, body) => {
    const link = siteOf(body.url);
    if (!link) throw new DemoError(400, '올바른 문제 링크를 넣어 주세요.');
    if (body.solvedOn > today()) throw new DemoError(400, '푼 날은 오늘보다 늦을 수 없어요.');
    if (db.cards.some((c) => c.site === link.site && c.externalId === link.externalId)) {
      throw new DemoError(409, '이미 등록한 문제예요. 내 문제에서 확인해 주세요.');
    }
    const url = /^https?:/i.test(body.url.trim()) ? body.url.trim() : `https://${body.url.trim()}`;
    const card = { id: ++db.seq, ...link, url, title: body.title.trim(), category: blank(body.category),
      memo: blank(body.memo), solvedOn: body.solvedOn, solveMethod: body.solveMethod,
      ...first(body.solveMethod, body.solvedOn), status: 'ACTIVE' };
    db.cards.push(card);
    return view(card);
  }],
  ['GET', /^\/api\/cards\/(\d+)$/, ([id]) => ({
    card: view(find(id)), logs: db.logs.filter((l) => l.cardId === Number(id)) })],
  ['PATCH', /^\/api\/cards\/(\d+)$/, ([id], body) => {
    const card = find(id);
    Object.assign(card, { title: body.title.trim(), category: blank(body.category), memo: blank(body.memo) });
    if (body.status === 'PAUSED' && card.status === 'ACTIVE') card.status = 'PAUSED';
    if (body.status === 'ACTIVE' && card.status === 'GRADUATED') Object.assign(card, next(card.stage, 'FAILED', today()));
    if (body.status === 'ACTIVE' && card.status === 'PAUSED') {
      card.status = 'ACTIVE';
      if (card.nextReviewOn < today()) card.nextReviewOn = today();
    }
    return view(card);
  }],
  ['DELETE', /^\/api\/cards\/(\d+)$/, ([id]) => {
    find(id);
    db.cards = db.cards.filter((c) => c.id !== Number(id));
    db.logs = db.logs.filter((l) => l.cardId !== Number(id));
    return null;
  }],
  ['POST', /^\/api\/cards\/(\d+)\/reviews$/, ([id], body) => {
    const card = find(id);
    if (card.status !== 'ACTIVE' || card.nextReviewOn > today()) {
      throw new DemoError(409, '오늘 복습할 문제가 아니에요. 이미 기록했는지 확인해 주세요.');
    }
    db.logs.push({ cardId: card.id, reviewedOn: today(), stage: card.stage, result: body.result });
    Object.assign(card, next(card.stage, body.result, today()));
    return view(card);
  }],
];

export async function demoRequest(method, path, body) {
  const [pathname, query] = path.split('?');
  if (!db.signedIn && !pathname.startsWith('/api/auth/')) throw new DemoError(401, '다시 로그인해 주세요.');
  for (const [m, pattern, handler] of routes) {
    const match = m === method && pathname.match(pattern);
    if (match) {
      const result = handler(match.slice(1), body, new URLSearchParams(query));
      save();
      return structuredClone(result);
    }
  }
  throw new DemoError(404, '체험판에서는 쓸 수 없는 기능이에요.');
}
