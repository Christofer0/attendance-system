<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { attendanceLogApi } from '@/lib/masterData'

const logs         = ref<any[]>([])
const loading      = ref(false)
const filterStatus = ref('failed_token')
const page         = ref(0)
const totalPages   = ref(0)
const size         = 20

const FAILURE_TYPES = [
  { value: 'failed_token',    label: 'Token Invalid' },
  { value: 'failed_location', label: 'Lokasi Jauh' },
  { value: 'failed_device',   label: 'Device Tidak Dikenal' },
  { value: 'failed_schedule', label: 'Di Luar Jadwal' },
]

async function load() {
  loading.value = true
  try {
    const res = await attendanceLogApi.failed(filterStatus.value, page.value, size)
    const data = res.data.data
    logs.value       = data.content ?? []
    totalPages.value = data.totalPages ?? 0
  } finally { loading.value = false }
}

function changeFilter(v: string) {
  filterStatus.value = v; page.value = 0; load()
}

function fmt(dt: string) {
  return new Date(dt).toLocaleString('id-ID', { day:'2-digit', month:'short', year:'numeric', hour:'2-digit', minute:'2-digit' })
}

onMounted(load)
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <div>
        <h2 class="text-lg font-semibold text-gray-800">Log Gagal</h2>
        <p class="text-xs text-gray-500">Investigasi percobaan scan yang gagal</p>
      </div>
    </div>

    <!-- Filter tabs -->
    <div class="flex gap-1 flex-wrap">
      <button v-for="t in FAILURE_TYPES" :key="t.value"
        @click="changeFilter(t.value)"
        class="px-3 py-1.5 text-xs rounded-lg font-medium transition-colors"
        :class="filterStatus === t.value
          ? 'bg-red-600 text-white'
          : 'bg-gray-100 text-gray-600 hover:bg-gray-200'">
        {{ t.label }}
      </button>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div v-if="loading" class="p-8 text-center text-sm text-gray-400">Memuat...</div>
      <table v-else class="w-full text-sm">
        <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
          <tr>
            <th class="px-4 py-3 text-left">Waktu</th>
            <th class="px-4 py-3 text-left">Karyawan</th>
            <th class="px-4 py-3 text-left hidden sm:table-cell">Kantor</th>
            <th class="px-4 py-3 text-center hidden md:table-cell">Tipe Scan</th>
            <th class="px-4 py-3 text-center hidden md:table-cell">Jarak</th>
            <th class="px-4 py-3 text-left">Keterangan</th>
            <th class="px-4 py-3 text-left hidden lg:table-cell">IP</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-50">
          <tr v-for="l in logs" :key="l.id" class="hover:bg-gray-50">
            <td class="px-4 py-3 text-xs font-mono text-gray-600 whitespace-nowrap">{{ fmt(l.scannedAt) }}</td>
            <td class="px-4 py-3">
              <p class="font-medium text-gray-800 text-xs">{{ l.fullName }}</p>
              <p class="text-xs text-gray-400">{{ l.employeeNumber }}</p>
            </td>
            <td class="px-4 py-3 text-gray-500 hidden sm:table-cell text-xs">{{ l.officeName ?? '-' }}</td>
            <td class="px-4 py-3 text-center hidden md:table-cell">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium"
                :class="l.scanType === 'check_in' ? 'bg-blue-100 text-blue-700' : 'bg-orange-100 text-orange-700'">
                {{ l.scanType === 'check_in' ? 'Masuk' : 'Pulang' }}
              </span>
            </td>
            <td class="px-4 py-3 text-center text-gray-500 hidden md:table-cell text-xs">
              {{ l.distanceMeters != null ? Math.round(l.distanceMeters) + 'm' : '-' }}
            </td>
            <td class="px-4 py-3 text-xs text-red-600 max-w-[200px] truncate">{{ l.failureReason ?? '-' }}</td>
            <td class="px-4 py-3 text-xs text-gray-400 hidden lg:table-cell font-mono">{{ l.ipAddress ?? '-' }}</td>
          </tr>
          <tr v-if="logs.length === 0">
            <td colspan="7" class="px-4 py-8 text-center text-gray-400 text-sm">Tidak ada log gagal</td>
          </tr>
        </tbody>
      </table>

      <!-- Pagination -->
      <div v-if="totalPages > 1" class="px-4 py-3 border-t flex items-center justify-between text-xs text-gray-500">
        <span>Halaman {{ page + 1 }} dari {{ totalPages }}</span>
        <div class="flex gap-2">
          <button @click="page--; load()" :disabled="page === 0"
            class="px-3 py-1 border rounded hover:bg-gray-50 disabled:opacity-40">← Prev</button>
          <button @click="page++; load()" :disabled="page >= totalPages - 1"
            class="px-3 py-1 border rounded hover:bg-gray-50 disabled:opacity-40">Next →</button>
        </div>
      </div>
    </div>
  </div>
</template>
