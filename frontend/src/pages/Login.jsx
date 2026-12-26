import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Curve from '../Curve.jsx';

const NAMES = { google: '구글로 시작하기', github: '깃허브로 시작하기' };

export default function Login({ onLogin, failed }) {
  const [options, setOptions] = useState(null);
  const [email, setEmail] = useState('');
  const [error, setError] = useState(failed ? '로그인하지 못했어요. 다시 시도해 주세요.' : '');

  useEffect(() => { api.get('/api/auth/options').then(setOptions).catch((e) => setError(e.message)); }, []);

  const submit = (event) => {
    event.preventDefault();
    setError('');
    api.post('/api/auth/local-login', { email }).then(onLogin).catch((e) => setError(e.message));
  };

  return (
    <main className="login">
      <div className="band">
        <div>
          <h1>푼 문제, 잊기 전에 다시</h1>
          <p>문제 링크를 등록하면 1·3·7·14·30일 뒤에 복습하라고 알려드려요.</p>
          <div className="login-form">
            {options?.providers.map((id) => (
              <a key={id} className="button" href={`/oauth2/authorization/${id}`}>{NAMES[id] ?? id}</a>
            ))}
            {options?.localLogin && (
              <form onSubmit={submit}>
                <label htmlFor="login-email">이메일(내 컴퓨터에서 쓰는 간편 로그인)</label>
                <input id="login-email" type="email" required value={email} placeholder="me@example.com"
                  onChange={(e) => setEmail(e.target.value)} />
                <button className="primary">시작하기</button>
              </form>
            )}
            {options && !options.localLogin && !options.providers.length && <p>로그인 방법이 설정되지 않았어요.</p>}
            {error && <p className="error" role="alert">{error}</p>}
          </div>
        </div>
        <Curve />
      </div>
    </main>
  );
}
