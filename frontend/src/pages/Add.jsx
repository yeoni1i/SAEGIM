import { useRef, useState } from 'react';
import { api } from '../api.js';
import { addDays, daysBetween, first, niceDay, today } from '../policy.js';
import { SITES, siteOf } from '../sites.js';

export const CATEGORIES = ['구현', '완전 탐색', 'DFS/BFS', 'DP', '그리디', '이분 탐색', '스택/큐', '해시', '힙',
  '정렬', '최단 경로', '투 포인터', '문자열', '트리'];
const METHODS = [['EASY', '쉽게 풂'], ['HINT', '힌트 봄'], ['ANSWER', '답 봄']];
const EMPTY = { url: '', title: '', solveMethod: '', category: '', memo: '' };

export default function Add({ notify, fail }) {
  const [form, setForm] = useState(EMPTY);
  const [when, setWhen] = useState('today');
  const [custom, setCustom] = useState('');
  const [busy, setBusy] = useState(false);
  const urlInput = useRef();
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });

  const day = today();
  const solvedOn = when === 'today' ? day : when === 'yesterday' ? addDays(day, -1) : custom;
  const link = siteOf(form.url);
  const plan = solvedOn && form.solveMethod ? first(form.solveMethod, solvedOn) : null;
  const firstDay = plan && (daysBetween(day, plan.nextReviewOn) < 0 ? day : plan.nextReviewOn);

  const submit = async (event) => {
    event.preventDefault();
    setBusy(true);
    try {
      const saved = await api.post('/api/cards', { ...form, solvedOn });
      const reviewDay = saved.nextReviewOn < day ? day : saved.nextReviewOn;
      notify(`‘${saved.title}’ 등록 완료. 첫 복습은 ${niceDay(reviewDay)}이에요.`);
      setForm(EMPTY); // 푼 날은 그대로 두어 여러 문제를 이어서 등록하기 쉽게 한다.
      urlInput.current.focus();
    } catch (e) {
      fail(e);
    } finally {
      setBusy(false);
    }
  };

  return (
    <main className="page narrow">
      <h1>푼 문제 등록</h1>
      <form onSubmit={submit} className="form">
        <div>
          <label htmlFor="add-url">문제 링크</label>
          <input id="add-url" ref={urlInput} required inputMode="url" autoComplete="off" value={form.url}
            placeholder="https://school.programmers.co.kr/…" onChange={set('url')} />
          {form.url && <p className="sub">{link ? `${SITES[link.site]} 문제로 등록해요.` : '올바른 링크인지 확인해 주세요.'}</p>}
        </div>
        <div>
          <label htmlFor="add-title">제목</label>
          <input id="add-title" required maxLength="200" autoComplete="off" value={form.title} onChange={set('title')} />
        </div>
        <fieldset>
          <legend>푼 날</legend>
          <div className="choices">
            {[['today', '오늘'], ['yesterday', '어제'], ['custom', '직접 선택']].map(([id, name]) => (
              <label key={id}><input type="radio" name="when" checked={when === id} onChange={() => setWhen(id)} /><span>{name}</span></label>
            ))}
          </div>
          {when === 'custom' && (
            <input type="date" aria-label="푼 날짜" required max={day} value={custom} onChange={(e) => setCustom(e.target.value)} />
          )}
        </fieldset>
        <fieldset>
          <legend>어떻게 풀었나요?</legend>
          <div className="choices">
            {METHODS.map(([id, name]) => (
              <label key={id}><input type="radio" name="method" required checked={form.solveMethod === id}
                onChange={() => setForm({ ...form, solveMethod: id })} /><span>{name}</span></label>
            ))}
          </div>
        </fieldset>
        <div>
          <label htmlFor="add-category">유형 <small>선택</small></label>
          <input id="add-category" list="categories" maxLength="30" autoComplete="off" value={form.category} onChange={set('category')} />
          <datalist id="categories">{CATEGORIES.map((c) => <option key={c} value={c} />)}</datalist>
        </div>
        <div>
          <label htmlFor="add-memo">핵심 아이디어 한 줄 <small>선택</small></label>
          <textarea id="add-memo" rows="2" maxLength="500" value={form.memo} onChange={set('memo')} />
        </div>
        {firstDay && <p className="plan">첫 복습은 <strong>{niceDay(firstDay)}</strong>이에요.</p>}
        <button className="primary" disabled={busy}>{busy ? '등록하는 중…' : '등록하기'}</button>
      </form>
    </main>
  );
}
