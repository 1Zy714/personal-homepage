#!/bin/bash
# ============================================
# Personal Homepage - 服务端启动脚本（开发环境）
# ============================================
# 用法:
#   ./start.sh             - 前台启动
#   ./start.sh --detach    - 后台启动
#   ./start.sh --stop      - 停止后台服务
# ============================================

set -e

APP_NAME="personal-homepage"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PID_FILE="$SCRIPT_DIR/.server.pid"
LOG_FILE="$SCRIPT_DIR/server.log"

cd "$SCRIPT_DIR"

stop_server() {
  if [ -f "$PID_FILE" ]; then
    local pid=$(cat "$PID_FILE")
    if kill -0 "$pid" 2>/dev/null; then
      echo "Stopping $APP_NAME (PID $pid)..."
      kill "$pid" 2>/dev/null
      sleep 2
      # Force kill if still running
      if kill -0 "$pid" 2>/dev/null; then
        kill -9 "$pid" 2>/dev/null
        echo "Force killed."
      else
        echo "Stopped."
      fi
    else
      echo "Process $pid not found."
    fi
    rm -f "$PID_FILE"
  else
    echo "$APP_NAME is not running."
  fi
  exit 0
}

# Handle --stop flag
if [ "$1" = "--stop" ]; then
  stop_server
fi

# Verify Maven is available
if ! command -v mvn &>/dev/null; then
  echo "Error: Maven (mvn) is not found."
  echo "Please install Maven or use IDEA to run the project."
  exit 1
fi

echo "========================================="
echo "  $APP_NAME - Starting..."
echo "  Profile: dev"
echo "  Port:    8080"
echo "========================================="

MAVEN_OPTS="-Dspring-boot.run.profiles=dev"

if [ "$1" = "--detach" ]; then
  echo "Starting in background (log: $LOG_FILE)..."
  nohup mvn spring-boot:run -pl personal-homepage-impl -am > "$LOG_FILE" 2>&1 &
  echo $! > "$PID_FILE"
  echo "$APP_NAME started (PID $(cat $PID_FILE))"
  echo "Watch logs: tail -f $LOG_FILE"
else
  # 前台启动
  mvn spring-boot:run -pl personal-homepage-impl -am
fi
