export const SITES = {
  PROGRAMMERS: '프로그래머스', BOJ: '백준', LEETCODE: 'LeetCode', SWEA: 'SWEA',
  SOFTEER: 'Softeer', CODEFORCES: 'Codeforces', OTHER: '기타',
};

const RULES = [
  ['PROGRAMMERS', 'programmers.co.kr', (u) => u.pathname.match(/\/lessons\/(\d+)/)?.[1]],
  ['BOJ', 'acmicpc.net', (u) => u.pathname.match(/^\/problem\/(\d+)/)?.[1]],
  ['LEETCODE', 'leetcode.com', (u) => u.pathname.match(/^\/problems\/([\w-]+)/)?.[1]],
  ['SWEA', 'swexpertacademy.com', (u) => u.searchParams.get('contestProbId')],
  ['SOFTEER', 'softeer.ai', (u) => u.pathname.match(/^\/practice\/(\d+)/)?.[1]],
  ['CODEFORCES', 'codeforces.com', (u) => {
    const m = u.pathname.match(/^\/(?:contest\/(\d+)\/problem|problemset\/problem\/(\d+))\/(\w+)/);
    return m && (m[1] ?? m[2]) + m[3].toUpperCase();
  }],
];

/** 링크를 붙여넣는 즉시 사이트를 보여주기 위한 판별. 저장할 때는 서버가 다시 확인한다. */
export function siteOf(text) {
  const raw = (text ?? '').trim();
  if (!raw) return null;
  let url;
  try { url = new URL(raw.includes('://') ? raw : `https://${raw}`); } catch { return null; }
  if (!/^https?:$/.test(url.protocol) || !url.hostname.includes('.') || url.username) return null;
  for (const [site, domain, id] of RULES) {
    if (url.hostname === domain || url.hostname.endsWith(`.${domain}`)) {
      const externalId = id(url);
      if (externalId) return { site, externalId };
    }
  }
  return { site: 'OTHER', externalId: url.hostname + url.pathname + url.search };
}
