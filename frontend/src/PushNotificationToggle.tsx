import { useEffect, useState } from "react";
import api from "./api.ts";

type SubscriptionState =
  | "loading"
  | "unsupported"
  | "prompt"
  | "subscribed"
  | "denied";

function computeInitialState(): SubscriptionState {
  if (!("serviceWorker" in navigator) || !("Notification" in window)) {
    return "unsupported";
  }
  if (Notification.permission === "denied") {
    return "denied";
  }
  return "loading";
}

export default function PushNotificationToggle() {
  const [state, setState] = useState<SubscriptionState>(computeInitialState);

  useEffect(() => {
    if (state !== "loading") return;

    navigator.serviceWorker.ready
      .then((reg) => reg.pushManager.getSubscription())
      .then((sub) => {
        setState(
          sub && Notification.permission === "granted"
            ? "subscribed"
            : "prompt",
        );
      })
      .catch(() => setState("prompt"));
  }, [state]);

  async function handleSubscribe() {
    try {
      const permission = await Notification.requestPermission();
      if (permission !== "granted") {
        setState("denied");
        return;
      }

      const { publicKey } = await api
        .url("/api/push/vapid-key")
        .get()
        .json<{ publicKey: string }>();

      const registration = await navigator.serviceWorker.ready;
      const subscription = await registration.pushManager.subscribe({
        userVisibleOnly: true,
        applicationServerKey: publicKey,
      });

      const json = subscription.toJSON();
      await api
        .url("/api/push/subscribe")
        .post({
          endpoint: json.endpoint,
          p256dh: json.keys?.p256dh,
          auth: json.keys?.auth,
        })
        .res();

      setState("subscribed");
    } catch {
      setState("prompt");
    }
  }

  if (state === "loading" || state === "unsupported") {
    return null;
  }

  if (state === "denied") {
    return (
      <p className="text-sm text-slate-500 text-center">
        Powiadomienia zablokowane w ustawieniach przeglądarki
      </p>
    );
  }

  if (state === "subscribed") {
    return (
      <p className="text-sm text-emerald-400 text-center font-medium">
        Powiadomienia włączone
      </p>
    );
  }

  return (
    <button
      onClick={handleSubscribe}
      className="w-full rounded-2xl bg-emerald-600/20 border border-emerald-500/40 px-6 py-4 text-emerald-300 font-semibold hover:bg-emerald-600/30 active:bg-emerald-600/40 transition-colors"
    >
      Włącz powiadomienia
    </button>
  );
}
