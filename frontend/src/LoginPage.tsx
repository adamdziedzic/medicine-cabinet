import { useState } from "react";
import { useForm } from "react-hook-form";
import api from "./api.ts";

interface LoginFormData {
  email: string;
}

export default function LoginPage() {
  const [submitted, setSubmitted] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const { register, handleSubmit, formState } = useForm<LoginFormData>();

  async function onSubmit(data: LoginFormData) {
    setError(null);
    try {
      await api.url("/api/auth/login").post(data).res();
      setSubmitted(true);
    } catch {
      setError("Nie udało się wysłać linku logowania. Spróbuj ponownie.");
    }
  }

  if (submitted) {
    return (
      <div className="text-center space-y-4">
        <h2 className="text-xl font-semibold text-slate-100">
          Sprawdź swoją skrzynkę
        </h2>
        <p className="text-slate-300">
          Link logowania został wysłany na podany adres email. Kliknij w link,
          aby się zalogować.
        </p>
      </div>
    );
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
          htmlFor="email"
          className="block text-sm font-medium text-slate-300 mb-1"
        >
          Adres email
        </label>
        <input
          id="email"
          type="email"
          {...register("email", { required: "Email jest wymagany" })}
          className="w-full rounded-lg bg-slate-700/50 border border-slate-600 px-4 py-2.5 text-slate-100 placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-blue-500/50"
          placeholder="twoj@email.com"
        />
        {formState.errors.email && (
          <p className="mt-1 text-sm text-red-400">
            {formState.errors.email.message}
          </p>
        )}
      </div>

      <button
        type="submit"
        disabled={formState.isSubmitting}
        className="w-full rounded-lg bg-blue-600 px-4 py-2.5 font-semibold text-white hover:bg-blue-500 active:bg-blue-700 disabled:opacity-50 transition-colors"
      >
        {formState.isSubmitting ? "Wysyłanie..." : "Wyślij link logowania"}
      </button>
    </form>
  );
}
