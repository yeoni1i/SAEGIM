import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { mode, next, niceDay, today } from '../policy.js';
import { SITES } from '../sites.js';

export const RESULTS = [
  ['SOLVED', '혼자 해결', 'good'],
  ['HINT', '힌트 봄', 'warn'],
  ['FAILED', '못 풂', 'bad'],
];

export default function Review({ id, notify, fail }) {
  const [card, setCard] = useState(null);
  const [memo, setMemo] = useState(false);
  const [busy, setBusy] = useState(false);
  const [missing, setMissing] = useState(false);

  useEffect(() => {
    api.get(`/api/cards/${id}`).then((d) => setCard(d.card))
      .catch((e) => (e.status === 404 ? setMissing(true) : fail(e)));
  }, [id, fail]);

  if (missing) return <main className="page"><p>문제를 찾을 수 없어요.</p><a className="button" href="#today">오늘로 돌아가기</a></main>;
  if (!card) return <main className="page"><p>불러오는 중…</p></main>;

  const day = today();
  const due = card.status === 'ACTIVE' && card.nextReviewOn <= day;
  const how = mode(card.stage);

  const record = async (result) => {
    setBusy(true);
    try {
      const saved = await api.post(`/api/cards/${id}/reviews`, { result });
      notify(saved.status === 'GRADUATED'
        ? `졸업! ${card.title} 복습을 모두 마쳤어요.`
        : `기록했어요. 다음 복습은 ${niceDay(saved.nextReviewOn)}이에요.`);
      window.location.hash = 'today';
    } catch (e) {
      setBusy(false);
      fail(e);
    }
  };

  return (
    <main className="page narrow">
      <a href="#today" className="back">오늘 목록</a>
      <h1>{card.title}</h1>
      <p className="sub">{[SITES[card.site], card.category].filter(Boolean).join(' · ')}</p>
      <div className="guide">
        <h2>{card.stage}단계 · {how.name}</h2>
        <p>{how.guide}</p>
        <a className="button" href={card.url} target="_blank" rel="noopener noreferrer">문제 열기</a>
      </div>
      {card.memo && (memo
        ? <p className="memo">{card.memo}</p>
        : <button className="quiet" onClick={() => setMemo(true)}>내 메모 보기(힌트)</button>)}
      {due ? (
        <>
          <h2>어떻게 됐나요?</h2>
          <div className="results">
            {RESULTS.map(([result, name, tone]) => {
              const plan = next(card.stage, result, day);
              return (
                <button key={result} className={tone} disabled={busy} onClick={() => record(result)}>
                  <strong>{name}</strong>
                  <span>{plan.nextReviewOn ? `다음 복습 ${niceDay(plan.nextReviewOn)}` : '복습 졸업'}</span>
                </button>
              );
            })}
          </div>
        </>
      ) : <p className="notice">{card.nextReviewOn && card.status === 'ACTIVE'
        ? `다음 복습은 ${niceDay(card.nextReviewOn)}이에요.` : '지금은 복습 중인 문제가 아니에요.'}</p>}
    </main>
  );
}
