import { useCallback, useEffect, useRef, useState } from 'react';
import { api, isDemo } from './api.js';
import Login from './pages/Login.jsx';
import Today from './pages/Today.jsx';
import Review from './pages/Review.jsx';
import Add from './pages/Add.jsx';
import Problems from './pages/Problems.jsx';
import Settings from './pages/Settings.jsx';

const TABS = [['today', '오늘'], ['add', '등록'], ['problems', '내 문제'], ['options', '설정']];
const readHash = () => window.location.hash.slice(1) || 'today';

export default function App() {
  const [route, setRoute] = useState(readHash);
  const [me, setMe] = useState(undefined); // undefined: 확인 중, null: 로그인 전
  const [failure, setFailure] = useState('');
  const [toast, setToast] = useState(null);
  const timer = useRef();

  const notify = useCallback((text, bad = false) => {
    clearTimeout(timer.current);
    setToast({ text, bad });
    timer.current = setTimeout(() => setToast(null), 5000);
  }, []);

  /** 화면마다 같은 방식으로 오류를 보여준다. 로그인이 풀렸으면 로그인 화면으로 보낸다. */
  const fail = useCallback((error) => {
    if (error.status === 401) setMe(null);
    else notify(error.message, true);
  }, [notify]);

  const loadMe = useCallback(() => {
    setFailure('');
    api.get('/api/me').then(setMe).catch((e) => (e.status === 401 ? setMe(null) : setFailure(e.message)));
  }, []);

  useEffect(loadMe, [loadMe]);
  useEffect(() => {
    const onHash = () => { setRoute(readHash()); window.scrollTo(0, 0); };
    window.addEventListener('hashchange', onHash);
    return () => window.removeEventListener('hashchange', onHash);
  }, []);

  if (failure) return <main className="page center"><p>{failure}</p><button onClick={loadMe}>다시 시도</button></main>;
  if (me === undefined) return <main className="page center"><p>불러오는 중…</p></main>;
  if (me === null) return <Login onLogin={loadMe} failed={route === 'login-failed'} />;

  const review = route.match(/^review-(\d+)$/);
  const props = { me, notify, fail };
  let page = <Today {...props} />;
  if (review) page = <Review key={review[1]} id={review[1]} {...props} />;
  else if (route === 'add') page = <Add {...props} />;
  else if (route === 'problems') page = <Problems {...props} />;
  else if (route === 'options') page = <Settings {...props} setMe={setMe} />;
  const current = review ? 'today' : TABS.some(([id]) => id === route) ? route : 'today';

  return (
    <>
      <header>
        <a className="brand" href="#today">코테 복습</a>
        {isDemo && <span className="demo">체험판 · 예시 데이터</span>}
        <nav>
          {TABS.map(([id, name]) => (
            <a key={id} href={`#${id}`} aria-current={current === id ? 'page' : undefined}>{name}</a>
          ))}
        </nav>
      </header>
      {page}
      <div className="toast-area" role="status">
        {toast && <p className={toast.bad ? 'toast bad' : 'toast'}>{toast.text}</p>}
      </div>
    </>
  );
}
