![](./readme/vanillabp-headline.png)

[![Apache License V.2](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](./LICENSE)

# Demo: migrating to another BPMS as a configuration change

This is the demo of the video [Migrating to another BPMS as a configuration change](https://www.youtube.com/watch?v=gLzGIpQrXG8).

*Vanilla BP* is an aspect orientated service provider interface (SPI) for workflow systems as a Java developer would expect it to be. The [VanillaBP wiki](https://github.com/vanillabp/adapter-platform-integration/wiki) explains it, and its page [BPMS migration](https://github.com/vanillabp/adapter-platform-integration/wiki/BPMS-migration) explains what this demo shows.

## What it shows

One Quarkus application holds the adapters of five BPMS: Camunda 7, Camunda 8, CIB seven, Operaton and ZenBPM. It places an order every two seconds. The order's workflow has two service tasks with a timer of five seconds between them.

Which BPMS runs *new* workflows is decided by the configuration property `vanillabp.prioritized-adapters`: its first entry. Workflows which are already running are finished by the BPMS which holds them, so every BPMS with running workflows stays in the list. Start the application with another BPMS first, and the migration is under way. No Java code changes.

## Content

1. [Prerequisites](#prerequisites)
2. [Build](#build)
3. [Run](#run)
4. [User interfaces](#user-interfaces)
5. [Where to look in the code](#where-to-look-in-the-code)
6. [Noteworthy & Contributors](#noteworthy--contributors)
7. [License](#license)

## Prerequisites

* Java 21 or newer
* Maven 3.9 or newer
* Docker with Docker Compose
* Free ports 5432, 8080, 8081, 8082, 8083, 8088, 8090, 9090, 9600 and 26500

## Build

VanillaBP and the adapters for Camunda 7, Camunda 8, CIB seven and Operaton are on Maven Central. The [adapter for ZenBPM](https://github.com/pbinitiative/zenbpm-vanillabp-adapter) is not released yet, so build it from its sources first. This demo was checked with the commit named here, and `compose.yaml` runs the ZenBPM engine that commit is tested against:

```bash
git clone https://github.com/pbinitiative/zenbpm-vanillabp-adapter.git
cd zenbpm-vanillabp-adapter
git checkout 7b13920835b6c8fbf20b742fffca73277e3209cb
mvn install -DskipTests
cd ..
```

Then build the demo:

```bash
git clone https://github.com/vanillabp-blueprints/youtube-episode-migrating-to-another-bpms-demo.git
cd youtube-episode-migrating-to-another-bpms-demo
mvn package
```

## Run

Start the database, Camunda 8 and ZenBPM:

```bash
docker compose up -d
```

Give Camunda 8 about half a minute to come up. Then start the application with one of these scripts. Each one calls the built application with another order of `vanillabp.prioritized-adapters`:

| Script | New workflows start in |
|---|---|
| [`./camunda7.sh`](./camunda7.sh) | Camunda 7 |
| [`./camunda8.sh`](./camunda8.sh) | Camunda 8 |
| [`./cibseven.sh`](./cibseven.sh) | CIB seven |
| [`./operaton.sh`](./operaton.sh) | Operaton |
| [`./zenbpm.sh`](./zenbpm.sh) | ZenBPM |

To migrate in a circle as in the video, run `./camunda7.sh`, let it work for some seconds, stop it with `Ctrl+C`, and go on with `./camunda8.sh`, `./cibseven.sh`, `./operaton.sh`, `./zenbpm.sh` and `./camunda7.sh` again. The log says which BPMS runs each task:

```
Order 1a2b3c4d placed
Order 1a2b3c4d: stock reserved, run by camunda7
Order 1a2b3c4d: parcel shipped, run by camunda7
```

Right after a switch you see both: new orders run in the new BPMS, and the orders still waiting for their timer are finished by the previous one.

Two errors in the log do no harm. At the very first start on empty databases, the first order may come before all tables exist; the next one works. And an order which comes while the application stops is reported as `Error Occurred After Shutdown`.

To start over with empty databases and engines:

```bash
docker compose --profile ui down -v
```

## User interfaces

Camunda 8 has its user interface in the container which is already running. The web applications of the three embedded engines read the tables which the application creates at its first start. So start the application once, then (the first time, this builds the image for Camunda 7 from its [Run distribution](./camunda7-ui/Dockerfile)):

```bash
docker compose --profile ui up -d
```

| BPMS | Address | User / password |
|---|---|---|
| Camunda 7 | http://localhost:8081/camunda/app/cockpit/default/ | demo / demo |
| Camunda 8 | http://localhost:8088/operate | demo / demo1234 |
| CIB seven | http://localhost:8082/webapp/ | demo / demo |
| Operaton | http://localhost:8083/operaton/app/cockpit/default/ | demo / demo |
| ZenBPM | http://localhost:3000/processes/instances | none |

The user interface of ZenBPM is a project of its own, [`zenbpm-ui`](https://github.com/pbinitiative/zenbpm-ui). It needs Node.js and pnpm, and it expects the engine on port 8080, where `compose.yaml` puts it:

```bash
git clone https://github.com/pbinitiative/zenbpm-ui.git
cd zenbpm-ui
git checkout ac9a9e8
pnpm install
pnpm dev --mode live
```

The passwords and the open ports are meant for a demo on your own machine, nowhere else.

## Where to look in the code

| File | What it is |
|---|---|
| [`Service.java`](./src/main/java/demo/workflowmodule/order/Service.java) | the business code, places an order every two seconds |
| [`Workflow.java`](./src/main/java/demo/workflowmodule/order/Workflow.java) | what the business code asks of the workflow, through VanillaBP's `ProcessService` |
| [`WorkflowTaskHandler.java`](./src/main/java/demo/workflowmodule/order/WorkflowTaskHandler.java) | the methods the BPMS calls for the service tasks |
| [`application.yaml`](./src/main/resources/application.yaml) | all five adapters, without their order |
| [`processes`](./src/main/resources/processes) | the process models: one for Camunda 7, CIB seven and Operaton, one for Camunda 8, one for ZenBPM |

## Noteworthy & Contributors

VanillaBP was developed by [Phactum](https://www.phactum.at) with the intention of giving back to the community as it has benefited the community in the past.

![Phactum](./readme/phactum.png)

Special thanks go to Martin Schimak, [plexiti GmbH](https://plexiti.com/about/), who inspired us to apply DDD to workflow.

## License

Copyright 2026 Phactum Softwareentwicklung GmbH

Licensed under the Apache License, Version 2.0
