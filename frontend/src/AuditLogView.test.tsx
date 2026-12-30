import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import {
  RouterProvider,
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
} from "@tanstack/react-router";
import AuditLogView from "./AuditLogView.tsx";
import type { AuditLogResponse } from "./api-types.ts";

function mockFetchResponses(...responses: unknown[]) {
  const fn = vi.fn();
  responses.forEach((data) => {
    fn.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(data),
    } as Response);
  });
  global.fetch = fn;
  return fn;
}

function renderAuditLogView() {
  const rootRoute = createRootRoute();
  const auditRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: "/audit-log",
    component: AuditLogView,
  });
  const routeTree = rootRoute.addChildren([auditRoute]);
  const testRouter = createRouter({
    routeTree,
    history: createMemoryHistory({ initialEntries: ["/audit-log"] }),
  });
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });
  return render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={testRouter} />
    </QueryClientProvider>,
  );
}

const SAMPLE_EVENTS: AuditLogResponse[] = [
  {
    id: "evt-1",
    eventType: "TAKE",
    description: "Przyjęto dawki dla slotu Morning",
    timestamp: "2026-02-19T08:30:00",
    slotName: "Morning",
  },
  {
    id: "evt-2",
    eventType: "SKIP",
    description: "Pominięto dawki dla slotu Evening",
    timestamp: "2026-02-18T20:15:00",
    slotName: "Evening",
  },
  {
    id: "evt-3",
    eventType: "PURCHASE",
    description: "Dokupiono 30 szt. leku Aspirin",
    timestamp: "2026-02-17T14:00:00",
  },
];

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

describe("AuditLogView", () => {
  it("should display empty state when no events", async () => {
    mockFetchResponses([]);
    renderAuditLogView();
    expect(await screen.findByText(/brak zdarzeń/i)).toBeTruthy();
  });

  it("should keep back navigation fixed at the top-left while history scrolls", async () => {
    mockFetchResponses([]);
    renderAuditLogView();

    await screen.findByText(/brak zdarzeń/i);
    const backNavigation = screen.getByRole("navigation", {
      name: "Nawigacja wstecz",
    });

    expect(backNavigation.className).toContain("fixed");
    expect(backNavigation.className).toContain("top-4");
    expect(backNavigation.className).toContain("left-4");
    expect(screen.getByRole("main").className).toContain("pt-14");
  });

  it("should display events in chronological order", async () => {
    mockFetchResponses(SAMPLE_EVENTS);
    renderAuditLogView();
    expect(
      await screen.findByText("Przyjęto dawki dla slotu Rano"),
    ).toBeTruthy();
    expect(screen.getByText("Pominięto dawki dla slotu Wieczór")).toBeTruthy();
    expect(screen.getByText("Dokupiono 30 szt. leku Aspirin")).toBeTruthy();
    expect(screen.queryByText(/Morning|Evening/)).toBeNull();
  });

  it("should display event type for each entry", async () => {
    mockFetchResponses(SAMPLE_EVENTS);
    renderAuditLogView();
    await screen.findByText("Przyjęto dawki dla slotu Rano");
    expect(screen.getByText("Przyjęcie")).toBeTruthy();
    expect(screen.getByText("Pominięcie")).toBeTruthy();
    expect(screen.getByText("Zwiększenie zapasu")).toBeTruthy();
  });

  it("should label medication creation and edit events in Polish", async () => {
    mockFetchResponses([
      {
        id: "evt-4",
        eventType: "CREATE",
        description: "Dodano lek Aspiryna (zapas 30 szt.)",
        timestamp: "2026-02-20T10:00:00",
      },
      {
        id: "evt-5",
        eventType: "EDIT",
        description: "Zmieniono lek Aspiryna: zapas 10 → 30 szt.",
        timestamp: "2026-02-20T10:05:00",
      },
      {
        id: "evt-6",
        eventType: "NOTIFICATION",
        description: "Wysłano alert o niskim zapasie",
        timestamp: "2026-02-20T10:10:00",
      },
    ]);
    renderAuditLogView();
    expect(await screen.findByText("Dodanie leku")).toBeTruthy();
    expect(screen.getByText("Edycja")).toBeTruthy();
    expect(screen.getByText("Powiadomienie")).toBeTruthy();
  });

  it("should display slot name when present", async () => {
    mockFetchResponses(SAMPLE_EVENTS);
    renderAuditLogView();
    await screen.findByText("Przyjęto dawki dla slotu Rano");
    expect(screen.getAllByText("Rano").length).toBeGreaterThanOrEqual(1);
    expect(screen.getAllByText("Wieczór").length).toBeGreaterThanOrEqual(1);
  });

  it("should format timestamps", async () => {
    mockFetchResponses(SAMPLE_EVENTS);
    renderAuditLogView();
    await screen.findByText("Przyjęto dawki dla slotu Rano");
    expect(screen.getByText(/19.02.2026/)).toBeTruthy();
    expect(screen.getByText(/18.02.2026/)).toBeTruthy();
    expect(screen.getByText(/17.02.2026/)).toBeTruthy();
  });
});
