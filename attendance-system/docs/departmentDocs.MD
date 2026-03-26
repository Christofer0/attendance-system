# Department API Documentation

Base URL: `/api/v1/departments`

Semua endpoint memerlukan token dan hanya bisa diakses oleh `ADMIN` atau `SUPER_ADMIN`.

**Headers (semua endpoint)**
```
Authorization: Bearer <access_token>
```

---

## Endpoints

### 1. Get All Departments by Company
**GET** `/api/v1/departments?companyId={companyId}`

Ambil semua department berdasarkan company.

**Query Parameter**
| Parameter   | Tipe | Keterangan         |
|-------------|------|--------------------|
| `companyId` | UUID | ID company (wajib) |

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
      "name": "Engineering",
      "code": "ENG",
      "description": "Divisi pengembangan produk",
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

### 2. Get Department by ID
**GET** `/api/v1/departments/{id}`

Ambil detail satu department berdasarkan ID.

**Path Parameter**
| Parameter | Tipe | Keterangan      |
|-----------|------|-----------------|
| `id`      | UUID | ID department   |

**Response `200 OK`**
```json
{
  "success": true,
  "timestamp": "2026-03-17T13:00:00Z",
  "data": {
    "id": "uuid",
    "companyId": "uuid",
    "companyName": "PT Maju Jaya",
    "name": "Engineering",
    "code": "ENG",
    "description": "Divisi pengembangan produk",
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
| `404`  | Department tidak ditemukan |

---

### 3. Create Department
**POST** `/api/v1/departments`

Buat department baru.

**Request Body**
```json
{
  "companyId": "uuid",
  "name": "Engineering",
  "code": "ENG",
  "description": "Divisi pengembangan produk"
}
```

> `code` dan `description` bersifat opsional.

**Response `201 Created`**
```json
{
  "success": true,
  "message": "Department berhasil dibuat",
  "timestamp": "2026-03-17T13:00:00Z",
  "data": {
    "id": "uuid",
    "companyId": "uuid",
    "companyName": "PT Maju Jaya",
    "name": "Engineering",
    "code": "ENG",
    "description": "Divisi pengembangan produk",
    "isActive": true,
    "createdAt": "2026-03-17T13:00:00Z",
    "updatedAt": "2026-03-17T13:00:00Z"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `400`  | Validasi gagal (field wajib kosong, nama melebihi 255 karakter) |
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |
| `404`  | Company tidak ditemukan |

---

### 4. Update Department
**PUT** `/api/v1/departments/{id}`

Update data department.

**Path Parameter**
| Parameter | Tipe | Keterangan    |
|-----------|------|---------------|
| `id`      | UUID | ID department |

**Request Body**
```json
{
  "companyId": "uuid",
  "name": "Engineering Updated",
  "code": "ENG",
  "description": "Divisi pengembangan dan riset produk"
}
```

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Department berhasil diupdate",
  "timestamp": "2026-03-17T13:00:00Z",
  "data": {
    "id": "uuid",
    "companyId": "uuid",
    "companyName": "PT Maju Jaya",
    "name": "Engineering Updated",
    "code": "ENG",
    "description": "Divisi pengembangan dan riset produk",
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
| `404`  | Department tidak ditemukan |

---

### 5. Deactivate Department
**PATCH** `/api/v1/departments/{id}/deactivate`

Nonaktifkan department (set `isActive = false`).

**Path Parameter**
| Parameter | Tipe | Keterangan    |
|-----------|------|---------------|
| `id`      | UUID | ID department |

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Department dinonaktifkan",
  "timestamp": "2026-03-17T13:00:00Z",
  "data": null
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |
| `404`  | Department tidak ditemukan |

---

### 6. Activate Department
**PATCH** `/api/v1/departments/{id}/activate`

Aktifkan kembali department (set `isActive = true`).

**Path Parameter**
| Parameter | Tipe | Keterangan    |
|-----------|------|---------------|
| `id`      | UUID | ID department |

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Department diaktifkan",
  "timestamp": "2026-03-17T13:00:00Z",
  "data": null
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role tidak memiliki akses |
| `404`  | Department tidak ditemukan |

---

## Catatan Umum

- Semua response menggunakan wrapper `ApiResponse<T>` dengan field `success`, `message`, `data`, dan `timestamp`.
- Semua endpoint memerlukan `Authorization: Bearer <access_token>`.
- Semua endpoint hanya bisa diakses oleh `ADMIN` dan `SUPER_ADMIN`.
