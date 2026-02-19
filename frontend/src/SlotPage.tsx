import { Link, useParams } from "@tanstack/react-router";
import { useMutation, useQuery } from "@tanstack/react-query";
import api from "./api.ts";
import type { MedicationResponse, TakeDoseBatchRequest } from "./api-types.ts";

export default function SlotPage() {
  const { slotName } = useParams({ from: "/slot/$slotName" });

  const slotsQuery = useQuery({
    queryKey: ["slots"],
    queryFn: () => api.url("/api/slots").get().json<Record<string, string>>(),
  });

  const slotConfig = slotsQuery.data;
  const capitalizedSlotName =
    slotName.charAt(0).toUpperCase() + slotName.slice(1);
  const isKnownSlot = slotConfig ? capitalizedSlotName in slotConfig : false;

  const medicationsQuery = useQuery({
    queryKey: ["medications"],
    queryFn: () =>
      api.url("/api/medications").get().json<MedicationResponse[]>(),
  });

  const slotMedications = (medicationsQuery.data ?? []).filter(
    (med) => med.dosageSchedule && capitalizedSlotName in med.dosageSchedule,
  );

  const takeBatchMutation = useMutation({
    mutationFn: (request: TakeDoseBatchRequest) =>
      api
        .url("/api/actions/take-batch")
        .post(request)
        .json<MedicationResponse[]>(),
    onMutate: async (_, context) => {
      await context.client.cancelQueries({ queryKey: ["medications"] });
      const previous = context.client.getQueryData<MedicationResponse[]>([
        "medications",
      ]);
      context.client.setQueryData(
        ["medications"],
        (old: MedicationResponse[] | undefined) =>
          (old ?? []).map((med) => {
            const dosage = med.dosageSchedule?.[capitalizedSlotName];
            if (!dosage) return med;
            const newStock = (med.stock ?? 0) - (dosage.quantity ?? 0);
            return { ...med, stock: newStock >= 0 ? newStock : med.stock };
          }),
      );
      return { previous };
    },
    onError: (_, _2, onMutateResult, context) => {
      if (onMutateResult?.previous) {
        context.client.setQueryData(["medications"], onMutateResult.previous);
      }
    },
    onSettled: (_, _2, _3, _4, context) =>
      context.client.invalidateQueries({ queryKey: ["medications"] }),
  });

  const skipBatchMutation = useMutation({
    mutationFn: (request: TakeDoseBatchRequest) =>
      api
        .url("/api/actions/skip-batch")
        .post(request)
        .json<MedicationResponse[]>(),
    onSettled: (_, _2, _3, _4, context) =>
      context.client.invalidateQueries({ queryKey: ["medications"] }),
  });

  if (slotsQuery.isLoading) {
    return <p className="text-slate-400">Loading slot configuration...</p>;
  }

  if (!isKnownSlot) {
    return <p className="text-red-400 text-center">Unknown slot: {slotName}</p>;
  }

  const batchRequest: TakeDoseBatchRequest = {
    slotName: capitalizedSlotName,
  };

  return (
    <main className="space-y-6">
      <div className="flex items-center gap-4">
        <Link
          to="/"
          className="text-slate-400 hover:text-slate-200 transition-colors"
        >
          &larr; Back
        </Link>
        <h2 className="text-xl font-semibold text-slate-100">
          {capitalizedSlotName} Slot
        </h2>
      </div>

      {medicationsQuery.isLoading && (
        <p className="text-slate-400">Loading medications...</p>
      )}

      {!medicationsQuery.isLoading && slotMedications.length === 0 && (
        <p className="text-slate-400 text-center py-8">
          No medications scheduled for this slot.
        </p>
      )}

      {slotMedications.length > 0 && (
        <>
          <ul className="space-y-3">
            {slotMedications.map((med) => {
              const dosage = med.dosageSchedule?.[capitalizedSlotName];
              const lowStock = (med.stock ?? 0) < (dosage?.quantity ?? 0);
              return (
                <li
                  key={med.id}
                  className={`flex items-center justify-between rounded-xl px-4 py-3 border ${lowStock ? "bg-red-900/30 border-red-700/50" : "bg-slate-700/50 border-slate-600"}`}
                >
                  <div>
                    <span className="font-medium text-slate-100">
                      {med.name}
                    </span>
                    {dosage && (
                      <span className="ml-2 text-sm text-slate-400">
                        ({dosage.quantity}{" "}
                        {dosage.quantity === 1 ? "pill" : "pills"})
                      </span>
                    )}
                  </div>
                  <div className="flex items-center gap-3">
                    <span className="text-sm text-slate-300">
                      Stock:{" "}
                      <span
                        className={`font-semibold ${lowStock ? "text-red-400" : "text-indigo-400"}`}
                      >
                        {med.stock}
                      </span>
                    </span>
                    {lowStock && (
                      <span className="text-xs text-red-400">Low</span>
                    )}
                  </div>
                </li>
              );
            })}
          </ul>

          <div className="flex gap-4">
            <button
              onClick={() => takeBatchMutation.mutate(batchRequest)}
              disabled={
                takeBatchMutation.isPending || skipBatchMutation.isPending
              }
              className="flex-1 rounded-xl bg-emerald-600 px-4 py-3 text-white font-semibold shadow-lg shadow-emerald-600/25 hover:bg-emerald-500 active:bg-emerald-700 focus:outline-none focus:ring-2 focus:ring-emerald-300 focus:ring-offset-2 focus:ring-offset-slate-900 disabled:opacity-50 transition-colors"
            >
              Take
            </button>
            <button
              onClick={() => skipBatchMutation.mutate(batchRequest)}
              disabled={
                takeBatchMutation.isPending || skipBatchMutation.isPending
              }
              className="flex-1 rounded-xl bg-slate-600 px-4 py-3 text-white font-semibold shadow-lg hover:bg-slate-500 active:bg-slate-700 focus:outline-none focus:ring-2 focus:ring-slate-300 focus:ring-offset-2 focus:ring-offset-slate-900 disabled:opacity-50 transition-colors"
            >
              Skip
            </button>
          </div>
        </>
      )}
    </main>
  );
}
