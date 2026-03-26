<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { companyApi } from '@/lib/masterData'
import Modal from '@/components/ui/Modal.vue'

const router   = useRouter()
const companies = ref<any[]>([])
const loading   = ref(true)
const saving    = ref(false)
const error     = ref('')
const showForm  = ref(false)
const form      = ref({ name: '', slug: '', email: '', phone: '', address: '', logoUrl: '' })

async function load() {
  loading.value = true
  try { companies.value = (await companyApi.list()).data.data ?? [] }
  catch { error.value = 'Gagal memuat data' }
  finally { loading.value = false }
}

async function save() {
  saving.value = true; error.value = ''
  try {
    await companyApi.create(form.value)
    showForm.value = false
    form.value = { name: '', slug: '', email: '', phone: '', address: '', logoUrl: '' }
    await load()
  } catch (e: any) {
    error.value = e?.response?.data?.message ?? 'Gagal menyimpan'
  } finally { saving.value = false }
}

async function toggleStatus(c: any) {
  try {
    c.isActive ? await companyApi.deactivate(c.id) : await companyApi.activate(c.id)
    await load()
  } catch {}
}

// Auto-generate slug dari nama
function generateSlug() {
  form.value.slug = form.value.name
    .toLowerCase()
    .replace(/[^a-z0-9\s-]/g, '')
    .trim()
    .replace(/\s+/g, '-')
}

onMounted(load)
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h2 class="text-lg font-semibold text-gray-800">Perusahaan</h2>
      <button @click="showForm = true"
        class="px-4 py-2 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700">
        + Tambah Perusahaan
      </button>
    </div>

    <div v-if="error && !showForm" class="text-sm text-red-600 bg-red-50 px-4 py-2 rounded-lg">{{ error }}</div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <div v-if="loading" class="p-8 text-center text-sm text-gray-400">Memuat...</div>
      <table v-else class="w-full text-sm">
        <thead class="bg-gray-50 text-xs text-gray-500 uppercase">
          <tr>
            <th class="px-4 py-3 text-left">Nama</th>
            <th class="px-4 py-3 text-left hidden sm:table-cell">Slug</th>
            <th class="px-4 py-3 text-left hidden md:table-cell">Email</th>
            <th class="px-4 py-3 text-left hidden lg:table-cell">Telepon</th>
            <th class="px-4 py-3 text-center">Status</th>
            <th class="px-4 py-3 text-center">Aksi</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-gray-50">
          <tr v-for="c in companies" :key="c.id" class="hover:bg-gray-50">
            <td class="px-4 py-3 font-medium text-gray-800">{{ c.name }}</td>
            <td class="px-4 py-3 text-gray-500 hidden sm:table-cell font-mono text-xs">{{ c.slug }}</td>
            <td class="px-4 py-3 text-gray-500 hidden md:table-cell text-xs">{{ c.email ?? '-' }}</td>
            <td class="px-4 py-3 text-gray-500 hidden lg:table-cell text-xs">{{ c.phone ?? '-' }}</td>
            <td class="px-4 py-3 text-center">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium"
                :class="c.isActive ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-500'">
                {{ c.isActive ? 'Aktif' : 'Nonaktif' }}
              </span>
            </td>
            <td class="px-4 py-3 text-center">
              <div class="flex items-center justify-center gap-2">
                <button @click="router.push(`companies/${c.id}`)" class="text-xs text-blue-600 hover:underline">Edit</button>
                <button @click="toggleStatus(c)" class="text-xs"
                  :class="c.isActive ? 'text-red-500 hover:underline' : 'text-green-600 hover:underline'">
                  {{ c.isActive ? 'Nonaktifkan' : 'Aktifkan' }}
                </button>
              </div>
            </td>
          </tr>
          <tr v-if="companies.length === 0">
            <td colspan="6" class="px-4 py-8 text-center text-gray-400 text-sm">Belum ada perusahaan</td>
          </tr>
        </tbody>
      </table>
    </div>

    <Modal :show="showForm" title="Tambah Perusahaan" @close="showForm = false">
      <form @submit.prevent="save" class="space-y-3">
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Nama Perusahaan *</label>
          <input v-model="form.name" required @input="generateSlug"
            class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Slug * <span class="text-gray-400 font-normal">(unik, dipakai untuk login)</span></label>
          <input v-model="form.slug" required pattern="[a-z0-9\-]+"
            class="w-full border rounded-lg px-3 py-2 text-sm font-mono focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div class="grid grid-cols-2 gap-3">
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Email</label>
            <input v-model="form.email" type="email"
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
          <div class="space-y-1">
            <label class="text-xs font-medium text-gray-600">Telepon</label>
            <input v-model="form.phone"
              class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
          </div>
        </div>
        <div class="space-y-1">
          <label class="text-xs font-medium text-gray-600">Alamat</label>
          <textarea v-model="form.address" rows="2"
            class="w-full border rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"/>
        </div>
        <div v-if="error" class="text-xs text-red-600">{{ error }}</div>
        <div class="flex justify-end gap-2 pt-2">
          <button type="button" @click="showForm = false" class="px-4 py-2 text-sm text-gray-600 hover:bg-gray-100 rounded-lg">Batal</button>
          <button type="submit" :disabled="saving" class="px-4 py-2 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50">
            {{ saving ? 'Menyimpan...' : 'Simpan' }}
          </button>
        </div>
      </form>
    </Modal>
  </div>
</template>
