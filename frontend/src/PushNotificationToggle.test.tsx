import { render, screen, cleanup } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import PushNotificationToggle from "./PushNotificationToggle.tsx";

function mockFetchByUrl(mocks: Record<string, unknown>) {
  global.fetch = vi.fn((url: string) => {
    const body = mocks[url];
    return Promise.resolve({
      ok: true,
      status: 200,
      statusText: "OK",
      type: "basic",
      headers: new Headers({ "content-type": "application/json" }),
      json: () => Promise.resolve(body),
      text: () =>
        Promise.resolve(typeof body === "string" ? body : JSON.stringify(body)),
      clone() {
        return this;
      },
    });
  }) as unknown as typeof global.fetch;
}

function mockServiceWorkerWithSubscription(existing: PushSubscription | null) {
  const subscribeMock = vi.fn(() =>
    Promise.resolve({
      endpoint: "https://push.example.com/sub/abc",
      toJSON: () => ({
        endpoint: "https://push.example.com/sub/abc",
        keys: { p256dh: "test-p256dh-key", auth: "test-auth-key" },
      }),
    }),
  );

  Object.defineProperty(navigator, "serviceWorker", {
    value: {
      ready: Promise.resolve({
        pushManager: {
          getSubscription: () => Promise.resolve(existing),
          subscribe: subscribeMock,
        },
      }),
    },
    writable: true,
    configurable: true,
  });

  return subscribeMock;
}

describe("PushNotificationToggle", () => {
  const originalNotification = global.Notification;

  beforeEach(() => {
    vi.restoreAllMocks();
  });

  afterEach(() => {
    cleanup();
    Object.defineProperty(global, "Notification", {
      value: originalNotification,
      writable: true,
      configurable: true,
    });
  });

  it("shows enable button when notifications are not yet granted", async () => {
    Object.defineProperty(global, "Notification", {
      value: { permission: "default" },
      writable: true,
      configurable: true,
    });
    mockServiceWorkerWithSubscription(null);
    mockFetchByUrl({});

    render(<PushNotificationToggle />);

    expect(
      await screen.findByRole("button", { name: /powiadomienia/i }),
    ).toBeTruthy();
  });

  it("subscribes to push and sends subscription to backend on click", async () => {
    Object.defineProperty(global, "Notification", {
      value: {
        permission: "default",
        requestPermission: () =>
          Promise.resolve("granted" as NotificationPermission),
      },
      writable: true,
      configurable: true,
    });
    const subscribeMock = mockServiceWorkerWithSubscription(null);
    mockFetchByUrl({
      "/api/push/vapid-key": { publicKey: "BTestVapidPublicKey123" },
    });

    render(<PushNotificationToggle />);
    const user = userEvent.setup();
    await user.click(
      await screen.findByRole("button", { name: /powiadomienia/i }),
    );

    expect(subscribeMock).toHaveBeenCalledWith({
      userVisibleOnly: true,
      applicationServerKey: "BTestVapidPublicKey123",
    });
    const calls = (global.fetch as ReturnType<typeof vi.fn>).mock.calls as [
      string,
      RequestInit,
    ][];
    const subscribeCall = calls.find(([url]) =>
      url.includes("/api/push/subscribe"),
    );
    expect(subscribeCall).toBeDefined();
    const body = JSON.parse(subscribeCall![1].body as string);
    expect(body.endpoint).toBe("https://push.example.com/sub/abc");
  });

  it("shows active state when already subscribed", async () => {
    Object.defineProperty(global, "Notification", {
      value: { permission: "granted" },
      writable: true,
      configurable: true,
    });
    mockServiceWorkerWithSubscription({
      endpoint: "https://push.example.com/existing",
    } as PushSubscription);
    mockFetchByUrl({});

    render(<PushNotificationToggle />);

    expect(await screen.findByText(/powiadomienia włączone/i)).toBeTruthy();
  });
});
