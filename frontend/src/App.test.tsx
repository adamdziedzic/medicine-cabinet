import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import {
  RouterProvider,
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  Outlet,
} from "@tanstack/react-router";
import Dashboard from "./Dashboard.tsx";
import SlotPage from "./SlotPage.tsx";

vi.stubGlobal(
  "fetch",
  vi.fn((url: string) => {
    const urlStr = url.toString();
    if (urlStr.includes("/api/slots")) {
      return Promise.resolve({
        ok: true,
        json: () => Promise.resolve({ Morning: "08:00", Evening: "20:00" }),
      } as Response);
    }
    return Promise.resolve({
      ok: true,
      json: () => Promise.resolve([]),
    } as Response);
  }),
);

afterEach(() => {
  cleanup();
});

function createTestRouter(initialPath = "/") {
  const rootRoute = createRootRoute({ component: () => <Outlet /> });
  const indexRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: "/",
    component: Dashboard,
  });
  const slotRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: "/slot/$slotName",
    component: SlotPage,
  });
  const routeTree = rootRoute.addChildren([indexRoute, slotRoute]);
  return createRouter({
    routeTree,
    history: createMemoryHistory({ initialEntries: [initialPath] }),
  });
}

function renderApp(initialPath = "/") {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });
  const testRouter = createTestRouter(initialPath);
  return render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={testRouter} />
    </QueryClientProvider>,
  );
}

describe("App", () => {
  it("renders Morning and Evening slot navigation on dashboard", async () => {
    renderApp();
    expect(await screen.findByText("Rano")).toBeTruthy();
    expect(screen.getByText("Wieczór")).toBeTruthy();
  });

  it("navigates to morning slot page", async () => {
    renderApp("/slot/morning");
    expect(await screen.findByRole("heading", { name: "Rano" })).toBeTruthy();
  });

  it("navigates to evening slot page", async () => {
    renderApp("/slot/evening");
    expect(
      await screen.findByRole("heading", { name: "Wieczór" }),
    ).toBeTruthy();
  });
});
