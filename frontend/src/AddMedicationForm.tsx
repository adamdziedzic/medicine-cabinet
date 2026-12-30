import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import api from "./api.ts";

const numberField = (requiredMessage: string, integerMessage: string) =>
  z.number({ message: requiredMessage }).int(integerMessage);

const medicationSchema = z.object({
  name: z.string().min(1, "Nazwa jest wymagana"),
  stock: numberField("Zapas musi być liczbą", "Zapas musi być liczbą całkowitą")
    .min(0, "Zapas nie może być ujemny")
    .optional(),
  morningQuantity: numberField(
    "Ilość musi być liczbą",
    "Ilość musi być liczbą całkowitą",
  )
    .min(1, "Ilość musi być większa od 0")
    .optional(),
  eveningQuantity: numberField(
    "Ilość musi być liczbą",
    "Ilość musi być liczbą całkowitą",
  )
    .min(1, "Ilość musi być większa od 0")
    .optional(),
});

type MedicationFormData = z.infer<typeof medicationSchema>;

function buildDosageSchedule(data: MedicationFormData) {
  const schedule: Record<string, number> = {};
  if (data.morningQuantity !== undefined) {
    schedule["Morning"] = data.morningQuantity;
  }
  if (data.eveningQuantity !== undefined) {
    schedule["Evening"] = data.eveningQuantity;
  }
  return Object.keys(schedule).length > 0 ? schedule : undefined;
}

const optionalNumberRegister = {
  setValueAs: (v: string) => (v === "" ? undefined : Number(v)),
};

export default function AddMedicationForm() {
  const queryClient = useQueryClient();
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<MedicationFormData>({
    resolver: zodResolver(medicationSchema),
  });

  const createMutation = useMutation({
    mutationFn: (data: MedicationFormData) =>
      api
        .url("/api/medications")
        .post({
          name: data.name,
          stock: data.stock,
          dosageSchedule: buildDosageSchedule(data),
        })
        .res(),
    onSuccess: () => {
      setServerError(null);
      queryClient.invalidateQueries({ queryKey: ["medications"] });
      reset();
    },
    onError: (error: Error) => {
      try {
        const body = JSON.parse(error.message) as { error?: string };
        if (body.error) {
          setServerError(body.error);
          return;
        }
      } catch {
        // message is not JSON
      }
      setServerError("Wystąpił nieoczekiwany błąd");
    },
  });

  function onSubmit(data: MedicationFormData) {
    setServerError(null);
    createMutation.mutate(data);
  }

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div>
        <label
          htmlFor="name"
          className="block text-sm font-medium text-slate-300 mb-1"
        >
          Nazwa
        </label>
        <input
          id="name"
          type="text"
          {...register("name")}
          className="w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-slate-100 placeholder-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
          placeholder="np. Aspiryna"
        />
        {errors.name && (
          <p className="mt-1 text-sm text-red-400">{errors.name.message}</p>
        )}
      </div>

      <div>
        <label
          htmlFor="stock"
          className="block text-sm font-medium text-slate-300 mb-1"
        >
          Zapas (szt.)
        </label>
        <input
          id="stock"
          type="number"
          {...register("stock", optionalNumberRegister)}
          className="w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-slate-100 placeholder-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
          placeholder="0"
          min={0}
        />
        {errors.stock && (
          <p className="mt-1 text-sm text-red-400">{errors.stock.message}</p>
        )}
      </div>

      <fieldset className="rounded-lg border border-slate-600 p-3">
        <legend className="text-sm font-medium text-slate-300 px-1">
          Slot poranny
        </legend>
        <div>
          <label
            htmlFor="morningQuantity"
            className="block text-xs text-slate-400 mb-1"
          >
            Ilość tabletek
          </label>
          <input
            id="morningQuantity"
            type="number"
            {...register("morningQuantity", optionalNumberRegister)}
            className="w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-slate-100 placeholder-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
            placeholder="1"
            min={1}
          />
          {errors.morningQuantity && (
            <p className="mt-1 text-sm text-red-400">
              {errors.morningQuantity.message}
            </p>
          )}
        </div>
      </fieldset>

      <fieldset className="rounded-lg border border-slate-600 p-3">
        <legend className="text-sm font-medium text-slate-300 px-1">
          Slot wieczorny
        </legend>
        <div>
          <label
            htmlFor="eveningQuantity"
            className="block text-xs text-slate-400 mb-1"
          >
            Ilość tabletek
          </label>
          <input
            id="eveningQuantity"
            type="number"
            {...register("eveningQuantity", optionalNumberRegister)}
            className="w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-slate-100 placeholder-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
            placeholder="1"
            min={1}
          />
          {errors.eveningQuantity && (
            <p className="mt-1 text-sm text-red-400">
              {errors.eveningQuantity.message}
            </p>
          )}
        </div>
      </fieldset>

      {serverError && <p className="text-sm text-red-400">{serverError}</p>}

      <button
        type="submit"
        disabled={createMutation.isPending}
        className="w-full rounded-xl bg-emerald-500 px-4 py-2.5 text-sm text-white font-medium shadow-lg shadow-emerald-500/25 hover:bg-emerald-400 active:bg-emerald-600 focus:outline-none focus:ring-2 focus:ring-emerald-300 focus:ring-offset-2 focus:ring-offset-slate-900 disabled:opacity-50"
      >
        {createMutation.isPending ? "Dodawanie..." : "Dodaj lek"}
      </button>
    </form>
  );
}
