import { cleanup, render, screen } from "@testing-library/react";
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
});
