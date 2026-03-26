<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { leaveApi } from '@/lib/masterData'

const router = useRouter()

const tab          = ref<'pending' | 'all'>('pending')
const pendingList  = ref<any[]>([])
const allList      = ref<any[]>([])
const totalPages   = ref(0)
const page         = ref(0)
const loading      = ref(false)
const actionId     = ref('')   // id yang sedang diproses
const rejectNotes  = ref('')
const showReject   = ref(false)
const rejectTarget = ref('')

async function loadPending() {
  loading.value = true
  try { pendingList.value = (await leaveApi.pending()).data.data ?? [] }
  finally { loading.value = false }
}

async function loadAll() {
  loading.value = true
  try {
    const res = await leaveApi.all(null, page.value, 20)
    allList.value  = res.data.data?.content ?? []
    totalPages.value = res.data.data?.totalPages ?? 0
  } finally { loading.value = false }
}

async function switchTab(t: 'pending' | 'all') {
  tab.value = t; page.value = 0
  t === 'pending' ? await loadPending() : await loadAll()
}

async function approve(id: string) {
  actionId.value = id
  try { await leaveApi.approve(id); await reload() }
  finally { actionId.value = '' }
}

function openReject(id: string) {
  rejectTarget.value = id; rejectNotes.value = ''; showReject.value = true
}

async function confirmReject() {
  actionId.value = rejectTarget.value
  showReject.value = false
  try { await leaveApi.reject(rejectTarget.value, rejectNotes.value || undefined); await reload() }
  finally { actionId.value = '' }
}

async function reload() {
  tab.value === 'pending' ? await loadPending() : await loadAll()
}

const LEAVE_LABEL: Record<string, string> = { S: 'Sakit', I: 'Izin', C: 'Cuti' }
const LEAVE_CLASS: Record<string, string> = {
  S: 'bg-blue-100 text-blue-700', I: 'bg-yellow-100 text-yellow-700', C: 'bg-purple-100 text-purple-700',
}
const STATUS_CLASS: Record<string, string> = {
  pending: 'bg-yellow-100 text-yellow-700', approved: 'bg-green-100 text-green-700', rejected: 'bg-red-100 text-red-700',
}

const rows = () => tab.value === 'pending' ? pendingList.value : allList.value

onMounted(loadPending)
</script>

<template>
  <div class="space-y-4">
    <h2 class="text-lg font-semibold text-gray-800">Izin & Cuti</h2>

    <!-- Tabs -->
    <div class="flex gap-1 border-b border-gray-200">
      <button v-for="t in [{ key:'pending', label:'Pending' }, { key:'all', label:'Semua' }]" :key="t.key"
        @click="switchTab(t.key as any)"
        class="px-4 py-2 text-sm border-b-2 transition-colors"
        :class="tab === t.key ? 'border-blue-600 text-blue-600 font-medium' : 'border-transparent text-gray-500 hover:text-gray-700'">
        {{ t.label }}
        <span v-if="t.key === 'pending' && pendingList.length"
          class="ml-1.5 px-1.5 py-0.5 rounded-full text-xs bg-yellow-400 text-gray-900 font-bold">
          {{ pendingList.length }}
        </span>
      </button>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div v-if="loading" class="p-8 text-center text-sm text-gray-400">Memuat...</div>
      <table v-else class="w-full text-sm">
        <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
          <tr>
            <th class="px-4 py-3 text-left">Karyawan</th>
            <th class="px-4 py-3 text-center">Tipe</th>
            <th class="px-4 py-3 text-left hidden sm:table-cell">Periode</th>
            <th class="px-4 py-3 text-center hidden md:table-cell">Hari</th>
            <th class="px-4 py-3 text-left hidden lg:table-cell">Alasan</th>
            <th class="px-4 py-3 text-center">Status</th>
            <th class="px-4 py-3 text-center">Aksi</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-50">
          <tr v-for="r in rows()" :key="r.id" class="hover:bg-gray-50">
            <td class="px-4 py-3">
              <p class="font-medium text-gray-800">{{ r.fullName }}</p>
              <p class="text-xs text-gray-400">{{ r.departmentName ?? '-' }}</p>
            </td>
            <td class="px-4 py-3 text-center">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium" :class="LEAVE_CLASS[r.leaveType]">
                {{ LEAVE_LABEL[r.leaveType] }}
              </span>
            </td>
            <td class="px-4 py-3 text-gray-600 text-xs hidden sm:table-cell whitespace-nowrap">
              {{ r.startDate }} s/d {{ r.endDate }}
            </td>
            <td class="px-4 py-3 text-center text-gray-600 hidden md:table-cell">{{ r.totalDays }}h</td>
            <td class="px-4 py-3 text-gray-500 hidden lg:table-cell text-xs truncate max-w-[160px]">
              {{ r.reason ?? '-' }}
            </td>
            <td class="px-4 py-3 text-center">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium" :class="STATUS_CLASS[r.status]">
                {{ r.status }}
              </span>
            </td>
            <td class="px-4 py-3 text-center">
              <div class="flex items-center justify-center gap-2">
                <button @click="router.push(`leave-requests/${r.id}`)"
                  class="text-xs text-blue-600 hover:underline">Detail</button>
                <template v-if="r.status === 'pending'">
                  <button @click="approve(r.id)" :disabled="actionId === r.id"
                    class="text-xs text-green-600 hover:underline disabled:opacity-40">Setuju</button>
                  <button @click="openReject(r.id)" :disabled="actionId === r.id"
                    class="text-xs text-red-500 hover:underline disabled:opacity-40">Tolak</button>
                </template>
              </div>
            </td>
          </tr>
          <tr v-if="rows().length === 0">
            <td colspan="7" class="px-4 py-8 text-center text-gray-400 text-sm">Tidak ada data</td>
          </tr>
        </tbody>
      </table>

      <!-- Pagination (tab all) -->
      <div v-if="tab === 'all' && totalPages > 1" class="px-4 py-3 border-t flex items-center justify-between text-xs text-gray-500">
        <span>Halaman {{ page + 1 }} dari {{ totalPages }}</span>
        <div class="flex gap-2">
          <button @click="page--; loadAll()" :disabled="page === 0"
            class="px-3 py-1 border rounded hover:bg-gray-50 disabled:opacity-40">← Prev</button>
          <button @click="page++; loadAll()" :disabled="page >= totalPages - 1"
            class="px-3 py-1 border rounded hover:bg-gray-50 disabled:opacity-40">Next →</button>
        </div>
      </div>
    </div>

    <!-- Reject modal -->
    <Teleport to="body">
      <div v-if="showReject" class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/40"
        @click.self="showReject = false">
        <div class="bg-white rounded-xl shadow-xl w-full max-w-sm p-5 space-y-4">
          <h3 class="font-semibold text-gray-800">Tolak Pengajuan</h3>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Catatan (opsional)</label>
            <textarea v-model="rejectNotes" rows="3" placeholder="Alasan penolakan..."
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-red-400"/>
          </div>
          <div class="flex justify-end gap-2">
            <button @click="showReject = false" class="px-4 py-2 text-sm text-gray-600 hover:bg-gray-100 rounded-lg">Batal</button>
            <button @click="confirmReject" class="px-4 py-2 text-sm bg-red-600 text-white rounded-lg hover:bg-red-700">Tolak</button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>
