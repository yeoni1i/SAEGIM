// 웹 푸시를 받아 알림으로 보여준다.
self.addEventListener('push', (event) => {
  const text = event.data ? event.data.text() : '오늘 복습할 문제가 있어요';
  event.waitUntil(self.registration.showNotification('코테 복습', {
    body: text, icon: './icon-192.png', tag: 'today-review',
  }));
});

self.addEventListener('notificationclick', (event) => {
  event.notification.close();
  event.waitUntil((async () => {
    const windows = await self.clients.matchAll({ type: 'window' });
    if (windows.length) return windows[0].focus();
    return self.clients.openWindow('./#today');
  })());
});
