<script setup lang="ts">
import { ref } from 'vue'
import { reportApi } from '@/lib/masterData'

const now     = new Date()
const year    = ref(now.getFullYear())
const month   = ref(now.getMonth() + 1)
const rows    = ref<any[]>([])
const loading = ref(false)
const exporting = ref<'excel' | 'csv' | ''>('')
const error   = ref('')

const MONTHS = ['Januari','Februari','Maret','April','Mei','Juni',
                'Juli','Agustus','September','Oktober','November','Desember']

const years = Array.from({ length: 6 }, (_, i) => now.getFullYear() - i)

async function load() {
  loading.value = true; error.value = ''
  try {
    rows.value = (await reportApi.monthly(year.value, month.value)).data.data ?? []
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Gagal memuat data'
  } finally { loading.value = false }
}

function downloadBlob(blob: Blob, filename: string) {
  const url = URL.createObjectURL(blob)
  const a   = document.createElement('a')
  a.href = url; a.download = filename; a.click()
  URL.revokeObjectURL(url)
}

async function exportExcel() {
  exporting.value = 'excel'
  try {
    const res = await reportApi.exportExcel(year.value, month.value)
    downloadBlob(res.data, `absensi_${year.value}_${month.value}.xlsx`)
  } catch { error.value = 'Gagal export Excel' }
  finally { exporting.value = '' }
}

async function exportCsv() {
  exporting.value = 'csv'
  try {
    const res = await reportApi.exportCsv(year.value, month.value)
    downloadBlob(res.data, `absensi_${year.value}_${month.value}.csv`)
  } catch { error.value = 'Gagal export CSV' }
  finally { exporting.value = '' }
}

// Summary totals
const totals = () => ({
  V: rows.value.reduce((s, r) => s + (r.totalV ?? 0), 0),
  A: rows.value.reduce((s, r) => s + (r.totalA ?? 0), 0),
  S: rows.value.reduce((s, r) => s + (r.totalS ?? 0), 0),
  I: rows.value.reduce((s, r) => s + (r.totalI ?? 0), 0),
  C: rows.value.reduce((s, r) => s + (r.totalC ?? 0), 0),
  hours: rows.value.reduce((s, r) => s + parseFloat(r.totalWorkHours ?? 0), 0).toFixed(1),
})
</script>

