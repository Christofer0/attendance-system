<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { companyApi } from '@/lib/masterData'

const route  = useRoute()
const router = useRouter()
const id     = route.params.id as string

const company = ref<any>(null)
const loading = ref(true)
const saving  = ref(false)
const error   = ref('')
const success = ref('')
const form    = ref({ name: '', slug: '', email: '', phone: '', address: '', logoUrl: '' })

async function load() {
  loading.value = true
  try {
    company.value = (await companyApi.get(id)).data.data
    const c = company.value
    form.value = { name: c.name, slug: c.slug, email: c.email ?? '', phone: c.phone ?? '', address: c.address ?? '', logoUrl: c.logoUrl ?? '' }
  } catch { error.value = 'Gagal memuat data' }
  finally { loading.value = false }
}

async function save() {
  saving.value = true; error.value = ''; success.value = ''
  try {
    await companyApi.update(id, form.value)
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
      <h2 class="text-lg font-semibold text-gray-800">{{ company?.name ?? 'Detail Perusahaan' }}</h2>
      <span v-if="company" class="px-2 py-0.5 rounded-full text-xs font-medium"
        :class="company.isActive ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'">
        {{ company.isActive ? 'Aktif' : 'Nonaktif' }}
      </span>
    </div>

    <div v-if="loading" class="text-sm text-gray-400">Memuat...</div>

    <div v-else class="bg-white rounded-xl shadow-sm border border-gray-100 p-5">
      <form @submit.prevent="save" class="space-y-3">
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Nama Perusahaan *</label>
          <input v-model="form.name" required
            class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Slug *</label>
          <input v-model="form.slug" required pattern="[a-z0-9\-]+"
            class="w-full border rounded-lg px-3 py-2 text-sm font-mono focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="grid grid-cols-2 gap-3">
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Email</label>
            <input v-model="form.email" type="email"
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Telepon</label>
            <input v-model="form.phone"
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Alamat</label>
          <textarea v-model="form.address" rows="2"
            class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Logo URL</label>
          <input v-model="form.logoUrl" type="url" placeholder="https://..."
            class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          <img v-if="form.logoUrl" :src="form.logoUrl" alt="Logo" class="mt-2 h-12 object-contain rounded border"/>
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
