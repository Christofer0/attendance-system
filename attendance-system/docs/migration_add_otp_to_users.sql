-- Migration: Tambah kolom OTP per-user ke tabel users
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS otp_secret  TEXT,
    ADD COLUMN IF NOT EXISTS otp_enabled BOOLEAN NOT NULL DEFAULT FALSE;
