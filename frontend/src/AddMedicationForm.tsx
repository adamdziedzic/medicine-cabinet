import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import api from "./api.ts";

const medicationSchema = z.object({
  name: z.string().min(1, "Name is required"),
  stock: z.number().int().min(0).optional(),
  morningHour: z.number().int().min(0).max(23).optional(),
  morningQuantity: z.number().int().min(1).optional(),
  eveningHour: z.number().int().min(0).max(23).optional(),
  eveningQuantity: z.number().int().min(1).optional(),
});

type MedicationFormData = z.infer<typeof medicationSchema>;

function buildDosageSchedule(data: MedicationFormData) {
  const schedule: Record<string, { hour: number; quantity: number }> = {};
  const mHour = data.morningHour;
  const mQty = data.morningQuantity;
  if (mHour !== undefined && mQty !== undefined) {
    schedule["Morning"] = { hour: mHour, quantity: mQty };
  }
  const eHour = data.eveningHour;
  const eQty = data.eveningQuantity;
  if (eHour !== undefined && eQty !== undefined) {
    schedule["Evening"] = { hour: eHour, quantity: eQty };
  }
  return Object.keys(schedule).length > 0 ? schedule : undefined;
}

const optionalNumberRegister = {
  setValueAs: (v: string) => (v === "" ? undefined : Number(v)),
};

export default function AddMedicationForm() {
  const queryClient = useQueryClient();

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
      queryClient.invalidateQueries({ queryKey: ["medications"] });
      reset();
    },
  });

  function onSubmit(data: MedicationFormData) {
    createMutation.mutate(data);
  }

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div>
        <label
          htmlFor="name"
          className="block text-sm font-medium text-slate-300 mb-1"
        >
          Name
        </label>
        <input
          id="name"
          type="text"
          {...register("name")}
          className="w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-slate-100 placeholder-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
          placeholder="e.g. Aspirin"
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
          Stock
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

      <fieldset className="rounded-lg border border-slate-600 p-3 space-y-2">
        <legend className="text-sm font-medium text-slate-300 px-1">
          Morning Slot
        </legend>
        <div className="grid grid-cols-2 gap-3">
          <div>
            <label
              htmlFor="morningHour"
              className="block text-xs text-slate-400 mb-1"
            >
              Morning Hour
            </label>
            <input
              id="morningHour"
              type="number"
              {...register("morningHour", optionalNumberRegister)}
              className="w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-slate-100 placeholder-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              placeholder="8"
              min={0}
              max={23}
            />
          </div>
          <div>
            <label
              htmlFor="morningQuantity"
              className="block text-xs text-slate-400 mb-1"
            >
              Morning Quantity
            </label>
            <input
              id="morningQuantity"
              type="number"
              {...register("morningQuantity", optionalNumberRegister)}
              className="w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-slate-100 placeholder-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              placeholder="1"
              min={1}
            />
          </div>
        </div>
      </fieldset>

      <fieldset className="rounded-lg border border-slate-600 p-3 space-y-2">
        <legend className="text-sm font-medium text-slate-300 px-1">
          Evening Slot
        </legend>
        <div className="grid grid-cols-2 gap-3">
          <div>
            <label
              htmlFor="eveningHour"
              className="block text-xs text-slate-400 mb-1"
            >
              Evening Hour
            </label>
            <input
              id="eveningHour"
              type="number"
              {...register("eveningHour", optionalNumberRegister)}
              className="w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-slate-100 placeholder-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              placeholder="20"
              min={0}
              max={23}
            />
          </div>
          <div>
            <label
              htmlFor="eveningQuantity"
              className="block text-xs text-slate-400 mb-1"
            >
              Evening Quantity
            </label>
            <input
              id="eveningQuantity"
              type="number"
              {...register("eveningQuantity", optionalNumberRegister)}
              className="w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-slate-100 placeholder-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
              placeholder="1"
              min={1}
            />
          </div>
        </div>
      </fieldset>

      <button
        type="submit"
        disabled={createMutation.isPending}
        className="w-full rounded-xl bg-emerald-500 px-4 py-2 text-sm text-white font-medium shadow-lg shadow-emerald-500/25 hover:bg-emerald-400 active:bg-emerald-600 focus:outline-none focus:ring-2 focus:ring-emerald-300 focus:ring-offset-2 focus:ring-offset-slate-900 disabled:opacity-50"
      >
        Add Medication
      </button>
    </form>
  );
}
