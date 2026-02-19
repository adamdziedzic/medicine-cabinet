import { cleanup, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi, afterEach } from "vitest";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import AddMedicationForm from "./AddMedicationForm.tsx";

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

describe("AddMedicationForm", () => {
  it("should validate required fields", async () => {
    renderWithQuery(<AddMedicationForm />);
    const user = userEvent.setup();

    await user.click(screen.getByRole("button", { name: /add medication/i }));

    expect(await screen.findByText(/name is required/i)).toBeTruthy();
  });

  it("should submit valid form", async () => {
    const fetchMock = mockFetchResponses({
      id: "new-123",
      name: "Aspirin",
      stock: 50,
    });
    renderWithQuery(<AddMedicationForm />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/name/i), "Aspirin");
    await user.type(screen.getByLabelText(/stock/i), "50");
    await user.click(screen.getByRole("button", { name: /add medication/i }));

    await waitFor(() => {
      const postCall = fetchMock.mock.calls.find(
        (call: string[]) =>
          call[0]?.toString().includes("/api/medications") &&
          call[1] &&
          JSON.parse((call[1] as RequestInit).body as string).name ===
            "Aspirin",
      );
      expect(postCall).toBeTruthy();
    });
  });

  it("should submit form with dosage schedule", async () => {
    const fetchMock = mockFetchResponses({});
    renderWithQuery(<AddMedicationForm />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/name/i), "Aspirin");
    await user.type(screen.getByLabelText(/stock/i), "50");
    await user.type(document.getElementById("morningQuantity")!, "2");
    await user.click(screen.getByRole("button", { name: /add medication/i }));

    await waitFor(() => {
      const postCall = fetchMock.mock.calls.find(
        (call: string[]) =>
          call[0]?.toString().includes("/api/medications") &&
          call[1] &&
          JSON.parse((call[1] as RequestInit).body as string).dosageSchedule
            ?.Morning === 2,
      );
      expect(postCall).toBeTruthy();
    });
  });

  it("should display duplicate name error on 409", async () => {
    const body = JSON.stringify({
      error: "Medication with name 'Aspirin' already exists for this user",
    });
    const mockResponse = {
      ok: false,
      status: 409,
      statusText: "Conflict",
      type: "basic",
      clone() {
        return this;
      },
      text: () => Promise.resolve(body),
    };
    global.fetch = vi
      .fn()
      .mockResolvedValueOnce(mockResponse as unknown as Response);
    renderWithQuery(<AddMedicationForm />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/name/i), "Aspirin");
    await user.type(screen.getByLabelText(/stock/i), "50");
    await user.click(screen.getByRole("button", { name: /add medication/i }));

    expect(await screen.findByText(/already exists/i)).toBeTruthy();
  });
});
