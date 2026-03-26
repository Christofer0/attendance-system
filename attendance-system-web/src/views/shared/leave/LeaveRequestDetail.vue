<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { leaveApi } from '@/lib/masterData'

const route  = useRoute()
const router = useRouter()
const id     = route.params.id as string

const leave       = ref<any>(null)
const loading     = ref(true)
const processing  = ref(false)
const error       = ref('')
const rejectNotes = ref('')
const showReject  = ref(false)

async function load() {
  loading.value = true
  try { leave.value = (await leaveApi.get(id)).data.data }
  finally { loading.value = false }
}

async function approve() {
  processing.value = true; error.value = ''
  try { await leaveApi.approve(id); await load() }
  catch (e: any) { error.value = e?.response?.data?.message ?? 'Gagal' }
  finally { processing.value = false }
}

async function reject() {
  processing.value = true; error.value = ''; showReject.value = false
  try { await leaveApi.reject(id, rejectNotes.value || undefined); await load() }
  catch (e: any) { error.value = e?.response?.data?.message ?? 'Gagal' }
  finally { processing.value = false }
}

const LEAVE_LABEL: Record<string, string> = { S: 'Sakit', I: 'Izin', C: 'Cuti' }
const LEAVE_CLASS: Record<string, string> = {
  S: 'bg-blue-100 text-blue-700', I: 'bg-yellow-100 text-yellow-700', C: 'bg-purple-100 text-purple-700',
}
const STATUS_CLASS: Record<string, string> = {
  pending: 'bg-yellow-100 text-yellow-700', approved: 'bg-green-100 text-green-700', rejected: 'bg-red-100 text-red-700',
}

function fmtDate(d: string) {
  return new Date(d).toLocaleDateString('id-ID', { weekday:'long', day:'numeric', month:'long', year:'numeric' })
}

onMounted(load)
</script>

<template>
  <div class="space-y-6 max-w-2xl">
    <div class="flex items-center gap-3">
      <button @click="router.back()" class="text-gray-400 hover:text-gray-600">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7"/>
        </svg>
      </button>
      <h2 class="text-lg font-semibold text-gray-800">Detail Pengajuan</h2>
    </div>

    <div v-if="loading" class="text-sm text-gray-400">Memuat...</div>

    <template v-else-if="leave">
      <!-- Info card -->
      <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-5 space-y-4">
        <div class="flex items-start justify-between">
          <div>
            <p class="font-semibold text-gray-800">{{ leave.fullName }}</p>
            <p class="text-xs text-gray-400">{{ leave.departmentName ?? '-' }}</p>
          </div>
          <span class="px-3 py-1 rounded-full text-sm font-bold" :class="STATUS_CLASS[leave.status]">
            {{ leave.status }}
          </span>
        </div>

        <div class="grid grid-cols-2 gap-4 text-sm">
          <div>
            <p class="text-xs text-gray-400">Tipe</p>
            <span class="px-2 py-0.5 rounded-full text-xs font-medium" :class="LEAVE_CLASS[leave.leaveType]">
              {{ LEAVE_LABEL[leave.leaveType] }}
            </span>
          </div>
          <div>
            <p class="text-xs text-gray-400">Durasi</p>
            <p class="font-medium text-gray-700">{{ leave.totalDays }} hari</p>
          </div>
          <div>
            <p class="text-xs text-gray-400">Tanggal Mulai</p>
            <p class="font-medium text-gray-700">{{ fmtDate(leave.startDate) }}</p>
          </div>
          <div>
            <p class="text-xs text-gray-400">Tanggal Selesai</p>
            <p class="font-medium text-gray-700">{{ fmtDate(leave.endDate) }}</p>
          </div>
          <div class="col-span-2" v-if="leave.reason">
            <p class="text-xs text-gray-400">Alasan</p>
            <p class="text-gray-700">{{ leave.reason }}</p>
          </div>
          <div class="col-span-2" v-if="leave.attachmentUrl">
            <p class="text-xs text-gray-400 mb-1">Lampiran</p>
            <a :href="leave.attachmentUrl" target="_blank"
              class="inline-flex items-center gap-1.5 text-sm text-blue-600 hover:underline">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round"
                  d="M15.172 7l-6.586 6.586a2 2 0 102.828 2.828l6.414-6.586a4 4 0 00-5.656-5.656l-6.415 6.585a6 6 0 108.486 8.486L20.5 13"/>
              </svg>
              Lihat Lampiran
            </a>
            <!-- Preview jika URL gambar -->
            <div v-if="/\.(jpg|jpeg|png|gif|webp)$/i.test(leave.attachmentUrl)" class="mt-2">
              <img :src="leave.attachmentUrl" alt="Lampiran" class="max-w-xs rounded-lg border shadow-sm"/>
            </div>
          </div>
        </div>

        <!-- Review info (jika sudah diproses) -->
        <div v-if="leave.status !== 'pending'" class="pt-3 border-t space-y-1">
          <p class="text-xs text-gray-400">Diproses oleh</p>
          <p class="text-sm text-gray-700">{{ leave.reviewedByEmail ?? '-' }}</p>
          <p class="text-xs text-gray-400">{{ leave.reviewedAt ? new Date(leave.reviewedAt).toLocaleString('id-ID') : '' }}</p>
          <p v-if="leave.reviewNotes" class="text-sm text-gray-600 italic">"{{ leave.reviewNotes }}"</p>
        </div>
      </div>

      <!-- Action buttons (hanya jika pending) -->
      <div v-if="leave.status === 'pending'" class="bg-white rounded-xl shadow-sm border border-gray-100 p-5 space-y-3">
        <h3 class="text-sm font-semibold text-gray-700">Tindakan</h3>
        <div v-if="error" class="text-xs text-red-600">{{ error }}</div>
        <div class="flex gap-3">
          <button @click="approve" :disabled="processing"
            class="flex-1 py-2.5 bg-green-600 text-white text-sm font-medium rounded-lg hover:bg-green-700 disabled:opacity-50">
            ✓ Setujui Pengajuan
          </button>
          <button @click="showReject = true" :disabled="processing"
            class="flex-1 py-2.5 bg-red-50 text-red-600 border border-red-200 text-sm font-medium rounded-lg hover:bg-red-100 disabled:opacity-50">
            ✕ Tolak Pengajuan
          </button>
        </div>
      </div>
    </template>

    <!-- Reject modal -->
    <Teleport to="body">
      <div v-if="showReject" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40"
        @click.self="showReject = false">
        <div class="bg-white rounded-xl shadow-xl w-full max-w-sm p-5 space-y-4">
          <h3 class="font-semibold text-gray-800">Tolak Pengajuan</h3>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Catatan penolakan (opsional)</label>
            <textarea v-model="rejectNotes" rows="3" placeholder="Alasan penolakan..."
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-red-400"/>
          </div>
          <div class="flex justify-end gap-2">
            <button @click="showReject = false" class="px-4 py-2 text-sm text-gray-600 hover:bg-gray-100 rounded-lg">Batal</button>
            <button @click="reject" :disabled="processing"
              class="px-4 py-2 text-sm bg-red-600 text-white rounded-lg hover:bg-red-700 disabled:opacity-50">
              Tolak
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>
