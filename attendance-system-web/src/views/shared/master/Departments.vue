<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { deptApi } from '@/lib/masterData'

const router = useRouter()
const auth   = useAuthStore()

const depts    = ref<any[]>([])
const loading  = ref(true)
const saving   = ref(false)
const error    = ref('')
const showForm = ref(false)
const form     = ref({ name: '', code: '', description: '' })

async function load() {
  loading.value = true
  try { depts.value = (await deptApi.list()).data.data ?? [] }
  catch { error.value = 'Gagal memuat data' }
  finally { loading.value = false }
}

async function save() {
  saving.value = true; error.value = ''
  try {
    await deptApi.create({ ...form.value, companyId: auth.user?.companyId })
    form.value = { name: '', code: '', description: '' }
    showForm.value = false
    await load()
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Gagal menyimpan'
  } finally { saving.value = false }
}

async function toggleStatus(d: any) {
  try {
    d.isActive ? await deptApi.deactivate(d.id) : await deptApi.activate(d.id)
    await load()
  } catch {}
}

onMounted(load)
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h2 class="text-lg font-semibold text-gray-800">Departemen</h2>
      <button @click="showForm = !showForm"
        class="px-4 py-2 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700">
        {{ showForm ? 'Tutup' : '+ Tambah' }}
      </button>
    </div>

    <!-- Inline form -->
    <div v-if="showForm" class="bg-white rounded-xl shadow-sm border border-gray-100 p-5">
      <h3 class="text-sm font-semibold text-gray-700 mb-3">Tambah Departemen</h3>
      <form @submit.prevent="save" class="grid grid-cols-1 sm:grid-cols-3 gap-3">
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Nama *</label>
          <input v-model="form.name" required class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Kode</label>
          <input v-model="form.code" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Deskripsi</label>
          <input v-model="form.description" class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div v-if="error" class="sm:col-span-3 text-xs text-red-600">{{ error }}</div>
        <div class="sm:col-span-3 flex justify-end gap-2">
          <button type="button" @click="showForm = false" class="px-4 py-2 text-sm text-gray-600 hover:bg-gray-100 rounded-lg">Batal</button>
          <button type="submit" :disabled="saving" class="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {{ saving ? 'Menyimpan...' : 'Simpan' }}
          </button>
        </div>
      </form>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div v-if="loading" class="p-8 text-center text-sm text-gray-400">Memuat...</div>
      <table v-else class="w-full text-sm">
        <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
          <tr>
            <th class="px-4 py-3 text-left">Nama</th>
            <th class="px-4 py-3 text-left hidden sm:table-cell">Kode</th>
            <th class="px-4 py-3 text-left hidden md:table-cell">Deskripsi</th>
            <th class="px-4 py-3 text-center">Status</th>
            <th class="px-4 py-3 text-center">Aksi</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-50">
          <tr v-for="d in depts" :key="d.id" class="hover:bg-gray-50">
            <td class="px-4 py-3 font-medium text-gray-800">{{ d.name }}</td>
            <td class="px-4 py-3 text-gray-500 hidden sm:table-cell">{{ d.code ?? '-' }}</td>
            <td class="px-4 py-3 text-gray-500 hidden md:table-cell truncate max-w-[200px]">{{ d.description ?? '-' }}</td>
            <td class="px-4 py-3 text-center">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium"
                :class="d.isActive ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'">
                {{ d.isActive ? 'Aktif' : 'Nonaktif' }}
              </span>
            </td>
            <td class="px-4 py-3 text-center">
              <div class="flex items-center justify-center gap-2">
                <button @click="router.push(`departments/${d.id}`)" class="text-xs text-blue-600 hover:underline">Edit</button>
                <button @click="toggleStatus(d)" class="text-xs"
                  :class="d.isActive ? 'text-red-500 hover:underline' : 'text-green-600 hover:underline'">
                  {{ d.isActive ? 'Nonaktifkan' : 'Aktifkan' }}
                </button>
              </div>
            </td>
          </tr>
          <tr v-if="depts.length === 0">
            <td colspan="5" class="px-4 py-8 text-center text-gray-400 text-sm">Belum ada departemen</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
