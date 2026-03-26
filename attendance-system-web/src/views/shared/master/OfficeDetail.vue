<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { officeApi } from '@/lib/masterData'

const route  = useRoute()
const router = useRouter()
const id     = route.params.id as string

const office  = ref<any>(null)
const qr      = ref<{ token: string; qrBase64: string; expiresIn: number } | null>(null)
const loading = ref(true)
const saving  = ref(false)
const error   = ref('')
const success = ref('')
const form    = ref<any>({})

let qrTimer: ReturnType<typeof setInterval>

async function load() {
  loading.value = true
  try {
    office.value = (await officeApi.get(id)).data.data
    form.value = {
      name: office.value.name, code: office.value.code ?? '',
      address: office.value.address ?? '',
      latitude: office.value.latitude, longitude: office.value.longitude,
      radiusMeters: office.value.radiusMeters,
      companyId: office.value.companyId,
    }
  } catch { error.value = 'Gagal memuat data' }
  finally { loading.value = false }
}

async function loadQr() {
  try { qr.value = (await officeApi.qr(id)).data.data }
  catch {}
}

async function save() {
  saving.value = true; error.value = ''; success.value = ''
  try {
    await officeApi.update(id, { ...form.value,
      latitude: parseFloat(form.value.latitude), longitude: parseFloat(form.value.longitude) })
    success.value = 'Perubahan berhasil disimpan'
    await load()
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Gagal menyimpan'
  } finally { saving.value = false }
}

async function regenerate() {
  if (!confirm('Regenerate secret? Semua QR lama akan tidak valid.')) return
  try {
    await officeApi.regenerateSecret(id)
    await loadQr()
    success.value = 'Secret berhasil di-regenerate'
  } catch (e: any) { error.value = e?.response?.data?.message ?? 'Gagal' }
}

onMounted(async () => {
  await load()
  await loadQr()
  qrTimer = setInterval(loadQr, 30_000)
})
onUnmounted(() => clearInterval(qrTimer))
</script>

<template>
  <div class="space-y-6 max-w-4xl">
    <div class="flex items-center gap-3">
      <button @click="router.back()" class="text-gray-400 hover:text-gray-600">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7"/>
        </svg>
      </button>
      <h2 class="text-lg font-semibold text-gray-800">{{ office?.name ?? 'Detail Kantor' }}</h2>
      <span v-if="office" class="px-2 py-0.5 rounded-full text-xs font-medium"
        :class="office.isActive ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'">
        {{ office.isActive ? 'Aktif' : 'Nonaktif' }}
      </span>
    </div>

    <div v-if="loading" class="text-sm text-gray-400">Memuat...</div>

    <div v-else class="grid grid-cols-1 lg:grid-cols-5 gap-6">
      <!-- Form Edit -->
      <div class="lg:col-span-3 bg-white rounded-xl shadow-sm border border-gray-100 p-5">
        <h3 class="text-sm font-semibold text-gray-700 mb-4">Edit Informasi Kantor</h3>
        <form @submit.prevent="save" class="space-y-3">
          <div class="grid grid-cols-2 gap-3">
            <div class="col-span-2 space-y-1">
              <label class="text-xs font-medium text-gray-600">Nama Kantor *</label>
              <input v-model="form.name" required class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="space-y-1">
              <label class="text-xs font-medium text-gray-600">Kode</label>
              <input v-model="form.code" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="space-y-1">
              <label class="text-xs font-medium text-gray-600">Radius (meter)</label>
              <input v-model.number="form.radiusMeters" type="number" min="10" max="5000" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="space-y-1">
              <label class="text-xs font-medium text-gray-600">Latitude</label>
              <input v-model="form.latitude" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="space-y-1">
              <label class="text-xs font-medium text-gray-600">Longitude</label>
              <input v-model="form.longitude" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="col-span-2 space-y-1">
              <label class="text-xs font-medium text-gray-600">Alamat</label>
              <textarea v-model="form.address" rows="2" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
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

      <!-- QR Panel -->
      <div class="lg:col-span-2 space-y-4">
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-5 text-center">
          <h3 class="text-sm font-semibold text-gray-700 mb-3">QR Code Absensi</h3>
          <div v-if="qr">
            <img :src="qr.qrBase64" alt="QR Code" class="w-48 h-48 mx-auto rounded-lg border"/>
            <p class="mt-2 text-xs text-gray-500">Token: <span class="font-mono font-bold text-gray-800">{{ qr.token }}</span></p>
            <p class="text-xs text-gray-400">Refresh otomatis setiap 30 detik</p>
          </div>
          <div v-else class="text-sm text-gray-400 py-8">QR tidak tersedia</div>
        </div>

        <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-5">
          <h3 class="text-sm font-semibold text-gray-700 mb-2">Keamanan</h3>
          <p class="text-xs text-gray-500 mb-3">Regenerate secret jika QR code bocor. Semua QR lama akan langsung tidak valid.</p>
          <button @click="regenerate"
            class="w-full px-4 py-2 text-sm bg-red-50 text-red-600 border border-red-200 rounded-lg hover:bg-red-100">
            🔄 Regenerate Secret
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
