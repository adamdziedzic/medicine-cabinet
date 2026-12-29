import { cleanup, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi, afterEach } from "vitest";
import LoginPage from "./LoginPage.tsx";

const navigateMock = vi.fn();

vi.mock("@tanstack/react-router", () => ({
  useNavigate: () => navigateMock,
}));

function mockFetch(status: number) {
  const fn = vi.fn().mockResolvedValue({
    ok: status >= 200 && status < 300,
    status,
    statusText: "",
    type: "basic",
    clone() {
      return this;
    },
    text: () => Promise.resolve(""),
  } as unknown as Response);
  global.fetch = fn;
  return fn;
}

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
  navigateMock.mockClear();
});

describe("LoginPage", () => {
  it("should submit password and navigate to dashboard", async () => {
    const fetchMock = mockFetch(200);
    render(<LoginPage />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/hasło/i), "Kot-Stol-1666");
    await user.click(screen.getByRole("button", { name: /zaloguj się/i }));

    await waitFor(() => {
      const postCall = (fetchMock.mock.calls as [string, RequestInit][]).find(
        ([url, opts]) =>
          url.includes("/api/auth/login") && opts?.method === "POST",
      );
      expect(postCall).toBeTruthy();
      expect(JSON.parse(postCall![1].body as string).password).toBe(
        "Kot-Stol-1666",
      );
      expect(navigateMock).toHaveBeenCalledWith({ to: "/" });
    });
  });

  it("should display error for wrong password", async () => {
    mockFetch(401);
    render(<LoginPage />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/hasło/i), "wrong");
    await user.click(screen.getByRole("button", { name: /zaloguj się/i }));

    expect(await screen.findByText(/nieprawidłowe hasło/i)).toBeTruthy();
    expect(navigateMock).not.toHaveBeenCalled();
  });

  it("should display generic error on server failure", async () => {
    mockFetch(500);
    render(<LoginPage />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/hasło/i), "secret");
    await user.click(screen.getByRole("button", { name: /zaloguj się/i }));

    expect(await screen.findByText(/nie udało się zalogować/i)).toBeTruthy();
  });
});
