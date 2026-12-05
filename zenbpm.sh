#!/usr/bin/env bash
# Starts the application with ZenBPM first: new workflows start there. Stop it with Ctrl+C.
cd "$(dirname "$0")" || exit 1
exec java -Dvanillabp.prioritized-adapters=zenbpm,camunda7,camunda8,cibseven,operaton \
  -jar target/quarkus-app/quarkus-run.jar
