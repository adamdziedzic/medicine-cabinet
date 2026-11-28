import { Link } from "@tanstack/react-router";
import MedicationList from "./MedicationList.tsx";
import AddMedicationForm from "./AddMedicationForm.tsx";
import PushNotificationToggle from "./PushNotificationToggle.tsx";
import LogoutButton from "./LogoutButton.tsx";

export default function Dashboard() {
  return (
    <main className="space-y-8">
      <nav className="grid grid-cols-2 gap-4">
        <Link
          to="/slot/$slotName"
          params={{ slotName: "morning" }}
          className="flex flex-col items-center justify-center gap-2 rounded-2xl bg-amber-500/20 border border-amber-500/40 px-6 py-5 text-amber-300 font-semibold shadow-lg hover:bg-amber-500/30 active:bg-amber-500/40 transition-colors"
        >
          <span className="text-2xl">&#9728;</span>
          <span>Morning</span>
        </Link>
        <Link
          to="/slot/$slotName"
          params={{ slotName: "evening" }}
          className="flex flex-col items-center justify-center gap-2 rounded-2xl bg-indigo-500/20 border border-indigo-500/40 px-6 py-5 text-indigo-300 font-semibold shadow-lg hover:bg-indigo-500/30 active:bg-indigo-500/40 transition-colors"
        >
          <span className="text-2xl">&#9790;</span>
          <span>Evening</span>
        </Link>
      </nav>

      <PushNotificationToggle />

      <LogoutButton />

      <Link
        to="/audit-log"
        className="block w-full text-center rounded-2xl bg-slate-700/40 border border-slate-600 px-6 py-4 text-slate-300 font-semibold hover:bg-slate-700/60 active:bg-slate-700/80 transition-colors"
      >
        Historia
      </Link>

      <section className="bg-slate-800/60 border border-slate-700 rounded-2xl shadow-xl backdrop-blur p-6 sm:p-8">
        <MedicationList />
      </section>

      <section className="bg-slate-800/60 border border-slate-700 rounded-2xl shadow-xl backdrop-blur p-6 sm:p-8">
        <h2 className="text-lg font-semibold text-slate-100 mb-4">
          Add Medication
        </h2>
        <AddMedicationForm />
      </section>
    </main>
  );
}
