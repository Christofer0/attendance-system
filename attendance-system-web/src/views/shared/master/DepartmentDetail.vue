<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { deptApi } from '@/lib/masterData'

const route  = useRoute()
const router = useRouter()
const id     = route.params.id as string

const dept    = ref<any>(null)
const loading = ref(true)
const saving  = ref(false)
const error   = ref('')
const success = ref('')
const form    = ref({ name: '', code: '', description: '' })

async function load() {
  loading.value = true
  try {
    dept.value = (await deptApi.get(id)).data.data
    form.value = { name: dept.value.name, code: dept.value.code ?? '', description: dept.value.description ?? '' }
  } catch { error.value = 'Gagal memuat data' }
  finally { loading.value = false }
}

async function save() {
  saving.value = true; error.value = ''; success.value = ''
  try {
    await deptApi.update(id, { ...form.value, companyId: dept.value.companyId })
    success.value = 'Perubahan berhasil disimpan'
    await load()
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Gagal menyimpan'
  } finally { saving.value = false }
}

onMounted(load)
</script>

<template>
  <div class="space-y-6 max-w-lg">
    <div class="flex items-center gap-3">
      <button @click="router.back()" class="text-gray-400 hover:text-gray-600">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7"/>
        </svg>
      </button>
      <h2 class="text-lg font-semibold text-gray-800">{{ dept?.name ?? 'Detail Departemen' }}</h2>
    </div>

    <div v-if="loading" class="text-sm text-gray-400">Memuat...</div>

    <div v-else class="bg-white rounded-xl shadow-sm border border-gray-100 p-5">
      <form @submit.prevent="save" class="space-y-3">
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Nama *</label>
          <input v-model="form.name" required class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Kode</label>
          <input v-model="form.code" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Deskripsi</label>
          <textarea v-model="form.description" rows="3" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div v-if="error" class="text-xs text-red-600">{{ error }}</div>
        <div v-if="success" class="text-xs text-green-600">{{ success }}</div>
        <div class="flex justify-end">
          <button type="submit" :disabled="saving"
            class="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {{ saving ? 'Menyimpan...' : 'Simpan Perubahan' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>
