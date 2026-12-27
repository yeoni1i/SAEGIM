import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Curve from '../Curve.jsx';

const NAMES = {
  google: 'Google로 시작하기',
  github: 'GitHub로 시작하기',
  kakao: '카카오로 시작하기',
};

export default function Login({ onLogin, failed }) {
  const [options, setOptions] = useState(null);
  const [email, setEmail] = useState('');
  const [error, setError] = useState(failed ? '로그인하지 못했어요. 다시 시도해 주세요.' : '');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    api.get('/api/auth/options')
      .then(setOptions)
      .catch((e) => setError(e.message));
  }, []);

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    setBusy(true);
    try {
      await api.post('/api/auth/local-login', { email });
      onLogin();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };

  const providers = options?.providers ?? [];

  return (
    <main className="login landing">
      <div className="landing-shell">
        <div className="landing-header">
          <div className="landing-brand">
            <span className="landing-logo-mark" aria-hidden="true" />
            <span>새김</span>
          </div>
          <span className="landing-header-note">코딩테스트 복습</span>
        </div>

        <section className="landing-hero">
          <div className="landing-copy">
            <h1>
              한 번 푼 문제,<br />
              <span>오래 기억하는 실력으로.</span>
            </h1>
            <p className="landing-description">
              문제를 등록하면 복습 일정을 자동으로 관리해 드려요.
              잊기 전에 다시 풀고, 나의 복습 기록을 확인하세요.
            </p>

            <div className="landing-auth">
              <h2>새김 시작하기</h2>
              {providers.map((id) => (
                <a key={id} className="button landing-provider"
                   href={`/oauth2/authorization/${encodeURIComponent(id)}`}>
                  {NAMES[id] ?? `${id}로 시작하기`}
                  <span aria-hidden="true">→</span>
                </a>
              ))}

              {options?.localLogin && (
                <form className="landing-local-form" onSubmit={submit}>
                  <label htmlFor="login-email">이메일 (로컬 간편 로그인)</label>
                  <input id="login-email" type="email" required
                         value={email} placeholder="me@example.com"
                         autoComplete="email"
                         onChange={(e) => setEmail(e.target.value)} />
                  <button className="primary" disabled={busy}>
                    {busy ? '로그인 중…' : '시작하기'}
                  </button>
                </form>
              )}

              {!options && !error && <p className="sub" role="status">로그인 방법을 확인하는 중…</p>}
              {options && !options.localLogin && !providers.length && (
                <p className="sub">로그인 방법이 설정되지 않았어요.</p>
              )}
              {error && <p className="landing-error" role="alert">{error}</p>}
            </div>
          </div>

          <div className="landing-preview" aria-label="예시 데이터로 구성한 서비스 화면 미리보기">
            <div className="preview-top">
              <strong>새김</strong>
              <span>서비스 미리보기</span>
            </div>
            <div className="preview-body">
              <div className="preview-banner">
                <span>오늘의 복습</span>
                <h2>오늘 복습할 문제 <em>2개</em></h2>
                <Curve />
              </div>

              <div className="preview-section-title">
                <strong>오늘의 복습 문제</strong>
                <span>예시</span>
              </div>
              <div className="preview-problem">
                <div><strong>명예의 전당 (1)</strong><small>프로그래머스 · 힙</small></div>
                <span>1단계</span>
              </div>
              <div className="preview-problem">
                <div><strong>시저 암호</strong><small>프로그래머스 · 문자열</small></div>
                <span>3단계</span>
              </div>
              <div className="preview-schedule">
                <div><span>내일</span><strong>1문제</strong></div>
                <div><span>3일 이내</span><strong>3문제</strong></div>
                <div><span>7일 이내</span><strong>5문제</strong></div>
              </div>
            </div>
          </div>
        </section>

        <section className="landing-features" aria-label="새김 주요 기능">
          <article>
            <strong>자동 복습 일정</strong>
            <p>1·3·7·14·30일 기준의 단계별 복습을 관리해요.</p>
          </article>
          <article>
            <strong>나만의 풀이 힌트</strong>
            <p>핵심 아이디어를 기록하고 막힐 때 떠올려요.</p>
          </article>
          <article>
            <strong>복습 히스토리</strong>
            <p>문제별 복습 결과와 다음 일정을 한눈에 확인해요.</p>
          </article>
        </section>
      </div>
    </main>
  );
}
