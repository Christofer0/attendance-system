export interface SidebarItem {
  label: string
  href: string
  icon: string
  badge?: 'warn' | 'pending-count'
}

export interface SidebarSection {
  section: string
  onlyRoles?: string[]
  items: SidebarItem[]
}

export const MENU_SUPER_ADMIN: SidebarSection[] = [
  {
    section: 'Utama',
    items: [
      { label: 'Dashboard', href: '/dashboard', icon: 'grid' },
    ],
  },
  {
    section: 'Manajemen Sistem',
    onlyRoles: ['super_admin'],
    items: [
      { label: 'Perusahaan', href: '/companies', icon: 'building' },
    ],
  },
  {
    section: 'Master Data',
    items: [
      { label: 'Kantor',       href: '/offices',        icon: 'map-pin' },
      { label: 'Departemen',   href: '/departments',    icon: 'users' },
      { label: 'Jadwal Kerja', href: '/work-schedules', icon: 'clock' },
    ],
  },
  {
    section: 'Karyawan',
    items: [
      { label: 'Data Karyawan', href: '/employees', icon: 'user' },
    ],
  },
  {
    section: 'Absensi',
    items: [
      { label: 'Rekap Absensi', href: '/attendance',             icon: 'clipboard' },
      { label: 'Log Scan',      href: '/attendance-logs',        icon: 'calendar' },
      { label: 'Log Gagal',     href: '/attendance-logs/failed', icon: 'alert-circle', badge: 'warn' },
    ],
  },
  {
    section: 'Izin & Cuti',
    items: [
      { label: 'Pengajuan Izin', href: '/leave-requests', icon: 'diamond', badge: 'pending-count' },
    ],
  },
  {
    section: 'Laporan',
    items: [
      { label: 'Laporan Bulanan', href: '/reports/monthly', icon: 'file-text' },
    ],
  },
]
