#!/usr/bin/env bash
# Deploys the latest code from GitHub: pull, rebuild changed images, restart changed containers.
# Run on the server from the deploy/ folder:  ./deploy.sh
set -euo pipefail
cd "$(dirname "$0")"

git pull --ff-only
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
docker image prune -f > /dev/null   # remove old image layers so the disk doesn't fill up
docker compose -f docker-compose.prod.yml --env-file .env ps
