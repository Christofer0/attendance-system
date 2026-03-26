<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { companyApi } from '@/lib/masterData'

defineProps<{ title?: string }>()
const emit = defineEmits<{ toggleSidebar: [] }>()
const auth = useAuthStore()

const companies  = ref<any[]>([])
const showPicker = ref(false)

onMounted(async () => {
  if (auth.isSuperAdmin) {
    try { companies.value = (await companyApi.list()).data.data ?? [] } catch {}
  }
})

function selectCompany(c: any) {
  auth.setActiveCompany(c.id, c.name)
  showPicker.value = false
  window.location.reload()
}
</script>

<template>
  <header class="h-14 bg-white border-b border-gray-200 flex items-center justify-between px-4 shrink-0">
    <!-- Left -->
    <div class="flex items-center gap-3">
      <button @click="emit('toggleSidebar')"
        class="p-1.5 rounded-md text-gray-500 hover:bg-gray-100 lg:hidden">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M4 6h16M4 12h16M4 18h16"/>
        </svg>
      </button>
      <h1 class="text-sm font-semibold text-gray-700 truncate">{{ title ?? 'Dashboard' }}</h1>
    </div>

    <!-- Right -->
    <div class="flex items-center gap-3">
      <!-- Company switcher (super_admin only) -->
      <div v-if="auth.isSuperAdmin" class="relative">
        <button @click="showPicker = !showPicker"
          class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg border text-xs font-medium transition-colors"
          :class="auth.activeCompanyId
            ? 'border-blue-200 bg-blue-50 text-blue-700'
            : 'border-orange-200 bg-orange-50 text-orange-600 animate-pulse'">
          <svg class="w-3.5 h-3.5 shrink-0" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M3 21h18M9 21V7l6-4v18M9 11h6M9 15h6"/>
          </svg>
          <span class="max-w-[140px] truncate">{{ auth.activeCompanyName }}</span>
          <svg class="w-3 h-3 shrink-0" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" d="M19 9l-7 7-7-7"/>
          </svg>
        </button>

        <!-- Dropdown -->
        <div v-if="showPicker"
          class="absolute right-0 top-full mt-1 w-64 bg-white rounded-xl shadow-lg border border-gray-100 z-50 overflow-hidden">
          <div class="px-3 py-2 border-b text-xs text-gray-400 font-medium uppercase">Pilih Perusahaan</div>
          <div class="max-h-60 overflow-y-auto">
            <button v-for="c in companies.filter(c => c.isActive)" :key="c.id"
              @click="selectCompany(c)"
              class="w-full text-left px-4 py-2.5 text-sm hover:bg-gray-50 flex items-center justify-between"
              :class="auth.activeCompanyId === c.id ? 'text-blue-600 font-medium bg-blue-50' : 'text-gray-700'">
              <span class="truncate">{{ c.name }}</span>
              <svg v-if="auth.activeCompanyId === c.id" class="w-4 h-4 shrink-0 text-blue-600" fill="none" stroke="currentColor" stroke-width="2.5" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7"/>
              </svg>
            </button>
            <div v-if="companies.filter(c => c.isActive).length === 0"
              class="px-4 py-3 text-xs text-gray-400 text-center">Tidak ada perusahaan aktif</div>
          </div>
        </div>
        <!-- Backdrop -->
        <div v-if="showPicker" class="fixed inset-0 z-40" @click="showPicker = false"/>
      </div>

      <!-- Company name (admin) -->
      <span v-else class="hidden sm:block text-xs text-gray-500 truncate max-w-[160px]">
        {{ auth.user?.companyName }}
      </span>

      <!-- Avatar -->
      <div class="w-8 h-8 rounded-full bg-blue-600 flex items-center justify-center text-white text-xs font-bold shrink-0">
        {{ auth.user?.fullName?.charAt(0)?.toUpperCase() ?? '?' }}
      </div>
    </div>
  </header>
</template>
