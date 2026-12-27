import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import { niceDay } from '../policy.js';
import { SITES } from '../sites.js';
import { RESULTS } from './Review.jsx';

const STATUS = { ACTIVE: '복습 중', PAUSED: '멈춤', GRADUATED: '졸업' };
const RESULT_NAMES = Object.fromEntries(RESULTS.map(([id, name]) => [id, name]));

export default function Problems({ notify, fail }) {
  const [filter, setFilter] = useState({ q: '', site: '', stage: '', status: '' });
  const [cards, setCards] = useState(null);
  const [open, setOpen] = useState(null);
  const set = (key) => (e) => setFilter({ ...filter, [key]: e.target.value });

  const load = useCallback(() => {
    const query = new URLSearchParams(Object.entries(filter).filter(([, v]) => v));
    return api.get(`/api/cards?${query}`);
  }, [filter]);

  useEffect(() => {
    let latest = true; // 늦게 도착한 이전 검색 결과는 버린다.
    const timer = setTimeout(() => load().then((d) => latest && setCards(d)).catch(fail), 200);
    return () => { latest = false; clearTimeout(timer); };
  }, [load, fail]);

  const reload = () => load().then(setCards).catch(fail);
  const filtered = Object.values(filter).some(Boolean);

  return (
    <main className="page">
      <h1>내 문제</h1>
      <div className="filters">
        <input type="search" id="filter-q" aria-label="제목이나 유형 검색" placeholder="제목이나 유형 검색" value={filter.q} onChange={set('q')} />
        <select id="filter-site" aria-label="사이트" value={filter.site} onChange={set('site')}>
          <option value="">모든 사이트</option>
          {Object.entries(SITES).map(([id, name]) => <option key={id} value={id}>{name}</option>)}
        </select>
        <select id="filter-stage" aria-label="단계" value={filter.stage} onChange={set('stage')}>
          <option value="">모든 단계</option>
          {[1, 2, 3, 4, 5].map((s) => <option key={s} value={s}>{s}단계</option>)}
        </select>
        <select id="filter-status" aria-label="상태" value={filter.status} onChange={set('status')}>
          <option value="">모든 상태</option>
          {Object.entries(STATUS).map(([id, name]) => <option key={id} value={id}>{name}</option>)}
        </select>
      </div>
      {cards && !cards.length && <p>{filtered ? '조건에 맞는 문제가 없어요.' : '아직 등록한 문제가 없어요.'}</p>}
      <ul className="list">
        {cards?.map((card) => (
          <li key={card.id}>
            <div className="problem-list-row">

    <a className="row" href={`#review-${card.id}`}>

        <span className="row-main">
            <strong>{card.title}</strong>

            <span className="sub">
                {[SITES[card.site], card.category]
                    .filter(Boolean).join(' · ')}
            </span>
        </span>

        <span className="row-side">
            <span>
                {card.status === 'ACTIVE'
                    ? `${card.stage}단계`
                    : STATUS[card.status]}
            </span>

            {card.status === 'ACTIVE' && card.nextReviewOn && (
                <span className="sub">
                    다음 복습 {niceDay(card.nextReviewOn)}
                </span>
            )}
        </span>
    </a>

    <button
        type="button"
        className="manage-button"
        aria-expanded={open === card.id}
        onClick={() => setOpen(
            open === card.id ? null : card.id
        )}
    >
        {open === card.id ? '닫기' : '관리'}
    </button>

</div>
            {open === card.id && (
              <Detail card={card} notify={notify} fail={fail}
                onChange={() => { reload(); }} onDelete={() => { setOpen(null); reload(); }} />
            )}
          </li>
        ))}
      </ul>
    </main>
  );
}

function Detail({ card, notify, fail, onChange, onDelete }) {
  const [logs, setLogs] = useState([]);
  const [form, setForm] = useState({ title: card.title, category: card.category ?? '', memo: card.memo ?? '' });
  const [confirming, setConfirming] = useState(false);
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });
  const active = card.status === 'ACTIVE';

  useEffect(() => { api.get(`/api/cards/${card.id}`).then((d) => setLogs(d.logs)).catch(fail); }, [card.id, fail]);

  const update = (status, message) => api.patch(`/api/cards/${card.id}`, { ...form, status })
    .then(() => { notify(message); onChange(); }).catch(fail);
  const remove = () => api.delete(`/api/cards/${card.id}`)
    .then(() => { notify('문제를 지웠어요.'); onDelete(); }).catch(fail);

  return (
    <div className="detail">
      <form className="form" onSubmit={(e) => { e.preventDefault(); update(null, '저장했어요.'); }}>
        <div><label htmlFor="edit-title">제목</label>
          <input id="edit-title" required maxLength="200" value={form.title} onChange={set('title')} /></div>
        <div><label htmlFor="edit-category">유형</label>
          <input id="edit-category" maxLength="30" value={form.category} onChange={set('category')} /></div>
        <div><label htmlFor="edit-memo">핵심 아이디어</label>
          <textarea id="edit-memo" rows="2" maxLength="500" value={form.memo} onChange={set('memo')} /></div>
        <div className="actions">
          <button className="primary">저장</button>
          <a className="button" href={card.url} target="_blank" rel="noopener noreferrer">문제 열기</a>
          <button type="button" onClick={() => update(active ? 'PAUSED' : 'ACTIVE', active ? '복습을 멈췄어요.' : '복습을 다시 시작해요.')}>
            {active ? '복습 멈추기' : '다시 복습하기'}
          </button>
          {confirming
            ? <button type="button" className="danger" onClick={remove}>기록까지 정말 지우기</button>
            : <button type="button" className="quiet" onClick={() => setConfirming(true)}>지우기</button>}
        </div>
      </form>
      <div>
        <h2>복습 이력</h2>
        <ol className="history">
          <li><span>{niceDay(card.solvedOn)}</span>처음 풂</li>
          {logs.map((log, i) => (
            <li key={i}><span>{niceDay(log.reviewedOn)}</span>{log.stage}단계 · {RESULT_NAMES[log.result]}</li>
          ))}
        </ol>
      </div>
    </div>
  );
}
