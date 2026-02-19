import { useMutation, useQuery } from "@tanstack/react-query";
import api from "./api.ts";
import type { MedicationResponse, TakeDoseBatchRequest } from "./api-types.ts";

export default function MedicationList() {
  const medicationsQuery = useQuery({
    queryKey: ["medications"],
    queryFn: () =>
      api.url("/api/medications").get().json<MedicationResponse[]>(),
  });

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
          (old ?? []).map((med) => ({
            ...med,
            stock: (med.stock ?? 0) > 0 ? (med.stock ?? 0) - 1 : med.stock,
          })),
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

  if (medicationsQuery.isLoading) {
    return <p className="text-slate-400">Loading medications...</p>;
  }

  if (!medicationsQuery.data || medicationsQuery.data.length === 0) {
    return (
      <p className="text-slate-400 text-center py-8">
        No medications yet. Add your first medication to get started.
      </p>
    );
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-lg font-semibold text-slate-100">Medications</h2>
        <button
          onClick={() =>
            takeBatchMutation.mutate({ slotName: "Morning", hour: 8 })
          }
          className="inline-flex items-center gap-2 rounded-xl bg-indigo-500 px-4 py-2 text-sm text-white font-medium shadow-lg shadow-indigo-500/25 hover:bg-indigo-400 active:bg-indigo-600 focus:outline-none focus:ring-2 focus:ring-indigo-300 focus:ring-offset-2 focus:ring-offset-slate-900 disabled:opacity-50"
          disabled={takeBatchMutation.isPending}
        >
          Take All
        </button>
      </div>
      <ul className="space-y-3">
        {medicationsQuery.data.map((med) => (
          <li
            key={med.id}
            className="flex items-center justify-between bg-slate-700/50 border border-slate-600 rounded-xl px-4 py-3"
          >
            <span className="font-medium text-slate-100">{med.name}</span>
            <span className="text-sm text-slate-300">
              Stock:{" "}
              <span className="font-semibold text-indigo-400">{med.stock}</span>
            </span>
          </li>
        ))}
      </ul>
    </div>
  );
}
