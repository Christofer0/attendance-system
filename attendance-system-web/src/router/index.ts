import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import { superadmin_routes } from "./superadmin_routes";
import { admin_routes } from "./admin_routes";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: "/",
      redirect: "/login",
    },
    {
      path: "/login",
      name: "Login",
      component: () => import("@/views/auth/Login.vue"),
      meta: { requiresAuth: false },
    },
    {
      path: "/addUser",
      name: "Register",
      component: () => import("@/views/AddUser.vue"),
      meta: { requiresAuth: false },
    },
    {
      path: "/forgot-password",
      name: "ForgotPassword",
      component: () => import("@/views/auth/ForgotPassword.vue"),
      meta: { requiresAuth: false },
    },
    {
      path: "/superadmin",
      component: () => import("@/layouts/SuperAdminLayout.vue"),
      children: superadmin_routes,
      meta: { requiresAuth: true, role: "super_admin" },
    },
    {
      path: "/admin",
      component: () => import("@/layouts/AdminLayout.vue"),
      children: admin_routes,
      meta: { requiresAuth: true, role: "admin" },
    },
    {
      path: "/:pathMatch(.*)*",
      redirect: "/login",
    },
  ],
});

router.beforeEach((to) => {
  const auth = useAuthStore();

  if (!to.meta.requiresAuth) return;

  if (!auth.isAuthenticated()) return "/login";

  if (to.meta.role && auth.user?.role !== to.meta.role) {
    return getRoleDashboard(auth.user?.role);
  }
});

export function getRoleDashboard(role?: string) {
  if (role === "super_admin") return "/superadmin/dashboard";
  if (role === "admin") return "/admin/dashboard";
  return "/login";
}

export default router;
