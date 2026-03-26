<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { scheduleApi } from '@/lib/masterData'
import Modal from '@/components/ui/Modal.vue'

const router = useRouter()
const auth   = useAuthStore()

const schedules = ref<any[]>([])
const loading   = ref(true)
const saving    = ref(false)
const error     = ref('')
const showForm  = ref(false)
const form      = ref({ name: '', checkInStart: '08:00', checkInEnd: '09:00', workDurationHours: 8, breakDurationHours: 1, isDefault: false })

async function load() {
  loading.value = true
  try { schedules.value = (await scheduleApi.list()).data.data ?? [] }
  catch { error.value = 'Gagal memuat data' }
  finally { loading.value = false }
}

async function save() {
  saving.value = true; error.value = ''
  try {
    await scheduleApi.create({ ...form.value, companyId: auth.user?.companyId })
    showForm.value = false
    form.value = { name: '', checkInStart: '08:00', checkInEnd: '09:00', workDurationHours: 8, breakDurationHours: 1, isDefault: false }
    await load()
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Gagal menyimpan'
  } finally { saving.value = false }
}

async function setDefault(s: any) {
  try { await scheduleApi.setDefault(s.id); await load() } catch {}
}

async function toggleStatus(s: any) {
  try {
    s.isActive ? await scheduleApi.deactivate(s.id) : await scheduleApi.activate(s.id)
    await load()
  } catch {}
}

onMounted(load)
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h2 class="text-lg font-semibold text-gray-800">Jadwal Kerja</h2>
      <button @click="showForm = true"
        class="px-4 py-2 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700">
        + Tambah Jadwal
      </button>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div v-if="loading" class="p-8 text-center text-sm text-gray-400">Memuat...</div>
      <table v-else class="w-full text-sm">
        <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
          <tr>
            <th class="px-4 py-3 text-left">Nama</th>
            <th class="px-4 py-3 text-center">Masuk</th>
            <th class="px-4 py-3 text-center">Toleransi</th>
            <th class="px-4 py-3 text-center hidden sm:table-cell">Jam Kerja</th>
            <th class="px-4 py-3 text-center">Default</th>
            <th class="px-4 py-3 text-center">Status</th>
            <th class="px-4 py-3 text-center">Aksi</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-50">
          <tr v-for="s in schedules" :key="s.id" class="hover:bg-gray-50">
            <td class="px-4 py-3 font-medium text-gray-800">{{ s.name }}</td>
            <td class="px-4 py-3 text-center text-gray-600">{{ s.checkInStart }}</td>
            <td class="px-4 py-3 text-center text-gray-600">{{ s.checkInEnd }}</td>
            <td class="px-4 py-3 text-center text-gray-600 hidden sm:table-cell">{{ s.workDurationHours }}j</td>
            <td class="px-4 py-3 text-center">
              <span v-if="s.isDefault" class="px-2 py-0.5 rounded-full text-xs bg-blue-100 text-blue-700">Default</span>
              <button v-else @click="setDefault(s)" class="text-xs text-gray-400 hover:text-blue-600">Set default</button>
            </td>
            <td class="px-4 py-3 text-center">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium"
                :class="s.isActive ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'">
                {{ s.isActive ? 'Aktif' : 'Nonaktif' }}
              </span>
            </td>
            <td class="px-4 py-3 text-center">
              <div class="flex items-center justify-center gap-2">
                <button @click="router.push(`work-schedules/${s.id}`)" class="text-xs text-blue-600 hover:underline">Edit</button>
                <button v-if="!s.isDefault" @click="toggleStatus(s)" class="text-xs"
                  :class="s.isActive ? 'text-red-500 hover:underline' : 'text-green-600 hover:underline'">
                  {{ s.isActive ? 'Nonaktifkan' : 'Aktifkan' }}
                </button>
              </div>
            </td>
          </tr>
          <tr v-if="schedules.length === 0">
            <td colspan="7" class="px-4 py-8 text-center text-gray-400 text-sm">Belum ada jadwal kerja</td>
          </tr>
        </tbody>
      </table>
    </div>

    <Modal :show="showForm" title="Tambah Jadwal Kerja" @close="showForm = false">
      <form @submit.prevent="save" class="space-y-3">
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Nama Jadwal *</label>
          <input v-model="form.name" required class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="grid grid-cols-2 gap-3">
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Batas Awal Masuk</label>
            <input v-model="form.checkInStart" type="time" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Batas Akhir Masuk</label>
            <input v-model="form.checkInEnd" type="time" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Jam Kerja (jam)</label>
            <input v-model.number="form.workDurationHours" type="number" min="1" max="24" step="0.5" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Jam Istirahat (jam)</label>
            <input v-model.number="form.breakDurationHours" type="number" min="0" max="4" step="0.5" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
        </div>
        <label class="flex items-center gap-2 text-sm text-gray-600 cursor-pointer">
          <input v-model="form.isDefault" type="checkbox" class="rounded"/>
          Jadikan default
        </label>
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
