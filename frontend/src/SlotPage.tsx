import { useState } from "react";
import { Link, useParams } from "@tanstack/react-router";
import { useMutation, useQuery } from "@tanstack/react-query";
import dayjs from "dayjs";
import "dayjs/locale/pl";
import api from "./api.ts";
import type {
  AuditLogResponse,
  MedicationResponse,
  TakeDoseBatchRequest,
} from "./api-types.ts";

dayjs.locale("pl");

const SLOT_LABELS: Record<string, string> = {
  Morning: "Rano",
  Evening: "Wieczór",
};

function formatPills(quantity: number): string {
  if (quantity === 1) return "tabletka";
  if (
    quantity % 10 >= 2 &&
    quantity % 10 <= 4 &&
    (quantity % 100 < 10 || quantity % 100 >= 20)
  ) {
    return "tabletki";
  }
  return "tabletek";
}

export default function SlotPage() {
  const { slotName } = useParams({ from: "/slot/$slotName" });
  const [completedAction, setCompletedAction] = useState<{
    eventType: "TAKE" | "SKIP";
    timestamp: string;
  } | null>(null);

  const slotsQuery = useQuery({
    queryKey: ["slots"],
    queryFn: () => api.url("/api/slots").get().json<Record<string, string>>(),
  });

  const slotConfig = slotsQuery.data;
  const capitalizedSlotName =
    slotName.charAt(0).toUpperCase() + slotName.slice(1);
  const isKnownSlot = slotConfig ? capitalizedSlotName in slotConfig : false;
  const slotLabel = SLOT_LABELS[capitalizedSlotName] ?? capitalizedSlotName;

  const medicationsQuery = useQuery({
    queryKey: ["medications"],
    queryFn: () =>
      api.url("/api/medications").get().json<MedicationResponse[]>(),
  });

  const auditLogQuery = useQuery({
    queryKey: ["audit-log"],
    queryFn: () => api.url("/api/audit-log").get().json<AuditLogResponse[]>(),
  });

  const latestEvent = (auditLogQuery.data ?? [])
    .filter(
      (event) =>
        event.slotName === capitalizedSlotName &&
        (event.eventType === "TAKE" || event.eventType === "SKIP") &&
        event.timestamp &&
        dayjs(event.timestamp).isSame(dayjs(), "day"),
    )
    .sort(
      (first, second) =>
        dayjs(second.timestamp).valueOf() - dayjs(first.timestamp).valueOf(),
    )[0];
  const recentCompletedAction =
    completedAction && dayjs(completedAction.timestamp).isSame(dayjs(), "day")
      ? completedAction
      : null;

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
    onSuccess: () =>
      setCompletedAction({
        eventType: "TAKE",
        timestamp: new Date().toISOString(),
      }),
    onError: (_, _2, onMutateResult, context) => {
      if (onMutateResult?.previous) {
        context.client.setQueryData(["medications"], onMutateResult.previous);
      }
    },
    onSettled: (_, _2, _3, _4, context) => {
      context.client.invalidateQueries({ queryKey: ["medications"] });
      context.client.invalidateQueries({ queryKey: ["audit-log"] });
    },
  });

  const skipBatchMutation = useMutation({
    mutationFn: (request: TakeDoseBatchRequest) =>
      api
        .url("/api/actions/skip-batch")
        .post(request)
        .json<MedicationResponse[]>(),
    onSuccess: () =>
      setCompletedAction({
        eventType: "SKIP",
        timestamp: new Date().toISOString(),
      }),
    onSettled: (_, _2, _3, _4, context) => {
      context.client.invalidateQueries({ queryKey: ["medications"] });
      context.client.invalidateQueries({ queryKey: ["audit-log"] });
    },
  });

  if (slotsQuery.isLoading) {
    return <p className="text-slate-400">Ładowanie konfiguracji slotu...</p>;
  }

  if (!isKnownSlot) {
    return (
      <p className="text-red-400 text-center">Nieznany slot: {slotName}</p>
    );
  }

  const batchRequest: TakeDoseBatchRequest = {
    slotName: capitalizedSlotName,
  };
  const isBusy = takeBatchMutation.isPending || skipBatchMutation.isPending;
  const actionCompleted = recentCompletedAction !== null;

  return (
    <main className="space-y-5 pt-14">
      <div>
        <nav aria-label="Nawigacja wstecz" className="fixed left-4 top-4 z-50">
          <Link
            to="/"
            className="inline-flex items-center rounded-lg border border-slate-600 bg-slate-900/95 px-3 py-2 text-sm text-slate-300 shadow-lg backdrop-blur transition-colors hover:border-slate-500 hover:text-white"
          >
            &larr; Wróć
          </Link>
        </nav>
        <div className="flex items-center justify-between gap-3">
          <h2 className="text-xl font-semibold text-slate-100">{slotLabel}</h2>
          <span className="text-sm text-slate-400">
            {slotConfig?.[capitalizedSlotName]}
          </span>
        </div>
      </div>

      {medicationsQuery.isLoading && (
        <p className="text-slate-400">Ładowanie leków...</p>
      )}

      {!medicationsQuery.isLoading && slotMedications.length === 0 && (
        <p className="text-slate-400 text-center py-8">
          Brak leków zaplanowanych dla tego slotu.
        </p>
      )}

      {slotMedications.length > 0 && (
        <>
          <ul className="slot-medication-list rounded-xl border border-slate-600 bg-slate-700/40 px-4">
            {slotMedications.map((med) => {
              const dosage = med.dosageSchedule?.[capitalizedSlotName];
              return (
                <li
                  key={med.id}
                  className="slot-medication-row flex items-center justify-between gap-3 py-3"
                >
                  <span className="min-w-0 break-words font-medium text-slate-100">
                    {med.name}
                  </span>
                  {dosage && (
                    <span className="shrink-0 text-right text-sm text-slate-300">
                      <strong className="text-slate-100">
                        {dosage.quantity}
                      </strong>{" "}
                      {formatPills(dosage.quantity ?? 0)}
                    </span>
                  )}
                </li>
              );
            })}
          </ul>

          <div
            data-testid="slot-action-area"
            className={`slot-action-area ${
              actionCompleted ? "slot-action-area-complete" : ""
            }`}
          >
            {latestEvent?.timestamp && !actionCompleted ? (
              <div
                role="status"
                aria-live="polite"
                data-action={latestEvent.eventType === "TAKE" ? "take" : "skip"}
                className={`slot-action-result ${
                  latestEvent.eventType === "TAKE"
                    ? "slot-action-result-take"
                    : "slot-action-result-skip"
                }`}
              >
                <span aria-hidden="true">
                  {latestEvent.eventType === "TAKE" ? "✓" : "—"}
                </span>
                <span>
                  {latestEvent.eventType === "TAKE"
                    ? "Wzięto dziś o "
                    : "Pominięto dziś o "}
                  {dayjs(latestEvent.timestamp).format("HH:mm")}
                </span>
              </div>
            ) : (
              <>
                <button
                  type="button"
                  role={
                    recentCompletedAction?.eventType === "TAKE"
                      ? "status"
                      : undefined
                  }
                  aria-live={
                    recentCompletedAction?.eventType === "TAKE"
                      ? "polite"
                      : undefined
                  }
                  aria-hidden={recentCompletedAction?.eventType === "SKIP"}
                  data-action="take"
                  onClick={() => takeBatchMutation.mutate(batchRequest)}
                  disabled={isBusy || actionCompleted}
                  tabIndex={actionCompleted ? -1 : undefined}
                  className={`slot-action-button slot-action-button-take ${
                    recentCompletedAction?.eventType === "TAKE"
                      ? "slot-action-button-result slot-action-result-take"
                      : "rounded-xl bg-emerald-600 font-semibold text-white shadow-lg shadow-emerald-600/25 transition-colors hover:bg-emerald-500 active:bg-emerald-700 disabled:opacity-50"
                  }`}
                >
                  {recentCompletedAction?.eventType === "TAKE" ? (
                    <>
                      <span aria-hidden="true">✓</span>
                      <span>
                        Wzięto dziś o{" "}
                        {dayjs(recentCompletedAction.timestamp).format("HH:mm")}
                      </span>
                    </>
                  ) : (
                    "Weź"
                  )}
                </button>
                <button
                  type="button"
                  role={
                    recentCompletedAction?.eventType === "SKIP"
                      ? "status"
                      : undefined
                  }
                  aria-live={
                    recentCompletedAction?.eventType === "SKIP"
                      ? "polite"
                      : undefined
                  }
                  aria-hidden={recentCompletedAction?.eventType === "TAKE"}
                  data-action="skip"
                  onClick={() => skipBatchMutation.mutate(batchRequest)}
                  disabled={isBusy || actionCompleted}
                  tabIndex={actionCompleted ? -1 : undefined}
                  className={`slot-action-button slot-action-button-skip ${
                    recentCompletedAction?.eventType === "SKIP"
                      ? "slot-action-button-result slot-action-result-skip"
                      : "rounded-xl bg-slate-600 font-semibold text-white shadow-lg transition-colors hover:bg-slate-500 active:bg-slate-700 disabled:opacity-50"
                  }`}
                >
                  {recentCompletedAction?.eventType === "SKIP" ? (
                    <>
                      <span aria-hidden="true">—</span>
                      <span>
                        Pominięto dziś o{" "}
                        {dayjs(recentCompletedAction.timestamp).format("HH:mm")}
                      </span>
                    </>
                  ) : (
                    "Pomiń"
                  )}
                </button>
              </>
            )}
          </div>
        </>
      )}
    </main>
  );
}
