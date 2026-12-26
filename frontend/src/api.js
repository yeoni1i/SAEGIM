export const isDemo = import.meta.env.MODE === 'demo';

export class ApiError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}

function csrfToken() {
  const found = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/);
  return found ? decodeURIComponent(found[1]) : '';
}

async function send(method, path, body) {
  try {
    return await fetch(path, {
      method,
      credentials: 'same-origin',
      headers: {
        ...(body ? { 'Content-Type': 'application/json' } : {}),
        ...(method === 'GET' ? {} : { 'X-XSRF-TOKEN': csrfToken() }),
      },
      body: body ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new ApiError(0, '서버에 연결할 수 없어요. 잠시 뒤 다시 시도해 주세요.');
  }
}

async function serverRequest(method, path, body) {
  let response = await send(method, path, body);
  if (response.status === 403 && method !== 'GET') {
    // 보안 토큰이 만료됐을 수 있으니 새로 받아 한 번만 다시 보낸다.
    await send('GET', '/api/auth/options');
    response = await send(method, path, body);
  }
  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok) throw new ApiError(response.status, data?.message ?? '요청을 처리하지 못했어요. 다시 시도해 주세요.');
  return data;
}

// 체험판 코드는 demo 빌드에만 들어간다.
const request = import.meta.env.MODE === 'demo'
  ? async (...args) => (await import('./demo.js')).demoRequest(...args)
  : serverRequest;

export const api = {
  get: (path) => request('GET', path),
  post: (path, body) => request('POST', path, body),
  patch: (path, body) => request('PATCH', path, body),
  delete: (path, body) => request('DELETE', path, body),
};
