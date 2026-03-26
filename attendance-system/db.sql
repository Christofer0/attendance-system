-- ============================================================
--  QR CODE ATTENDANCE SYSTEM — PostgreSQL Database Schema
--  Version    : 1.0.0
--  Description: Schema lengkap sistem absensi digital berbasis
--               QR Code dengan TOTP, device binding, multi-kantor,
--               leave management, audit log, dan laporan absensi.
-- ============================================================

-- Enable useful extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================
-- ENUM TYPES
-- ============================================================

CREATE TYPE user_role AS ENUM ('super_admin', 'admin', 'employee');

CREATE TYPE attendance_status AS ENUM ('V', 'A', 'S', 'I', 'C');
-- V = Valid (≥8 jam kerja)
-- A = Alfa / Tidak Hadir
-- S = Sakit
-- I = Izin
-- C = Cuti

CREATE TYPE scan_type AS ENUM ('check_in', 'check_out');

CREATE TYPE validation_status AS ENUM ('success', 'failed_token', 'failed_location', 'failed_device', 'failed_schedule');

CREATE TYPE leave_type AS ENUM ('S', 'I', 'C');
-- S = Sakit, I = Izin, C = Cuti

CREATE TYPE leave_status AS ENUM ('pending', 'approved', 'rejected');

CREATE TYPE device_status AS ENUM ('active', 'revoked');

-- ============================================================
-- 1. COMPANIES
--    Tabel utama perusahaan. Dirancang multi-tenant-ready
--    (company_id ada di hampir semua tabel) sehingga mudah
--    dikembangkan menjadi SaaS di masa mendatang.
-- ============================================================

