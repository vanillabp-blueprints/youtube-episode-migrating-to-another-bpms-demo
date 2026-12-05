#!/usr/bin/env bash
# Starts the application with Camunda 7 first: new workflows start there. Stop it with Ctrl+C.
cd "$(dirname "$0")" || exit 1
exec java -Dvanillabp.prioritized-adapters=camunda7,camunda8,cibseven,operaton,zenbpm \
  -jar target/quarkus-app/quarkus-run.jar
