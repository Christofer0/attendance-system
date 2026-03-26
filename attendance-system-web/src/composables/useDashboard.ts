import { ref, onMounted, onUnmounted } from 'vue'
import { apiClient } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'

export interface AttendanceRow {
  id: string
  employeeNumber: string
  fullName: string
  departmentName: string | null
  officeName: string | null
  checkInTime: string | null
  checkOutTime: string | null
  totalWorkHours: number | null
  status: 'V' | 'A' | 'S' | 'I' | 'C'
}

export interface DashboardStats {
  hadir: number
  alfa: number
  izin: number
  pendingLeave: number
}

export function useDashboard() {
  const auth        = useAuthStore()
  const companyId   = auth.user?.companyId ?? ''

  const stats       = ref<DashboardStats>({ hadir: 0, alfa: 0, izin: 0, pendingLeave: 0 })
  const todayRows   = ref<AttendanceRow[]>([])
  const chartData   = ref<{ date: string; hadir: number; alfa: number }[]>([])
  const loading     = ref(true)
  const error       = ref('')

  async function fetchToday() {
    const today = new Date().toISOString().split('T')[0]
    const { data } = await apiClient.get('/v1/attendance/today', {
      params: { companyId, date: today },
    })
    todayRows.value = data.data ?? []

    stats.value.hadir = todayRows.value.filter(r => r.status === 'V' || r.checkInTime).length
    stats.value.alfa  = todayRows.value.filter(r => r.status === 'A' && !r.checkInTime).length
    stats.value.izin  = todayRows.value.filter(r => ['S','I','C'].includes(r.status)).length
  }

  async function fetchPending() {
    const { data } = await apiClient.get('/v1/leave-requests/pending', { params: { companyId } })
    stats.value.pendingLeave = (data.data ?? []).length
  }

  async function fetchChart() {
    const results = []
    for (let i = 6; i >= 0; i--) {
      const d = new Date()
      d.setDate(d.getDate() - i)
      const dateStr = d.toISOString().split('T')[0]
      try {
        const { data } = await apiClient.get('/v1/attendance/today', {
          params: { companyId, date: dateStr },
        })
        const rows: AttendanceRow[] = data.data ?? []
        results.push({
          date: dateStr.slice(5),   // "MM-DD"
          hadir: rows.filter(r => r.checkInTime).length,
          alfa:  rows.filter(r => r.status === 'A' && !r.checkInTime).length,
        })
      } catch {
        results.push({ date: dateStr.slice(5), hadir: 0, alfa: 0 })
      }
    }
    chartData.value = results
  }

  async function load() {
    loading.value = true
    error.value   = ''
    try {
      await Promise.all([fetchToday(), fetchPending(), fetchChart()])
    } catch (e: any) {
      error.value = e?.response?.data?.message ?? 'Gagal memuat data'
    } finally {
      loading.value = false
    }
  }

  // Auto-refresh every 60s
  let timer: ReturnType<typeof setInterval>
  onMounted(() => { load(); timer = setInterval(load, 60_000) })
  onUnmounted(() => clearInterval(timer))

  return { stats, todayRows, chartData, loading, error, reload: load }
}
