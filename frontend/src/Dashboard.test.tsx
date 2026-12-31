import {
  cleanup,
  fireEvent,
  render,
  screen,
  waitFor,
} from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import {
  RouterProvider,
  createMemoryHistory,
  createRootRoute,
  createRoute,
  createRouter,
  Outlet,
} from "@tanstack/react-router";
import { afterEach, describe, expect, it, vi } from "vitest";
import Dashboard from "./Dashboard.tsx";

function createTestRouter() {
  const rootRoute = createRootRoute({ component: () => <Outlet /> });
  const dashboardRoute = createRoute({
    getParentRoute: () => rootRoute,
    path: "/",
    component: Dashboard,
  });
  return createRouter({
    routeTree: rootRoute.addChildren([dashboardRoute]),
    history: createMemoryHistory({ initialEntries: ["/"] }),
  });
}

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

describe("Dashboard", () => {
  it("closes the add form and displays a medication after it is created", async () => {
    let medicationCreated = false;
    global.fetch = vi.fn((input: RequestInfo | URL, init?: RequestInit) => {
      const isCreateRequest =
        String(input).includes("/api/medications") && init?.method === "POST";
      if (isCreateRequest) medicationCreated = true;

      const medications = medicationCreated
        ? [{ id: "new-123", name: "Aspirin", stock: 50 }]
        : [];
      return Promise.resolve({
        ok: true,
        status: 200,
        json: () => Promise.resolve(medications),
        text: () => Promise.resolve(JSON.stringify(medications)),
      } as Response);
    });
    const queryClient = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });
    const router = createTestRouter();
    const user = userEvent.setup();

    render(
      <QueryClientProvider client={queryClient}>
        <RouterProvider router={router} />
      </QueryClientProvider>,
    );
    await user.click(
      await screen.findByRole("button", { name: "+ Dodaj lek" }),
    );
    await user.type(screen.getByLabelText(/nazwa/i), "Aspirin");
    await user.type(screen.getByLabelText(/zapas/i), "50");
    await user.click(screen.getByRole("button", { name: "Dodaj lek" }));

    expect(await screen.findByText("Aspirin")).toBeTruthy();
    expect(screen.getByText("Aspirin").closest("li")?.className).toContain(
      "animate-medication-enter",
    );
    const formPanel = screen.getByTestId("add-medication-panel");
    expect(formPanel.className).toContain("animate-add-medication-close");
    fireEvent.animationEnd(formPanel);
    await waitFor(() => {
      expect(screen.queryByLabelText(/nazwa/i)).toBeNull();
    });
  });
});
