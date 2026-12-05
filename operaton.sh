#!/usr/bin/env bash
# Starts the application with Operaton first: new workflows start there. Stop it with Ctrl+C.
cd "$(dirname "$0")" || exit 1
exec java -Dvanillabp.prioritized-adapters=operaton,zenbpm,camunda7,camunda8,cibseven \
  -jar target/quarkus-app/quarkus-run.jar
