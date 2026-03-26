<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { employeeApi, deptApi, scheduleApi, officeApi, deviceApi, attendanceApi, leaveApi } from '@/lib/masterData'

const route  = useRoute()
const router = useRouter()
const id     = route.params.id as string

const tab      = ref<'info'|'offices'|'devices'|'attendance'|'leave'>('info')
const employee = ref<any>(null)
const loading  = ref(true)
const saving   = ref(false)
const error    = ref('')
const success  = ref('')

// Tab data
const assignedOffices = ref<any[]>([])
const allOffices      = ref<any[]>([])
const devices         = ref<any[]>([])
const attendances     = ref<any[]>([])
const leaves          = ref<any[]>([])
const depts           = ref<any[]>([])
const schedules       = ref<any[]>([])

// Edit form
const form = ref<any>({})

// Office assign
const newOffice = ref({ officeLocationId: '', isPrimary: false })

// Attendance filter
const attStart = ref(new Date(new Date().setDate(1)).toISOString().split('T')[0])
const attEnd   = ref(new Date().toISOString().split('T')[0])

async function load() {
  loading.value = true
  try {
    const [empRes, deptRes, schRes] = await Promise.all([
      employeeApi.get(id), deptApi.list(), scheduleApi.list()
    ])
    employee.value = empRes.data.data
    depts.value    = deptRes.data.data ?? []
    schedules.value = schRes.data.data ?? []
    const e = employee.value
    form.value = {
      fullName: e.fullName, position: e.position ?? '', phone: e.phone ?? '',
      joinDate: e.joinDate ?? '', departmentId: e.departmentId ?? '',
      workScheduleId: e.workScheduleId ?? '',
      companyId: e.companyId, email: e.email, password: '________', role: e.role,
      employeeNumber: e.employeeNumber,
    }
  } finally { loading.value = false }
}

async function loadTab() {
  if (tab.value === 'offices') {
    const [aRes, oRes] = await Promise.all([employeeApi.offices(id), officeApi.list()])
    assignedOffices.value = aRes.data.data ?? []
    allOffices.value = (oRes.data.data ?? []).filter((o: any) => o.isActive)
  } else if (tab.value === 'devices') {
    devices.value = (await deviceApi.byEmployee(id)).data.data ?? []
  } else if (tab.value === 'attendance') {
    attendances.value = (await attendanceApi.byEmployee(id, attStart.value, attEnd.value)).data.data ?? []
  } else if (tab.value === 'leave') {
    leaves.value = (await leaveApi.byEmployee(id)).data.data?.content ?? []
  }
}

async function saveInfo() {
  saving.value = true; error.value = ''; success.value = ''
  try {
    const payload = { ...form.value,
      departmentId: form.value.departmentId || null,
      workScheduleId: form.value.workScheduleId || null,
      joinDate: form.value.joinDate || null,
    }
    await employeeApi.update(id, payload)
    success.value = 'Perubahan berhasil disimpan'
    await load()
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Gagal menyimpan'
  } finally { saving.value = false }
}

async function assignOffice() {
  if (!newOffice.value.officeLocationId) return
  try {
    await employeeApi.assignOffice(id, newOffice.value)
    newOffice.value = { officeLocationId: '', isPrimary: false }
    await loadTab()
  } catch (e: any) { error.value = e?.response?.data?.message ?? 'Gagal' }
}

async function unassignOffice(officeId: string) {
  try { await employeeApi.unassignOffice(id, officeId); await loadTab() }
  catch (e: any) { error.value = e?.response?.data?.message ?? 'Gagal' }
}

async function revokeDevice(deviceId: string) {
  if (!confirm('Revoke perangkat ini?')) return
  try { await deviceApi.revoke(deviceId); await loadTab() }
  catch {}
}

const leaveTypeLabel: Record<string, string> = { S:'Sakit', I:'Izin', C:'Cuti' }
const leaveTypeClass: Record<string, string> = { S:'bg-blue-100 text-blue-700', I:'bg-yellow-100 text-yellow-700', C:'bg-purple-100 text-purple-700' }
const leaveStatusClass: Record<string, string> = { pending:'bg-yellow-100 text-yellow-700', approved:'bg-green-100 text-green-700', rejected:'bg-red-100 text-red-700' }

