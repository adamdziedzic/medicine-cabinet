/// <reference lib="webworker" />
import { cleanupOutdatedCaches, precacheAndRoute } from "workbox-precaching";
import {
  getDoseActionRequest,
  getNotificationRoute,
} from "./notificationHelpers";

type NotificationActionOption = {
  action: string;
  title: string;
  icon?: string;
};

declare global {
  interface NotificationOptions {
    actions?: NotificationActionOption[];
    timestamp?: number;
  }
}

declare let self: ServiceWorkerGlobalScope;

cleanupOutdatedCaches();
precacheAndRoute(self.__WB_MANIFEST);

type ReminderPayload = {
  title?: string;
  body?: string;
  slot?: string;
};

self.addEventListener("push", (event: PushEvent) => {
  const data = (event.data?.json() ?? {
    title: "PillStack",
    body: "Czas na dawkę!",
  }) as ReminderPayload;
  const title = data.title ?? "PillStack";
  const hasDoseSlot = data.slot === "Morning" || data.slot === "Evening";
  const actions: NotificationActionOption[] = hasDoseSlot
    ? [
        { action: "take", title: "Weź" },
        { action: "skip", title: "Pomiń" },
      ]
    : [];

  event.waitUntil(
    self.registration.showNotification(title, {
      body: data.body ?? "Czas na dawkę!",
      icon: "/pwa-icon.svg",
      badge: "/pwa-icon.svg",
      timestamp: Date.now(),
      requireInteraction: true,
      data: {
        slot: data.slot,
        route: getNotificationRoute(data.slot),
      },
      actions,
    }),
  );
});

self.addEventListener("notificationclick", (event: NotificationEvent) => {
  event.notification.close();
  const notificationData = event.notification.data as
    | { slot?: unknown }
    | undefined;
  const actionRequest = getDoseActionRequest(
    event.action,
    notificationData?.slot,
  );
  const route = getNotificationRoute(notificationData?.slot);

  if (!event.action || !actionRequest) {
    event.waitUntil(openNotificationRoute(route));
    return;
  }

  event.waitUntil(performDoseAction(actionRequest, route));
});

async function performDoseAction(
  request: { url: string; body: { slotName: "Morning" | "Evening" } },
  fallbackRoute: string,
) {
  try {
    const response = await fetch(request.url, {
      method: "POST",
      credentials: "include",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(request.body),
    });
    if (!response.ok) await openNotificationRoute(fallbackRoute);
  } catch {
    await openNotificationRoute(fallbackRoute);
  }
}

async function openNotificationRoute(route: string) {
  const url = new URL(route, self.registration.scope).href;
  const clientList = await self.clients.matchAll({
    type: "window",
    includeUncontrolled: true,
  });

  for (const client of clientList) {
    if ("navigate" in client && "focus" in client) {
      await client.navigate(url);
      return client.focus();
    }
  }

  return self.clients.openWindow(url);
}
