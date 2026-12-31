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
      status: 200,
      json: () => Promise.resolve(data),
      text: () => Promise.resolve(JSON.stringify(data)),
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
    expect(await screen.findByText(/brak leków/i)).toBeTruthy();
  });

  it("should display medication list with stock and details", async () => {
    mockFetchResponses([
      {
        id: "abc-123",
        name: "Aspirin",
        stock: 100,
        dose: "500 mg",
        packageSize: 30,
      },
      { id: "def-456", name: "Ibuprofen", stock: 50 },
    ]);
    renderWithQuery(<MedicationList />);
    expect(await screen.findByText("Aspirin")).toBeTruthy();
    expect(screen.getByText("Ibuprofen")).toBeTruthy();
    expect(screen.getByText("100")).toBeTruthy();
    expect(screen.getByText("50")).toBeTruthy();
    expect(screen.getByText("Dawka: 500 mg")).toBeTruthy();
    expect(screen.getByText("· Opakowanie: 30 szt.")).toBeTruthy();
  });

  it("should not visually truncate long medication names or details", async () => {
    mockFetchResponses([
      {
        id: "abc-123",
        name: "Witamina D — długa nazwa preparatu 2000 jednostek",
        stock: 24,
        dose: "2000 IU",
        packageSize: 60,
      },
    ]);
    renderWithQuery(<MedicationList />);

    const name = await screen.findByText(
      "Witamina D — długa nazwa preparatu 2000 jednostek",
    );
    expect(name.className).not.toContain("truncate");
    expect(screen.getByText("Dawka: 2000 IU").className).not.toContain(
      "truncate",
    );
    expect(screen.getByText("· Opakowanie: 60 szt.").className).not.toContain(
      "truncate",
    );
  });

  it("should display how many days the stock will last", async () => {
    mockFetchResponses([
      { id: "abc-123", name: "Aspirin", stock: 60, daysRemaining: 30 },
      { id: "def-456", name: "Vitamin D", stock: 5, daysRemaining: 1 },
      { id: "ghi-789", name: "Magnez", stock: 10 },
    ]);
    renderWithQuery(<MedicationList />);
    expect(await screen.findByText(/Na 30 dni/)).toBeTruthy();
    expect(screen.getByText(/Na 1 dzień/).className).toContain(
      "text-amber-300",
    );
    expect(screen.getByText("Magnez").closest("li")?.textContent).not.toContain(
      "na ",
    );
  });

  it("should show one restock button for the whole list", async () => {
    mockFetchResponses([
      { id: "abc-123", name: "Aspirin", stock: 100, packageSize: 30 },
    ]);
    renderWithQuery(<MedicationList />);
    await screen.findByText("Aspirin");
    expect(
      screen.getAllByRole("button", { name: "Uzupełnij zapasy" }),
    ).toHaveLength(1);
    expect(screen.queryByRole("button", { name: /^\+ zapas/i })).toBeNull();
  });

  it("should collect restock amounts for multiple medications and save once", async () => {
    const user = userEvent.setup();
    const fetchMock = mockFetchResponses(
      [
        { id: "abc-123", name: "Aspirin", stock: 100, packageSize: 30 },
        { id: "def-456", name: "Magnez", stock: 8, packageSize: 60 },
      ],
      undefined,
      undefined,
    );
    renderWithQuery(<MedicationList />);
    await screen.findByText("Aspirin");
    await user.click(screen.getByRole("button", { name: "Uzupełnij zapasy" }));

    await user.click(screen.getByRole("button", { name: "+1 opak. (+30)" }));
    await user.click(
      screen.getByRole("button", { name: "Podać inną liczbę dla Magnez" }),
    );
    await user.type(screen.getByLabelText("Inna liczba dla Magnez"), "14");
    await user.click(screen.getByRole("button", { name: "Ustaw" }));

    const summaryLine = (text: string) =>
      screen.getByText(
        (_, el) => el?.tagName === "SPAN" && el.textContent === text,
      );
    expect(summaryLine("Aspirin +30 szt.")).toBeTruthy();
    expect(summaryLine("Magnez +14 szt.")).toBeTruthy();

    await user.click(screen.getByRole("button", { name: "Zapisz zmiany" }));

    await waitFor(() => {
      const calls = (fetchMock.mock.calls as [string, RequestInit][]).filter(
        (c) => typeof c[0] === "string" && c[0].includes("/stock"),
      );
      expect(calls).toHaveLength(2);
      const amounts = calls
        .map((c) => JSON.parse(c[1].body as string).amount)
        .sort((a, b) => a - b);
      expect(amounts).toEqual([14, 30]);
    });
  });

  it("should edit medication inline", async () => {
    const user = userEvent.setup();
    const fetchMock = mockFetchResponses(
      [
        {
          id: "abc-123",
          name: "Aspirin",
          stock: 12,
          dose: "500 mg",
          packageSize: 30,
          dosageSchedule: { Morning: { quantity: 1 } },
        },
      ],
      undefined,
    );
    renderWithQuery(<MedicationList />);
    await screen.findByText("Aspirin");

    await user.click(screen.getByRole("button", { name: "Edytuj" }));
    const nameInput = screen.getByLabelText(/nazwa/i);
    await user.clear(nameInput);
    await user.type(nameInput, "Aspiryna");
    await user.click(screen.getByRole("button", { name: "Zapisz" }));

    await waitFor(() => {
      const call = (fetchMock.mock.calls as [string, RequestInit][]).find(
        (c) =>
          typeof c[0] === "string" &&
          c[0].endsWith("/api/medications/abc-123") &&
          c[1]?.method === "PUT",
      );
      expect(call).toBeTruthy();
      const body = JSON.parse(call![1].body as string);
      expect(body.name).toBe("Aspiryna");
      expect(body.stock).toBe(12);
      expect(body.dose).toBe("500 mg");
      expect(body.packageSize).toBe(30);
    });
  });
});
