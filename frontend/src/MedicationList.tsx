import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import api from "./api.ts";
import type { MedicationResponse } from "./api-types.ts";

function AddStockButton({ medicationId }: { medicationId: string }) {
  const [open, setOpen] = useState(false);
  const [amount, setAmount] = useState("");
  const queryClient = useQueryClient();

  const mutation = useMutation({
    mutationFn: (qty: number) =>
      api
        .url(`/api/medications/${medicationId}/stock`)
        .post({ amount: qty })
        .res(),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["medications"] });
      setOpen(false);
      setAmount("");
    },
  });

  if (!open) {
    return (
      <button
        onClick={() => setOpen(true)}
        className="text-xs bg-emerald-600 hover:bg-emerald-500 text-white px-3 py-1 rounded-lg transition-colors"
      >
        + Zapas
      </button>
    );
  }

  return (
    <form
      className="flex items-center gap-2"
      onSubmit={(e) => {
        e.preventDefault();
        const qty = Number(amount);
        if (qty > 0) mutation.mutate(qty);
      }}
    >
      <input
        type="number"
        min="1"
        placeholder="Ilość"
        value={amount}
        onChange={(e) => setAmount(e.target.value)}
        className="w-20 bg-slate-600 text-slate-100 text-sm rounded-lg px-2 py-1 border border-slate-500 focus:border-indigo-400 focus:outline-none"
      />
      <button
        type="submit"
        className="text-xs bg-emerald-600 hover:bg-emerald-500 text-white px-3 py-1 rounded-lg transition-colors"
      >
        Dodaj
      </button>
      <button
        type="button"
        onClick={() => {
          setOpen(false);
          setAmount("");
        }}
        className="text-xs text-slate-400 hover:text-slate-200 px-2 py-1"
      >
        Anuluj
      </button>
    </form>
  );
}

export default function MedicationList() {
  const medicationsQuery = useQuery({
    queryKey: ["medications"],
    queryFn: () =>
      api.url("/api/medications").get().json<MedicationResponse[]>(),
  });

  if (medicationsQuery.isLoading) {
    return <p className="text-slate-400">Ładowanie leków...</p>;
  }

  if (!medicationsQuery.data || medicationsQuery.data.length === 0) {
    return (
      <div className="text-center py-8">
        <p className="text-slate-200 font-medium">Brak leków</p>
        <p className="mt-1 text-sm text-slate-400">
          Dodaj swój pierwszy lek przyciskiem poniżej.
        </p>
      </div>
    );
  }

  return (
    <div>
      <h2 className="text-lg font-semibold text-slate-100 mb-4">Leki</h2>
      <ul className="space-y-3">
        {medicationsQuery.data.map((med) => (
          <li
            key={med.id}
            className="flex items-center justify-between bg-slate-700/50 border border-slate-600 rounded-xl px-4 py-3"
          >
            <span className="font-medium text-slate-100">{med.name}</span>
            <div className="flex items-center gap-3">
              <span className="text-sm text-slate-300">
                Zapas:{" "}
                <span className="font-semibold text-indigo-400">
                  {med.stock}
                </span>
              </span>
              <AddStockButton medicationId={med.id!} />
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
