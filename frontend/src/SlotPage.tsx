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

const EVENT_LABELS: Record<string, string> = {
  TAKE: "Przyjęcie",
  SKIP: "Pominięcie",
  PURCHASE: "Zakup",
  EDIT: "Edycja",
};

function eventDescription(description?: string): string {
  if (!description) return "";
  return description.replace(/^(Przyjęto|Pominięto) leki w slocie [^:]+: /, "");
}

function formatDaysRemaining(days: number): string {
  return days === 1 ? "dzień" : "dni";
}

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

  const todayEvents = (auditLogQuery.data ?? []).filter(
    (event) =>
      event.slotName === capitalizedSlotName &&
      (event.eventType === "TAKE" || event.eventType === "SKIP") &&
      event.timestamp &&
      dayjs(event.timestamp).isSame(dayjs(), "day"),
  );
  const takenToday = todayEvents.some((e) => e.eventType === "TAKE");
  const skippedToday = todayEvents.some((e) => e.eventType === "SKIP");
  const latestEvent = todayEvents[todayEvents.length - 1];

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

  return (
    <main className="space-y-5">
      <div>
        <div className="flex items-center gap-4">
          <Link
            to="/"
            className="text-slate-400 hover:text-slate-200 transition-colors"
          >
            &larr; Wróć
          </Link>
          <h2 className="text-xl font-semibold text-slate-100">{slotLabel}</h2>
        </div>
        <p className="text-sm text-slate-400 mt-1 ml-9">
          {dayjs().format("dddd, D MMMM YYYY")} · dziś
        </p>
      </div>

      {latestEvent && latestEvent.timestamp && (
        <div
          className={`rounded-xl px-4 py-3 border ${
            latestEvent.eventType === "TAKE"
              ? "bg-emerald-500/10 border-emerald-500/35"
              : "bg-slate-500/10 border-slate-500/35"
          }`}
        >
          <div
            className={`font-semibold text-sm ${
              latestEvent.eventType === "TAKE"
                ? "text-emerald-300"
                : "text-slate-200"
            }`}
          >
            {latestEvent.eventType === "TAKE"
              ? "✓ Wzięto dziś o "
              : "— Pominięto dziś o "}
            {dayjs(latestEvent.timestamp).format("HH:mm")}
          </div>
          <div className="flex gap-3 mt-2 text-xs text-slate-400">
            {takenToday && (
              <button
                onClick={() => takeBatchMutation.mutate(batchRequest)}
                disabled={isBusy}
                className="underline underline-offset-2 hover:text-slate-200"
              >
                Weź ponownie
              </button>
            )}
            {latestEvent.eventType === "SKIP" && !takenToday && (
              <button
                onClick={() => takeBatchMutation.mutate(batchRequest)}
                disabled={isBusy}
                className="underline underline-offset-2 hover:text-slate-200"
              >
                Weź mimo to
              </button>
            )}
            {skippedToday && (
              <button
                onClick={() => skipBatchMutation.mutate(batchRequest)}
                disabled={isBusy}
                className="underline underline-offset-2 hover:text-slate-200"
              >
                Pomiń ponownie
              </button>
            )}
          </div>
        </div>
      )}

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
                        ({dosage.quantity} {formatPills(dosage.quantity ?? 0)})
                      </span>
                    )}
                    {med.dose && (
                      <span className="ml-2 text-xs text-slate-500">
                        {med.dose}
                      </span>
                    )}
                  </div>
                  <div className="flex items-center gap-3">
                    <span className="text-sm text-slate-300">
                      Zapas:{" "}
                      <span
                        className={`font-semibold ${lowStock ? "text-red-400" : "text-indigo-400"}`}
                      >
                        {med.stock}
                      </span>
                      {typeof med.daysRemaining === "number" && (
                        <span
                          className={`ml-1 font-medium ${
                            med.daysRemaining <= 14
                              ? "text-amber-300"
                              : "text-emerald-400"
                          }`}
                        >
                          · na {med.daysRemaining}{" "}
                          {formatDaysRemaining(med.daysRemaining)}
                        </span>
                      )}
                    </span>
                    {lowStock && (
                      <span className="text-xs text-red-400">Mało</span>
                    )}
                  </div>
                </li>
              );
            })}
          </ul>

          <div className="flex gap-4">
            <button
              onClick={() => takeBatchMutation.mutate(batchRequest)}
              disabled={isBusy || takenToday}
              className={`flex-1 rounded-xl px-4 py-3 font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-emerald-300 focus:ring-offset-2 focus:ring-offset-slate-900 ${
                takenToday
                  ? "bg-slate-800 text-slate-400 border border-slate-600"
                  : "bg-emerald-600 text-white shadow-lg shadow-emerald-600/25 hover:bg-emerald-500 active:bg-emerald-700"
              }`}
            >
              {takenToday ? "Wzięto ✓" : "Weź"}
            </button>
            <button
              onClick={() => skipBatchMutation.mutate(batchRequest)}
              disabled={isBusy || skippedToday}
              className={`flex-1 rounded-xl px-4 py-3 font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-slate-300 focus:ring-offset-2 focus:ring-offset-slate-900 ${
                skippedToday
                  ? "bg-slate-800 text-slate-400 border border-slate-600"
                  : "bg-slate-600 text-white shadow-lg hover:bg-slate-500 active:bg-slate-700"
              }`}
            >
              {skippedToday ? "Pominięto ✓" : "Pomiń"}
            </button>
          </div>
        </>
      )}

      <div className="bg-slate-800/60 border border-slate-700 rounded-2xl px-4 py-3">
        <h3 className="text-xs font-semibold text-slate-300 uppercase tracking-wide mb-2">
          Dziś w tym slocie
        </h3>
        {todayEvents.length === 0 ? (
          <p className="text-sm text-slate-400">Brak wpisów na dziś.</p>
        ) : (
          <ul className="space-y-2">
            {todayEvents.map((event, index) => (
              <li
                key={event.id ?? index}
                className="flex items-baseline gap-3 text-xs text-slate-300"
              >
                <span className="text-slate-500 whitespace-nowrap">
                  {event.timestamp
                    ? dayjs(event.timestamp).format("HH:mm")
                    : ""}
                </span>
                <span>
                  <span className="font-semibold text-emerald-300">
                    {EVENT_LABELS[event.eventType ?? ""] ?? event.eventType}
                  </span>
                  {eventDescription(event.description)
                    ? ` · ${eventDescription(event.description)}`
                    : ""}
                </span>
              </li>
            ))}
          </ul>
        )}
      </div>
    </main>
  );
}
