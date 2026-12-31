import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import api from "./api.ts";
import type { MedicationResponse } from "./api-types.ts";
import MedicationForm from "./MedicationForm.tsx";
import {
  buildDosageSchedule,
  type MedicationFormValues,
} from "./medicationFormHelpers.ts";

type PendingChanges = Record<string, number[]>;

function formatDaysRemaining(days: number): string {
  return days === 1 ? "dzień" : "dni";
}

function errorMessage(error: Error, fallback: string): string {
  try {
    const body = JSON.parse(error.message) as { error?: string };
    if (body.error) return body.error;
  } catch {
    // message is not JSON
  }
  return fallback;
}

export default function MedicationList() {
  const queryClient = useQueryClient();
  const [restockMode, setRestockMode] = useState(false);
  const [pending, setPending] = useState<PendingChanges>({});
  const [customOpen, setCustomOpen] = useState<Record<string, boolean>>({});
  const [customAmount, setCustomAmount] = useState<Record<string, string>>({});
  const [editingId, setEditingId] = useState<string | null>(null);
  const [editError, setEditError] = useState<string | null>(null);
  const [restockError, setRestockError] = useState<string | null>(null);

  const medicationsQuery = useQuery({
    queryKey: ["medications"],
    queryFn: () =>
      api.url("/api/medications").get().json<MedicationResponse[]>(),
  });

  const saveRestockMutation = useMutation({
    mutationFn: (entries: { id: string; amount: number }[]) =>
      Promise.all(
        entries.map(({ id, amount }) =>
          api.url(`/api/medications/${id}/stock`).post({ amount }).res(),
        ),
      ),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["medications"] });
      queryClient.invalidateQueries({ queryKey: ["audit-log"] });
      setRestockError(null);
      setPending({});
      setCustomOpen({});
      setCustomAmount({});
      setRestockMode(false);
    },
    onError: (error: Error) => {
      queryClient.invalidateQueries({ queryKey: ["medications"] });
      setRestockError(errorMessage(error, "Nie udało się zapisać zapasów"));
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({
      id,
      values,
    }: {
      id: string;
      values: MedicationFormValues;
    }) =>
      api
        .url(`/api/medications/${id}`)
        .put({
          name: values.name,
          stock: values.stock,
          dosageSchedule: buildDosageSchedule(values),
          dose: values.dose,
          packageSize: values.packageSize,
        })
        .res(),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["medications"] });
      setEditingId(null);
      setEditError(null);
    },
    onError: (error: Error) =>
      setEditError(errorMessage(error, "Nie udało się zapisać leku")),
  });

  function addPending(id: string, amount: number) {
    if (amount <= 0) return;
    setPending((prev) => ({ ...prev, [id]: [...(prev[id] ?? []), amount] }));
  }

  function removePending(id: string, index: number) {
    setPending((prev) => ({
      ...prev,
      [id]: (prev[id] ?? []).filter((_, i) => i !== index),
    }));
  }

  function exitRestockMode() {
    setRestockMode(false);
    setRestockError(null);
    setPending({});
    setCustomOpen({});
    setCustomAmount({});
  }

  if (medicationsQuery.isLoading) {
    return <p className="text-slate-400">Ładowanie leków...</p>;
  }

  const medications = medicationsQuery.data ?? [];
  const pendingEntries = Object.entries(pending).flatMap(([id, amounts]) =>
    amounts.map((amount) => ({ id, amount })),
  );
  const nameById = new Map(medications.map((med) => [med.id, med.name]));

  return (
    <div>
      <div className="flex items-center justify-between gap-3 mb-4">
        <h2 className="text-lg font-semibold text-slate-100">Leki</h2>
        <button
          onClick={() =>
            restockMode ? exitRestockMode() : setRestockMode(true)
          }
          className="text-xs font-medium text-slate-300 hover:text-slate-100 border border-slate-600 rounded-lg px-3 py-1.5 transition-colors"
        >
          {restockMode ? "Zakończ uzupełnianie" : "Uzupełnij zapasy"}
        </button>
      </div>

      {medications.length === 0 && (
        <div className="text-center py-8">
          <p className="text-slate-200 font-medium">Brak leków</p>
          <p className="mt-1 text-sm text-slate-400">
            Dodaj swój pierwszy lek przyciskiem poniżej.
          </p>
        </div>
      )}

      <ul className="space-y-3">
        {medications.map((med) => {
          const medId = med.id!;
          const pendingAmounts = pending[medId] ?? [];
          const pendingTotal = pendingAmounts.reduce((sum, a) => sum + a, 0);
          if (editingId === medId) {
            return (
              <li
                key={medId}
                className="bg-slate-700/50 border border-indigo-500/60 rounded-xl px-4 py-3"
              >
                <MedicationForm
                  initial={med}
                  onSubmit={(values) =>
                    updateMutation.mutate({ id: medId, values })
                  }
                  submitLabel="Zapisz"
                  isPending={updateMutation.isPending}
                  serverError={editError}
                  onCancel={() => {
                    setEditingId(null);
                    setEditError(null);
                  }}
                />
              </li>
            );
          }

          return (
            <li
              key={medId}
              className={`animate-medication-enter bg-slate-700/50 border rounded-xl px-4 py-3 transition-colors ${
                pendingAmounts.length > 0
                  ? "border-emerald-500/50"
                  : "border-slate-600"
              }`}
            >
              <div className="flex flex-wrap items-start justify-between gap-2">
                <div className="min-w-0 flex-1">
                  <h3 className="break-words font-semibold leading-snug text-slate-100">
                    {med.name}
                  </h3>
                  <div className="mt-1 flex flex-wrap gap-x-2 gap-y-1 text-xs text-slate-400">
                    {med.dose && <span>Dawka: {med.dose}</span>}
                    {med.packageSize ? (
                      <span>
                        {med.dose ? "· " : ""}Opakowanie: {med.packageSize} szt.
                      </span>
                    ) : (
                      <span>{med.dose ? "· " : ""}Opakowanie: niepodane</span>
                    )}
                  </div>
                </div>
                {!restockMode && (
                  <button
                    onClick={() => {
                      setEditError(null);
                      setEditingId(medId);
                    }}
                    className="shrink-0 rounded-lg border border-slate-600 px-2.5 py-1 text-xs text-slate-400 transition-colors hover:text-slate-200"
                  >
                    Edytuj
                  </button>
                )}
              </div>

              <div className="mt-3 flex flex-wrap gap-2 border-b border-slate-600/70 pb-3">
                {Object.entries(med.dosageSchedule ?? {}).length > 0 ? (
                  Object.entries(med.dosageSchedule ?? {}).map(
                    ([slot, dosage]) => (
                      <span
                        key={slot}
                        className="rounded-lg border border-slate-600 bg-slate-800/60 px-2 py-1 text-xs text-slate-300"
                      >
                        {slot === "Morning"
                          ? "Rano"
                          : slot === "Evening"
                            ? "Wieczór"
                            : slot}{" "}
                        · {dosage.quantity} szt.
                      </span>
                    ),
                  )
                ) : (
                  <span className="text-xs text-slate-500">
                    Nie ustawiono dawkowania
                  </span>
                )}
              </div>

              <div className="mt-3 flex flex-wrap items-center justify-between gap-2">
                <div className="text-sm text-slate-300">
                  Zapas{" "}
                  <span className="text-lg font-semibold text-indigo-300">
                    {med.stock}
                  </span>{" "}
                  szt.
                  {pendingTotal > 0 && (
                    <span className="ml-1 font-semibold text-emerald-400">
                      (+{pendingTotal})
                    </span>
                  )}
                </div>
                {typeof med.daysRemaining === "number" ? (
                  <span
                    className={`rounded-full px-2.5 py-1 text-xs font-semibold ${
                      med.daysRemaining <= 14
                        ? "bg-amber-500/15 text-amber-300"
                        : "bg-emerald-500/15 text-emerald-300"
                    }`}
                  >
                    Na {med.daysRemaining}{" "}
                    {formatDaysRemaining(med.daysRemaining)}
                    {med.daysRemaining <= 14 ? " · niski zapas" : ""}
                  </span>
                ) : null}
              </div>

              {restockMode && (
                <div className="mt-3 pt-3 border-t border-slate-600">
                  <div className="text-xs text-slate-400 mb-2">Do dodania</div>
                  <div className="flex flex-wrap items-center gap-2">
                    {med.packageSize && (
                      <button
                        onClick={() => addPending(medId, med.packageSize!)}
                        className="text-xs font-semibold text-emerald-300 bg-emerald-500/15 border border-emerald-500/35 rounded-lg px-3 py-1.5 hover:bg-emerald-500/25 transition-colors"
                      >
                        +1 opak. (+{med.packageSize})
                      </button>
                    )}
                    <button
                      aria-label={`Podać inną liczbę dla ${med.name}`}
                      onClick={() =>
                        setCustomOpen((prev) => ({
                          ...prev,
                          [medId]: !prev[medId],
                        }))
                      }
                      className="text-xs text-slate-400 hover:text-slate-200 underline underline-offset-2"
                    >
                      Inna liczba
                    </button>
                  </div>
                  {customOpen[medId] && (
                    <div className="flex items-center gap-2 mt-2">
                      <input
                        type="number"
                        min={1}
                        placeholder="szt."
                        aria-label={`Inna liczba dla ${med.name}`}
                        value={customAmount[medId] ?? ""}
                        onChange={(e) =>
                          setCustomAmount((prev) => ({
                            ...prev,
                            [medId]: e.target.value,
                          }))
                        }
                        className="w-24 bg-slate-800 border border-slate-600 rounded-lg px-2 py-1.5 text-base text-slate-100 focus:border-indigo-400 focus:outline-none"
                      />
                      <button
                        onClick={() => {
                          const amount = Number(customAmount[medId]);
                          if (amount > 0) {
                            addPending(medId, amount);
                            setCustomAmount((prev) => ({
                              ...prev,
                              [medId]: "",
                            }));
                            setCustomOpen((prev) => ({
                              ...prev,
                              [medId]: false,
                            }));
                          }
                        }}
                        className="text-xs text-slate-200 bg-slate-600 hover:bg-slate-500 rounded-lg px-3 py-1.5"
                      >
                        Ustaw
                      </button>
                    </div>
                  )}
                  {pendingAmounts.length > 0 && (
                    <div className="flex flex-wrap gap-2 mt-2">
                      {pendingAmounts.map((amount, index) => (
                        <button
                          key={index}
                          onClick={() => removePending(medId, index)}
                          aria-label={`Usuń +${amount} szt. dla ${med.name}`}
                          className="text-xs font-semibold text-emerald-300 bg-emerald-500/15 border border-emerald-500/30 rounded-full px-2.5 py-0.5 hover:bg-emerald-500/25 transition-colors"
                        >
                          +{amount} szt. ×
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </li>
          );
        })}
      </ul>

      {pendingEntries.length > 0 && (
        <div className="mt-4 bg-slate-900/60 border border-slate-600 rounded-xl px-4 py-3 flex flex-wrap items-center justify-between gap-3">
          <div>
            <div className="text-xs font-medium text-slate-300">
              Do zapisania:
            </div>
            <div className="flex flex-wrap gap-x-4 gap-y-1 mt-1">
              {pendingEntries.map((entry, index) => (
                <span key={index} className="text-xs text-slate-200">
                  {nameById.get(entry.id)}{" "}
                  <span className="text-emerald-400 font-semibold">
                    +{entry.amount} szt.
                  </span>
                </span>
              ))}
            </div>
          </div>
          <div className="flex gap-2 ml-auto">
            <button
              onClick={exitRestockMode}
              className="text-xs text-slate-400 hover:text-slate-200 px-2 py-1.5"
            >
              Odrzuć
            </button>
            <button
              onClick={() => saveRestockMutation.mutate(pendingEntries)}
              disabled={saveRestockMutation.isPending}
              className="text-xs font-semibold text-white bg-emerald-600 hover:bg-emerald-500 rounded-lg px-3 py-1.5 disabled:opacity-50"
            >
              {saveRestockMutation.isPending
                ? "Zapisywanie..."
                : "Zapisz zmiany"}
            </button>
          </div>
          {restockError && (
            <p className="w-full text-xs text-red-400">{restockError}</p>
          )}
        </div>
      )}
    </div>
  );
}
