import { Link, useParams } from "@tanstack/react-router";

const SLOT_CONFIG: Record<
  string,
  { label: string; slotName: string; hour: number }
> = {
  morning: { label: "Morning", slotName: "Morning", hour: 8 },
  evening: { label: "Evening", slotName: "Evening", hour: 20 },
};

export default function SlotPage() {
  const { slotName } = useParams({ from: "/slot/$slotName" });
  const config = SLOT_CONFIG[slotName];

  if (!config) {
    return <p className="text-red-400 text-center">Unknown slot: {slotName}</p>;
  }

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
          {config.label} Slot
        </h2>
      </div>
      <p className="text-slate-400 text-center py-8">
        Slot page coming soon...
      </p>
    </main>
  );
}
