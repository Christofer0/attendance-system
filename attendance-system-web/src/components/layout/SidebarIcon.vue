<script setup lang="ts">
defineProps<{ name: string }>()
</script>

<template>
  <svg fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24"
       class="w-4 h-4" xmlns="http://www.w3.org/2000/svg">
    <!-- grid -->
    <template v-if="name === 'grid'">
      <rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/>
      <rect x="3" y="14" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/>
    </template>
    <!-- building -->
    <template v-else-if="name === 'building'">
      <path stroke-linecap="round" stroke-linejoin="round"
        d="M3 21h18M9 21V7l6-4v18M9 11h6M9 15h6M9 7h.01"/>
    </template>
    <!-- map-pin -->
    <template v-else-if="name === 'map-pin'">
      <path stroke-linecap="round" stroke-linejoin="round"
        d="M12 2C8.686 2 6 4.686 6 8c0 5.25 6 13 6 13s6-7.75 6-13c0-3.314-2.686-6-6-6z"/>
      <circle cx="12" cy="8" r="2"/>
    </template>
    <!-- users -->
    <template v-else-if="name === 'users'">
      <path stroke-linecap="round" stroke-linejoin="round"
        d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/>
      <circle cx="9" cy="7" r="4"/>
      <path stroke-linecap="round" stroke-linejoin="round"
        d="M23 21v-2a4 4 0 00-3-3.87M16 3.13a4 4 0 010 7.75"/>
    </template>
    <!-- clock -->
    <template v-else-if="name === 'clock'">
      <circle cx="12" cy="12" r="10"/>
      <path stroke-linecap="round" stroke-linejoin="round" d="M12 6v6l4 2"/>
    </template>
    <!-- user -->
    <template v-else-if="name === 'user'">
      <path stroke-linecap="round" stroke-linejoin="round"
        d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
      <circle cx="12" cy="7" r="4"/>
    </template>
    <!-- clipboard -->
    <template v-else-if="name === 'clipboard'">
      <path stroke-linecap="round" stroke-linejoin="round"
        d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2"/>
      <rect x="9" y="3" width="6" height="4" rx="1"/>
    </template>
    <!-- calendar -->
    <template v-else-if="name === 'calendar'">
      <rect x="3" y="4" width="18" height="18" rx="2"/>
      <path stroke-linecap="round" d="M16 2v4M8 2v4M3 10h18"/>
    </template>
    <!-- alert-circle -->
    <template v-else-if="name === 'alert-circle'">
      <circle cx="12" cy="12" r="10"/>
      <path stroke-linecap="round" stroke-linejoin="round" d="M12 8v4M12 16h.01"/>
    </template>
    <!-- diamond -->
    <template v-else-if="name === 'diamond'">
      <path stroke-linecap="round" stroke-linejoin="round"
        d="M2.7 10.3l9 9a1 1 0 001.4 0l9-9a1 1 0 000-1.4l-9-9a1 1 0 00-1.4 0l-9 9a1 1 0 000 1.4z"/>
    </template>
    <!-- file-text -->
    <template v-else-if="name === 'file-text'">
      <path stroke-linecap="round" stroke-linejoin="round"
        d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
      <path stroke-linecap="round" stroke-linejoin="round" d="M14 2v6h6M16 13H8M16 17H8M10 9H8"/>
    </template>
    <!-- menu (hamburger) -->
    <template v-else-if="name === 'menu'">
      <path stroke-linecap="round" stroke-linejoin="round" d="M4 6h16M4 12h16M4 18h16"/>
    </template>
    <!-- x -->
    <template v-else-if="name === 'x'">
      <path stroke-linecap="round" stroke-linejoin="round" d="M18 6L6 18M6 6l12 12"/>
    </template>
    <!-- fallback dot -->
    <template v-else>
      <circle cx="12" cy="12" r="4"/>
    </template>
  </svg>
</template>
