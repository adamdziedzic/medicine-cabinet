import { cleanup, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi, afterEach } from "vitest";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import MedicationList from "./MedicationList.tsx";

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

function renderWithQuery(ui: React.ReactElement) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });
  return render(
    <QueryClientProvider client={queryClient}>{ui}</QueryClientProvider>,
  );
}

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

describe("MedicationList", () => {
  it("should display empty state when no medications", async () => {
    mockFetchResponses([]);
    renderWithQuery(<MedicationList />);
    expect(await screen.findByText(/no medications/i)).toBeTruthy();
  });

  it("should display medication list with stock", async () => {
    mockFetchResponses([
      { id: "abc-123", name: "Aspirin", stock: 100 },
      { id: "def-456", name: "Ibuprofen", stock: 50 },
    ]);
    renderWithQuery(<MedicationList />);
    expect(await screen.findByText("Aspirin")).toBeTruthy();
    expect(screen.getByText("Ibuprofen")).toBeTruthy();
    expect(screen.getByText("100")).toBeTruthy();
    expect(screen.getByText("50")).toBeTruthy();
  });

  it("should display add stock button for each medication", async () => {
    mockFetchResponses([{ id: "abc-123", name: "Aspirin", stock: 100 }]);
    renderWithQuery(<MedicationList />);
    await screen.findByText("Aspirin");
    expect(screen.getByRole("button", { name: /add stock/i })).toBeTruthy();
  });

  it("should submit stock amount and update list", async () => {
    const user = userEvent.setup();
    const fetchMock = mockFetchResponses(
      [{ id: "abc-123", name: "Aspirin", stock: 100 }],
      undefined,
      [{ id: "abc-123", name: "Aspirin", stock: 130 }],
    );
    renderWithQuery(<MedicationList />);
    await screen.findByText("Aspirin");
    await user.click(screen.getByRole("button", { name: /add stock/i }));
    const input = screen.getByPlaceholderText(/amount/i);
    await user.type(input, "30");
    await user.click(screen.getByRole("button", { name: /confirm/i }));
    await waitFor(() => {
      const call = fetchMock.mock.calls.find(
        (c: [string, RequestInit]) =>
          typeof c[0] === "string" && c[0].includes("/stock"),
      ) as [string, RequestInit] | undefined;
      expect(call).toBeTruthy();
      expect(JSON.parse(call![1].body as string)).toEqual({ amount: 30 });
    });
  });
});
