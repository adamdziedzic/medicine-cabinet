type DoseSlotName = "Morning" | "Evening";

type DoseActionRequest = {
  url: string;
  body: { slotName: DoseSlotName };
};

export function getNotificationRoute(slot: unknown): string {
  if (slot === "Morning") return "/slot/morning";
  if (slot === "Evening") return "/slot/evening";
  return "/";
}

export function getDoseActionRequest(
  action: string,
  slot: unknown,
): DoseActionRequest | null {
  if (slot !== "Morning" && slot !== "Evening") return null;
  if (action !== "take" && action !== "skip") return null;

  return {
    url: `/api/actions/${action}-batch`,
    body: { slotName: slot },
  };
}
