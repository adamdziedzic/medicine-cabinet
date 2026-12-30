export type MedicationFormValues = {
  name: string;
  stock: number;
  morningQuantity?: number;
  eveningQuantity?: number;
  dose?: string;
  packageSize?: number;
};

export type MedicationFormInitial = {
  name?: string;
  stock?: number;
  dosageSchedule?: Record<string, { quantity?: number }>;
  dose?: string;
  packageSize?: number;
};

export function buildDosageSchedule(values: MedicationFormValues) {
  const schedule: Record<string, number> = {};
  if (values.morningQuantity) schedule["Morning"] = values.morningQuantity;
  if (values.eveningQuantity) schedule["Evening"] = values.eveningQuantity;
  return schedule;
}

export function toFormValues(
  initial?: MedicationFormInitial,
): MedicationFormValues {
  return {
    name: initial?.name ?? "",
    stock: initial?.stock ?? 0,
    morningQuantity: initial?.dosageSchedule?.Morning?.quantity,
    eveningQuantity: initial?.dosageSchedule?.Evening?.quantity,
    dose: initial?.dose ?? "",
    packageSize: initial?.packageSize,
  };
}
