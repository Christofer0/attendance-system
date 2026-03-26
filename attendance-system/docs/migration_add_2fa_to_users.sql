-- Migration: Hapus kolom 2FA dari tabel users
ALTER TABLE users
    DROP COLUMN IF EXISTS two_factor_secret,
    DROP COLUMN IF EXISTS is_2fa_verified;
