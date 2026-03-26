<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { employeeApi, deptApi, scheduleApi, officeApi } from '@/lib/masterData'

const router = useRouter()
const auth   = useAuthStore()

const step   = ref(1)
const saving = ref(false)
const error  = ref('')
const depts     = ref<any[]>([])
const schedules = ref<any[]>([])
const offices   = ref<any[]>([])

// Step 1 — User
const user = ref({ email: '', password: '', role: 'employee' })
// Step 2 — Employee
const emp  = ref({ employeeNumber: '', fullName: '', position: '', phone: '', joinDate: '', departmentId: '', workScheduleId: '' })
// Step 3 — Office assignment
const selectedOffices = ref<{ officeLocationId: string; isPrimary: boolean }[]>([])
const createdEmployeeId = ref('')

async function loadOptions() {
  const [d, s, o] = await Promise.all([deptApi.list(), scheduleApi.list(), officeApi.list()])
  depts.value     = d.data.data ?? []
  schedules.value = s.data.data ?? []
  offices.value   = o.data.data?.filter((o: any) => o.isActive) ?? []
}

function toggleOffice(officeId: string) {
  const idx = selectedOffices.value.findIndex(o => o.officeLocationId === officeId)
  if (idx >= 0) selectedOffices.value.splice(idx, 1)
  else selectedOffices.value.push({ officeLocationId: officeId, isPrimary: selectedOffices.value.length === 0 })
}

function setPrimary(officeId: string) {
  selectedOffices.value.forEach(o => o.isPrimary = o.officeLocationId === officeId)
}

function isSelected(officeId: string) {
  return selectedOffices.value.some(o => o.officeLocationId === officeId)
}

function isPrimary(officeId: string) {
  return selectedOffices.value.find(o => o.officeLocationId === officeId)?.isPrimary ?? false
}

async function submitStep2() {
  saving.value = true; error.value = ''
  try {
    const payload = {
      companyId: auth.user?.companyId,
      email: user.value.email,
      password: user.value.password,
      role: user.value.role,
      employeeNumber: emp.value.employeeNumber,
      fullName: emp.value.fullName,
      position: emp.value.position || null,
      phone: emp.value.phone || null,
      joinDate: emp.value.joinDate || null,
      departmentId: emp.value.departmentId || null,
      workScheduleId: emp.value.workScheduleId || null,
    }
    const res = await employeeApi.create(payload)
    createdEmployeeId.value = res.data.data.id
    step.value = 3
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Gagal membuat karyawan'
  } finally { saving.value = false }
}

async function submitStep3() {
  saving.value = true; error.value = ''
  try {
    for (const o of selectedOffices.value) {
      await employeeApi.assignOffice(createdEmployeeId.value, o)
    }
    router.push(`../employees/${createdEmployeeId.value}`)
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Gagal assign kantor'
  } finally { saving.value = false }
}

onMounted(loadOptions)
</script>

