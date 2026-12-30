import { Link } from "@tanstack/react-router";
import { useQuery } from "@tanstack/react-query";
import dayjs from "dayjs";
import api from "./api.ts";
import type { AuditLogResponse } from "./api-types.ts";

const EVENT_TYPE_STYLES: Record<string, string> = {
  TAKE: "bg-emerald-500/20 text-emerald-300 border-emerald-500/40",
  SKIP: "bg-slate-500/20 text-slate-300 border-slate-500/40",
  PURCHASE: "bg-amber-500/20 text-amber-300 border-amber-500/40",
  EDIT: "bg-indigo-500/20 text-indigo-300 border-indigo-500/40",
  CREATE: "bg-cyan-500/20 text-cyan-300 border-cyan-500/40",
  NOTIFICATION: "bg-slate-500/20 text-slate-300 border-slate-500/40",
};

const EVENT_TYPE_LABELS: Record<string, string> = {
  TAKE: "Przyjęcie",
  SKIP: "Pominięcie",
  PURCHASE: "Zwiększenie zapasu",
  EDIT: "Edycja",
  CREATE: "Dodanie leku",
  NOTIFICATION: "Powiadomienie",
};

const SLOT_LABELS: Record<string, string> = {
  Morning: "Rano",
  Evening: "Wieczór",
};

function translateSlotNames(description: string): string {
  return description
    .replace(/\bMorning\b/g, SLOT_LABELS.Morning)
    .replace(/\bEvening\b/g, SLOT_LABELS.Evening);
}

export default function AuditLogView() {
  const eventsQuery = useQuery({
    queryKey: ["audit-log"],
    queryFn: () => api.url("/api/audit-log").get().json<AuditLogResponse[]>(),
  });

  return (
    <main className="space-y-6 pt-14">
      <nav aria-label="Nawigacja wstecz" className="fixed left-4 top-4 z-50">
        <Link
          to="/"
          className="inline-flex items-center rounded-lg border border-slate-600 bg-slate-900/95 px-3 py-2 text-sm text-slate-300 shadow-lg backdrop-blur transition-colors hover:border-slate-500 hover:text-white"
        >
          &larr; Wróć
        </Link>
      </nav>
      <div>
        <h2 className="text-xl font-semibold text-slate-100">Historia</h2>
      </div>

      {eventsQuery.isLoading && (
        <p className="text-slate-400">Ładowanie zdarzeń...</p>
      )}

      {!eventsQuery.isLoading && (eventsQuery.data ?? []).length === 0 && (
        <p className="text-slate-400 text-center py-8">Brak zdarzeń.</p>
      )}

      {(eventsQuery.data ?? []).length > 0 && (
        <ul className="space-y-3">
          {eventsQuery.data!.map((event) => {
            const typeStyle =
              EVENT_TYPE_STYLES[event.eventType ?? ""] ??
              "bg-slate-500/20 text-slate-300 border-slate-500/40";
            const typeLabel =
              EVENT_TYPE_LABELS[event.eventType ?? ""] ?? event.eventType;
            const slotLabel = event.slotName
              ? (SLOT_LABELS[event.slotName] ?? event.slotName)
              : null;
            return (
              <li
                key={event.id}
                className="rounded-xl bg-slate-700/50 border border-slate-600 px-4 py-3"
              >
                <div className="flex items-center justify-between mb-1">
                  <span
                    className={`text-xs font-semibold px-2 py-0.5 rounded-full border ${typeStyle}`}
                  >
                    {typeLabel}
                  </span>
                  {slotLabel && (
                    <span className="text-xs text-slate-400">{slotLabel}</span>
                  )}
                </div>
                <p className="text-slate-100 text-sm">
                  {translateSlotNames(event.description ?? "")}
                </p>
                <p className="text-xs text-slate-400 mt-1">
                  {dayjs(event.timestamp).format("DD.MM.YYYY HH:mm")}
                </p>
              </li>
            );
          })}
        </ul>
      )}
    </main>
  );
}
