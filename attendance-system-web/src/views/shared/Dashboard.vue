<script setup lang="ts">
import { computed } from 'vue'
import { useDashboard } from '@/composables/useDashboard'

const { stats, todayRows, chartData, loading, error, reload } = useDashboard()

const statCards = computed(() => [
  { label: 'Hadir Hari Ini',   value: stats.value.hadir,        color: 'bg-green-500',  text: 'text-green-600',  bg: 'bg-green-50'  },
  { label: 'Alfa',             value: stats.value.alfa,         color: 'bg-red-500',    text: 'text-red-600',    bg: 'bg-red-50'    },
  { label: 'Izin / Sakit',     value: stats.value.izin,         color: 'bg-yellow-500', text: 'text-yellow-600', bg: 'bg-yellow-50' },
  { label: 'Pending Izin',     value: stats.value.pendingLeave, color: 'bg-blue-500',   text: 'text-blue-600',   bg: 'bg-blue-50'   },
])

const chartMax = computed(() => Math.max(...chartData.value.map(d => d.hadir + d.alfa), 1))

function statusClass(status: string) {
  return {
    V: 'bg-green-100 text-green-700',
    A: 'bg-red-100 text-red-700',
    S: 'bg-blue-100 text-blue-700',
    I: 'bg-yellow-100 text-yellow-700',
    C: 'bg-purple-100 text-purple-700',
  }[status] ?? 'bg-gray-100 text-gray-600'
}

function fmt(dt: string | null) {
  if (!dt) return '-'
  return new Date(dt).toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' })
}
</script>

<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex items-center justify-between">
      <div>
        <h2 class="text-lg font-semibold text-gray-800">Dashboard</h2>
        <p class="text-sm text-gray-500">{{ new Date().toLocaleDateString('id-ID', { weekday:'long', year:'numeric', month:'long', day:'numeric' }) }}</p>
      </div>
      <button @click="reload" :disabled="loading"
        class="flex items-center gap-1.5 text-sm text-gray-500 hover:text-gray-800 disabled:opacity-40">
        <svg class="w-4 h-4" :class="loading && 'animate-spin'" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M4 4v5h.582M20 20v-5h-.581M4.582 9A8 8 0 0120 15M19.418 15A8 8 0 014 9"/>
        </svg>
        Refresh
      </button>
    </div>

    <!-- Error -->
    <div v-if="error" class="text-sm text-red-600 bg-red-50 px-4 py-2 rounded-lg">{{ error }}</div>

    <!-- Stat Cards -->
    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
      <div v-for="card in statCards" :key="card.label"
        class="rounded-xl p-4 flex items-center gap-4" :class="card.bg">
        <div class="w-10 h-10 rounded-full flex items-center justify-center shrink-0" :class="card.color">
          <span class="text-white text-lg font-bold">{{ card.value }}</span>
        </div>
        <div>
          <p class="text-xs text-gray-500">{{ card.label }}</p>
          <p class="text-2xl font-bold" :class="card.text">{{ card.value }}</p>
        </div>
      </div>
    </div>

    <!-- Chart + Table row -->
    <div class="grid grid-cols-1 xl:grid-cols-5 gap-6">

      <!-- Bar Chart 7 hari -->
      <div class="xl:col-span-2 bg-white rounded-xl shadow-sm border border-gray-100 p-5">
        <h3 class="text-sm font-semibold text-gray-700 mb-4">Kehadiran 7 Hari Terakhir</h3>
        <div v-if="loading" class="h-40 flex items-center justify-center text-gray-400 text-sm">Memuat...</div>
        <div v-else class="flex items-end gap-2 h-40">
          <div v-for="d in chartData" :key="d.date" class="flex-1 flex flex-col items-center gap-1">
            <div class="w-full flex flex-col-reverse gap-0.5" style="height:120px">
              <!-- Alfa bar -->
              <div class="w-full bg-red-300 rounded-sm transition-all"
                :style="{ height: (d.alfa / chartMax * 100) + '%' }" />
              <!-- Hadir bar -->
              <div class="w-full bg-green-400 rounded-sm transition-all"
                :style="{ height: (d.hadir / chartMax * 100) + '%' }" />
            </div>
            <span class="text-[10px] text-gray-400">{{ d.date }}</span>
          </div>
        </div>
        <!-- Legend -->
        <div class="flex gap-4 mt-3">
          <span class="flex items-center gap-1 text-xs text-gray-500">
            <span class="w-3 h-3 rounded-sm bg-green-400 inline-block"/> Hadir
          </span>
          <span class="flex items-center gap-1 text-xs text-gray-500">
            <span class="w-3 h-3 rounded-sm bg-red-300 inline-block"/> Alfa
          </span>
        </div>
      </div>

      <!-- Tabel absensi hari ini -->
      <div class="xl:col-span-3 bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        <div class="px-5 py-4 border-b border-gray-100 flex items-center justify-between">
          <h3 class="text-sm font-semibold text-gray-700">Absensi Hari Ini</h3>
          <span class="text-xs text-gray-400">{{ todayRows.length }} karyawan</span>
        </div>
        <div v-if="loading" class="p-6 text-center text-sm text-gray-400">Memuat...</div>
        <div v-else-if="todayRows.length === 0" class="p-6 text-center text-sm text-gray-400">
          Belum ada data absensi hari ini
        </div>
        <div v-else class="overflow-x-auto">
          <table class="w-full text-sm">
            <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
              <tr>
                <th class="px-4 py-3 text-left">Karyawan</th>
                <th class="px-4 py-3 text-left hidden sm:table-cell">Departemen</th>
                <th class="px-4 py-3 text-center">Masuk</th>
                <th class="px-4 py-3 text-center">Pulang</th>
                <th class="px-4 py-3 text-center">Status</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-50">
              <tr v-for="row in todayRows" :key="row.id" class="hover:bg-gray-50 transition-colors">
                <td class="px-4 py-3">
                  <p class="font-medium text-gray-800 truncate max-w-[140px]">{{ row.fullName }}</p>
                  <p class="text-xs text-gray-400">{{ row.employeeNumber }}</p>
                </td>
                <td class="px-4 py-3 text-gray-500 hidden sm:table-cell text-xs">
                  {{ row.departmentName ?? '-' }}
                </td>
                <td class="px-4 py-3 text-center text-gray-600">{{ fmt(row.checkInTime) }}</td>
                <td class="px-4 py-3 text-center text-gray-600">{{ fmt(row.checkOutTime) }}</td>
                <td class="px-4 py-3 text-center">
                  <span class="px-2 py-0.5 rounded-full text-xs font-medium" :class="statusClass(row.status)">
                    {{ row.status }}
                  </span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>
