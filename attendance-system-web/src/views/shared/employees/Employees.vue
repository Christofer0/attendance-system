<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { employeeApi, deptApi } from '@/lib/masterData'

const router = useRouter()

const employees = ref<any[]>([])
const depts     = ref<any[]>([])
const loading   = ref(true)
const search    = ref('')
const filterDept   = ref('')
const filterStatus = ref('')

async function load() {
  loading.value = true
  try {
    const [empRes, deptRes] = await Promise.all([employeeApi.list(), deptApi.list()])
    employees.value = empRes.data.data ?? []
    depts.value     = deptRes.data.data ?? []
  } finally { loading.value = false }
}

const filtered = computed(() => {
  let list = employees.value
  if (search.value)
    list = list.filter(e =>
      e.fullName.toLowerCase().includes(search.value.toLowerCase()) ||
      e.employeeNumber.toLowerCase().includes(search.value.toLowerCase()))
  if (filterDept.value)
    list = list.filter(e => e.departmentId === filterDept.value)
  if (filterStatus.value !== '')
    list = list.filter(e => String(e.isActive) === filterStatus.value)
  return list
})

async function toggleStatus(e: any) {
  try {
    e.isActive ? await employeeApi.deactivate(e.id) : await employeeApi.activate(e.id)
    await load()
  } catch {}
}

onMounted(load)
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h2 class="text-lg font-semibold text-gray-800">Data Karyawan</h2>
      <button @click="router.push('employees/create')"
        class="px-4 py-2 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700">
        + Tambah Karyawan
      </button>
    </div>

    <!-- Filters -->
    <div class="flex flex-wrap gap-3">
      <input v-model="search" placeholder="Cari nama / NIK..."
        class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 w-56"/>
      <select v-model="filterDept"
        class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
        <option value="">Semua Departemen</option>
        <option v-for="d in depts" :key="d.id" :value="d.id">{{ d.name }}</option>
      </select>
      <select v-model="filterStatus"
        class="border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white">
        <option value="">Semua Status</option>
        <option value="true">Aktif</option>
        <option value="false">Nonaktif</option>
      </select>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div v-if="loading" class="p-8 text-center text-sm text-gray-400">Memuat...</div>
      <table v-else class="w-full text-sm">
        <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
          <tr>
            <th class="px-4 py-3 text-left">Karyawan</th>
            <th class="px-4 py-3 text-left hidden sm:table-cell">NIK</th>
            <th class="px-4 py-3 text-left hidden md:table-cell">Departemen</th>
            <th class="px-4 py-3 text-left hidden lg:table-cell">Jabatan</th>
            <th class="px-4 py-3 text-center">Status</th>
            <th class="px-4 py-3 text-center">Aksi</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-50">
          <tr v-for="e in filtered" :key="e.id" class="hover:bg-gray-50">
            <td class="px-4 py-3">
              <p class="font-medium text-gray-800">{{ e.fullName }}</p>
              <p class="text-xs text-gray-400">{{ e.email }}</p>
            </td>
            <td class="px-4 py-3 text-gray-500 hidden sm:table-cell font-mono text-xs">{{ e.employeeNumber }}</td>
            <td class="px-4 py-3 text-gray-500 hidden md:table-cell">{{ e.departmentName ?? '-' }}</td>
            <td class="px-4 py-3 text-gray-500 hidden lg:table-cell">{{ e.position ?? '-' }}</td>
            <td class="px-4 py-3 text-center">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium"
                :class="e.isActive ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'">
                {{ e.isActive ? 'Aktif' : 'Nonaktif' }}
              </span>
            </td>
            <td class="px-4 py-3 text-center">
              <div class="flex items-center justify-center gap-2">
                <button @click="router.push(`employees/${e.id}`)" class="text-xs text-blue-600 hover:underline">Detail</button>
                <button @click="toggleStatus(e)" class="text-xs"
                  :class="e.isActive ? 'text-red-500 hover:underline' : 'text-green-600 hover:underline'">
                  {{ e.isActive ? 'Nonaktifkan' : 'Aktifkan' }}
                </button>
              </div>
            </td>
          </tr>
          <tr v-if="filtered.length === 0">
            <td colspan="6" class="px-4 py-8 text-center text-gray-400 text-sm">Tidak ada data</td>
          </tr>
        </tbody>
      </table>
      <div class="px-4 py-2 border-t text-xs text-gray-400">{{ filtered.length }} karyawan</div>
    </div>
  </div>
</template>
