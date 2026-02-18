import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import MedicationList from "./MedicationList.tsx";
import type { MedicationResponse } from "./api-types.ts";

function mockFetch(data: MedicationResponse[]) {
  global.fetch = vi.fn().mockResolvedValue({
    ok: true,
    json: () => Promise.resolve(data),
  } as Response);
}

function renderWithQuery(ui: React.ReactElement) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });
  return render(
    <QueryClientProvider client={queryClient}>{ui}</QueryClientProvider>,
  );
}

describe("MedicationList", () => {
  it("should display empty state when no medications", async () => {
    mockFetch([]);
    renderWithQuery(<MedicationList />);
    expect(await screen.findByText(/no medications/i)).toBeTruthy();
  });

  it("should display medication list", async () => {
    mockFetch([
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
