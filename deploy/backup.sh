#!/usr/bin/env bash
# Daily database backup: writes backups/portfolio-YYYY-MM-DD_HHMM.sql.gz and keeps the last 14 days.
# Schedule with cron (see README.md). Restore instructions are in README.md.
set -euo pipefail
cd "$(dirname "$0")"

mkdir -p backups
file="backups/portfolio-$(date +%Y-%m-%d_%H%M).sql.gz"
docker compose -f docker-compose.prod.yml --env-file .env exec -T postgres \
  pg_dump -U portfolio_user --clean --if-exists portfolio_db | gzip > "$file"
find backups -name 'portfolio-*.sql.gz' -mtime +14 -delete
echo "Backup written: $file ($(du -h "$file" | cut -f1))"
