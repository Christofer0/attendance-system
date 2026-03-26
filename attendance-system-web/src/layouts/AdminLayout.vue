<script setup lang="ts">
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import AppSidebar from '@/components/layout/AppSidebar.vue'
import AppNavbar from '@/components/layout/AppNavbar.vue'
import { MENU_SUPER_ADMIN } from '@/config/sidebar'

const sidebarOpen = ref(true)
const route = useRoute()

const pageTitle = () => route.name?.toString().replace(/([A-Z])/g, ' $1').trim() ?? ''
</script>

<template>
  <div class="flex h-screen bg-gray-50 overflow-hidden">
    <div
      v-if="sidebarOpen"
      class="fixed inset-0 z-20 bg-black/40 lg:hidden"
      @click="sidebarOpen = false"
    />
    <div
      class="fixed inset-y-0 left-0 z-30 transition-transform duration-200 lg:static lg:translate-x-0"
      :class="sidebarOpen ? 'translate-x-0' : '-translate-x-full'"
    >
      <AppSidebar :menu="MENU_SUPER_ADMIN" base-path="/admin" />
    </div>
    <div class="flex flex-col flex-1 min-w-0 overflow-hidden">
      <AppNavbar :title="pageTitle()" @toggle-sidebar="sidebarOpen = !sidebarOpen" />
      <main class="flex-1 overflow-y-auto p-6">
        <RouterView />
      </main>
    </div>
  </div>
</template>
