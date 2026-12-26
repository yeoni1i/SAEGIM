import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import Curve from '../Curve.jsx';
import { daysBetween, mode } from '../policy.js';
import { SITES } from '../sites.js';

export default function Today({ notify, fail }) {
  const [data, setData] = useState(null);
  const load = useCallback(() => { api.get('/api/reviews/today').then(setData).catch(fail); }, [fail]);
  useEffect(() => {
    load();
    const refresh = () => { if (document.visibilityState === 'visible') load(); };
    document.addEventListener('visibilitychange', refresh);
    return () => document.removeEventListener('visibilitychange', refresh);
  }, [load]);

  if (!data) return <main className="page"><p>불러오는 중…</p></main>;
  const { cards, done, waiting, longOverdue, stageCounts } = data;
  const none = !stageCounts.some(Boolean) && !done;

  const pauseOld = () => api.post('/api/reviews/pause-overdue')
    .then(({ paused }) => { notify(`${paused}개의 복습을 멈췄어요. 내 문제에서 다시 시작할 수 있어요.`); load(); })
    .catch(fail);

  let title = `오늘 복습할 문제 ${cards.length}개`;
  if (!cards.length) title = none ? '첫 문제를 등록해 보세요' : done ? '오늘 복습을 마쳤어요' : '오늘은 복습이 없어요';

  return (
    <main>
      <section className="band">
        <div>
          <h1>{title}</h1>
          <p>{none ? '어제나 오늘 푼 문제의 링크를 넣으면 복습일을 정해 드려요.' : done ? `오늘 ${done}개를 마쳤어요.` : '점은 단계별로 복습 중인 문제 수예요.'}</p>
          <a className="button primary" href="#add">푼 문제 등록</a>
        </div>
        <Curve counts={stageCounts} />
      </section>
      <section className="page">
        {longOverdue > 0 && (
          <div className="notice">
            <p>2주 넘게 밀린 문제가 {longOverdue}개 있어요. 부담되면 잠시 멈춰 두세요.</p>
            <button onClick={pauseOld}>오래 밀린 문제 멈추기</button>
          </div>
        )}
        <ul className="list">
          {cards.map((card) => {
            const late = daysBetween(card.nextReviewOn, data.today);
            return (
              <li key={card.id}>
                <a className="row" href={`#review-${card.id}`}>
                  <span className="row-main">
                    <strong>{card.title}</strong>
                    <span className="sub">{[SITES[card.site], card.category].filter(Boolean).join(' · ')}</span>
                  </span>
                  <span className="row-side">
                    <span>{card.stage}단계 · {mode(card.stage).name}</span>
                    {late > 0 && <span className="late">{late}일 밀림</span>}
                  </span>
                  <span className="go">복습하기</span>
                </a>
              </li>
            );
          })}
        </ul>
        {waiting > 0 && (
          <p className="sub">하루 상한을 넘은 {waiting}개는 다음 날로 넘겼어요. 상한은 <a href="#options">설정</a>에서 바꿀 수 있어요.</p>
        )}
      </section>
    </main>
  );
}
