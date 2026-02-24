import { cleanup, render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi, afterEach } from "vitest";
import LoginPage from "./LoginPage.tsx";

function mockFetch(ok: boolean) {
  const fn = vi.fn().mockResolvedValue({
    ok,
    status: ok ? 200 : 500,
    statusText: ok ? "OK" : "Internal Server Error",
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
});

describe("LoginPage", () => {
  it("should submit email and call login endpoint", async () => {
    const fetchMock = mockFetch(true);
    render(<LoginPage />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/adres email/i), "test@example.com");
    await user.click(
      screen.getByRole("button", { name: /wyślij link logowania/i }),
    );

    await waitFor(() => {
      const postCall = (fetchMock.mock.calls as [string, RequestInit][]).find(
        ([url, opts]) =>
          url.includes("/api/auth/login") && opts?.method === "POST",
      );
      expect(postCall).toBeTruthy();
      const body = JSON.parse(postCall![1].body as string);
      expect(body.email).toBe("test@example.com");
    });
  });

  it("should display success message after submission", async () => {
    mockFetch(true);
    render(<LoginPage />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/adres email/i), "test@example.com");
    await user.click(
      screen.getByRole("button", { name: /wyślij link logowania/i }),
    );

    expect(await screen.findByText(/sprawdź swoją skrzynkę/i)).toBeTruthy();
  });

  it("should display error message on failure", async () => {
    mockFetch(false);
    render(<LoginPage />);
    const user = userEvent.setup();

    await user.type(screen.getByLabelText(/adres email/i), "test@example.com");
    await user.click(
      screen.getByRole("button", { name: /wyślij link logowania/i }),
    );

    expect(await screen.findByText(/nie udało się wysłać linku/i)).toBeTruthy();
  });
});
