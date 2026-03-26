import { apiClient } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'

const companyId = () => useAuthStore().activeCompanyId

// ── Offices ──────────────────────────────────────────────────────────────────
export const officeApi = {
  list:             ()        => apiClient.get('/v1/offices', { params: { companyId: companyId() } }),
  get:              (id: string) => apiClient.get(`/v1/offices/${id}`),
  create:           (data: any)  => apiClient.post('/v1/offices', data),
  update:           (id: string, data: any) => apiClient.put(`/v1/offices/${id}`, data),
  activate:         (id: string) => apiClient.patch(`/v1/offices/${id}/activate`),
  deactivate:       (id: string) => apiClient.patch(`/v1/offices/${id}/deactivate`),
  qr:               (id: string) => apiClient.get(`/v1/offices/${id}/qr`),
  regenerateSecret: (id: string) => apiClient.post(`/v1/offices/${id}/regenerate-secret`),
}

// ── Departments ───────────────────────────────────────────────────────────────
export const deptApi = {
  list:       ()        => apiClient.get('/v1/departments', { params: { companyId: companyId() } }),
  get:        (id: string) => apiClient.get(`/v1/departments/${id}`),
  create:     (data: any)  => apiClient.post('/v1/departments', data),
  update:     (id: string, data: any) => apiClient.put(`/v1/departments/${id}`, data),
  activate:   (id: string) => apiClient.patch(`/v1/departments/${id}/activate`),
  deactivate: (id: string) => apiClient.patch(`/v1/departments/${id}/deactivate`),
}

// ── Work Schedules ────────────────────────────────────────────────────────────
export const scheduleApi = {
  list:       ()        => apiClient.get('/v1/work-schedules', { params: { companyId: companyId() } }),
  get:        (id: string) => apiClient.get(`/v1/work-schedules/${id}`),
  create:     (data: any)  => apiClient.post('/v1/work-schedules', data),
  update:     (id: string, data: any) => apiClient.put(`/v1/work-schedules/${id}`, data),
  setDefault: (id: string) => apiClient.patch(`/v1/work-schedules/${id}/set-default`),
  activate:   (id: string) => apiClient.patch(`/v1/work-schedules/${id}/activate`),
  deactivate: (id: string) => apiClient.patch(`/v1/work-schedules/${id}/deactivate`),
}

// ── Employees ─────────────────────────────────────────────────────────────────
export const employeeApi = {
  list:         ()           => apiClient.get('/v1/employees', { params: { companyId: companyId() } }),
  get:          (id: string) => apiClient.get(`/v1/employees/${id}`),
  create:       (data: any)  => apiClient.post('/v1/employees', data),
  update:       (id: string, data: any) => apiClient.put(`/v1/employees/${id}`, data),
  activate:     (id: string) => apiClient.patch(`/v1/employees/${id}/activate`),
  deactivate:   (id: string) => apiClient.patch(`/v1/employees/${id}/deactivate`),
  offices:      (id: string) => apiClient.get(`/v1/employees/${id}/offices`),
  assignOffice: (id: string, data: any) => apiClient.post(`/v1/employees/${id}/offices`, data),
  unassignOffice: (id: string, officeId: string) => apiClient.delete(`/v1/employees/${id}/offices/${officeId}`),
}

// ── Attendance ────────────────────────────────────────────────────────────────
export const attendanceApi = {
  byEmployee: (id: string, start: string, end: string) =>
    apiClient.get(`/v1/attendance/employee/${id}`, { params: { start, end } }),
  today: (date: string) =>
    apiClient.get('/v1/attendance/today', { params: { companyId: companyId(), date } }),
  byCompanyRange: (start: string) =>
    apiClient.get('/v1/attendance/today', { params: { companyId: companyId(), date: start } }),
  get: (id: string) => apiClient.get(`/v1/attendance/${id}`),
}

// ── Attendance Logs ───────────────────────────────────────────────────────────
export const attendanceLogApi = {
  byEmployee: (employeeId: string, from: string, to: string) =>
    apiClient.get(`/v1/attendance-logs/employee/${employeeId}`, { params: { from, to } }),
  byAttendance: (attendanceId: string) =>
    apiClient.get(`/v1/attendance-logs/attendance/${attendanceId}`),
  failed: (status: string, page: number, size: number) =>
    apiClient.get('/v1/attendance-logs/failed', { params: { companyId: companyId(), status, page, size } }),
}

// ── Devices ───────────────────────────────────────────────────────────────────
export const deviceApi = {
  byEmployee: (id: string) => apiClient.get(`/v1/devices/employee/${id}`),
  revoke:     (id: string, reason?: string) => apiClient.post(`/v1/devices/${id}/revoke`, null, { params: { reason } }),
}

// ── Companies (super_admin only) ──────────────────────────────────────────────
export const companyApi = {
  list:       () => apiClient.get('/v1/companies'),
  get:        (id: string) => apiClient.get(`/v1/companies/${id}`),
  create:     (data: any)  => apiClient.post('/v1/companies', data),
  update:     (id: string, data: any) => apiClient.put(`/v1/companies/${id}`, data),
  activate:   (id: string) => apiClient.patch(`/v1/companies/${id}/activate`),
  deactivate: (id: string) => apiClient.patch(`/v1/companies/${id}/deactivate`),
}

// ── Reports ───────────────────────────────────────────────────────────────────
export const reportApi = {
  monthly:     (year: number, month: number) =>
    apiClient.get('/v1/reports/monthly', { params: { companyId: companyId(), year, month } }),
  exportExcel: (year: number, month: number) =>
    apiClient.get('/v1/reports/monthly/export/excel', {
      params: { companyId: companyId(), year, month },
      responseType: 'blob',
    }),
  exportCsv: (year: number, month: number) =>
    apiClient.get('/v1/reports/monthly/export/csv', {
      params: { companyId: companyId(), year, month },
      responseType: 'blob',
    }),
}
export const leaveApi = {
  byEmployee: (id: string, page = 0, size = 10) =>
    apiClient.get(`/v1/leave-requests/employee/${id}`, { params: { page, size } }),
  pending:    () =>
    apiClient.get('/v1/leave-requests/pending', { params: { companyId: companyId() } }),
  all:        (status: string | null, page: number, size: number) =>
    apiClient.get('/v1/leave-requests', { params: { companyId: companyId(), status: status || undefined, page, size } }),
  get:        (id: string) => apiClient.get(`/v1/leave-requests/${id}`),
  approve:    (id: string) => apiClient.patch(`/v1/leave-requests/${id}/approve`),
  reject:     (id: string, reviewNotes?: string) =>
    apiClient.patch(`/v1/leave-requests/${id}/reject`, null, { params: { reviewNotes } }),
}
