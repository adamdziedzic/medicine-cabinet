import { useQueryClient } from "@tanstack/react-query";
import { useRouter } from "@tanstack/react-router";
import api from "./api.ts";

export default function LogoutButton() {
  const router = useRouter();
  const queryClient = useQueryClient();

  async function handleLogout() {
    try {
      await api.url("/api/auth/logout").post({}).res();
    } finally {
      queryClient.clear();
      await router.navigate({ to: "/login" });
    }
  }

  return (
    <button
      onClick={handleLogout}
      className="w-full rounded-2xl bg-slate-700/40 border border-slate-600 px-6 py-3 text-slate-300 font-medium hover:bg-slate-700/60 active:bg-slate-700/80 transition-colors"
    >
      Wyloguj
    </button>
  );
}
