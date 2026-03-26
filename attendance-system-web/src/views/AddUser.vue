<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { apiClient } from "@/lib/api";

const router = useRouter();

const form = ref({
  companySlug: "",
  email: "",
  password: "",
  fullName: "",
  phone: "",
});
const error = ref("");
const success = ref("");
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

async function handleSubmit() {
  error.value = "";
  success.value = "";
  loading.value = true;
  try {
    await apiClient.post("/v1/auth/register", form.value);
    success.value = "Registrasi berhasil! Cek email Anda untuk kode 2FA.";
    setTimeout(() => router.push("/login"), 3000);
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? "Registrasi gagal.";
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-50 py-8">
    <form
      @submit.prevent="handleSubmit"
      class="bg-white p-8 rounded-xl shadow w-full max-w-sm space-y-4"
    >
      <h1 class="text-2xl font-semibold text-center">Register</h1>

      <div v-if="error" class="text-sm text-red-600 bg-red-50 p-2 rounded">
        {{ error }}
      </div>
      <div
        v-if="success"
        class="text-sm text-green-600 bg-green-50 p-2 rounded"
      >
        {{ success }}
      </div>

      <div class="space-y-1">
        <label class="text-sm font-medium">Perusahaan</label>
        <select
          v-model="form.companySlug"
          required
          class="w-full border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
        >
          <option value="" disabled>Pilih perusahaan</option>
          <option v-for="c in companies" :key="c.slug" :value="c.slug">
            {{ c.name }}
          </option>
        </select>
      </div>

      <div class="space-y-1">
        <label class="text-sm font-medium">Nama Lengkap</label>
        <input
          v-model="form.fullName"
          type="text"
          required
          placeholder="John Doe"
          class="w-full border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
      </div>

      <div class="space-y-1">
        <label class="text-sm font-medium">Email</label>
        <input
          v-model="form.email"
          type="email"
          required
          placeholder="you@example.com"
          class="w-full border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
      </div>

      <div class="space-y-1">
        <label class="text-sm font-medium">No. Telepon</label>
        <input
          v-model="form.phone"
          type="text"
          placeholder="08xxxxxxxxxx"
          class="w-full border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
      </div>

      <div class="space-y-1">
        <label class="text-sm font-medium">Password</label>
        <input
          v-model="form.password"
          type="password"
          required
          placeholder="••••••••"
          class="w-full border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
      </div>

      <button
        type="submit"
        :disabled="loading"
        class="w-full bg-blue-600 text-white py-2 rounded text-sm font-medium hover:bg-blue-700 disabled:opacity-50"
      >
        {{ loading ? "Mendaftar..." : "Register" }}
      </button>

      <p class="text-center text-sm text-gray-500">
        Sudah punya akun?
        <RouterLink to="/login" class="text-blue-600 hover:underline"
          >Sign In</RouterLink
        >
      </p>
    </form>
  </div>
</template>
