#!/usr/bin/env bash
# up.sh - Levanta PostgreSQL + Adminer con Docker Compose y ejecuta mvn test.
# Compatible con Bash (ejecutar con ./up.sh o bash up.sh).
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$PROJECT_DIR"

# Detectar binario de Docker Compose disponible
if docker compose version >/dev/null 2>&1; then
    COMPOSE=(docker compose)
elif command -v docker-compose >/dev/null 2>&1; then
    COMPOSE=(docker-compose)
else
    echo "Error: no se encontró 'docker compose' ni 'docker-compose'." >&2
    exit 1
fi

echo "==> Asegurando permisos en el volumen persistente ./postgres_data"
mkdir -p ./postgres_data
# El contenedor de PostgreSQL escribe como uid 999. Con bind mounts no siempre
# somos dueños del directorio, así que no fallamos si no podemos cambiar permisos.
chmod 777 ./postgres_data 2>/dev/null || true

echo "==> Levantando servicios con Docker Compose..."
"${COMPOSE[@]}" up -d

echo "==> Esperando a que el healthcheck de PostgreSQL pase a healthy..."
DB_CONTAINER=$("${COMPOSE[@]}" ps -q db)
if [ -z "$DB_CONTAINER" ]; then
    echo "Error: no se encontró el servicio 'db'." >&2
    "${COMPOSE[@]}" ps
    exit 1
fi

HEALTHY=false
for i in $(seq 1 60); do
    STATUS=$(docker inspect \
        --format='{{if .State.Health}}{{.State.Health.Status}}{{else}}sin-healthcheck{{end}}' \
        "$DB_CONTAINER" 2>/dev/null || echo "desconocido")
    echo "   [$i/60] estado de db: $STATUS"
    if [ "$STATUS" = "healthy" ]; then
        HEALTHY=true
        break
    fi
    sleep 2
done

if [ "$HEALTHY" != "true" ]; then
    echo "Error: PostgreSQL no alcanzó el estado healthy." >&2
    docker inspect --format='{{.State.Health}}' "$DB_CONTAINER" || true
    "${COMPOSE[@]}" logs db --tail=50 || true
    exit 1
fi

echo "==> PostgreSQL está listo. Ejecutando mvn test..."
mvn test
