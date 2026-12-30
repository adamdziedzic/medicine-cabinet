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
      className="text-slate-400 hover:text-slate-200 underline underline-offset-2 transition-colors"
    >
      Wyloguj
    </button>
  );
}
