<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import type { SidebarSection } from '@/config/sidebar'

const props = defineProps<{
  menu: SidebarSection[]
  basePath?: string
  pendingCount?: number
}>()

const route  = useRoute()
const router = useRouter()
const auth   = useAuthStore()

const visibleMenu = computed(() =>
  props.menu.filter(s => !s.onlyRoles || s.onlyRoles.includes(auth.user?.role ?? ''))
)

function fullHref(href: string) {
  return props.basePath ? props.basePath + href : href
}

function isActive(href: string) {
  const full = fullHref(href)
  return route.path === full || route.path.startsWith(full + '/')
}

function badgeLabel(badge?: string) {
  if (badge === 'warn') return '!'
  if (badge === 'pending-count' && props.pendingCount) return props.pendingCount
  return null
}

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <aside class="flex flex-col w-64 min-h-screen bg-gray-900 text-gray-100 shrink-0">
    <!-- Logo -->
    <div class="flex items-center gap-2 px-5 py-5 border-b border-gray-700">
      <span class="text-xl font-bold tracking-tight text-white">AttendanceSystem</span>
    </div>

    <!-- User info -->
    <div class="px-5 py-4 border-b border-gray-700">
      <p class="text-sm font-medium text-white truncate">{{ auth.user?.fullName }}</p>
      <p class="text-xs text-gray-400 truncate">{{ auth.user?.email }}</p>
      <span class="mt-1 inline-block text-xs bg-blue-600 text-white px-2 py-0.5 rounded-full capitalize">
        {{ auth.user?.role?.replace('_', ' ') }}
      </span>
    </div>

    <!-- Menu -->
    <nav class="flex-1 overflow-y-auto px-3 py-4 space-y-5">
      <div v-for="section in visibleMenu" :key="section.section">
        <p class="px-2 mb-1 text-xs font-semibold uppercase tracking-wider text-gray-500">
          {{ section.section }}
        </p>
        <ul class="space-y-0.5">
          <li v-for="item in section.items" :key="item.href">
            <RouterLink
              :to="fullHref(item.href)"
              class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors"
              :class="isActive(item.href)
                ? 'bg-blue-600 text-white font-medium'
                : 'text-gray-300 hover:bg-gray-800 hover:text-white'"
            >
              <!-- Icon (lucide via CSS class trick — pakai text) -->
              <span class="w-4 h-4 shrink-0 opacity-80">
                <SidebarIcon :name="item.icon" />
              </span>
              <span class="flex-1 truncate">{{ item.label }}</span>
              <!-- Badge -->
              <span
                v-if="badgeLabel(item.badge)"
                class="text-xs font-bold px-1.5 py-0.5 rounded-full"
                :class="item.badge === 'warn'
                  ? 'bg-red-500 text-white'
                  : 'bg-yellow-400 text-gray-900'"
              >
                {{ badgeLabel(item.badge) }}
              </span>
            </RouterLink>
          </li>
        </ul>
      </div>
    </nav>

    <!-- Logout -->
    <div class="px-3 py-4 border-t border-gray-700">
      <button
        @click="logout"
        class="w-full flex items-center gap-3 px-3 py-2 rounded-lg text-sm text-gray-300 hover:bg-gray-800 hover:text-white transition-colors"
      >
        <svg class="w-4 h-4 shrink-0" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round"
            d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a2 2 0 01-2 2H5a2 2 0 01-2-2V7a2 2 0 012-2h6a2 2 0 012 2v1"/>
        </svg>
        Keluar
      </button>
    </div>
  </aside>
</template>
