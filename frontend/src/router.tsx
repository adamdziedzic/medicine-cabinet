import {
  createRouter,
  createRootRoute,
  createRoute,
  Outlet,
  redirect,
} from "@tanstack/react-router";
import Dashboard from "./Dashboard.tsx";
import SlotPage from "./SlotPage.tsx";
import AuditLogView from "./AuditLogView.tsx";
import LoginPage from "./LoginPage.tsx";
import VerifyPage from "./VerifyPage.tsx";
import api from "./api.ts";

async function checkAuth() {
  try {
    await api.url("/api/auth/me").get().json();
    return true;
  } catch {
    return false;
  }
}

const rootRoute = createRootRoute({
  component: function RootLayout() {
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
          <Outlet />
        </div>
      </div>
    );
  },
});

const loginRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: "/login",
  component: LoginPage,
});

const verifyRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: "/auth/verify",
  component: VerifyPage,
  validateSearch: (search: Record<string, unknown>) => ({
    token: (search.token as string) || "",
  }),
});

async function requireAuth() {
  const isAuthenticated = await checkAuth();
  if (!isAuthenticated) {
    throw redirect({ to: "/login" });
  }
}

const indexRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: "/",
  component: Dashboard,
  beforeLoad: requireAuth,
});

const slotRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: "/slot/$slotName",
  component: SlotPage,
  beforeLoad: requireAuth,
});

const auditLogRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: "/audit-log",
  component: AuditLogView,
  beforeLoad: requireAuth,
});

const routeTree = rootRoute.addChildren([
  indexRoute,
  slotRoute,
  auditLogRoute,
  loginRoute,
  verifyRoute,
]);

export const router = createRouter({ routeTree });

declare module "@tanstack/react-router" {
  interface Register {
    router: typeof router;
  }
}
