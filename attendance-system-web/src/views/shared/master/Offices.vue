<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { officeApi } from '@/lib/masterData'
import Modal from '@/components/ui/Modal.vue'

const router = useRouter()
const auth   = useAuthStore()

const offices  = ref<any[]>([])
const loading  = ref(true)
const showForm = ref(false)
const saving   = ref(false)
const error    = ref('')
const form     = ref({ name: '', code: '', address: '', latitude: '', longitude: '', radiusMeters: 50 })

async function load() {
  loading.value = true
  try { offices.value = (await officeApi.list()).data.data ?? [] }
  catch { error.value = 'Gagal memuat data' }
  finally { loading.value = false }
}

async function save() {
  saving.value = true
  try {
    await officeApi.create({ ...form.value, companyId: auth.user?.companyId,
      latitude: parseFloat(form.value.latitude), longitude: parseFloat(form.value.longitude) })
    showForm.value = false
    form.value = { name: '', code: '', address: '', latitude: '', longitude: '', radiusMeters: 50 }
    await load()
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Gagal menyimpan'
  } finally { saving.value = false }
}

async function toggleStatus(o: any) {
  try {
    o.isActive ? await officeApi.deactivate(o.id) : await officeApi.activate(o.id)
    await load()
  } catch {}
}

onMounted(load)
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h2 class="text-lg font-semibold text-gray-800">Kantor</h2>
      <button @click="showForm = true"
        class="px-4 py-2 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700">
        + Tambah Kantor
      </button>
    </div>

    <div v-if="error" class="text-sm text-red-600 bg-red-50 px-4 py-2 rounded-lg">{{ error }}</div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div v-if="loading" class="p-8 text-center text-sm text-gray-400">Memuat...</div>
      <table v-else class="w-full text-sm">
        <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
          <tr>
            <th class="px-4 py-3 text-left">Nama Kantor</th>
            <th class="px-4 py-3 text-left hidden md:table-cell">Kode</th>
            <th class="px-4 py-3 text-left hidden lg:table-cell">Alamat</th>
            <th class="px-4 py-3 text-center">Radius</th>
            <th class="px-4 py-3 text-center">Status</th>
            <th class="px-4 py-3 text-center">Aksi</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-50">
          <tr v-for="o in offices" :key="o.id" class="hover:bg-gray-50">
            <td class="px-4 py-3 font-medium text-gray-800">{{ o.name }}</td>
            <td class="px-4 py-3 text-gray-500 hidden md:table-cell">{{ o.code ?? '-' }}</td>
            <td class="px-4 py-3 text-gray-500 hidden lg:table-cell truncate max-w-[200px]">{{ o.address ?? '-' }}</td>
            <td class="px-4 py-3 text-center text-gray-600">{{ o.radiusMeters }}m</td>
            <td class="px-4 py-3 text-center">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium"
                :class="o.isActive ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'">
                {{ o.isActive ? 'Aktif' : 'Nonaktif' }}
              </span>
            </td>
            <td class="px-4 py-3 text-center">
              <div class="flex items-center justify-center gap-2">
                <button @click="router.push(`offices/${o.id}`)"
                  class="text-xs text-blue-600 hover:underline">Detail</button>
                <button @click="toggleStatus(o)"
                  class="text-xs" :class="o.isActive ? 'text-red-500 hover:underline' : 'text-green-600 hover:underline'">
                  {{ o.isActive ? 'Nonaktifkan' : 'Aktifkan' }}
                </button>
              </div>
            </td>
          </tr>
          <tr v-if="offices.length === 0">
            <td colspan="6" class="px-4 py-8 text-center text-gray-400 text-sm">Belum ada kantor</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Modal Tambah -->
    <Modal :show="showForm" title="Tambah Kantor" @close="showForm = false">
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
            <label class="text-xs font-medium text-gray-600">Radius (meter) *</label>
            <input v-model.number="form.radiusMeters" type="number" min="10" max="5000" required class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Latitude *</label>
            <input v-model="form.latitude" required placeholder="-6.2087634" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Longitude *</label>
            <input v-model="form.longitude" required placeholder="106.8455653" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="col-span-2 space-y-1">
            <label class="text-xs font-medium text-gray-600">Alamat</label>
            <textarea v-model="form.address" rows="2" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
        </div>
        <div v-if="error" class="text-xs text-red-600">{{ error }}</div>
        <div class="flex justify-end gap-2 pt-2">
          <button type="button" @click="showForm = false" class="px-4 py-2 text-sm text-gray-600 hover:bg-gray-100 rounded-lg">Batal</button>
          <button type="submit" :disabled="saving" class="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {{ saving ? 'Menyimpan...' : 'Simpan' }}
          </button>
        </div>
      </form>
    </Modal>
  </div>
</template>
