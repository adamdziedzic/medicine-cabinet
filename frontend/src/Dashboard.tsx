import { useState } from "react";
import { Link } from "@tanstack/react-router";
import MedicationList from "./MedicationList.tsx";
import AddMedicationForm from "./AddMedicationForm.tsx";
import PushNotificationToggle from "./PushNotificationToggle.tsx";
import LogoutButton from "./LogoutButton.tsx";

export default function Dashboard() {
  const [showAddForm, setShowAddForm] = useState(false);
  const [closingAddForm, setClosingAddForm] = useState(false);

  function closeAddForm() {
    setClosingAddForm(true);
  }

  function finishClosingAddForm() {
    setShowAddForm(false);
    setClosingAddForm(false);
  }

  return (
    <main className="space-y-6">
      <nav className="grid grid-cols-2 gap-4">
        <Link
          to="/slot/$slotName"
          params={{ slotName: "morning" }}
          className="flex flex-col items-center justify-center gap-2 rounded-2xl bg-amber-500/20 border border-amber-500/40 px-6 py-4 text-amber-300 font-semibold shadow-lg hover:bg-amber-500/30 active:bg-amber-500/40 transition-colors"
        >
          <span className="text-2xl">&#9728;</span>
          <span>Rano</span>
        </Link>
        <Link
          to="/slot/$slotName"
          params={{ slotName: "evening" }}
          className="flex flex-col items-center justify-center gap-2 rounded-2xl bg-indigo-500/20 border border-indigo-500/40 px-6 py-4 text-indigo-300 font-semibold shadow-lg hover:bg-indigo-500/30 active:bg-indigo-500/40 transition-colors"
        >
          <span className="text-2xl">&#9790;</span>
          <span>Wieczór</span>
        </Link>
      </nav>

      <section className="bg-slate-800/60 border border-slate-700 rounded-2xl shadow-xl backdrop-blur p-5 sm:p-6">
        <MedicationList />
        <div className="mt-5 border-t border-slate-700 pt-4">
          {showAddForm ? (
            <div
              data-testid="add-medication-panel"
              aria-hidden={closingAddForm}
              onAnimationEnd={(event) => {
                if (event.target === event.currentTarget && closingAddForm) {
                  finishClosingAddForm();
                }
              }}
              className={`space-y-3 ${
                closingAddForm ? "animate-add-medication-close" : ""
              }`}
            >
              <div className="flex items-center justify-between">
                <h3 className="text-base font-semibold text-slate-100">
                  Nowy lek
                </h3>
                <button
                  onClick={closeAddForm}
                  disabled={closingAddForm}
                  className="text-sm text-slate-400 hover:text-slate-200 transition-colors"
                >
                  Zamknij
                </button>
              </div>
              <AddMedicationForm onCreated={closeAddForm} />
            </div>
          ) : (
            <button
              onClick={() => {
                setClosingAddForm(false);
                setShowAddForm(true);
              }}
              className="w-full rounded-xl border border-dashed border-slate-600 px-4 py-3 text-sm font-medium text-slate-300 hover:bg-slate-700/40 hover:text-slate-100 transition-colors"
            >
              + Dodaj lek
            </button>
          )}
        </div>
      </section>

      <footer className="flex flex-wrap items-center justify-center gap-x-4 gap-y-2 text-sm text-slate-400">
        <Link
          to="/audit-log"
          className="hover:text-slate-200 transition-colors"
        >
          Historia
        </Link>
        <span className="text-slate-600" aria-hidden="true">
          ·
        </span>
        <PushNotificationToggle />
        <span className="text-slate-600" aria-hidden="true">
          ·
        </span>
        <LogoutButton />
      </footer>
    </main>
  );
}
