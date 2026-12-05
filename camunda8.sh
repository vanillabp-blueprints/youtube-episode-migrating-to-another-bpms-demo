#!/usr/bin/env bash
# Starts the application with Camunda 8 first: new workflows start there. Stop it with Ctrl+C.
cd "$(dirname "$0")" || exit 1
exec java -Dvanillabp.prioritized-adapters=camunda8,cibseven,operaton,zenbpm,camunda7 \
  -jar target/quarkus-app/quarkus-run.jar
