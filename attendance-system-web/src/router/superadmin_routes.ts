import type { RouteRecordRaw } from "vue-router";

const masterRoutes: RouteRecordRaw[] = [
  { path: "offices",              name: "Offices",            component: () => import("@/views/shared/master/Offices.vue") },
  { path: "offices/:id",          name: "OfficeDetail",       component: () => import("@/views/shared/master/OfficeDetail.vue") },
  { path: "departments",          name: "Departments",        component: () => import("@/views/shared/master/Departments.vue") },
  { path: "departments/:id",      name: "DepartmentDetail",   component: () => import("@/views/shared/master/DepartmentDetail.vue") },
  { path: "work-schedules",       name: "WorkSchedules",      component: () => import("@/views/shared/master/WorkSchedules.vue") },
  { path: "work-schedules/:id",   name: "WorkScheduleDetail", component: () => import("@/views/shared/master/WorkScheduleDetail.vue") },
  { path: "employees",            name: "Employees",          component: () => import("@/views/shared/employees/Employees.vue") },
  { path: "employees/create",     name: "EmployeeCreate",     component: () => import("@/views/shared/employees/EmployeeCreate.vue") },
  { path: "employees/:id",        name: "EmployeeDetail",     component: () => import("@/views/shared/employees/EmployeeDetail.vue") },
  { path: "attendance",                   name: "Attendance",            component: () => import("@/views/shared/attendance/Attendance.vue") },
  { path: "attendance/:id",               name: "AttendanceDetail",      component: () => import("@/views/shared/attendance/AttendanceDetail.vue") },
  { path: "attendance-logs",              name: "AttendanceLogs",        component: () => import("@/views/shared/attendance/AttendanceLogs.vue") },
  { path: "attendance-logs/failed",       name: "AttendanceLogsFailed",  component: () => import("@/views/shared/attendance/AttendanceLogsFailed.vue") },
  { path: "leave-requests",       name: "LeaveRequests",       component: () => import("@/views/shared/leave/LeaveRequests.vue") },
  { path: "leave-requests/:id",   name: "LeaveRequestDetail",  component: () => import("@/views/shared/leave/LeaveRequestDetail.vue") },
  { path: "reports/monthly",      name: "ReportsMonthly",      component: () => import("@/views/shared/reports/MonthlyReport.vue") },
]

export const superadmin_routes: RouteRecordRaw[] = [
  { path: "", redirect: "/superadmin/dashboard" },
  { path: "dashboard",      name: "SuperAdminDashboard", component: () => import("@/views/shared/Dashboard.vue") },
  { path: "companies",      name: "Companies",           component: () => import("@/views/superadmin/Companies.vue") },
  { path: "companies/:id",  name: "CompanyDetail",       component: () => import("@/views/superadmin/CompanyDetail.vue") },
  ...masterRoutes.map(r => ({ ...r, name: "SA_" + String(r.name) })),
]
