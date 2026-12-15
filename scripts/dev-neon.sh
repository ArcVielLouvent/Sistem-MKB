#!/usr/bin/env bash
# Menjalankan backend ke database Neon tanpa ada secret yang disalin antar laptop.
# Cara kerja: login ke Neon lewat browser (OAuth) sekali, lalu kredensial diambil on-demand oleh neonctl
# dan hanya dipasang sebagai environment variable proses ini. Tidak ada file/secret yang disimpan di repo.
# Syarat: Node.js (untuk npx), JDK 21, Maven, dan akun Neon kamu sudah diundang ke project (lihat docs/DATABASE.md).
set -euo pipefail

PROJECT_ID="${NEON_PROJECT_ID:-fancy-haze-36499301}"
DATABASE="${NEON_DATABASE:-neondb}"
BRANCH="${NEON_BRANCH:-}"   # kosong = branch default

command -v npx >/dev/null 2>&1 || { echo "Butuh Node.js (npx) untuk neonctl." >&2; exit 1; }
NEONCTL=(npx --yes neonctl@latest)

if ! "${NEONCTL[@]}" me >/dev/null 2>&1; then
  echo "Belum login Neon. Browser akan terbuka untuk login..."
  "${NEONCTL[@]}" auth
fi

ARGS=(connection-string --project-id "$PROJECT_ID" --database-name "$DATABASE" --pooled)
if [ -n "$BRANCH" ]; then ARGS=(connection-string "$BRANCH" --project-id "$PROJECT_ID" --database-name "$DATABASE" --pooled); fi
URI="$("${NEONCTL[@]}" "${ARGS[@]}")"

# postgresql://user:pass@host/db?params  ->  JDBC + username + password terpisah
if [[ ! "$URI" =~ ^postgres(ql)?://([^:]+):([^@]+)@([^/]+)/([^?]+) ]]; then
  echo "Format connection string tidak dikenali." >&2
  exit 1
fi
export DATABASE_USERNAME="${BASH_REMATCH[2]}"
export DATABASE_PASSWORD="${BASH_REMATCH[3]}"
export DATABASE_URL="jdbc:postgresql://${BASH_REMATCH[4]}/${BASH_REMATCH[5]}?sslmode=require"
export SPRING_PROFILES_ACTIVE=postgres

cd "$(dirname "$0")/../backend"
exec mvn -B spring-boot:run
