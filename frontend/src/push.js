import { api, isDemo } from './api.js';

export const pushSupported = !isDemo && 'serviceWorker' in navigator && 'PushManager' in window && 'Notification' in window;
export const needsHomeScreen = !isDemo && !pushSupported && /iPhone|iPad/.test(navigator.userAgent);

const registration = () => navigator.serviceWorker.register('./sw.js').then(() => navigator.serviceWorker.ready);

export async function pushEnabled() {
  if (!pushSupported) return false;
  const found = await navigator.serviceWorker.getRegistration();
  return Boolean(await found?.pushManager.getSubscription());
}

export async function enablePush(vapidPublicKey) {
  if (await Notification.requestPermission() !== 'granted') {
    throw new Error('브라우저 설정에서 이 사이트의 알림을 허용해 주세요.');
  }
  const base64 = vapidPublicKey.replace(/-/g, '+').replace(/_/g, '/');
  const key = Uint8Array.from(atob(base64), (c) => c.charCodeAt(0));
  const ready = await registration();
  const subscription = await ready.pushManager.subscribe({ userVisibleOnly: true, applicationServerKey: key });
  const { endpoint, keys } = subscription.toJSON();
  try {
    await api.post('/api/push-subscriptions', { endpoint, keys });
  } catch (error) {
    await subscription.unsubscribe();
    throw error;
  }
}

export async function disablePush() {
  const found = await navigator.serviceWorker.getRegistration();
  const subscription = await found?.pushManager.getSubscription();
  if (!subscription) return;
  await api.delete('/api/push-subscriptions', { endpoint: subscription.endpoint });
  await subscription.unsubscribe();
}