<template>
  <div class="max-w-2xl space-y-6">
    <div class="flex items-center gap-3">
      <button @click="router.back()" class="text-gray-400 hover:text-gray-600">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7"/>
        </svg>
      </button>
      <h2 class="text-lg font-semibold text-gray-800">Tambah Karyawan</h2>
    </div>

    <!-- Step indicator -->
    <div class="flex items-center gap-2">
      <div v-for="n in 3" :key="n" class="flex items-center gap-2">
        <div class="w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold transition-colors"
          :class="step >= n ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-500'">{{ n }}</div>
        <span class="text-xs hidden sm:block" :class="step >= n ? 'text-blue-600 font-medium' : 'text-gray-400'">
          {{ ['Akun', 'Data Karyawan', 'Assign Kantor'][n-1] }}
        </span>
        <div v-if="n < 3" class="w-8 h-px bg-gray-200"/>
      </div>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">

      <!-- Step 1: User account -->
      <form v-if="step === 1" @submit.prevent="step = 2" class="space-y-4">
        <h3 class="text-sm font-semibold text-gray-700">Informasi Akun</h3>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Email *</label>
          <input v-model="user.email" type="email" required
            class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Password * (min 8 karakter)</label>
          <input v-model="user.password" type="password" required minlength="8"
            class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Role</label>
          <select v-model="user.role"
            class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
            <option value="employee">Employee</option>
            <option value="admin">Admin</option>
          </select>
        </div>
        <div class="flex justify-end">
          <button type="submit" class="px-5 py-2 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700">
            Lanjut →
          </button>
        </div>
      </form>

      <!-- Step 2: Employee data -->
      <form v-else-if="step === 2" @submit.prevent="submitStep2" class="space-y-4">
        <h3 class="text-sm font-semibold text-gray-700">Data Karyawan</h3>
        <div class="grid grid-cols-2 gap-3">
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">NIK / No. Karyawan *</label>
            <input v-model="emp.employeeNumber" required
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Nama Lengkap *</label>
            <input v-model="emp.fullName" required
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Jabatan</label>
            <input v-model="emp.position"
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">No. HP</label>
            <input v-model="emp.phone"
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Tanggal Bergabung</label>
            <input v-model="emp.joinDate" type="date"
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Departemen</label>
            <select v-model="emp.departmentId"
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
              <option value="">— Pilih —</option>
              <option v-for="d in depts" :key="d.id" :value="d.id">{{ d.name }}</option>
            </select>
          </div>
          <div class="col-span-2 space-y-1">
            <label class="text-xs font-medium text-gray-600">Jadwal Kerja</label>
            <select v-model="emp.workScheduleId"
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
              <option value="">— Gunakan default —</option>
              <option v-for="s in schedules" :key="s.id" :value="s.id">{{ s.name }}</option>
            </select>
          </div>
        </div>
        <div v-if="error" class="text-xs text-red-600">{{ error }}</div>
        <div class="flex justify-between">
          <button type="button" @click="step = 1" class="px-4 py-2 text-sm text-gray-600 hover:bg-gray-100 rounded-lg">← Kembali</button>
          <button type="submit" :disabled="saving" class="px-5 py-2 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {{ saving ? 'Menyimpan...' : 'Simpan & Lanjut →' }}
          </button>
        </div>
      </form>

      <!-- Step 3: Assign offices -->
      <div v-else class="space-y-4">
        <h3 class="text-sm font-semibold text-gray-700">Assign Kantor <span class="text-gray-400 font-normal">(opsional)</span></h3>
        <p class="text-xs text-gray-500">Pilih kantor tempat karyawan bertugas. Centang "Utama" untuk kantor primer.</p>
        <div class="space-y-2 max-h-64 overflow-y-auto">
          <label v-for="o in offices" :key="o.id"
            class="flex items-center gap-3 p-3 border rounded-lg cursor-pointer hover:bg-gray-50"
            :class="isSelected(o.id) ? 'border-blue-400 bg-blue-50' : 'border-gray-200'">
            <input type="checkbox" :checked="isSelected(o.id)" @change="toggleOffice(o.id)" class="rounded"/>
            <div class="flex-1">
              <p class="text-sm font-medium text-gray-800">{{ o.name }}</p>
              <p class="text-xs text-gray-400">{{ o.address ?? '-' }}</p>
            </div>
            <label v-if="isSelected(o.id)" class="flex items-center gap-1 text-xs text-blue-600 cursor-pointer" @click.stop>
              <input type="radio" :checked="isPrimary(o.id)" @change="setPrimary(o.id)" name="primary"/>
              Utama
            </label>
          </label>
        </div>
        <div v-if="error" class="text-xs text-red-600">{{ error }}</div>
        <div class="flex justify-between">
          <button @click="router.push('../employees')" class="px-4 py-2 text-sm text-gray-600 hover:bg-gray-100 rounded-lg">Lewati</button>
          <button @click="submitStep3" :disabled="saving"
            class="px-5 py-2 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {{ saving ? 'Menyimpan...' : 'Selesai' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
