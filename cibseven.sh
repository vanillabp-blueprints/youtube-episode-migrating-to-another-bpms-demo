#!/usr/bin/env bash
# Starts the application with CIB seven first: new workflows start there. Stop it with Ctrl+C.
cd "$(dirname "$0")" || exit 1
exec java -Dvanillabp.prioritized-adapters=cibseven,operaton,zenbpm,camunda7,camunda8 \
  -jar target/quarkus-app/quarkus-run.jar
