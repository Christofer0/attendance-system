<script setup lang="ts">
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import AppSidebar from '@/components/layout/AppSidebar.vue'
import AppNavbar from '@/components/layout/AppNavbar.vue'
import SidebarIcon from '@/components/layout/SidebarIcon.vue'
import { MENU_SUPER_ADMIN } from '@/config/sidebar'

// SidebarIcon must be globally available inside AppSidebar template
// We register it here so it's available in the component tree
defineOptions({ components: { SidebarIcon } })

const sidebarOpen = ref(true)
const route = useRoute()

// Derive page title from current route name
const pageTitle = () => {
  const name = route.name?.toString() ?? ''
  return name.replace(/([A-Z])/g, ' $1').trim()
}
</script>

<template>
  <div class="flex h-screen bg-gray-50 overflow-hidden">
    <!-- Sidebar overlay (mobile) -->
    <div
      v-if="sidebarOpen"
      class="fixed inset-0 z-20 bg-black/40 lg:hidden"
      @click="sidebarOpen = false"
    />

    <!-- Sidebar -->
    <div
      class="fixed inset-y-0 left-0 z-30 transition-transform duration-200 lg:static lg:translate-x-0"
      :class="sidebarOpen ? 'translate-x-0' : '-translate-x-full'"
    >
      <AppSidebar :menu="MENU_SUPER_ADMIN" base-path="/superadmin" />
    </div>

    <!-- Main -->
    <div class="flex flex-col flex-1 min-w-0 overflow-hidden">
      <AppNavbar :title="pageTitle()" @toggle-sidebar="sidebarOpen = !sidebarOpen" />
      <main class="flex-1 overflow-y-auto p-6">
        <RouterView />
      </main>
    </div>
  </div>
</template>
