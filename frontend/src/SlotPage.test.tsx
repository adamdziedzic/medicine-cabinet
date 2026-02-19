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
import type { MedicationResponse } from "./api-types.ts";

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
    dosageSchedule: { Morning: { hour: 8, quantity: 2 } },
  },
  {
    id: "med-2",
    name: "Vitamin D",
    stock: 50,
    dosageSchedule: {
      Morning: { hour: 8, quantity: 1 },
      Evening: { hour: 20, quantity: 1 },
    },
  },
  {
    id: "med-3",
    name: "Melatonin",
    stock: 30,
    dosageSchedule: { Evening: { hour: 20, quantity: 1 } },
  },
];

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

describe("SlotPage", () => {
  it("should display only medications for the morning slot", async () => {
    mockFetchResponses(MORNING_MEDS);
    renderSlotPage("morning");
    expect(await screen.findByText("Aspirin")).toBeTruthy();
    expect(screen.getByText("Vitamin D")).toBeTruthy();
    expect(screen.queryByText("Melatonin")).toBeNull();
  });

  it("should call take-batch on Take button click", async () => {
    const fetchMock = mockFetchResponses(MORNING_MEDS, [], []);
    renderSlotPage("morning");
    await screen.findByText("Aspirin");

    const user = userEvent.setup();
    await user.click(screen.getByRole("button", { name: /take/i }));

    await waitFor(() => {
      const postCall = fetchMock.mock.calls.find((call: string[]) =>
        call[0]?.toString().includes("/api/actions/take-batch"),
      );
      expect(postCall).toBeTruthy();
    });
  });

  it("should call skip-batch on Skip button click", async () => {
    const fetchMock = mockFetchResponses(MORNING_MEDS, [], []);
    renderSlotPage("morning");
    await screen.findByText("Aspirin");

    const user = userEvent.setup();
    await user.click(screen.getByRole("button", { name: /skip/i }));

    await waitFor(() => {
      const postCall = fetchMock.mock.calls.find((call: string[]) =>
        call[0]?.toString().includes("/api/actions/skip-batch"),
      );
      expect(postCall).toBeTruthy();
    });
  });

  it("should update stock optimistically after Take", async () => {
    mockFetchResponses(MORNING_MEDS, [], []);
    renderSlotPage("morning");
    expect(await screen.findByText("100")).toBeTruthy();

    const user = userEvent.setup();
    await user.click(screen.getByRole("button", { name: /take/i }));

    await waitFor(() => {
      expect(screen.queryByText("100")).toBeNull();
    });
  });
});