<template>
  <div class="space-y-5">
    <h2 class="text-lg font-semibold text-gray-800">Laporan Bulanan</h2>

    <!-- Filter + actions -->
    <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-4">
      <div class="flex flex-wrap items-end gap-3">
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Bulan</label>
          <select v-model="month"
            class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
            <option v-for="(m, i) in MONTHS" :key="i" :value="i + 1">{{ m }}</option>
          </select>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Tahun</label>
          <select v-model="year"
            class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
            <option v-for="y in years" :key="y" :value="y">{{ y }}</option>
          </select>
        </div>
        <button @click="load" :disabled="loading"
          class="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50">
          {{ loading ? 'Memuat...' : 'Tampilkan' }}
        </button>

        <div class="ml-auto flex gap-2">
          <button @click="exportExcel" :disabled="rows.length === 0 || !!exporting"
            class="flex items-center gap-1.5 px-4 py-2 text-sm bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:opacity-40">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" d="M4 16v1a2 2 0 002 2h12a2 2 0 002-2v-1M12 12v8M8 16l4 4 4-4"/>
            </svg>
            {{ exporting === 'excel' ? 'Mengunduh...' : 'Excel' }}
          </button>
          <button @click="exportCsv" :disabled="rows.length === 0 || !!exporting"
            class="flex items-center gap-1.5 px-4 py-2 text-sm bg-gray-600 text-white rounded-lg hover:bg-gray-700 disabled:opacity-40">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" d="M4 16v1a2 2 0 002 2h12a2 2 0 002-2v-1M12 12v8M8 16l4 4 4-4"/>
            </svg>
            {{ exporting === 'csv' ? 'Mengunduh...' : 'CSV' }}
          </button>
        </div>
      </div>
      <div v-if="error" class="mt-2 text-xs text-red-600">{{ error }}</div>
    </div>

    <!-- Summary cards -->
    <div v-if="rows.length" class="grid grid-cols-3 sm:grid-cols-6 gap-3">
      <div v-for="[key, label, cls] in [
        ['V','Hadir','bg-green-50 text-green-700'],
        ['A','Alfa','bg-red-50 text-red-700'],
        ['S','Sakit','bg-blue-50 text-blue-700'],
        ['I','Izin','bg-yellow-50 text-yellow-700'],
        ['C','Cuti','bg-purple-50 text-purple-700'],
        ['hours','Total Jam','bg-gray-50 text-gray-700'],
      ]" :key="key" class="rounded-xl p-3 text-center" :class="cls">
        <p class="text-xs opacity-70">{{ label }}</p>
        <p class="text-xl font-bold">{{ (totals() as any)[key] }}</p>
      </div>
    </div>

    <!-- Table preview -->
    <div v-if="rows.length" class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div class="px-4 py-3 border-b flex items-center justify-between">
        <h3 class="text-sm font-semibold text-gray-700">
          Rekap {{ MONTHS[month - 1] }} {{ year }}
        </h3>
        <span class="text-xs text-gray-400">{{ rows.length }} karyawan</span>
      </div>
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
            <tr>
              <th class="px-4 py-3 text-left sticky left-0 bg-gray-50">Karyawan</th>
              <th class="px-4 py-3 text-left hidden md:table-cell">Departemen</th>
              <th class="px-4 py-3 text-center text-green-600">V</th>
              <th class="px-4 py-3 text-center text-red-600">A</th>
              <th class="px-4 py-3 text-center text-blue-600">S</th>
              <th class="px-4 py-3 text-center text-yellow-600">I</th>
              <th class="px-4 py-3 text-center text-purple-600">C</th>
              <th class="px-4 py-3 text-center">Total Jam</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-50">
            <tr v-for="r in rows" :key="r.employeeId" class="hover:bg-gray-50">
              <td class="px-4 py-3 sticky left-0 bg-white hover:bg-gray-50">
                <p class="font-medium text-gray-800">{{ r.fullName }}</p>
                <p class="text-xs text-gray-400">{{ r.employeeNumber }}</p>
              </td>
              <td class="px-4 py-3 text-gray-500 hidden md:table-cell text-xs">{{ r.departmentName ?? '-' }}</td>
              <td class="px-4 py-3 text-center font-medium text-green-700">{{ r.totalV }}</td>
              <td class="px-4 py-3 text-center font-medium" :class="r.totalA > 0 ? 'text-red-600' : 'text-gray-400'">{{ r.totalA }}</td>
              <td class="px-4 py-3 text-center font-medium text-blue-600">{{ r.totalS }}</td>
              <td class="px-4 py-3 text-center font-medium text-yellow-600">{{ r.totalI }}</td>
              <td class="px-4 py-3 text-center font-medium text-purple-600">{{ r.totalC }}</td>
              <td class="px-4 py-3 text-center text-gray-600">{{ r.totalWorkHours }}</td>
            </tr>
            <!-- Footer total -->
            <tr class="bg-gray-50 font-semibold text-sm border-t-2 border-gray-200">
              <td class="px-4 py-3 sticky left-0 bg-gray-50">TOTAL</td>
              <td class="hidden md:table-cell"/>
              <td class="px-4 py-3 text-center text-green-700">{{ totals().V }}</td>
              <td class="px-4 py-3 text-center text-red-600">{{ totals().A }}</td>
              <td class="px-4 py-3 text-center text-blue-600">{{ totals().S }}</td>
              <td class="px-4 py-3 text-center text-yellow-600">{{ totals().I }}</td>
              <td class="px-4 py-3 text-center text-purple-600">{{ totals().C }}</td>
              <td class="px-4 py-3 text-center text-gray-700">{{ totals().hours }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Empty state -->
    <div v-else-if="!loading" class="bg-white rounded-xl shadow-sm border border-gray-100 p-12 text-center">
      <p class="text-gray-400 text-sm">Pilih bulan dan tahun lalu klik <strong>Tampilkan</strong></p>
    </div>
  </div>
</template>
