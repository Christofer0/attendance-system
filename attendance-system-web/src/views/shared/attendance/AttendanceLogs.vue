<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { employeeApi, attendanceLogApi } from '@/lib/masterData'

const employees    = ref<any[]>([])
const logs         = ref<any[]>([])
const loading      = ref(false)
const selectedEmp  = ref('')
const from = ref(new Date(new Date().setHours(0,0,0,0)).toISOString().slice(0,16))
const to   = ref(new Date().toISOString().slice(0,16))

async function load() {
  if (!selectedEmp.value) return
  loading.value = true
  try {
    logs.value = (await attendanceLogApi.byEmployee(
      selectedEmp.value,
      from.value + ':00+07:00',
      to.value   + ':00+07:00',
    )).data.data ?? []
  } finally { loading.value = false }
}

function validationClass(s: string) {
  return s === 'success' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
}

function fmt(dt: string) {
  return new Date(dt).toLocaleString('id-ID', { day:'2-digit', month:'short', hour:'2-digit', minute:'2-digit', second:'2-digit' })
}

onMounted(async () => {
  employees.value = (await employeeApi.list()).data.data ?? []
})
</script>

<template>
  <div class="space-y-4">
    <h2 class="text-lg font-semibold text-gray-800">Log Scan</h2>

    <div class="flex flex-wrap gap-3 items-end">
      <div class="space-y-1">
        <label class="text-xs font-medium text-gray-600">Karyawan</label>
        <select v-model="selectedEmp"
          class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white w-52">
          <option value="">— Pilih karyawan —</option>
          <option v-for="e in employees" :key="e.id" :value="e.id">{{ e.fullName }}</option>
        </select>
      </div>
      <div class="space-y-1">
        <label class="text-xs font-medium text-gray-600">Dari</label>
        <input v-model="from" type="datetime-local"
          class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
      </div>
      <div class="space-y-1">
        <label class="text-xs font-medium text-gray-600">Sampai</label>
        <input v-model="to" type="datetime-local"
          class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
      </div>
      <button @click="load" :disabled="!selectedEmp"
        class="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-40">
        Tampilkan
      </button>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div v-if="!selectedEmp" class="p-8 text-center text-sm text-gray-400">Pilih karyawan untuk melihat log</div>
      <div v-else-if="loading" class="p-8 text-center text-sm text-gray-400">Memuat...</div>
      <table v-else class="w-full text-sm">
        <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
          <tr>
            <th class="px-4 py-3 text-left">Waktu</th>
            <th class="px-4 py-3 text-center">Tipe</th>
            <th class="px-4 py-3 text-left hidden sm:table-cell">Kantor</th>
            <th class="px-4 py-3 text-center">Validasi</th>
            <th class="px-4 py-3 text-center hidden md:table-cell">Jarak</th>
            <th class="px-4 py-3 text-left hidden lg:table-cell">Keterangan</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-50">
          <tr v-for="l in logs" :key="l.id" class="hover:bg-gray-50">
            <td class="px-4 py-3 text-gray-700 text-xs font-mono">{{ fmt(l.scannedAt) }}</td>
            <td class="px-4 py-3 text-center">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium"
                :class="l.scanType === 'check_in' ? 'bg-blue-100 text-blue-700' : 'bg-orange-100 text-orange-700'">
                {{ l.scanType === 'check_in' ? 'Masuk' : 'Pulang' }}
              </span>
            </td>
            <td class="px-4 py-3 text-gray-500 hidden sm:table-cell text-xs">{{ l.officeName ?? '-' }}</td>
            <td class="px-4 py-3 text-center">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium" :class="validationClass(l.validationStatus)">
                {{ l.validationStatus }}
              </span>
            </td>
            <td class="px-4 py-3 text-center text-gray-500 hidden md:table-cell text-xs">
              {{ l.distanceMeters != null ? Math.round(l.distanceMeters) + 'm' : '-' }}
            </td>
            <td class="px-4 py-3 text-gray-500 hidden lg:table-cell text-xs">{{ l.failureReason ?? '-' }}</td>
          </tr>
          <tr v-if="logs.length === 0">
            <td colspan="6" class="px-4 py-8 text-center text-gray-400 text-sm">Tidak ada log</td>
          </tr>
        </tbody>
      </table>
      <div v-if="logs.length" class="px-4 py-2 border-t text-xs text-gray-400">{{ logs.length }} log</div>
    </div>
  </div>
</template>
