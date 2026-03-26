<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { attendanceApi, deptApi } from '@/lib/masterData'

const router = useRouter()

const rows    = ref<any[]>([])
const depts   = ref<any[]>([])
const loading = ref(false)

const filterDate   = ref(new Date().toISOString().split('T')[0])
const filterDept   = ref('')
const filterStatus = ref('')

async function load() {
  loading.value = true
  try {
    const [attRes, deptRes] = await Promise.all([
      attendanceApi.today(filterDate.value),
      depts.value.length ? Promise.resolve(null) : deptApi.list(),
    ])
    rows.value  = attRes.data.data ?? []
    if (deptRes) depts.value = deptRes.data.data ?? []
  } finally { loading.value = false }
}

const filtered = computed(() => {
  let list = rows.value
  if (filterDept.value)   list = list.filter(r => r.departmentName === filterDept.value)
  if (filterStatus.value) list = list.filter(r => r.status === filterStatus.value)
  return list
})

const uniqueDepts = computed(() => [...new Set(rows.value.map((r: any) => r.departmentName).filter(Boolean))])

function statusClass(s: string) {
  return ({ V:'bg-green-100 text-green-700', A:'bg-red-100 text-red-700',
            S:'bg-blue-100 text-blue-700',   I:'bg-yellow-100 text-yellow-700',
            C:'bg-purple-100 text-purple-700' } as Record<string,string>)[s] ?? 'bg-gray-100 text-gray-600'
}

function fmt(dt: string | null) {
  return dt ? new Date(dt).toLocaleTimeString('id-ID', { hour:'2-digit', minute:'2-digit' }) : '-'
}

onMounted(load)
</script>

<template>
  <div class="space-y-4">
    <h2 class="text-lg font-semibold text-gray-800">Rekap Absensi</h2>

    <!-- Filters -->
    <div class="flex flex-wrap gap-3">
      <input v-model="filterDate" type="date" @change="load"
        class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
      <select v-model="filterDept"
        class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
        <option value="">Semua Departemen</option>
        <option v-for="d in uniqueDepts" :key="d" :value="d">{{ d }}</option>
      </select>
      <select v-model="filterStatus"
        class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
        <option value="">Semua Status</option>
        <option value="V">V — Hadir</option>
        <option value="A">A — Alfa</option>
        <option value="S">S — Sakit</option>
        <option value="I">I — Izin</option>
        <option value="C">C — Cuti</option>
      </select>
      <button @click="load" class="px-4 py-2 text-sm bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200">
        Refresh
      </button>
    </div>

    <!-- Summary chips -->
    <div class="flex gap-2 flex-wrap">
      <span v-for="s in ['V','A','S','I','C']" :key="s"
        class="px-3 py-1 rounded-full text-xs font-medium" :class="statusClass(s)">
        {{ s }}: {{ rows.filter(r => r.status === s).length }}
      </span>
      <span class="px-3 py-1 rounded-full text-xs font-medium bg-gray-100 text-gray-600">
        Total: {{ filtered.length }}
      </span>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div v-if="loading" class="p-8 text-center text-sm text-gray-400">Memuat...</div>
      <table v-else class="w-full text-sm">
        <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
          <tr>
            <th class="px-4 py-3 text-left">Karyawan</th>
            <th class="px-4 py-3 text-left hidden md:table-cell">Departemen</th>
            <th class="px-4 py-3 text-left hidden sm:table-cell">Kantor</th>
            <th class="px-4 py-3 text-center">Masuk</th>
            <th class="px-4 py-3 text-center">Pulang</th>
            <th class="px-4 py-3 text-center hidden sm:table-cell">Jam Kerja</th>
            <th class="px-4 py-3 text-center">Status</th>
            <th class="px-4 py-3 text-center">Detail</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-50">
          <tr v-for="r in filtered" :key="r.id" class="hover:bg-gray-50">
            <td class="px-4 py-3">
              <p class="font-medium text-gray-800">{{ r.fullName }}</p>
              <p class="text-xs text-gray-400">{{ r.employeeNumber }}</p>
            </td>
            <td class="px-4 py-3 text-gray-500 hidden md:table-cell text-xs">{{ r.departmentName ?? '-' }}</td>
            <td class="px-4 py-3 text-gray-500 hidden sm:table-cell text-xs">{{ r.officeName ?? '-' }}</td>
            <td class="px-4 py-3 text-center text-gray-600">{{ fmt(r.checkInTime) }}</td>
            <td class="px-4 py-3 text-center text-gray-600">{{ fmt(r.checkOutTime) }}</td>
            <td class="px-4 py-3 text-center text-gray-600 hidden sm:table-cell">
              {{ r.totalWorkHours != null ? r.totalWorkHours + 'j' : '-' }}
            </td>
            <td class="px-4 py-3 text-center">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium" :class="statusClass(r.status)">
                {{ r.status }}
              </span>
            </td>
            <td class="px-4 py-3 text-center">
              <button @click="router.push(`attendance/${r.id}`)" class="text-xs text-blue-600 hover:underline">
                Lihat
              </button>
            </td>
          </tr>
          <tr v-if="filtered.length === 0">
            <td colspan="8" class="px-4 py-8 text-center text-gray-400 text-sm">Tidak ada data</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
