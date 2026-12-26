import { useEffect, useState } from 'react';
import { api, isDemo } from '../api.js';
import { disablePush, enablePush, needsHomeScreen, pushEnabled, pushSupported } from '../push.js';

const TIMES = Array.from({ length: 48 }, (_, i) => `${String(i >> 1).padStart(2, '0')}:${i % 2 ? '30' : '00'}`);
const label = (time) => {
  const [h, m] = time.split(':').map(Number);
  return `${h < 12 ? '오전' : '오후'} ${h % 12 || 12}시${m ? ` ${m}분` : ''}`;
};

export default function Settings({ me, setMe, notify, fail }) {
  const [form, setForm] = useState({ morningTime: me.morningTime, eveningTime: me.eveningTime ?? '',
    dailyLimit: me.dailyLimit, emailEnabled: me.emailEnabled });
  const [push, setPush] = useState(false);
  const [busy, setBusy] = useState(false);
  const [local, setLocal] = useState(false);
  const [confirming, setConfirming] = useState(false);

  useEffect(() => {
    pushEnabled().then(setPush).catch(() => {});
    api.get('/api/auth/options').then((o) => setLocal(o.localLogin && !isDemo)).catch(() => {});
  }, []);

  const save = (event) => {
    event.preventDefault();
    api.patch('/api/settings', {
      ...form, eveningTime: form.eveningTime || null, dailyLimit: Number(form.dailyLimit),
      timezone: Intl.DateTimeFormat().resolvedOptions().timeZone || me.timezone,
    }).then((saved) => { setMe(saved); notify('설정을 저장했어요.'); }).catch(fail);
  };

  const togglePush = async () => {
    setBusy(true);
    try {
      if (push) await disablePush(); else await enablePush(me.vapidPublicKey);
      setPush(!push);
      notify(push ? '이 기기의 푸시 알림을 껐어요.' : '이 기기로 푸시 알림을 보내드릴게요.');
    } catch (e) {
      fail(e);
    } finally {
      setBusy(false);
    }
  };

  const test = () => api.post('/api/local/notify-now')
    .then(({ sent }) => notify(sent ? '알림을 보냈어요. 이메일은 서버 실행 창에 출력돼요.' : '오늘 복습할 문제가 없거나 켜진 알림이 없어요.'))
    .catch(fail);
  const logout = async () => {
    try {
      if (push) await disablePush();
      await api.post('/api/auth/logout');
      window.location.hash = 'today';
      setMe(null);
    } catch (e) { fail(e); }
  };
  const leave = () => api.delete('/api/me').then(() => setMe(null)).catch(fail);

  let pushNote = '켜면 이 기기로 알림이 와요.';
  if (isDemo) pushNote = '체험판에서는 알림을 보내지 않아요.';
  else if (needsHomeScreen) pushNote = '아이폰과 아이패드는 공유 버튼에서 홈 화면에 추가한 뒤, 그 아이콘으로 열어야 켤 수 있어요.';
  else if (!pushSupported) pushNote = '이 브라우저는 푸시 알림을 지원하지 않아요.';

  return (
    <main className="page narrow">
      <h1>설정</h1>
      <form className="form" onSubmit={save}>
        <div>
          <label htmlFor="set-morning">아침 알림</label>
          <select id="set-morning" value={form.morningTime} onChange={(e) => setForm({ ...form, morningTime: e.target.value })}>
            {TIMES.map((t) => <option key={t} value={t}>{label(t)}</option>)}
          </select>
        </div>
        <div>
          <label htmlFor="set-evening">저녁 알림</label>
          <select id="set-evening" value={form.eveningTime} onChange={(e) => setForm({ ...form, eveningTime: e.target.value })}>
            <option value="">보내지 않음</option>
            {TIMES.filter((t) => t > form.morningTime).map((t) => <option key={t} value={t}>{label(t)}</option>)}
          </select>
          <p className="sub">복습이 남아 있을 때만 보내요.</p>
        </div>
        <div>
          <label htmlFor="set-limit">하루에 복습할 문제 수</label>
          <input id="set-limit" type="number" min="1" max="30" required value={form.dailyLimit}
            onChange={(e) => setForm({ ...form, dailyLimit: e.target.value })} />
        </div>
        <div>
          <label className="check"><input type="checkbox" checked={form.emailEnabled && Boolean(me.email)} disabled={!me.email}
            onChange={(e) => setForm({ ...form, emailEnabled: e.target.checked })} />이메일 알림</label>
          <p className="sub">{me.email ?? '계정에서 이메일을 받지 못해 푸시 알림만 쓸 수 있어요.'}</p>
        </div>
        <button className="primary">저장</button>
      </form>
      <section>
        <h2>푸시 알림</h2>
        <p>{pushNote}</p>
        <div className="actions">
          {pushSupported && <button disabled={busy} onClick={togglePush}>{push ? '이 기기에서 끄기' : '이 기기에서 켜기'}</button>}
          {local && <button onClick={test}>지금 알림 보내 보기</button>}
        </div>
      </section>
      <section>
        <h2>계정</h2>
        <p>{me.name}</p>
        <div className="actions">
          <button onClick={logout}>로그아웃</button>
          {confirming
            ? <button className="danger" onClick={leave}>모든 기록을 지우고 탈퇴</button>
            : <button className="quiet" onClick={() => setConfirming(true)}>탈퇴</button>}
        </div>
      </section>
    </main>
  );
}