function statusClass(s: string) {
  return { V:'bg-green-100 text-green-700', A:'bg-red-100 text-red-700',
           S:'bg-blue-100 text-blue-700', I:'bg-yellow-100 text-yellow-700',
           C:'bg-purple-100 text-purple-700' }[s as 'V'|'A'|'S'|'I'|'C'] ?? 'bg-gray-100 text-gray-600'
}

function fmt(dt: string | null) {
  return dt ? new Date(dt).toLocaleTimeString('id-ID', { hour:'2-digit', minute:'2-digit' }) : '-'
}

function switchTab(t: typeof tab.value) {
  tab.value = t; error.value = ''; loadTab()
}

onMounted(async () => { await load(); await loadTab() })
</script>

<template>
  <div class="space-y-5 max-w-5xl">
    <!-- Header -->
    <div class="flex items-center gap-3">
      <button @click="router.back()" class="text-gray-400 hover:text-gray-600">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7"/>
        </svg>
      </button>
      <div v-if="employee">
        <h2 class="text-lg font-semibold text-gray-800">{{ employee.fullName }}</h2>
        <p class="text-xs text-gray-400">{{ employee.employeeNumber }} · {{ employee.email }}</p>
      </div>
      <span v-if="employee" class="ml-auto px-2 py-0.5 rounded-full text-xs font-medium"
        :class="employee.isActive ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'">
        {{ employee.isActive ? 'Aktif' : 'Nonaktif' }}
      </span>
    </div>

    <div v-if="loading" class="text-sm text-gray-400">Memuat...</div>

    <div v-else>
      <!-- Tabs -->
      <div class="flex gap-1 border-b border-gray-200 mb-5 overflow-x-auto">
        <button v-for="t in [
          { key:'info', label:'Info' }, { key:'offices', label:'Kantor' },
          { key:'devices', label:'Device' }, { key:'attendance', label:'Absensi' },
          { key:'leave', label:'Izin' }]" :key="t.key"
          @click="switchTab(t.key as any)"
          class="px-4 py-2 text-sm whitespace-nowrap border-b-2 transition-colors"
          :class="tab === t.key
            ? 'border-blue-600 text-blue-600 font-medium'
            : 'border-transparent text-gray-500 hover:text-gray-700'">
          {{ t.label }}
        </button>
      </div>

      <!-- TAB: Info -->
      <div v-if="tab === 'info'" class="bg-white rounded-xl shadow-sm border border-gray-100 p-5">
        <form @submit.prevent="saveInfo" class="space-y-3">
          <div class="grid grid-cols-2 gap-3">
            <div class="space-y-1">
              <label class="text-xs font-medium text-gray-600">Nama Lengkap *</label>
              <input v-model="form.fullName" required class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="space-y-1">
              <label class="text-xs font-medium text-gray-600">Jabatan</label>
              <input v-model="form.position" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="space-y-1">
              <label class="text-xs font-medium text-gray-600">No. HP</label>
              <input v-model="form.phone" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="space-y-1">
              <label class="text-xs font-medium text-gray-600">Tanggal Bergabung</label>
              <input v-model="form.joinDate" type="date" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
            </div>
            <div class="space-y-1">
              <label class="text-xs font-medium text-gray-600">Departemen</label>
              <select v-model="form.departmentId" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
                <option value="">— Tidak ada —</option>
                <option v-for="d in depts" :key="d.id" :value="d.id">{{ d.name }}</option>
              </select>
            </div>
            <div class="space-y-1">
              <label class="text-xs font-medium text-gray-600">Jadwal Kerja</label>
              <select v-model="form.workScheduleId" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
                <option value="">— Default —</option>
                <option v-for="s in schedules" :key="s.id" :value="s.id">{{ s.name }}</option>
              </select>
            </div>
          </div>
          <div v-if="error" class="text-xs text-red-600">{{ error }}</div>
          <div v-if="success" class="text-xs text-green-600">{{ success }}</div>
          <div class="flex justify-end">
            <button type="submit" :disabled="saving"
              class="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50">
              {{ saving ? 'Menyimpan...' : 'Simpan Perubahan' }}
            </button>
          </div>
        </form>
      </div>

      <!-- TAB: Offices -->
      <div v-else-if="tab === 'offices'" class="space-y-4">
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-5">
          <h3 class="text-sm font-semibold text-gray-700 mb-3">Assign Kantor Baru</h3>
          <div class="flex gap-3">
            <select v-model="newOffice.officeLocationId"
              class="flex-1 border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
              <option value="">— Pilih kantor —</option>
              <option v-for="o in allOffices.filter(o => !assignedOffices.find((a:any) => a.officeId === o.id))"
                :key="o.id" :value="o.id">{{ o.name }}</option>
            </select>
            <label class="flex items-center gap-1 text-sm text-gray-600 cursor-pointer">
              <input v-model="newOffice.isPrimary" type="checkbox" class="rounded"/> Utama
            </label>
            <button @click="assignOffice" :disabled="!newOffice.officeLocationId"
              class="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-40">
              Assign
            </button>
          </div>
          <div v-if="error" class="mt-2 text-xs text-red-600">{{ error }}</div>
        </div>
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
          <table class="w-full text-sm">
            <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
              <tr>
                <th class="px-4 py-3 text-left">Kantor</th>
                <th class="px-4 py-3 text-center">Utama</th>
                <th class="px-4 py-3 text-center">Sejak</th>
                <th class="px-4 py-3 text-center">Aksi</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-50">
              <tr v-for="o in assignedOffices" :key="o.id" class="hover:bg-gray-50">
                <td class="px-4 py-3 font-medium text-gray-800">{{ o.officeName }}</td>
                <td class="px-4 py-3 text-center">
                  <span v-if="o.isPrimary" class="px-2 py-0.5 rounded-full text-xs bg-blue-100 text-blue-700">Utama</span>
                </td>
                <td class="px-4 py-3 text-center text-xs text-gray-500">
                  {{ new Date(o.assignedAt).toLocaleDateString('id-ID') }}
                </td>
                <td class="px-4 py-3 text-center">
                  <button v-if="!o.isPrimary" @click="unassignOffice(o.officeId)"
                    class="text-xs text-red-500 hover:underline">Unassign</button>
                </td>
              </tr>
              <tr v-if="assignedOffices.length === 0">
                <td colspan="4" class="px-4 py-6 text-center text-gray-400 text-sm">Belum ada kantor</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- TAB: Devices -->
      <div v-else-if="tab === 'devices'" class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        <table class="w-full text-sm">
          <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
            <tr>
              <th class="px-4 py-3 text-left">Perangkat</th>
              <th class="px-4 py-3 text-left hidden sm:table-cell">Platform</th>
              <th class="px-4 py-3 text-center">Status</th>
              <th class="px-4 py-3 text-center hidden md:table-cell">Terakhir Aktif</th>
              <th class="px-4 py-3 text-center">Aksi</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-50">
            <tr v-for="d in devices" :key="d.id" class="hover:bg-gray-50">
              <td class="px-4 py-3">
                <p class="font-medium text-gray-800">{{ d.deviceName ?? 'Unknown' }}</p>
                <p class="text-xs text-gray-400 font-mono">{{ d.deviceId }}</p>
              </td>
              <td class="px-4 py-3 text-gray-500 hidden sm:table-cell capitalize">{{ d.platform ?? '-' }}</td>
              <td class="px-4 py-3 text-center">
                <span class="px-2 py-0.5 rounded-full text-xs font-medium"
                  :class="d.status === 'active' ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'">
                  {{ d.status }}
                </span>
              </td>
              <td class="px-4 py-3 text-center text-xs text-gray-500 hidden md:table-cell">
                {{ d.lastSeenAt ? new Date(d.lastSeenAt).toLocaleString('id-ID') : '-' }}
              </td>
              <td class="px-4 py-3 text-center">
                <button v-if="d.status === 'active'" @click="revokeDevice(d.id)"
                  class="text-xs text-red-500 hover:underline">Revoke</button>
              </td>
            </tr>
            <tr v-if="devices.length === 0">
              <td colspan="5" class="px-4 py-6 text-center text-gray-400 text-sm">Belum ada perangkat</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- TAB: Attendance -->
      <div v-else-if="tab === 'attendance'" class="space-y-4">
        <div class="flex gap-3 items-end">
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Dari</label>
            <input v-model="attStart" type="date" class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Sampai</label>
            <input v-model="attEnd" type="date" class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <button @click="loadTab" class="px-4 py-2 text-sm bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200">Tampilkan</button>
        </div>
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
          <table class="w-full text-sm">
            <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
              <tr>
                <th class="px-4 py-3 text-left">Tanggal</th>
                <th class="px-4 py-3 text-center">Masuk</th>
                <th class="px-4 py-3 text-center">Pulang</th>
                <th class="px-4 py-3 text-center hidden sm:table-cell">Jam Kerja</th>
                <th class="px-4 py-3 text-center">Status</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-50">
              <tr v-for="a in attendances" :key="a.id" class="hover:bg-gray-50">
                <td class="px-4 py-3 text-gray-700">{{ new Date(a.attendanceDate).toLocaleDateString('id-ID', { weekday:'short', day:'numeric', month:'short' }) }}</td>
                <td class="px-4 py-3 text-center text-gray-600">{{ fmt(a.checkInTime) }}</td>
                <td class="px-4 py-3 text-center text-gray-600">{{ fmt(a.checkOutTime) }}</td>
                <td class="px-4 py-3 text-center text-gray-600 hidden sm:table-cell">{{ a.totalWorkHours ? a.totalWorkHours + 'j' : '-' }}</td>
                <td class="px-4 py-3 text-center">
                  <span class="px-2 py-0.5 rounded-full text-xs font-medium" :class="statusClass(a.status)">{{ a.status }}</span>
                </td>
              </tr>
              <tr v-if="attendances.length === 0">
                <td colspan="5" class="px-4 py-6 text-center text-gray-400 text-sm">Tidak ada data</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- TAB: Leave -->
      <div v-else-if="tab === 'leave'" class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        <table class="w-full text-sm">
          <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
            <tr>
              <th class="px-4 py-3 text-left">Tipe</th>
              <th class="px-4 py-3 text-left">Periode</th>
              <th class="px-4 py-3 text-center hidden sm:table-cell">Hari</th>
              <th class="px-4 py-3 text-left hidden md:table-cell">Alasan</th>
              <th class="px-4 py-3 text-center">Status</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-50">
            <tr v-for="l in leaves" :key="l.id" class="hover:bg-gray-50">
              <td class="px-4 py-3">
                <span class="px-2 py-0.5 rounded-full text-xs font-medium"
                  :class="leaveTypeClass[l.leaveType]">
                  {{ leaveTypeLabel[l.leaveType] }}
                </span>
              </td>
              <td class="px-4 py-3 text-gray-600 text-xs">{{ l.startDate }} s/d {{ l.endDate }}</td>
              <td class="px-4 py-3 text-center text-gray-600 hidden sm:table-cell">{{ l.totalDays }}h</td>
              <td class="px-4 py-3 text-gray-500 hidden md:table-cell truncate max-w-[160px]">{{ l.reason ?? '-' }}</td>
              <td class="px-4 py-3 text-center">
                <span class="px-2 py-0.5 rounded-full text-xs font-medium"
                  :class="leaveStatusClass[l.status]">
                  {{ l.status }}
                </span>
              </td>
            </tr>
            <tr v-if="leaves.length === 0">
              <td colspan="5" class="px-4 py-6 text-center text-gray-400 text-sm">Tidak ada riwayat izin</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>
