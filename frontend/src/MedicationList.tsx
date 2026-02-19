import { useQuery } from "@tanstack/react-query";
import api from "./api.ts";
import type { MedicationResponse } from "./api-types.ts";

export default function MedicationList() {
  const medicationsQuery = useQuery({
    queryKey: ["medications"],
    queryFn: () =>
      api.url("/api/medications").get().json<MedicationResponse[]>(),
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
      <h2 className="text-lg font-semibold text-slate-100 mb-4">Medications</h2>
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
