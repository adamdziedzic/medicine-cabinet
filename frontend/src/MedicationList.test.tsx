import { cleanup, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi, afterEach } from "vitest";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import MedicationList from "./MedicationList.tsx";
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

function renderWithQuery(ui: React.ReactElement) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  });
  return {
    queryClient,
    ...render(
      <QueryClientProvider client={queryClient}>{ui}</QueryClientProvider>,
    ),
  };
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

  it("should display medication list", async () => {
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

  it("should call take batch on button click", async () => {
    const medications: MedicationResponse[] = [
      { id: "abc-123", name: "Aspirin", stock: 100 },
    ];
    const fetchMock = mockFetchResponses(
      medications,
      [{ id: "abc-123", name: "Aspirin", stock: 98 }],
      [{ id: "abc-123", name: "Aspirin", stock: 98 }],
    );
    renderWithQuery(<MedicationList />);
    await screen.findByText("Aspirin");

    const user = userEvent.setup();
    await user.click(screen.getByRole("button", { name: /take all/i }));

    await waitFor(() => {
      const postCall = fetchMock.mock.calls.find((call: string[]) =>
        call[0]?.toString().includes("/api/actions/take-batch"),
      );
      expect(postCall).toBeTruthy();
    });
  });

  it("should update UI optimistically after take batch", async () => {
    const medications: MedicationResponse[] = [
      { id: "abc-123", name: "Aspirin", stock: 100 },
    ];
    mockFetchResponses(
      medications,
      [{ id: "abc-123", name: "Aspirin", stock: 98 }],
      [{ id: "abc-123", name: "Aspirin", stock: 98 }],
    );
    renderWithQuery(<MedicationList />);
    expect(await screen.findByText("100")).toBeTruthy();

    const user = userEvent.setup();
    await user.click(screen.getByRole("button", { name: /take all/i }));

    await waitFor(() => {
      expect(screen.queryByText("100")).toBeNull();
    });
  });
});
