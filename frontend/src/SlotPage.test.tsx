import { cleanup, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import {
  RouterProvider,
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
} from "@tanstack/react-router";
import SlotPage from "./SlotPage.tsx";
import type { AuditLogResponse, MedicationResponse } from "./api-types.ts";

const SLOTS_CONFIG = { Morning: "08:00", Evening: "20:00" };

function mockFetchByUrl(responses: Record<string, unknown>) {
  const fn = vi.fn((url: string) => {
    const match = Object.entries(responses).find(([pattern]) =>
      url.toString().includes(pattern),
    );
    return Promise.resolve({
      ok: true,
      status: 200,
      json: () => Promise.resolve(match ? match[1] : []),
      text: () => Promise.resolve(JSON.stringify(match ? match[1] : [])),
    } as Response);
  });
  global.fetch = fn as unknown as typeof global.fetch;
  return fn;
}

function renderSlotPage(slotName: string) {
  const rootRoute = createRootRoute();
  const slotRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: "/slot/$slotName",
    component: SlotPage,
  });
  const routeTree = rootRoute.addChildren([slotRoute]);
  const testRouter = createRouter({
    routeTree,
    history: createMemoryHistory({ initialEntries: [`/slot/${slotName}`] }),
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

const MORNING_MEDS: MedicationResponse[] = [
  {
    id: "med-1",
    name: "Aspirin",
    stock: 100,
    dosageSchedule: { Morning: { quantity: 2 } },
  },
  {
    id: "med-2",
    name: "Vitamin D",
    stock: 50,
    dosageSchedule: {
      Morning: { quantity: 1 },
      Evening: { quantity: 1 },
    },
  },
  {
    id: "med-3",
    name: "Melatonin",
    stock: 30,
    dosageSchedule: { Evening: { quantity: 1 } },
  },
];

const todayAt = (hour: number) => {
  const date = new Date();
  date.setHours(hour, 5, 0, 0);
  return date.toISOString();
};

const yesterday = () => {
  const date = new Date();
  date.setDate(date.getDate() - 1);
  date.setHours(8, 5, 0, 0);
  return date.toISOString();
};

const todayEvent = (
  eventType: string,
  timestamp = todayAt(8),
): AuditLogResponse[] => [
  {
    id: "event-1",
    eventType,
    slotName: "Morning",
    description: "Aspirin, Vitamin D",
    timestamp,
  },
];

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

describe("SlotPage", () => {
  it("should display only medications for the morning slot", async () => {
    mockFetchByUrl({
      "/api/slots": SLOTS_CONFIG,
      "/api/medications": MORNING_MEDS,
    });
    renderSlotPage("morning");
    expect(await screen.findByText("Aspirin")).toBeTruthy();
    expect(screen.getByText("Vitamin D")).toBeTruthy();
    expect(screen.queryByText("Melatonin")).toBeNull();
  });

  it("should keep back navigation fixed at the top-left while content scrolls", async () => {
    mockFetchByUrl({
      "/api/slots": SLOTS_CONFIG,
      "/api/medications": MORNING_MEDS,
    });
    renderSlotPage("morning");

    await screen.findByRole("heading", { name: "Rano" });
    const backNavigation = screen.getByRole("navigation", {
      name: "Nawigacja wstecz",
    });

    expect(backNavigation.className).toContain("fixed");
    expect(backNavigation.className).toContain("top-4");
    expect(backNavigation.className).toContain("left-4");
    expect(screen.getByRole("main").className).toContain("pt-14");
  });

  it("should call take-batch on Take button click", async () => {
    const fetchMock = mockFetchByUrl({
      "/api/slots": SLOTS_CONFIG,
      "/api/medications": MORNING_MEDS,
    });
    renderSlotPage("morning");
    await screen.findByText("Aspirin");

    const user = userEvent.setup();
    await user.click(screen.getByRole("button", { name: /weź/i }));

    await waitFor(() => {
      const postCall = (fetchMock.mock.calls as [string][]).find((call) =>
        call[0]?.toString().includes("/api/actions/take-batch"),
      );
      expect(postCall).toBeTruthy();
    });
  });

  it("should call skip-batch on Skip button click", async () => {
    const fetchMock = mockFetchByUrl({
      "/api/slots": SLOTS_CONFIG,
      "/api/medications": MORNING_MEDS,
    });
    renderSlotPage("morning");
    await screen.findByText("Aspirin");

    const user = userEvent.setup();
    await user.click(screen.getByRole("button", { name: /pomiń/i }));

    await waitFor(() => {
      const postCall = (fetchMock.mock.calls as [string][]).find((call) =>
        call[0]?.toString().includes("/api/actions/skip-batch"),
      );
      expect(postCall).toBeTruthy();
    });
  });

  it("should show medication names and dosage without stock details", async () => {
    mockFetchByUrl({
      "/api/slots": SLOTS_CONFIG,
      "/api/medications": MORNING_MEDS,
    });
    renderSlotPage("morning");
    expect(await screen.findByText("Aspirin")).toBeTruthy();
    expect(screen.getByText("tabletki").closest("li")?.textContent).toContain(
      "2 tabletki",
    );
    expect(screen.queryByText(/zapas:/i)).toBeNull();
    expect(screen.queryByText(/na \d+ dni/i)).toBeNull();
  });

  it("should replace both action buttons with one full-width take status", async () => {
    mockFetchByUrl({
      "/api/slots": SLOTS_CONFIG,
      "/api/medications": MORNING_MEDS,
      "/api/audit-log": todayEvent("TAKE"),
    });
    renderSlotPage("morning");
    expect(await screen.findByText(/Wzięto dziś o 08:05/)).toBeTruthy();
    expect(screen.getByRole("status").className).toContain("w-full");
    expect(screen.queryByRole("button", { name: /weź/i })).toBeNull();
    expect(screen.queryByRole("button", { name: /pomiń/i })).toBeNull();
    expect(screen.queryByText("Dziś w tym slocie")).toBeNull();
  });

  it("should replace both action buttons with one full-width skip status", async () => {
    mockFetchByUrl({
      "/api/slots": SLOTS_CONFIG,
      "/api/medications": MORNING_MEDS,
      "/api/audit-log": todayEvent("SKIP"),
    });
    renderSlotPage("morning");
    expect(await screen.findByText(/Pominięto dziś o 08:05/)).toBeTruthy();
    expect(screen.getByRole("status").className).toContain("w-full");
    expect(screen.queryByRole("button", { name: /weź/i })).toBeNull();
    expect(screen.queryByRole("button", { name: /pomiń/i })).toBeNull();
  });

  it("should not treat yesterday's events as taken today", async () => {
    mockFetchByUrl({
      "/api/slots": SLOTS_CONFIG,
      "/api/medications": MORNING_MEDS,
      "/api/audit-log": todayEvent("TAKE", yesterday()),
    });
    renderSlotPage("morning");
    await screen.findByText("Aspirin");
    expect(
      screen.getByRole("button", { name: "Weź" }).hasAttribute("disabled"),
    ).toBe(false);
    expect(screen.queryByText(/wzięto dziś/i)).toBeNull();
  });
});
