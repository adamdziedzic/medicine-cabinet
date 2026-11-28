import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import LogoutButton from "./LogoutButton.tsx";

const { navigate, clear } = vi.hoisted(() => ({
  navigate: vi.fn(),
  clear: vi.fn(),
}));

vi.mock("@tanstack/react-router", () => ({
  useRouter: () => ({ navigate }),
}));

vi.mock("@tanstack/react-query", () => ({
  useQueryClient: () => ({ clear }),
}));

describe("LogoutButton", () => {
  it("calls logout endpoint and returns to login", async () => {
    global.fetch = vi.fn(() =>
      Promise.resolve({
        ok: true,
        status: 200,
        statusText: "OK",
        headers: new Headers(),
        text: () => Promise.resolve(""),
      }),
    ) as unknown as typeof global.fetch;

    render(<LogoutButton />);
    await userEvent.click(screen.getByRole("button", { name: /wyloguj/i }));

    expect(global.fetch).toHaveBeenCalledWith(
      "/api/auth/logout",
      expect.objectContaining({ method: "POST" }),
    );
    expect(clear).toHaveBeenCalled();
    expect(navigate).toHaveBeenCalledWith({ to: "/login" });
  });
});
