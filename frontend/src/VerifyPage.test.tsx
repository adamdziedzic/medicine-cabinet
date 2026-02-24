import { cleanup, render, screen, waitFor } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import {
  RouterProvider,
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  Outlet,
} from "@tanstack/react-router";
import VerifyPage from "./VerifyPage.tsx";

function mockFetchByUrl(responses: Record<string, { ok: boolean }>) {
  global.fetch = vi.fn((url: string) => {
    const match = Object.entries(responses).find(([key]) => url.includes(key));
    const res = match?.[1] ?? { ok: true };
    return Promise.resolve({
      ok: res.ok,
      status: res.ok ? 200 : 400,
      statusText: res.ok ? "OK" : "Bad Request",
      type: "basic",
      clone() {
        return this;
      },
      text: () => Promise.resolve(""),
      json: () => Promise.resolve({}),
    } as unknown as Response);
  }) as unknown as typeof global.fetch;
}

function createTestRouter(initialPath: string) {
  const rootRoute = createRootRoute({ component: () => <Outlet /> });
  const verifyRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: "/auth/verify",
    component: VerifyPage,
    validateSearch: (search: Record<string, unknown>) => ({
      token: (search.token as string) || "",
    }),
  });
  const indexRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: "/",
    component: () => <div>Dashboard</div>,
  });
  const routeTree = rootRoute.addChildren([verifyRoute, indexRoute]);
  return createRouter({
    routeTree,
    history: createMemoryHistory({ initialEntries: [initialPath] }),
  });
}

function renderVerify(initialPath: string) {
  const testRouter = createTestRouter(initialPath);
  return render(<RouterProvider router={testRouter} />);
}

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

describe("VerifyPage", () => {
  it("should call verify endpoint and navigate to dashboard on success", async () => {
    mockFetchByUrl({ "/api/auth/verify": { ok: true } });
    renderVerify("/auth/verify?token=valid-token-123");

    await waitFor(() => {
      expect(screen.getByText("Dashboard")).toBeTruthy();
    });
  });

  it("should display error when token is invalid or expired", async () => {
    mockFetchByUrl({ "/api/auth/verify": { ok: false } });
    renderVerify("/auth/verify?token=expired-token");

    expect(await screen.findByText(/nieprawidłowy lub wygasł/i)).toBeTruthy();
  });

  it("should display error when token is missing", async () => {
    mockFetchByUrl({});
    renderVerify("/auth/verify");

    expect(await screen.findByText(/brak tokenu/i)).toBeTruthy();
  });
});
