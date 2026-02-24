import { useEffect, useState } from "react";
import { useNavigate, useSearch } from "@tanstack/react-router";
import api from "./api.ts";

export default function VerifyPage() {
  const { token } = useSearch({ from: "/auth/verify" });
  const navigate = useNavigate();
  const [error, setError] = useState<string | null>(
    token ? null : "Brak tokenu w linku.",
  );

  useEffect(() => {
    if (!token) return;

    api
      .url(`/api/auth/verify?token=${token}`)
      .get()
      .res()
      .then(() => {
        navigate({ to: "/" });
      })
      .catch(() => {
        setError("Link logowania jest nieprawidłowy lub wygasł.");
      });
  }, [token, navigate]);

  if (error) {
    return (
      <div className="text-center space-y-4">
        <h2 className="text-xl font-semibold text-red-400">Błąd weryfikacji</h2>
        <p className="text-slate-300">{error}</p>
      </div>
    );
  }

  return (
    <div className="text-center">
      <p className="text-slate-300">Weryfikacja...</p>
    </div>
  );
}
