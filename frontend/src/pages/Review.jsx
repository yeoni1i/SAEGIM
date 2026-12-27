import { useEffect, useState } from 'react';
import { api } from '../api.js';
import { mode, next, niceDay, today, STAGE_DAYS } from '../policy.js';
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
  const [logs, setLogs] = useState([]);

  useEffect(() => {
    api.get(`/api/cards/${id}`)
        .then((d) => {
          setCard(d.card);
          setLogs(d.logs ?? []);
        })
        .catch((e) =>
            e.status === 404 ? setMissing(true) : fail(e)
        );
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
      <main className="page review-page">

        <a href="#today" className="back">
          ← 오늘 목록
        </a>

        <h1>{card.title}</h1>

        <p className="sub">
          {[SITES[card.site], card.category]
              .filter(Boolean).join(' · ')}
        </p>

        <div className="review-layout">

          {/* 왼쪽: 복습 진행 */}
          <section className="review-panel">

            <div className="review-guide">
              <h2>{card.stage}단계 · {how.name}</h2>
              <p>{how.guide}</p>
            </div>

            <a
                className="button problem-open"
                href={card.url}
                target="_blank"
                rel="noopener noreferrer"
            >
              문제 열기 ↗
            </a>

            {card.memo && (
                <>
                  <button
                      className="hint-button"
                      onClick={() => setMemo(!memo)}
                      aria-expanded={memo}
                  >
                    💡 {memo ? '힌트 접기' : '내 힌트 보기'}
                  </button>

                  {memo && (
                      <div className="memo">
                        {card.memo}
                      </div>
                  )}
                </>
            )}

            <div className="review-divider" />

            <h2>복습 결과</h2>

            {due ? (
                <div className="review-results">
                  {RESULTS.map(([result, name, tone]) => {
                    const plan = next(
                        card.stage, result, day
                    );

                    return (
                        <button
                            key={result}
                            className={tone}
                            disabled={busy}
                            onClick={() => record(result)}
                        >
                          <strong>{name}</strong>

                          <span>
                                        {plan.nextReviewOn
                                            ? `다음 복습 ${niceDay(plan.nextReviewOn)}`
                                            : '복습 졸업'}
                                    </span>
                        </button>
                    );
                  })}
                </div>
            ) : (
                <p className="sub">
                  {card.status === 'ACTIVE' && card.nextReviewOn
                      ? `다음 복습은 ${niceDay(card.nextReviewOn)}이에요.`
                      : '지금은 복습 중인 문제가 아니에요.'}
                </p>
            )}
          </section>

          {/* 오른쪽: 복습 히스토리 */}
          <section className="review-panel">

            <h2>복습 히스토리</h2>

            <p className="sub">현재 복습 단계</p>

            <div className="review-stages">
              {STAGE_DAYS.map((day, i) => (
                  <div
                      key={day}
                      className={
                        card.status === 'GRADUATED'
                            ? 'stage-item completed'
                            : i + 1 === card.stage
                                ? 'stage-item current'
                                : 'stage-item'
                      }
                  >
                    <div className="stage-bar" />
                    <span>{day}일</span>
                  </div>
              ))}
            </div>

            <div className="review-divider" />

            <ol className="review-timeline">

              {/* 다음 복습 일정 */}
              {card.status === 'ACTIVE' &&
                  card.nextReviewOn && (
                      <li>
                        <strong>다음 복습</strong>
                        <p className="sub">
                          {niceDay(card.nextReviewOn)}
                        </p>
                      </li>
                  )}

              {/* 이전 복습 기록 */}
              {[...logs]
                  .sort((a, b) =>
                      b.reviewedOn.localeCompare(a.reviewedOn)
                  )
                  .map((log, i) => {

                    const result = RESULTS.find(
                        ([id]) => id === log.result
                    );

                    return (
                        <li key={i}>
                          <strong>{log.reviewedOn}</strong>

                          <p className="sub">
                            {log.stage}단계 복습
                          </p>

                          <span
                              className={`history-badge ${result?.[2] ?? ''}`}
                          >
                                        {result?.[1] ?? log.result}
                                    </span>
                        </li>
                    );
                  })}

              {/* 최초 풀이 기록 */}
              <li>
                <strong>{card.solvedOn}</strong>
                <p className="sub">최초 풀이</p>
              </li>

            </ol>

          </section>
        </div>
      </main>
  );
}
