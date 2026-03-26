# Office API Documentation

Base URL: `/api/v1/offices`

Semua endpoint memerlukan token dan hanya bisa diakses oleh `ADMIN` atau `SUPER_ADMIN`, kecuali yang disebutkan berbeda.

**Headers (semua endpoint)**
```
Authorization: Bearer <access_token>
```

---

## Endpoints

### 1. Get All Offices by Company
**GET** `/api/v1/offices?companyId={companyId}`

Ambil semua office berdasarkan company.

**Query Parameter**
| Parameter   | Tipe   | Keterangan          |
|-------------|--------|---------------------|
| `companyId` | UUID   | ID company (wajib)  |

**Response `200 OK`**
```json
{
  "success": true,
  "timestamp": "2026-03-17T13:00:00Z",
  "data": [
    {
      "id": "uuid",
      "companyId": "uuid",
      "companyName": "PT Maju Jaya",
      "name": "Kantor Pusat",
      "code": "KP-01",
      "address": "Jl. Sudirman No. 1, Jakarta",
      "latitude": -6.208763,
      "longitude": 106.845599,
      "radiusMeters": 100,
      "totpPeriod": 30,
      "totpDigits": 6,
      "isActive": true,
      "createdAt": "2026-01-01T08:00:00Z",
      "updatedAt": "2026-03-01T08:00:00Z"
    }
  ]
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |

---

### 2. Get Office by ID
**GET** `/api/v1/offices/{id}`

Ambil detail satu office berdasarkan ID.

**Path Parameter**
| Parameter | Tipe | Keterangan     |
|-----------|------|----------------|
| `id`      | UUID | ID office      |

**Response `200 OK`**
```json
{
  "success": true,
  "timestamp": "2026-03-17T13:00:00Z",
  "data": {
    "id": "uuid",
    "companyId": "uuid",
    "companyName": "PT Maju Jaya",
    "name": "Kantor Pusat",
    "code": "KP-01",
    "address": "Jl. Sudirman No. 1, Jakarta",
    "latitude": -6.208763,
    "longitude": 106.845599,
    "radiusMeters": 100,
    "totpPeriod": 30,
    "totpDigits": 6,
    "isActive": true,
    "createdAt": "2026-01-01T08:00:00Z",
    "updatedAt": "2026-03-01T08:00:00Z"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |
| `404`  | Office tidak ditemukan |

---

### 3. Create Office
**POST** `/api/v1/offices`

Buat office baru.

**Request Body**
```json
{
  "companyId": "uuid",
  "name": "Kantor Pusat",
  "code": "KP-01",
  "address": "Jl. Sudirman No. 1, Jakarta",
  "latitude": -6.208763,
  "longitude": 106.845599,
  "radiusMeters": 100
}
```

> `code` dan `address` bersifat opsional. `radiusMeters` default `50`, min `10`, max `5000`.

**Response `201 Created`**
```json
{
  "success": true,
  "message": "Office berhasil dibuat",
  "timestamp": "2026-03-17T13:00:00Z",
  "data": {
    "id": "uuid",
    "companyId": "uuid",
    "companyName": "PT Maju Jaya",
    "name": "Kantor Pusat",
    "code": "KP-01",
    "address": "Jl. Sudirman No. 1, Jakarta",
    "latitude": -6.208763,
    "longitude": 106.845599,
    "radiusMeters": 100,
    "totpPeriod": 30,
    "totpDigits": 6,
    "isActive": true,
    "createdAt": "2026-03-17T13:00:00Z",
    "updatedAt": "2026-03-17T13:00:00Z"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `400`  | Validasi gagal (field wajib kosong, nilai latitude/longitude/radius di luar range) |
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |
| `404`  | Company tidak ditemukan |

---

### 4. Update Office
**PUT** `/api/v1/offices/{id}`

Update data office.

**Path Parameter**
| Parameter | Tipe | Keterangan |
|-----------|------|------------|
| `id`      | UUID | ID office  |

**Request Body**
```json
{
  "companyId": "uuid",
  "name": "Kantor Pusat Updated",
  "code": "KP-01",
  "address": "Jl. Thamrin No. 5, Jakarta",
  "latitude": -6.195139,
  "longitude": 106.823456,
  "radiusMeters": 150
}
```

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Office berhasil diupdate",
  "timestamp": "2026-03-17T13:00:00Z",
  "data": {
    "id": "uuid",
    "companyId": "uuid",
    "companyName": "PT Maju Jaya",
    "name": "Kantor Pusat Updated",
    "code": "KP-01",
    "address": "Jl. Thamrin No. 5, Jakarta",
    "latitude": -6.195139,
    "longitude": 106.823456,
    "radiusMeters": 150,
    "totpPeriod": 30,
    "totpDigits": 6,
    "isActive": true,
    "createdAt": "2026-01-01T08:00:00Z",
    "updatedAt": "2026-03-17T13:00:00Z"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `400`  | Validasi gagal |
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |
| `404`  | Office tidak ditemukan |

---

### 5. Deactivate Office
**PATCH** `/api/v1/offices/{id}/deactivate`

Nonaktifkan office (set `isActive = false`).

**Path Parameter**
| Parameter | Tipe | Keterangan |
|-----------|------|------------|
| `id`      | UUID | ID office  |

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Office dinonaktifkan",
  "timestamp": "2026-03-17T13:00:00Z",
  "data": null
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |
| `404`  | Office tidak ditemukan |

---

### 6. Activate Office
**PATCH** `/api/v1/offices/{id}/activate`

Aktifkan kembali office (set `isActive = true`).

**Path Parameter**
| Parameter | Tipe | Keterangan |
|-----------|------|------------|
| `id`      | UUID | ID office  |

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Office diaktifkan",
  "timestamp": "2026-03-17T13:00:00Z",
  "data": null
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |
| `404`  | Office tidak ditemukan |

---

### 7. Generate QR Token
**GET** `/api/v1/offices/{id}/qr`

Generate token TOTP saat ini untuk ditampilkan sebagai QR Code di monitor kantor. Bisa diakses oleh `EMPLOYEE`, `ADMIN`, dan `SUPER_ADMIN`.

**Path Parameter**
| Parameter | Tipe | Keterangan |
|-----------|------|------------|
| `id`      | UUID | ID office  |

**Response `200 OK`**
```json
{
  "success": true,
  "timestamp": "2026-03-17T13:00:00Z",
  "data": {
    "officeId": "uuid",
    "officeName": "Kantor Pusat",
    "token": "482910",
    "remainingSeconds": 18,
    "period": 30
  }
}
```

> `token` adalah kode TOTP 6 digit yang valid selama `remainingSeconds` detik. Setelah habis, client perlu request ulang.

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |
| `404`  | Office tidak ditemukan |

---

### 8. Regenerate TOTP Secret
**POST** `/api/v1/offices/{id}/regenerate-secret`

Reset TOTP secret office. Semua QR Code lama langsung tidak valid. Gunakan hanya jika secret bocor.

**Path Parameter**
| Parameter | Tipe | Keterangan |
|-----------|------|------------|
| `id`      | UUID | ID office  |

**Response `200 OK`**
```json
{
  "success": true,
  "message": "TOTP secret berhasil di-regenerate",
  "timestamp": "2026-03-17T13:00:00Z",
  "data": null
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |
| `404`  | Office tidak ditemukan |

---

## Catatan Umum

- Semua response menggunakan wrapper `ApiResponse<T>` dengan field `success`, `message`, `data`, dan `timestamp`.
- Semua endpoint memerlukan `Authorization: Bearer <access_token>`.
- Endpoint `/qr` dapat diakses oleh `EMPLOYEE`, sisanya hanya `ADMIN` dan `SUPER_ADMIN`.
- `radiusMeters` digunakan untuk validasi radius absensi — karyawan harus berada dalam radius ini dari koordinat kantor.
- TOTP token di-refresh setiap `period` detik (default 30 detik).
