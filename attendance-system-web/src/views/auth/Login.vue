<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import { getRoleDashboard } from "@/router";
import { apiClient } from "@/lib/api";

const router = useRouter();
const auth = useAuthStore();

const email = ref("");
const password = ref("");
const companySlug = ref("");
const otp = ref("");
const error = ref("");
const loading = ref(false);

interface CompanyOption {
  name: string;
  slug: string;
}
const companies = ref<CompanyOption[]>([]);

onMounted(async () => {
  try {
    const res = await apiClient.get("/v1/companies/public");
    companies.value = res.data.data;
  } catch {}
});

async function handleLogin() {
  if (!email.value || !password.value || !companySlug.value || !otp.value) {
    error.value = "Semua field wajib diisi.";
    return;
  }
  if (!/^\d{6}$/.test(otp.value)) {
    error.value = "OTP harus 6 digit angka.";
    return;
  }
  error.value = "";
  loading.value = true;
  try {
    await auth.login(email.value, password.value, companySlug.value, otp.value);
    router.push(getRoleDashboard(auth.user?.role));
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? "Login gagal.";
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-50">
    <form
      @submit.prevent="handleLogin"
      class="bg-white p-8 rounded-xl shadow w-full max-w-sm space-y-4"
    >
      <h1 class="text-2xl font-semibold text-center">Sign In</h1>

      <div v-if="error" class="text-sm text-red-600 bg-red-50 p-2 rounded">
        {{ error }}
      </div>

      <div class="space-y-1">
        <label class="text-sm font-medium">Perusahaan</label>
        <select
          v-model="companySlug"
          class="w-full border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
        >
          <option value="" disabled>Pilih perusahaan</option>
          <option v-for="c in companies" :key="c.slug" :value="c.slug">
            {{ c.name }}
          </option>
        </select>
      </div>

      <div class="space-y-1">
        <label class="text-sm font-medium">Email</label>
        <input
          v-model="email"
          type="email"
          placeholder="you@example.com"
          class="w-full border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
      </div>

      <div class="space-y-1">
        <label class="text-sm font-medium">Password</label>
        <input
          v-model="password"
          type="password"
          placeholder="••••••••"
          class="w-full border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
      </div>

      <div class="space-y-1">
        <label class="text-sm font-medium">OTP</label>
        <input
          v-model="otp"
          type="text"
          maxlength="6"
          placeholder="123456"
          class="w-full border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 text-center tracking-widest text-lg"
        />
        <p class="text-xs text-gray-400">Kode 6 digit dari Google Authenticator</p>
      </div>

      <button
        type="submit"
        :disabled="loading"
        class="w-full bg-blue-600 text-white py-2 rounded text-sm font-medium hover:bg-blue-700 disabled:opacity-50"
      >
        {{ loading ? "Memproses..." : "Sign In" }}
      </button>

      <div class="text-center text-sm text-gray-500">
        <RouterLink to="/forgot-password" class="text-blue-600 hover:underline">
          Lupa password?
        </RouterLink>
      </div>
    </form>
  </div>
</template>
