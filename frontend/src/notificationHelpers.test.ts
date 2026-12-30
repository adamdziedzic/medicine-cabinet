import { describe, expect, it } from "vitest";
import {
  getDoseActionRequest,
  getNotificationRoute,
} from "./notificationHelpers.ts";

describe("notification helpers", () => {
  it("routes slot notifications to the matching screen", () => {
    expect(getNotificationRoute("Morning")).toBe("/slot/morning");
    expect(getNotificationRoute("Evening")).toBe("/slot/evening");
  });

  it("maps notification actions to the batch action API", () => {
    expect(getDoseActionRequest("take", "Morning")).toEqual({
      url: "/api/actions/take-batch",
      body: { slotName: "Morning" },
    });
    expect(getDoseActionRequest("skip", "Evening")).toEqual({
      url: "/api/actions/skip-batch",
      body: { slotName: "Evening" },
    });
  });

  it("rejects unknown notification actions and slots", () => {
    expect(getDoseActionRequest("delete", "Morning")).toBeNull();
    expect(getDoseActionRequest("take", "Night")).toBeNull();
    expect(getNotificationRoute("Night")).toBe("/");
  });
});
