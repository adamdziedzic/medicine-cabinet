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

function submittedBody(fetchMock: ReturnType<typeof mockFetchResponses>) {
  const postCall = (fetchMock.mock.calls as [string, RequestInit][]).find(
    (call) => call[0]?.toString().includes("/api/medications") && call[1],
  );
  return postCall ? JSON.parse(postCall[1].body as string) : null;
}

describe("AddMedicationForm", () => {
  it("should validate required fields", async () => {
    renderWithQuery(<AddMedicationForm />);
    const user = userEvent.setup();

    await user.click(screen.getByRole("button", { name: /dodaj lek/i }));

    expect(await screen.findByText(/wymagana nazwa/i)).toBeTruthy();
  });

  it("should submit valid form", async () => {
    const fetchMock = mockFetchResponses({
      id: "new-123",
      name: "Aspirin",
      stock: 50,
    });
    renderWithQuery(<AddMedicationForm />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/nazwa/i), "Aspirin");
    await user.type(screen.getByLabelText(/zapas/i), "50");
    await user.click(screen.getByRole("button", { name: /dodaj lek/i }));

    await waitFor(() => {
      expect(submittedBody(fetchMock)?.name).toBe("Aspirin");
    });
  });

  it("should submit form with dosage schedule", async () => {
    const fetchMock = mockFetchResponses({});
    renderWithQuery(<AddMedicationForm />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/nazwa/i), "Aspirin");
    await user.type(screen.getByLabelText(/zapas/i), "50");
    await user.type(document.getElementById("morningQuantity")!, "2");
    await user.click(screen.getByRole("button", { name: /dodaj lek/i }));

    await waitFor(() => {
      expect(submittedBody(fetchMock)?.dosageSchedule?.Morning).toBe(2);
    });
  });

  it("should leave slot unscheduled when quantity is blank or zero", async () => {
    const fetchMock = mockFetchResponses({});
    renderWithQuery(<AddMedicationForm />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/nazwa/i), "Aspirin");
    await user.type(document.getElementById("morningQuantity")!, "0");
    await user.click(screen.getByRole("button", { name: /dodaj lek/i }));

    await waitFor(() => {
      expect(submittedBody(fetchMock)?.dosageSchedule).toEqual({});
    });
  });

  it("should submit dose and package size", async () => {
    const fetchMock = mockFetchResponses({});
    renderWithQuery(<AddMedicationForm />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/nazwa/i), "Aspirin");
    await user.type(screen.getByLabelText(/^dawka$/i), "500 mg");
    await user.type(screen.getByLabelText(/opakowanie/i), "30");
    await user.click(screen.getByRole("button", { name: /dodaj lek/i }));

    await waitFor(() => {
      const body = submittedBody(fetchMock);
      expect(body?.dose).toBe("500 mg");
      expect(body?.packageSize).toBe(30);
    });
  });

  it("should display duplicate name error on 409", async () => {
    const body = JSON.stringify({
      error: "Lek o nazwie 'Aspirin' już istnieje dla tego użytkownika",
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

    await user.type(screen.getByLabelText(/nazwa/i), "Aspirin");
    await user.type(screen.getByLabelText(/zapas/i), "50");
    await user.click(screen.getByRole("button", { name: /dodaj lek/i }));

    expect(await screen.findByText(/już istnieje/i)).toBeTruthy();
  });
});
