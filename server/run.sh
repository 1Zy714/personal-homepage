#!/bin/bash
cd "$(dirname "$0")"

# 加载环境变量（如存在 .env 文件）
if [ -f ".env" ]; then
  source .env
fi

JAR="personal-homepage-impl/target/personal-homepage-impl-1.0.0.jar"
LOG="server.log"
PID_FILE=".server.pid"

if [ -f "$PID_FILE" ]; then
  OLD_PID=$(cat "$PID_FILE")
  kill "$OLD_PID" 2>/dev/null && echo "Stopped old process $OLD_PID"
  rm -f "$PID_FILE"
fi

nohup java -jar "$JAR" --spring.profiles.active=dev > "$LOG" 2>&1 &
echo $! > "$PID_FILE"
echo "Server started (PID $(cat $PID_FILE))"
echo "Log: $LOG"