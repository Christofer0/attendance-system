<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { attendanceApi, attendanceLogApi } from '@/lib/masterData'

const route  = useRoute()
const router = useRouter()
const id     = route.params.id as string

const attendance = ref<any>(null)
const logs       = ref<any[]>([])
const loading    = ref(true)

async function load() {
  loading.value = true
  try {
    const [attRes, logRes] = await Promise.all([
      attendanceApi.get(id),
      attendanceLogApi.byAttendance(id),
    ])
    attendance.value = attRes.data.data
    logs.value       = logRes.data.data ?? []
  } finally { loading.value = false }
}

function statusClass(s: string) {
  return ({ V:'bg-green-100 text-green-700', A:'bg-red-100 text-red-700',
            S:'bg-blue-100 text-blue-700',   I:'bg-yellow-100 text-yellow-700',
            C:'bg-purple-100 text-purple-700' } as Record<string,string>)[s] ?? 'bg-gray-100 text-gray-600'
}

function validationClass(s: string) {
  return s === 'success'
    ? 'bg-green-500'
    : 'bg-red-500'
}

function fmt(dt: string | null) {
  return dt ? new Date(dt).toLocaleString('id-ID', { hour:'2-digit', minute:'2-digit', second:'2-digit' }) : '-'
}

onMounted(load)
</script>

<template>
  <div class="space-y-6 max-w-3xl">
    <div class="flex items-center gap-3">
      <button @click="router.back()" class="text-gray-400 hover:text-gray-600">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7"/>
        </svg>
      </button>
      <h2 class="text-lg font-semibold text-gray-800">Detail Absensi</h2>
    </div>

    <div v-if="loading" class="text-sm text-gray-400">Memuat...</div>

    <template v-else-if="attendance">
      <!-- Info card -->
      <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-5">
        <div class="flex items-start justify-between mb-4">
          <div>
            <p class="font-semibold text-gray-800 text-base">{{ attendance.fullName }}</p>
            <p class="text-xs text-gray-400">{{ attendance.employeeNumber }}</p>
          </div>
          <span class="px-3 py-1 rounded-full text-sm font-bold" :class="statusClass(attendance.status)">
            {{ attendance.status }}
          </span>
        </div>
        <div class="grid grid-cols-2 sm:grid-cols-4 gap-4 text-sm">
          <div>
            <p class="text-xs text-gray-400">Tanggal</p>
            <p class="font-medium text-gray-700">{{ new Date(attendance.attendanceDate).toLocaleDateString('id-ID', { weekday:'long', day:'numeric', month:'long', year:'numeric' }) }}</p>
          </div>
          <div>
            <p class="text-xs text-gray-400">Kantor</p>
            <p class="font-medium text-gray-700">{{ attendance.officeName ?? '-' }}</p>
          </div>
          <div>
            <p class="text-xs text-gray-400">Check-in</p>
            <p class="font-medium text-gray-700">{{ fmt(attendance.checkInTime) }}</p>
          </div>
          <div>
            <p class="text-xs text-gray-400">Check-out</p>
            <p class="font-medium text-gray-700">{{ fmt(attendance.checkOutTime) }}</p>
          </div>
          <div>
            <p class="text-xs text-gray-400">Total Jam Kerja</p>
            <p class="font-medium text-gray-700">{{ attendance.totalWorkHours != null ? attendance.totalWorkHours + ' jam' : '-' }}</p>
          </div>
          <div v-if="attendance.notes">
            <p class="text-xs text-gray-400">Catatan</p>
            <p class="font-medium text-gray-700">{{ attendance.notes }}</p>
          </div>
        </div>
      </div>

      <!-- Timeline log -->
      <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-5">
        <h3 class="text-sm font-semibold text-gray-700 mb-4">Timeline Log Scan</h3>
        <div v-if="logs.length === 0" class="text-sm text-gray-400 text-center py-4">Tidak ada log</div>
        <div v-else class="relative">
          <!-- vertical line -->
          <div class="absolute left-3.5 top-0 bottom-0 w-px bg-gray-200"/>
          <div class="space-y-4">
            <div v-for="log in logs" :key="log.id" class="flex gap-4 relative">
              <!-- dot -->
              <div class="w-7 h-7 rounded-full flex items-center justify-center shrink-0 z-10 mt-0.5"
                :class="validationClass(log.validationStatus)">
                <svg class="w-3.5 h-3.5 text-white" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
                  <path v-if="log.validationStatus === 'success'" stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7"/>
                  <path v-else stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12"/>
                </svg>
              </div>
              <div class="flex-1 pb-4">
                <div class="flex items-center gap-2 flex-wrap">
                  <span class="text-sm font-medium text-gray-800">
                    {{ log.scanType === 'check_in' ? 'Check-in' : 'Check-out' }}
                  </span>
                  <span class="text-xs px-2 py-0.5 rounded-full"
                    :class="log.validationStatus === 'success'
                      ? 'bg-green-100 text-green-700'
                      : 'bg-red-100 text-red-700'">
                    {{ log.validationStatus }}
                  </span>
                  <span class="text-xs text-gray-400 ml-auto">{{ fmt(log.scannedAt) }}</span>
                </div>
                <div v-if="log.failureReason" class="mt-1 text-xs text-red-600">{{ log.failureReason }}</div>
                <div class="mt-1 grid grid-cols-2 sm:grid-cols-3 gap-x-4 text-xs text-gray-500">
                  <span v-if="log.deviceName">📱 {{ log.deviceName }}</span>
                  <span v-if="log.distanceMeters != null">📍 {{ Math.round(log.distanceMeters) }}m dari kantor</span>
                  <span v-if="log.ipAddress">🌐 {{ log.ipAddress }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
