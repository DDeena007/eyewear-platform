#!/usr/bin/env bash
set -uo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PIDS="$ROOT/.runtime/pids"

[ -d "$PIDS" ] || { echo "Nothing to stop."; exit 0; }

for name in api-gateway order-service inventory-service catalog-service discovery-server config-server kafka mongodb; do
    pid_file="$PIDS/$name.pid"
    [ -f "$pid_file" ] || continue
    pid=$(cat "$pid_file")
    if kill -0 "$pid" 2>/dev/null; then
        kill "$pid"
        for _ in $(seq 1 20); do
            kill -0 "$pid" 2>/dev/null || break
            sleep 1
        done
        kill -9 "$pid" 2>/dev/null || true
        echo "  stopped $name"
    fi
    rm -f "$pid_file"
done

for jar in api-gateway order-service inventory-service catalog-service discovery-server config-server; do
    pkill -f "$jar-1.0.0.jar" 2>/dev/null && echo "  stopped stray $jar" || true
done
echo "All components stopped."
