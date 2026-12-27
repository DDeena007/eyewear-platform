#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
RUNTIME="$ROOT/.runtime"
LOGS="$RUNTIME/logs"
PIDS="$RUNTIME/pids"
KAFKA_VERSION="4.2.1"
KAFKA_HOME="$RUNTIME/kafka_2.13-$KAFKA_VERSION"

mkdir -p "$LOGS" "$PIDS" "$RUNTIME/data" "$RUNTIME/mongo"

wait_for_port() {
    local name=$1 port=$2
    for _ in $(seq 1 90); do
        if nc -z localhost "$port" 2>/dev/null; then
            echo "  [ok] $name on :$port"
            return 0
        fi
        sleep 1
    done
    echo "  [fail] $name did not open :$port. See $LOGS/$name.log"
    exit 1
}

wait_for_health() {
    local name=$1 port=$2
    for _ in $(seq 1 120); do
        if curl -sf "http://localhost:$port/actuator/health" | grep -q '"UP"'; then
            echo "  [ok] $name healthy on :$port"
            return 0
        fi
        sleep 1
    done
    echo "  [fail] $name not healthy on :$port. See $LOGS/$name.log"
    exit 1
}

check_port_free() {
    if nc -z localhost "$2" 2>/dev/null; then
        echo "Port $2 needed by $1 is already in use. Run scripts/stop.sh or free the port."
        exit 1
    fi
}

echo "==> Checking prerequisites"
command -v java >/dev/null || { echo "Java 17+ is required"; exit 1; }
command -v mvn >/dev/null || { echo "Maven is required"; exit 1; }
command -v mongod >/dev/null || { echo "MongoDB is required (brew install mongodb-community)"; exit 1; }
for entry in mongodb:27017 kafka:9092 config-server:8888 discovery-server:8761 catalog-service:8081 inventory-service:8082 order-service:8083 api-gateway:8080; do
    check_port_free "${entry%%:*}" "${entry##*:}"
done

if [ ! -d "$KAFKA_HOME" ]; then
    echo "==> Downloading Kafka $KAFKA_VERSION"
    curl -sfL "https://downloads.apache.org/kafka/$KAFKA_VERSION/kafka_2.13-$KAFKA_VERSION.tgz" | tar xz -C "$RUNTIME"
fi

echo "==> Building services"
(cd "$ROOT" && mvn -q -DskipTests package)

echo "==> Starting infrastructure"
nohup mongod --dbpath "$RUNTIME/mongo" --port 27017 --bind_ip 127.0.0.1 > "$LOGS/mongodb.log" 2>&1 < /dev/null &
echo $! > "$PIDS/mongodb.pid"
wait_for_port mongodb 27017

if [ ! -f "$RUNTIME/kafka-data/meta.properties" ]; then
    "$KAFKA_HOME/bin/kafka-storage.sh" format --standalone -t "$("$KAFKA_HOME/bin/kafka-storage.sh" random-uuid)" \
        -c "$ROOT/config/kafka-server.properties" > "$LOGS/kafka-format.log" 2>&1
fi
KAFKA_LOG_DIR="$LOGS" LOG_DIR="$LOGS/kafka" nohup "$KAFKA_HOME/bin/kafka-server-start.sh" "$ROOT/config/kafka-server.properties" > "$LOGS/kafka.log" 2>&1 < /dev/null &
echo $! > "$PIDS/kafka.pid"
wait_for_port kafka 9092

start_service() {
    local name=$1 port=$2
    cd "$ROOT/$name"
    CONFIG_REPO="$ROOT/config-repo" DATA_DIR="$RUNTIME/data" \
        nohup java -jar "target/$name-1.0.0.jar" > "$LOGS/$name.log" 2>&1 < /dev/null &
    echo $! > "$PIDS/$name.pid"
    cd "$ROOT"
    wait_for_health "$name" "$port"
}

echo "==> Starting platform services"
start_service config-server 8888
start_service discovery-server 8761

echo "==> Starting business services"
start_service catalog-service 8081
start_service inventory-service 8082
start_service order-service 8083
start_service api-gateway 8080

echo "==> Waiting for gateway routes"
for _ in $(seq 1 60); do
    if curl -sf http://localhost:8080/api/catalog/products >/dev/null \
        && curl -sf http://localhost:8080/api/inventory >/dev/null \
        && curl -sf http://localhost:8080/api/orders >/dev/null; then
        echo
        echo "All components are up."
        echo "  UI:        http://localhost:8080"
        echo "  Eureka:    http://localhost:8761"
        echo "  Logs:      $LOGS"
        echo "  Stop with: scripts/stop.sh"
        exit 0
    fi
    sleep 2
done
echo "Gateway routes did not become ready. Check $LOGS/api-gateway.log"
exit 1