CREATE TABLE companies (
    id            UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name          VARCHAR(255)        NOT NULL,
    slug          VARCHAR(100) UNIQUE NOT NULL,   -- e.g. "pt-maju-jaya"
    email         VARCHAR(255),
    phone         VARCHAR(30),
    address       TEXT,
    logo_url      TEXT,
    is_active     BOOLEAN             NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ         NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ         NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE companies IS 'Data perusahaan. Multi-tenant-ready.';

-- ============================================================
-- 2. OFFICE LOCATIONS
--    Setiap kantor milik satu perusahaan.
--    Menyimpan koordinat GPS, radius validasi, dan TOTP secret
--    (secret key unik per kantor sesuai keputusan desain).
-- ============================================================

CREATE TABLE office_locations (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    company_id      UUID         NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    name            VARCHAR(255) NOT NULL,                 -- e.g. "Kantor Pusat Jakarta"
    code            VARCHAR(50),                           -- kode kantor opsional
    address         TEXT,
    latitude        NUMERIC(10, 7) NOT NULL,
    longitude       NUMERIC(10, 7) NOT NULL,
    radius_meters   INTEGER      NOT NULL DEFAULT 50,      -- radius area absensi (meter)
    totp_secret     VARCHAR(255) NOT NULL,                 -- base32 secret untuk TOTP per kantor
    totp_period     INTEGER      NOT NULL DEFAULT 30,      -- periode refresh QR (detik)
    totp_digits     INTEGER      NOT NULL DEFAULT 6,
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

COMMENT ON COLUMN office_locations.totp_secret  IS 'Secret key TOTP base32, unik per kantor. WAJIB dienkripsi di level aplikasi sebelum disimpan.';
COMMENT ON COLUMN office_locations.radius_meters IS 'Radius maksimum (meter) agar absensi dianggap valid secara lokasi.';

-- ============================================================
-- 3. DEPARTMENTS
--    Departemen dalam perusahaan.
-- ============================================================

CREATE TABLE departments (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    company_id  UUID         NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    code        VARCHAR(50),
    description TEXT,
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    UNIQUE (company_id, code)
);

-- ============================================================
-- 4. WORK SCHEDULES
--    Aturan jam kerja (bisa dikembangkan ke multi-shift).
--    Untuk kebutuhan saat ini: masuk 08:00–09:00, pulang +9 jam.
-- ============================================================

CREATE TABLE work_schedules (
    id                    UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    company_id            UUID        NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    name                  VARCHAR(100) NOT NULL,           -- e.g. "Jadwal Reguler"
    check_in_start        TIME        NOT NULL DEFAULT '08:00:00',  -- batas awal check-in
    check_in_end          TIME        NOT NULL DEFAULT '09:00:00',  -- batas akhir check-in (toleransi)
    work_duration_hours   NUMERIC(4,2) NOT NULL DEFAULT 8,          -- jam kerja efektif
    break_duration_hours  NUMERIC(4,2) NOT NULL DEFAULT 1,          -- jam istirahat
    -- total_duration = work_duration_hours + break_duration_hours
    -- check_out minimal = check_in_time + total_duration
    is_default            BOOLEAN     NOT NULL DEFAULT FALSE,
    is_active             BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

COMMENT ON COLUMN work_schedules.check_in_end   IS 'Batas akhir check-in agar tidak dianggap terlambat. Default 09:00.';
COMMENT ON COLUMN work_schedules.work_duration_hours  IS 'Jam kerja efektif. Default 8 jam.';
COMMENT ON COLUMN work_schedules.break_duration_hours IS 'Jam istirahat wajib. Default 1 jam. Total durasi = work + break.';

-- ============================================================
-- 5. USERS
--    Akun autentikasi. Dipisah dari data karyawan.
-- ============================================================

CREATE TABLE users (
    id                UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    company_id        UUID         NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    email             VARCHAR(255) NOT NULL,
    password_hash     TEXT         NOT NULL,               -- bcrypt / argon2
    role              user_role    NOT NULL DEFAULT 'employee',
    is_active         BOOLEAN      NOT NULL DEFAULT TRUE,
    last_login_at     TIMESTAMPTZ,
    password_reset_token        TEXT,
    password_reset_token_exp    TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    UNIQUE (company_id, email)
);

COMMENT ON COLUMN users.password_hash IS 'Hash password. Gunakan bcrypt min cost 12 atau argon2id.';

-- ============================================================
-- 6. EMPLOYEES
--    Profil karyawan, berelasi ke users dan departments.
-- ============================================================

CREATE TABLE employees (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id             UUID         NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    company_id          UUID         NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    department_id       UUID         REFERENCES departments(id) ON DELETE SET NULL,
    work_schedule_id    UUID         REFERENCES work_schedules(id) ON DELETE SET NULL,
    employee_number     VARCHAR(50)  NOT NULL,              -- nomor induk karyawan (NIK)
    full_name           VARCHAR(255) NOT NULL,
    position            VARCHAR(255),
    phone               VARCHAR(30),
    join_date           DATE,
    profile_photo_url   TEXT,
    is_active           BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    UNIQUE (company_id, employee_number)
);

COMMENT ON COLUMN employees.work_schedule_id IS 'Jadwal kerja karyawan. Jika NULL, gunakan work_schedule default perusahaan.';

-- ============================================================
-- 7. EMPLOYEE OFFICE ASSIGNMENTS
--    Junction table: satu karyawan bisa di banyak kantor.
--    primary_office = kantor utama (untuk laporan & default validasi).
-- ============================================================

CREATE TABLE employee_office_assignments (
    id                UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id       UUID        NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    office_location_id UUID       NOT NULL REFERENCES office_locations(id) ON DELETE CASCADE,
    is_primary        BOOLEAN     NOT NULL DEFAULT FALSE,
    assigned_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    unassigned_at     TIMESTAMPTZ,                          -- NULL = masih aktif

    UNIQUE (employee_id, office_location_id)
);

COMMENT ON COLUMN employee_office_assignments.is_primary IS 'Kantor utama karyawan. Hanya boleh satu yang TRUE per karyawan pada satu waktu (enforced di application layer).';

-- ============================================================
-- 8. DEVICES
--    Device binding: satu akun = satu perangkat aktif.
--    Riwayat perangkat lama tetap tersimpan (status = revoked).
-- ============================================================

CREATE TABLE devices (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id     UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    device_id       VARCHAR(255) NOT NULL,                  -- unique ID dari perangkat (ANDROID_ID / IDFV)
    device_name     VARCHAR(255),                           -- e.g. "Samsung Galaxy A54"
    platform        VARCHAR(50),                            -- 'android' | 'ios'
    os_version      VARCHAR(50),
    app_version     VARCHAR(50),
    fcm_token       TEXT,                                   -- untuk push notification (opsional)
    status          device_status NOT NULL DEFAULT 'active',
    revoked_at      TIMESTAMPTZ,
    revoked_by      UUID         REFERENCES users(id),      -- NULL = self-service, UUID = admin
    revoke_reason   TEXT,
    registered_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    last_seen_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE  devices      IS 'Device binding per karyawan. Hanya satu device berstatus active per employee.';
COMMENT ON COLUMN devices.revoked_by IS 'NULL = karyawan sendiri yang reset; diisi UUID = admin yang merevoke.';

-- ============================================================
-- 9. ATTENDANCE
--    Rekap absensi harian per karyawan.
--    Check-out bisa lebih dari sekali; check_out_time selalu
--    diupdate ke yang terakhir. total_work_hours dihitung ulang
--    setiap kali ada check-out baru.
-- ============================================================

CREATE TABLE attendance (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id         UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    office_location_id  UUID         REFERENCES office_locations(id) ON DELETE SET NULL,
    attendance_date     DATE         NOT NULL,
    check_in_time       TIMESTAMPTZ,
    check_out_time      TIMESTAMPTZ,                        -- selalu diupdate ke check-out TERAKHIR
    total_work_hours    NUMERIC(5,2),                       -- dihitung: (check_out - check_in) - break, dalam jam
    status              attendance_status NOT NULL DEFAULT 'A',
    -- Status dihitung otomatis:
    -- V jika total_work_hours >= work_duration_hours
    -- A jika tidak ada check-in dan tidak ada leave yang approved
    -- S / I / C jika ada leave_request approved untuk tanggal ini
    notes               TEXT,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    UNIQUE (employee_id, attendance_date)
);

COMMENT ON COLUMN attendance.check_out_time   IS 'Selalu di-UPDATE ke waktu check-out terbaru (bukan insert baru).';
COMMENT ON COLUMN attendance.total_work_hours IS 'Dihitung di application layer: (check_out - check_in) dikurangi break_duration_hours, lalu disimpan di sini.';
COMMENT ON COLUMN attendance.status           IS 'V=Valid(≥8jam), A=Alfa, S=Sakit, I=Izin, C=Cuti. Dihitung ulang setiap ada perubahan.';

-- ============================================================
-- 10. ATTENDANCE LOGS
--     Audit trail setiap scan QR Code (check-in maupun check-out).
--     Tidak pernah dihapus / diupdate — append only.
-- ============================================================

CREATE TABLE attendance_logs (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    attendance_id       UUID         REFERENCES attendance(id) ON DELETE SET NULL,
    employee_id         UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    office_location_id  UUID         REFERENCES office_locations(id) ON DELETE SET NULL,
    device_id           UUID         REFERENCES devices(id) ON DELETE SET NULL,
    scan_type           scan_type    NOT NULL,              -- 'check_in' | 'check_out'
    scanned_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    token_submitted     VARCHAR(20)  NOT NULL,              -- token TOTP yang dikirim dari HP
    scan_latitude       NUMERIC(10, 7),
    scan_longitude      NUMERIC(10, 7),
    distance_meters     NUMERIC(8, 2),                      -- jarak dihitung server (meter)
    validation_status   validation_status NOT NULL,
    failure_reason      TEXT,                               -- detail jika gagal
    ip_address          INET,
    user_agent          TEXT,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE  attendance_logs              IS 'Audit log setiap scan. Append-only, tidak boleh diupdate/delete.';
COMMENT ON COLUMN attendance_logs.token_submitted IS 'Token TOTP yang dikirim device. Disimpan untuk audit, bukan untuk re-validasi.';
COMMENT ON COLUMN attendance_logs.distance_meters IS 'Jarak antara GPS karyawan dan koordinat kantor, dihitung server dengan Haversine formula.';

-- ============================================================
-- 11. LEAVE REQUESTS
--     Pengajuan S/I/C dari karyawan lewat mobile app.
--     Setelah di-approve admin, tabel attendance akan diupdate
--     statusnya ke S/I/C untuk tanggal yang bersangkutan.
-- ============================================================

CREATE TABLE leave_requests (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id     UUID         NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    leave_type      leave_type   NOT NULL,                  -- 'S' | 'I' | 'C'
    start_date      DATE         NOT NULL,
    end_date        DATE         NOT NULL,
    reason          TEXT,
    attachment_url  TEXT,                                   -- foto surat dokter / surat izin
    status          leave_status NOT NULL DEFAULT 'pending',
    reviewed_by     UUID         REFERENCES users(id),      -- admin yang approve/reject
    reviewed_at     TIMESTAMPTZ,
    review_notes    TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_leave_dates CHECK (end_date >= start_date)
);

COMMENT ON TABLE  leave_requests             IS 'Pengajuan izin/sakit/cuti dari karyawan. Setelah approved, trigger update attendance.status.';
COMMENT ON COLUMN leave_requests.reviewed_by IS 'Admin yang memproses pengajuan.';

-- ============================================================
-- 12. ATTENDANCE REPORTS (MATERIALIZED — OPSIONAL)
--     Tabel ini OPSIONAL. Bisa digunakan sebagai cache laporan
--     bulanan agar query laporan lebih cepat tanpa harus
--     agregasi ulang setiap download.
--     Alternatif: generate langsung dari tabel attendance saat
--     admin download (query + export di application layer).
-- ============================================================

-- (Tidak dibuat sebagai tabel fisik — cukup query di application layer)
-- Lihat komentar di bagian VIEW di bawah.

-- ============================================================
-- INDEXES
-- Dibuat berdasarkan pola query yang paling umum:
-- - filter by company, employee, date range
-- - join attendance ↔ employees ↔ office_locations
-- ============================================================

-- companies
CREATE INDEX idx_companies_slug         ON companies(slug);

-- office_locations
CREATE INDEX idx_office_company         ON office_locations(company_id);

-- departments
CREATE INDEX idx_dept_company           ON departments(company_id);

-- users
CREATE INDEX idx_users_company_email    ON users(company_id, email);
CREATE INDEX idx_users_role             ON users(role);

-- employees
CREATE INDEX idx_emp_company            ON employees(company_id);
CREATE INDEX idx_emp_department         ON employees(department_id);
CREATE INDEX idx_emp_user               ON employees(user_id);
CREATE INDEX idx_emp_schedule           ON employees(work_schedule_id);

-- employee_office_assignments
CREATE INDEX idx_eoa_employee           ON employee_office_assignments(employee_id);
CREATE INDEX idx_eoa_office             ON employee_office_assignments(office_location_id);
CREATE INDEX idx_eoa_primary            ON employee_office_assignments(employee_id) WHERE is_primary = TRUE;

-- devices
CREATE INDEX idx_devices_employee       ON devices(employee_id);
CREATE INDEX idx_devices_device_id      ON devices(device_id);
CREATE INDEX idx_devices_active         ON devices(employee_id) WHERE status = 'active';

-- attendance — paling sering diquery untuk laporan
CREATE INDEX idx_att_employee_date      ON attendance(employee_id, attendance_date DESC);
CREATE INDEX idx_att_date               ON attendance(attendance_date DESC);
CREATE INDEX idx_att_office             ON attendance(office_location_id);
CREATE INDEX idx_att_status             ON attendance(status);

-- attendance_logs — audit & investigasi
CREATE INDEX idx_alog_employee          ON attendance_logs(employee_id, scanned_at DESC);
CREATE INDEX idx_alog_attendance        ON attendance_logs(attendance_id);
CREATE INDEX idx_alog_scan_type         ON attendance_logs(scan_type, scanned_at DESC);
CREATE INDEX idx_alog_validation        ON attendance_logs(validation_status);

-- leave_requests
CREATE INDEX idx_leave_employee         ON leave_requests(employee_id, start_date DESC);
CREATE INDEX idx_leave_status           ON leave_requests(status);
CREATE INDEX idx_leave_dates            ON leave_requests(start_date, end_date);

-- ============================================================
-- VIEWS
-- ============================================================

-- View: status absensi karyawan hari ini (untuk dashboard admin)
CREATE OR REPLACE VIEW v_today_attendance AS
SELECT
    e.id                    AS employee_id,
    e.employee_number,
    e.full_name,
    d.name                  AS department_name,
    ol.name                 AS office_name,
    a.attendance_date,
    a.check_in_time,
    a.check_out_time,
    a.total_work_hours,
    a.status,
    ws.work_duration_hours,
    ws.check_in_start,
    ws.check_in_end
FROM employees e
LEFT JOIN departments          d   ON e.department_id  = d.id
LEFT JOIN work_schedules       ws  ON e.work_schedule_id = ws.id
LEFT JOIN employee_office_assignments eoa
    ON e.id = eoa.employee_id AND eoa.is_primary = TRUE AND eoa.unassigned_at IS NULL
LEFT JOIN office_locations     ol  ON eoa.office_location_id = ol.id
LEFT JOIN attendance           a   ON e.id = a.employee_id
    AND a.attendance_date = CURRENT_DATE
WHERE e.is_active = TRUE;

COMMENT ON VIEW v_today_attendance IS 'Ringkasan absensi hari ini per karyawan untuk dashboard admin.';

-- View: rekap absensi bulanan (dasar untuk generate laporan CSV/Excel)
CREATE OR REPLACE VIEW v_monthly_attendance_summary AS
SELECT
    e.id                    AS employee_id,
    e.employee_number,
    e.full_name,
    d.name                  AS department_name,
    DATE_TRUNC('month', a.attendance_date) AS month,
    COUNT(*) FILTER (WHERE a.status = 'V') AS total_v,
    COUNT(*) FILTER (WHERE a.status = 'A') AS total_a,
    COUNT(*) FILTER (WHERE a.status = 'S') AS total_s,
    COUNT(*) FILTER (WHERE a.status = 'I') AS total_i,
    COUNT(*) FILTER (WHERE a.status = 'C') AS total_c,
    ROUND(SUM(a.total_work_hours), 2)       AS total_work_hours
FROM employees e
LEFT JOIN departments d ON e.department_id = d.id
LEFT JOIN attendance  a ON e.id = a.employee_id
GROUP BY e.id, e.employee_number, e.full_name, d.name, DATE_TRUNC('month', a.attendance_date);

COMMENT ON VIEW v_monthly_attendance_summary IS 'Rekap absensi per karyawan per bulan. Digunakan sebagai dasar export laporan.';

-- ============================================================
-- FUNCTIONS & TRIGGERS
-- ============================================================

-- Trigger: auto-update updated_at
CREATE OR REPLACE FUNCTION fn_set_updated_at()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$;

-- Terapkan trigger updated_at ke semua tabel yang relevan
DO $$
DECLARE
    t TEXT;
BEGIN
    FOREACH t IN ARRAY ARRAY[
        'companies', 'office_locations', 'departments', 'work_schedules',
        'users', 'employees', 'devices', 'attendance', 'leave_requests'
    ] LOOP
        EXECUTE FORMAT(
            'CREATE TRIGGER trg_%s_updated_at
             BEFORE UPDATE ON %I
             FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();',
            t, t
        );
    END LOOP;
END;
$$;

-- ============================================================
-- Function: Hitung total_work_hours dan update status attendance
-- Dipanggil dari application layer setiap ada check-out baru.
-- ============================================================
CREATE OR REPLACE FUNCTION fn_recalculate_attendance(p_attendance_id UUID)
RETURNS VOID LANGUAGE plpgsql AS $$
DECLARE
    v_att         attendance%ROWTYPE;
    v_schedule    work_schedules%ROWTYPE;
    v_emp         employees%ROWTYPE;
    v_work_hours  NUMERIC(5,2);
    v_new_status  attendance_status;
BEGIN
    SELECT * INTO v_att  FROM attendance  WHERE id = p_attendance_id;
    SELECT * INTO v_emp  FROM employees   WHERE id = v_att.employee_id;

    -- Ambil jadwal kerja; fallback ke default perusahaan jika NULL
    SELECT * INTO v_schedule
    FROM work_schedules
    WHERE id = COALESCE(
        v_emp.work_schedule_id,
        (SELECT id FROM work_schedules
         WHERE company_id = v_emp.company_id AND is_default = TRUE LIMIT 1)
    );

    -- Hitung jam kerja efektif (total durasi - jam istirahat)
    IF v_att.check_in_time IS NOT NULL AND v_att.check_out_time IS NOT NULL THEN
        v_work_hours := EXTRACT(EPOCH FROM (v_att.check_out_time - v_att.check_in_time)) / 3600.0
                        - COALESCE(v_schedule.break_duration_hours, 1);
        v_work_hours := GREATEST(v_work_hours, 0);
    ELSE
        v_work_hours := 0;
    END IF;

    -- Tentukan status
    IF v_work_hours >= COALESCE(v_schedule.work_duration_hours, 8) THEN
        v_new_status := 'V';
    ELSIF v_att.status IN ('S', 'I', 'C') THEN
        v_new_status := v_att.status;   -- jaga status leave yang sudah diset
    ELSE
        v_new_status := 'A';
    END IF;

    UPDATE attendance
    SET total_work_hours = v_work_hours,
        status           = v_new_status
    WHERE id = p_attendance_id;
END;
$$;

COMMENT ON FUNCTION fn_recalculate_attendance IS
'Hitung ulang total_work_hours dan status (V/A) untuk satu record attendance.
 Panggil setiap kali ada check-out baru atau koreksi data.';

-- ============================================================
-- Function: Sync status attendance setelah leave_request approved
-- ============================================================
CREATE OR REPLACE FUNCTION fn_sync_leave_to_attendance(p_leave_request_id UUID)
RETURNS VOID LANGUAGE plpgsql AS $$
DECLARE
    v_leave   leave_requests%ROWTYPE;
    v_date    DATE;
BEGIN
    SELECT * INTO v_leave FROM leave_requests WHERE id = p_leave_request_id;

    IF v_leave.status <> 'approved' THEN
        RETURN;
    END IF;

    -- Loop semua tanggal dalam rentang leave
    FOR v_date IN
        SELECT generate_series(v_leave.start_date, v_leave.end_date, '1 day'::INTERVAL)::DATE
    LOOP
        INSERT INTO attendance (employee_id, attendance_date, status)
        VALUES (v_leave.employee_id, v_date, v_leave.leave_type)
        ON CONFLICT (employee_id, attendance_date)
        DO UPDATE SET status = EXCLUDED.status, updated_at = NOW();
    END LOOP;
END;
$$;

COMMENT ON FUNCTION fn_sync_leave_to_attendance IS
'Setelah leave_request di-approve, update/insert attendance.status = S/I/C
 untuk setiap tanggal dalam rentang cuti/izin/sakit.';

-- ============================================================
-- SEED DATA — Data awal untuk development / testing
-- ============================================================

-- Perusahaan contoh
INSERT INTO companies (id, name, slug, email)
VALUES (
    'a0000000-0000-0000-0000-000000000001',
    'PT Maju Jaya Abadi',
    'pt-maju-jaya',
    'admin@majujaya.co.id'
);

-- Jadwal kerja default
INSERT INTO work_schedules (id, company_id, name, check_in_start, check_in_end,
                             work_duration_hours, break_duration_hours, is_default)
VALUES (
    'b0000000-0000-0000-0000-000000000001',
    'a0000000-0000-0000-0000-000000000001',
    'Jadwal Reguler',
    '08:00:00', '09:00:00',
    8, 1,
    TRUE
);

-- Kantor contoh (totp_secret adalah placeholder — ganti dengan secret nyata yang dienkripsi)
INSERT INTO office_locations (id, company_id, name, latitude, longitude, radius_meters, totp_secret)
VALUES (
    'c0000000-0000-0000-0000-000000000001',
    'a0000000-0000-0000-0000-000000000001',
    'Kantor Pusat Jakarta',
    -6.2087634, 106.8455653,
    50,
    'JBSWY3DPEHPK3PXP'  -- GANTI dengan secret terenkripsi di production!
);

-- Departemen contoh
INSERT INTO departments (id, company_id, name, code)
VALUES
    ('d0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Engineering',  'ENG'),
    ('d0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-000000000001', 'Human Resources', 'HR'),
    ('d0000000-0000-0000-0000-000000000003', 'a0000000-0000-0000-0000-000000000001', 'Finance',      'FIN');

-- ============================================================
-- CATATAN KEAMANAN
-- ============================================================
-- 1. totp_secret di tabel office_locations WAJIB dienkripsi
--    menggunakan AES-256 di application layer sebelum disimpan.
--    Jangan simpan plaintext secret di database.
--
-- 2. password_hash di tabel users WAJIB menggunakan bcrypt
--    (min cost 12) atau argon2id.
--
-- 3. Tabel attendance_logs adalah append-only. Pertimbangkan
--    Row Level Security (RLS) di PostgreSQL untuk mencegah
--    UPDATE/DELETE oleh role aplikasi.
--
-- 4. Untuk production multi-tenant di masa depan, aktifkan
--    RLS dengan filter company_id di setiap tabel utama.
-- ============================================================

-- ============================================================
-- END OF SCHEMA
-- ============================================================