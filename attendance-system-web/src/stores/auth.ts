import { defineStore } from "pinia";
import { ref, computed } from "vue";
import { apiClient } from "@/lib/api";

interface User {
  userId: string
  email: string
  fullName: string
  role: string
  companyId: string
  companyName: string
}

const USER_KEY    = "auth_user";
const COMPANY_KEY = "active_company";

export const useAuthStore = defineStore("auth", () => {
  const token = ref<string | null>(localStorage.getItem("token"));
  const user  = ref<User | null>(JSON.parse(localStorage.getItem(USER_KEY) ?? "null"));

  // Super admin bisa switch company context
  const _activeCompany = ref<{ id: string; name: string } | null>(
    JSON.parse(localStorage.getItem(COMPANY_KEY) ?? "null")
  );

  // companyId yang dipakai untuk semua API call
  const activeCompanyId = computed(() => {
    if (user.value?.role === 'super_admin') return _activeCompany.value?.id ?? '';
    return user.value?.companyId ?? '';
  });

  const activeCompanyName = computed(() => {
    if (user.value?.role === 'super_admin') return _activeCompany.value?.name ?? 'Pilih Perusahaan';
    return user.value?.companyName ?? '';
  });

  const isSuperAdmin = computed(() => user.value?.role === 'super_admin');

  function setActiveCompany(id: string, name: string) {
    _activeCompany.value = { id, name };
    localStorage.setItem(COMPANY_KEY, JSON.stringify({ id, name }));
  }

  const isAuthenticated = () => !!token.value;

  async function login(email: string, password: string, companySlug: string, otp: string) {
    const { data } = await apiClient.post<{ data: { accessToken: string } & User }>(
      "/v1/auth/login", { email, password, companySlug, otp }
    );

    token.value = data.data.accessToken;
    user.value  = {
      userId:      data.data.userId,
      email:       data.data.email,
      fullName:    data.data.fullName,
      role:        data.data.role,
      companyId:   data.data.companyId,
      companyName: data.data.companyName,
    };
    localStorage.setItem("token",  data.data.accessToken);
    localStorage.setItem(USER_KEY, JSON.stringify(user.value));
  }

  function logout() {
    token.value = null;
    user.value  = null;
    _activeCompany.value = null;
    localStorage.removeItem("token");
    localStorage.removeItem(USER_KEY);
    localStorage.removeItem(COMPANY_KEY);
  }

  return { token, user, activeCompanyId, activeCompanyName, isSuperAdmin, setActiveCompany, isAuthenticated, login, logout };
});
