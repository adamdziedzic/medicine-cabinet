import MedicationList from "./MedicationList.tsx";
import AddMedicationForm from "./AddMedicationForm.tsx";

export default function App() {
  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-900 via-slate-800 to-slate-900 text-slate-100 flex items-center justify-center p-6">
      <div className="w-full max-w-xl">
        <header className="text-center mb-10">
          <h1 className="text-3xl sm:text-4xl font-semibold tracking-tight">
            PillStack
          </h1>
          <p className="mt-2 text-slate-300">
            Track your medications, never miss a dose
          </p>
        </header>
        <main className="space-y-8">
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
      </div>
    </div>
  );
}
