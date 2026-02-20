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
};

export default function AuditLogView() {
  const eventsQuery = useQuery({
    queryKey: ["audit-log"],
    queryFn: () => api.url("/api/audit-log").get().json<AuditLogResponse[]>(),
  });

  return (
    <main className="space-y-6">
      <div className="flex items-center gap-4">
        <Link
          to="/"
          className="text-slate-400 hover:text-slate-200 transition-colors"
        >
          &larr; Back
        </Link>
        <h2 className="text-xl font-semibold text-slate-100">Historia</h2>
      </div>

      {eventsQuery.isLoading && (
        <p className="text-slate-400">Loading events...</p>
      )}

      {!eventsQuery.isLoading && (eventsQuery.data ?? []).length === 0 && (
        <p className="text-slate-400 text-center py-8">No events yet.</p>
      )}

      {(eventsQuery.data ?? []).length > 0 && (
        <ul className="space-y-3">
          {eventsQuery.data!.map((event) => {
            const typeStyle =
              EVENT_TYPE_STYLES[event.eventType ?? ""] ??
              "bg-slate-500/20 text-slate-300 border-slate-500/40";
            return (
              <li
                key={event.id}
                className="rounded-xl bg-slate-700/50 border border-slate-600 px-4 py-3"
              >
                <div className="flex items-center justify-between mb-1">
                  <span
                    className={`text-xs font-semibold px-2 py-0.5 rounded-full border ${typeStyle}`}
                  >
                    {event.eventType}
                  </span>
                  {event.slotName && (
                    <span className="text-xs text-slate-400">
                      {event.slotName}
                    </span>
                  )}
                </div>
                <p className="text-slate-100 text-sm">{event.description}</p>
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
