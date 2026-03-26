<script setup lang="ts">
import { ref } from "vue";
import { apiClient } from "@/lib/api";

const email = ref("");
const error = ref("");
const success = ref("");
const loading = ref(false);

async function handleSubmit() {
  error.value = "";
  success.value = "";
  loading.value = true;
  try {
    await apiClient.post("/api/v1/auth/forgot-password", { email: email.value });
    success.value = "Link reset password telah dikirim ke email Anda.";
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? "Gagal mengirim email reset.";
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-50">
    <form
      @submit.prevent="handleSubmit"
      class="bg-white p-8 rounded-xl shadow w-full max-w-sm space-y-4"
    >
      <h1 class="text-2xl font-semibold text-center">Lupa Password</h1>
      <p class="text-sm text-gray-500 text-center">Masukkan email Anda dan kami akan mengirimkan link reset password.</p>

      <div v-if="error" class="text-sm text-red-600 bg-red-50 p-2 rounded">{{ error }}</div>
      <div v-if="success" class="text-sm text-green-600 bg-green-50 p-2 rounded">{{ success }}</div>

      <div class="space-y-1">
        <label class="text-sm font-medium">Email</label>
        <input v-model="email" type="email" required placeholder="you@example.com" class="w-full border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" />
      </div>

      <button type="submit" :disabled="loading" class="w-full bg-blue-600 text-white py-2 rounded text-sm font-medium hover:bg-blue-700 disabled:opacity-50">
        {{ loading ? "Mengirim..." : "Kirim Link Reset" }}
      </button>

      <p class="text-center text-sm text-gray-500">
        <RouterLink to="/login" class="text-blue-600 hover:underline">Kembali ke Sign In</RouterLink>
      </p>
    </form>
  </div>
</template>
