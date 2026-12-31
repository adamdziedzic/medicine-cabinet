import { useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import api from "./api.ts";
import MedicationForm from "./MedicationForm.tsx";
import {
  buildDosageSchedule,
  type MedicationFormValues,
} from "./medicationFormHelpers.ts";

export default function AddMedicationForm({
  onCreated,
}: {
  onCreated?: () => void;
}) {
  const queryClient = useQueryClient();
  const [serverError, setServerError] = useState<string | null>(null);

  const createMutation = useMutation({
    mutationFn: (data: MedicationFormValues) =>
      api
        .url("/api/medications")
        .post({
          name: data.name,
          stock: data.stock,
          dosageSchedule: buildDosageSchedule(data),
          dose: data.dose,
          packageSize: data.packageSize,
        })
        .res(),
    onSuccess: () => {
      setServerError(null);
      queryClient.invalidateQueries({ queryKey: ["medications"] });
      onCreated?.();
    },
    onError: (error: Error) => {
      try {
        const body = JSON.parse(error.message) as { error?: string };
        if (body.error) {
          setServerError(body.error);
          return;
        }
      } catch {
        // message is not JSON
      }
      setServerError("Wystąpił nieoczekiwany błąd");
    },
  });

  return (
    <MedicationForm
      onSubmit={(values) => {
        setServerError(null);
        createMutation.mutate(values);
      }}
      submitLabel="Dodaj lek"
      isPending={createMutation.isPending}
      serverError={serverError}
    />
  );
}
