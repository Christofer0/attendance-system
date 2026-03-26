# Auth API Documentation

Base URL: `/api/v1/auth`

---

## Endpoints

### 1. Login
**POST** `/api/v1/auth/login`

Tidak memerlukan token. Digunakan oleh semua role.

**Request Body**
```json
{
  "email": "john@example.com",
  "password": "Admin@12345",
  "companySlug": "pt-maju-jaya"
}
```

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Login berhasil",
  "timestamp": "2026-03-16T09:00:00Z",
  "data": {
    "accessToken": "<jwt_access_token>",
    "refreshToken": "<jwt_refresh_token>",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "userId": "uuid",
    "employeeId": "uuid",
    "email": "john@example.com",
    "fullName": "John Doe",
    "role": "employee",
    "companyId": "uuid",
    "companyName": "PT Maju Jaya"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Email/password salah, akun tidak aktif |
| `404`  | Company slug tidak ditemukan |

---

### 2. Register
**POST** `/api/v1/auth/register`

Memerlukan token. Hanya bisa diakses oleh `ADMIN` atau `SUPER_ADMIN`.

**Headers**
```
Authorization: Bearer <access_token>
```

**Request Body**
```json
{
  "companySlug": "pt-maju-jaya",
  "email": "jane@example.com",
  "password": "Password@123",
  "fullName": "Jane Doe",
  "employeeNumber": "EMP-001",
  "position": "Software Engineer",
  "phone": "08123456789",
  "departmentId": "uuid-opsional",
  "workScheduleId": "uuid-opsional",
  "role": "employee"
}
```

> `departmentId`, `workScheduleId`, dan `position` bersifat opsional.
> `role` default `employee`, admin bisa set ke `admin`.

**Response `201 Created`**
```json
{
  "success": true,
  "message": "Registrasi berhasil",
  "timestamp": "2026-03-16T09:00:00Z",
  "data": {
    "accessToken": "<jwt_access_token>",
    "refreshToken": "<jwt_refresh_token>",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "userId": "uuid",
    "employeeId": "uuid",
    "email": "jane@example.com",
    "fullName": "Jane Doe",
    "role": "employee",
    "companyId": "uuid",
    "companyName": "PT Maju Jaya"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `400`  | Validasi gagal (field kosong, format email salah, password < 8 karakter) |
| `401`  | Token tidak valid / tidak ada |
| `403`  | Role tidak memiliki akses (bukan ADMIN/SUPER_ADMIN) |
| `409`  | Email atau employee number sudah terdaftar |

---

### 3. Refresh Token
**POST** `/api/v1/auth/refresh`

Tidak memerlukan token. Tukar refresh token dengan access token baru.

**Request Body**
```json
{
  "refreshToken": "<jwt_refresh_token>"
}
```

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Token diperbarui",
  "timestamp": "2026-03-16T09:00:00Z",
  "data": {
    "accessToken": "<jwt_access_token_baru>",
    "refreshToken": "<jwt_refresh_token_baru>",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "userId": "uuid",
    "employeeId": "uuid",
    "email": "john@example.com",
    "fullName": "John Doe",
    "role": "employee",
    "companyId": "uuid",
    "companyName": "PT Maju Jaya"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Refresh token tidak valid, kadaluarsa, atau bukan refresh token |

---

### 4. Logout
**POST** `/api/v1/auth/logout`

Memerlukan token. Client wajib menghapus token dari storage lokal setelah logout.

**Headers**
```
Authorization: Bearer <access_token>
```

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Logout berhasil",
  "timestamp": "2026-03-16T09:00:00Z",
  "data": null
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |

---

### 5. Change Password
**POST** `/api/v1/auth/change-password`

Memerlukan token. Ganti password user yang sedang login.

**Headers**
```
Authorization: Bearer <access_token>
```

**Request Body**
```json
{
  "oldPassword": "Admin@12345",
  "newPassword": "NewPass@6789"
}
```

> `newPassword` minimal 8 karakter dan tidak boleh sama dengan `oldPassword`.

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Password berhasil diubah",
  "timestamp": "2026-03-16T09:00:00Z",
  "data": null
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `400`  | Password lama salah, atau password baru sama dengan lama |
| `401`  | Token tidak valid atau tidak ada |

---

### 6. Me (Current User)
**GET** `/api/v1/auth/me`

Memerlukan token. Ambil informasi user yang sedang login.

**Headers**
```
Authorization: Bearer <access_token>
```

**Response `200 OK`**
```json
{
  "success": true,
  "timestamp": "2026-03-16T09:00:00Z",
  "data": {
    "userId": "uuid",
    "companyId": "uuid",
    "email": "john@example.com",
    "role": "employee"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |

---

## Catatan Umum

- Semua response menggunakan wrapper `ApiResponse<T>` dengan field `success`, `message`, `data`, dan `timestamp`.
- Access token berlaku **15 menit** (`expiresIn: 900`).
- Refresh token berlaku **7 hari**.
- Token type selalu `Bearer`.
- Multi-tenant: setiap request login/register wajib menyertakan `companySlug` untuk membedakan tenant.
