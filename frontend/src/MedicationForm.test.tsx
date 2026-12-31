import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import MedicationForm from "./MedicationForm.tsx";

describe("MedicationForm", () => {
  it("uses a 16px text size on fields to prevent mobile browser zoom", () => {
    render(<MedicationForm onSubmit={vi.fn()} submitLabel="Zapisz" />);

    expect(screen.getByLabelText("Nazwa").className).toContain("text-base");
  });
});
