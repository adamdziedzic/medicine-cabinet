import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import {
  toFormValues,
  type MedicationFormInitial,
  type MedicationFormValues,
} from "./medicationFormHelpers.ts";

const slotQuantity = z
  .number({ message: "Liczba" })
  .int("Liczba całkowita")
  .min(0, "Min. 0");

const medicationSchema = z.object({
  name: z.string().min(1, "Wymagana nazwa"),
  stock: z
    .number({ message: "Liczba" })
    .int("Liczba całkowita")
    .min(0, "Min. 0"),
  morningQuantity: slotQuantity.optional(),
  eveningQuantity: slotQuantity.optional(),
  dose: z.string().optional(),
  packageSize: z
    .number({ message: "Liczba" })
    .int("Liczba całkowita")
    .min(1, "Min. 1")
    .optional(),
});

const numberRegister = {
  setValueAs: (v: string) => (v === "" ? undefined : Number(v)),
};

const inputClass =
  "w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-base text-slate-100 placeholder-slate-500 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500";
const labelClass = "block text-xs font-medium text-slate-400 mb-1";

type MedicationFormProps = {
  initial?: MedicationFormInitial;
  onSubmit: (values: MedicationFormValues) => void;
  submitLabel: string;
  isPending?: boolean;
  serverError?: string | null;
  onCancel?: () => void;
};

export default function MedicationForm({
  initial,
  onSubmit,
  submitLabel,
  isPending,
  serverError,
  onCancel,
}: MedicationFormProps) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<MedicationFormValues>({
    resolver: zodResolver(medicationSchema),
    defaultValues: toFormValues(initial),
  });

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-3">
      <div>
        <label htmlFor="name" className={labelClass}>
          Nazwa
        </label>
        <input
          id="name"
          type="text"
          {...register("name")}
          className={inputClass}
          placeholder="np. Aspiryna"
        />
        {errors.name && (
          <p className="mt-1 text-xs text-red-400">{errors.name.message}</p>
        )}
      </div>

      <div className="grid grid-cols-3 gap-2">
        <div>
          <label htmlFor="stock" className={labelClass}>
            Zapas
          </label>
          <input
            id="stock"
            type="number"
            min={0}
            {...register("stock", {
              setValueAs: (v: string) => (v === "" ? 0 : Number(v)),
            })}
            className={inputClass}
          />
          {errors.stock && (
            <p className="mt-1 text-xs text-red-400">{errors.stock.message}</p>
          )}
        </div>
        <div>
          <label htmlFor="morningQuantity" className={labelClass}>
            Rano
          </label>
          <input
            id="morningQuantity"
            type="number"
            min={0}
            placeholder="—"
            {...register("morningQuantity", numberRegister)}
            className={inputClass}
          />
          {errors.morningQuantity && (
            <p className="mt-1 text-xs text-red-400">
              {errors.morningQuantity.message}
            </p>
          )}
        </div>
        <div>
          <label htmlFor="eveningQuantity" className={labelClass}>
            Wieczór
          </label>
          <input
            id="eveningQuantity"
            type="number"
            min={0}
            placeholder="—"
            {...register("eveningQuantity", numberRegister)}
            className={inputClass}
          />
          {errors.eveningQuantity && (
            <p className="mt-1 text-xs text-red-400">
              {errors.eveningQuantity.message}
            </p>
          )}
        </div>
      </div>

      <div className="grid grid-cols-2 gap-2">
        <div>
          <label htmlFor="dose" className={labelClass}>
            Dawka
          </label>
          <input
            id="dose"
            type="text"
            placeholder="np. 500 mg"
            {...register("dose", {
              setValueAs: (v: string) =>
                v.trim() === "" ? undefined : v.trim(),
            })}
            className={inputClass}
          />
        </div>
        <div>
          <label htmlFor="packageSize" className={labelClass}>
            Opakowanie (szt.)
          </label>
          <input
            id="packageSize"
            type="number"
            min={1}
            placeholder="np. 30"
            {...register("packageSize", numberRegister)}
            className={inputClass}
          />
          {errors.packageSize && (
            <p className="mt-1 text-xs text-red-400">
              {errors.packageSize.message}
            </p>
          )}
        </div>
      </div>

      {serverError && <p className="text-xs text-red-400">{serverError}</p>}

      <div className="flex gap-2 justify-end pt-1">
        {onCancel && (
          <button
            type="button"
            onClick={onCancel}
            className="rounded-lg px-3 py-2 text-xs text-slate-400 hover:text-slate-200 transition-colors"
          >
            Anuluj
          </button>
        )}
        <button
          type="submit"
          disabled={isPending}
          className="rounded-xl bg-emerald-500 px-4 py-2 text-sm font-medium text-white shadow-lg shadow-emerald-500/25 hover:bg-emerald-400 active:bg-emerald-600 focus:outline-none focus:ring-2 focus:ring-emerald-300 disabled:opacity-50"
        >
          {isPending ? "Zapisywanie..." : submitLabel}
        </button>
      </div>
    </form>
  );
}
