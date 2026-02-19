import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import api from "./api.ts";
import type { MedicationResponse } from "./api-types.ts";

const medicationSchema = z.object({
  name: z.string().min(1, "Name is required"),
  stock: z.number().int().min(0).optional(),
});

type MedicationFormData = z.infer<typeof medicationSchema>;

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
      api.url("/api/medications").post(data).json<MedicationResponse>(),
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
          {...register("stock", { valueAsNumber: true })}
          className="w-full rounded-lg border border-slate-600 bg-slate-700/50 px-3 py-2 text-slate-100 placeholder-slate-400 focus:border-indigo-500 focus:outline-none focus:ring-1 focus:ring-indigo-500"
          placeholder="0"
          min={0}
        />
        {errors.stock && (
          <p className="mt-1 text-sm text-red-400">{errors.stock.message}</p>
        )}
      </div>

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
