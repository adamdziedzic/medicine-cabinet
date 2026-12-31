import { useState } from "react";
import { useForm } from "react-hook-form";
import { useNavigate } from "@tanstack/react-router";
import api from "./api.ts";

interface LoginFormData {
  password: string;
}

export default function LoginPage() {
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate();
  const { register, handleSubmit, formState } = useForm<LoginFormData>();

  async function onSubmit(data: LoginFormData) {
    setError(null);
    try {
      await api.url("/api/auth/login").post(data).res();
      navigate({ to: "/" });
    } catch (err) {
      const status = (err as { status?: number }).status;
      setError(
        status === 401
          ? "Nieprawidłowe hasło."
          : "Nie udało się zalogować. Spróbuj ponownie.",
      );
    }
  }

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
      <h2 className="text-xl font-semibold text-slate-100 text-center">
        Zaloguj się
      </h2>

      {error && (
        <p className="text-red-400 text-sm text-center" role="alert">
          {error}
        </p>
      )}

      <div>
        <label
          htmlFor="password"
          className="block text-sm font-medium text-slate-300 mb-1"
        >
          Hasło
        </label>
        <input
          id="password"
          type="password"
          autoComplete="current-password"
          {...register("password", { required: "Hasło jest wymagane" })}
          className="w-full rounded-lg bg-slate-700/50 border border-slate-600 px-4 py-2.5 text-base text-slate-100 placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-blue-500/50"
          placeholder="Wpisz hasło"
        />
        {formState.errors.password && (
          <p className="mt-1 text-sm text-red-400">
            {formState.errors.password.message}
          </p>
        )}
      </div>

      <button
        type="submit"
        disabled={formState.isSubmitting}
        className="w-full rounded-lg bg-blue-600 px-4 py-2.5 font-semibold text-white hover:bg-blue-500 active:bg-blue-700 disabled:opacity-50 transition-colors"
      >
        {formState.isSubmitting ? "Logowanie..." : "Zaloguj się"}
      </button>
    </form>
  );
}
