# Company API Documentation

Base URL: `/api/v1/companies`

> Semua endpoint di bawah ini hanya bisa diakses oleh **`SUPER_ADMIN`**.

---

## Endpoints

### 1. Get All Companies
**GET** `/api/v1/companies`

Mengambil seluruh daftar perusahaan.

**Headers**
```
Authorization: Bearer <access_token>
```

**Response `200 OK`**
```json
{
  "success": true,
  "timestamp": "2026-03-17T10:00:00Z",
  "data": [
    {
      "id": "uuid",
      "name": "PT Maju Jaya",
      "slug": "pt-maju-jaya",
      "email": "info@ptmajujaya.com",
      "phone": "02112345678",
      "address": "Jl. Sudirman No. 1, Jakarta",
      "logoUrl": "https://example.com/logo.png",
      "isActive": true,
      "createdAt": "2026-01-01T00:00:00Z",
      "updatedAt": "2026-03-17T10:00:00Z"
    }
  ]
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role bukan `SUPER_ADMIN` |

---

### 2. Get Company by ID
**GET** `/api/v1/companies/{id}`

Mengambil detail satu perusahaan berdasarkan ID.

**Headers**
```
Authorization: Bearer <access_token>
```

**Path Variable**
| Parameter | Tipe   | Keterangan |
|-----------|--------|------------|
| `id`      | UUID   | ID perusahaan |

**Response `200 OK`**
```json
{
  "success": true,
  "timestamp": "2026-03-17T10:00:00Z",
  "data": {
    "id": "uuid",
    "name": "PT Maju Jaya",
    "slug": "pt-maju-jaya",
    "email": "info@ptmajujaya.com",
    "phone": "02112345678",
    "address": "Jl. Sudirman No. 1, Jakarta",
    "logoUrl": "https://example.com/logo.png",
    "isActive": true,
    "createdAt": "2026-01-01T00:00:00Z",
    "updatedAt": "2026-03-17T10:00:00Z"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role bukan `SUPER_ADMIN` |
| `404`  | Company dengan ID tersebut tidak ditemukan |

---

### 3. Create Company
**POST** `/api/v1/companies`

Membuat perusahaan baru.

**Headers**
```
Authorization: Bearer <access_token>
```

**Request Body**
```json
{
  "name": "PT Maju Jaya",
  "slug": "pt-maju-jaya",
  "email": "info@ptmajujaya.com",
  "phone": "02112345678",
  "address": "Jl. Sudirman No. 1, Jakarta",
  "logoUrl": "https://example.com/logo.png"
}
```

| Field     | Tipe   | Wajib | Keterangan |
|-----------|--------|-------|------------|
| `name`    | String | ✅    | Nama perusahaan, maks 255 karakter |
| `slug`    | String | ✅    | Slug unik perusahaan, maks 100 karakter |
| `email`   | String | ❌    | Format email valid |
| `phone`   | String | ❌    | Nomor telepon, maks 30 karakter |
| `address` | String | ❌    | Alamat perusahaan |
| `logoUrl` | String | ❌    | URL logo perusahaan |

**Response `201 Created`**
```json
{
  "success": true,
  "message": "Company berhasil dibuat",
  "timestamp": "2026-03-17T10:00:00Z",
  "data": {
    "id": "uuid",
    "name": "PT Maju Jaya",
    "slug": "pt-maju-jaya",
    "email": "info@ptmajujaya.com",
    "phone": "02112345678",
    "address": "Jl. Sudirman No. 1, Jakarta",
    "logoUrl": "https://example.com/logo.png",
    "isActive": true,
    "createdAt": "2026-03-17T10:00:00Z",
    "updatedAt": "2026-03-17T10:00:00Z"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `400`  | Validasi gagal (name/slug kosong, format email salah) |
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role bukan `SUPER_ADMIN` |
| `409`  | Slug sudah digunakan perusahaan lain |

---

### 4. Update Company
**PUT** `/api/v1/companies/{id}`

Memperbarui data perusahaan.

**Headers**
```
Authorization: Bearer <access_token>
```

**Path Variable**
| Parameter | Tipe | Keterangan |
|-----------|------|------------|
| `id`      | UUID | ID perusahaan |

**Request Body**
```json
{
  "name": "PT Maju Jaya Updated",
  "slug": "pt-maju-jaya",
  "email": "baru@ptmajujaya.com",
  "phone": "02198765432",
  "address": "Jl. Thamrin No. 5, Jakarta",
  "logoUrl": "https://example.com/logo-baru.png"
}
```

> Struktur request body sama dengan endpoint Create.

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Company berhasil diupdate",
  "timestamp": "2026-03-17T10:00:00Z",
  "data": {
    "id": "uuid",
    "name": "PT Maju Jaya Updated",
    "slug": "pt-maju-jaya",
    "email": "baru@ptmajujaya.com",
    "phone": "02198765432",
    "address": "Jl. Thamrin No. 5, Jakarta",
    "logoUrl": "https://example.com/logo-baru.png",
    "isActive": true,
    "createdAt": "2026-01-01T00:00:00Z",
    "updatedAt": "2026-03-17T10:00:00Z"
  }
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `400`  | Validasi gagal |
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role bukan `SUPER_ADMIN` |
| `404`  | Company dengan ID tersebut tidak ditemukan |
| `409`  | Slug sudah digunakan perusahaan lain |

---

### 5. Deactivate Company
**PATCH** `/api/v1/companies/{id}/deactivate`

Menonaktifkan perusahaan (set `isActive = false`).

**Headers**
```
Authorization: Bearer <access_token>
```

**Path Variable**
| Parameter | Tipe | Keterangan |
|-----------|------|------------|
| `id`      | UUID | ID perusahaan |

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Company dinonaktifkan",
  "timestamp": "2026-03-17T10:00:00Z",
  "data": null
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role bukan `SUPER_ADMIN` |
| `404`  | Company dengan ID tersebut tidak ditemukan |

---

### 6. Activate Company
**PATCH** `/api/v1/companies/{id}/activate`

Mengaktifkan kembali perusahaan (set `isActive = true`).

**Headers**
```
Authorization: Bearer <access_token>
```

**Path Variable**
| Parameter | Tipe | Keterangan |
|-----------|------|------------|
| `id`      | UUID | ID perusahaan |

**Response `200 OK`**
```json
{
  "success": true,
  "message": "Company diaktifkan",
  "timestamp": "2026-03-17T10:00:00Z",
  "data": null
}
```

**Error Responses**
| Status | Kondisi |
|--------|---------|
| `401`  | Token tidak valid atau tidak ada |
| `403`  | Role bukan `SUPER_ADMIN` |
| `404`  | Company dengan ID tersebut tidak ditemukan |

---

## Catatan Umum

- Semua endpoint memerlukan token `SUPER_ADMIN`.
- Semua response menggunakan wrapper `ApiResponse<T>` dengan field `success`, `message`, `data`, dan `timestamp`.
- `slug` bersifat unik di seluruh sistem dan digunakan sebagai identifier tenant saat login.
- Perusahaan yang dinonaktifkan tidak bisa digunakan untuk login oleh karyawannya.
