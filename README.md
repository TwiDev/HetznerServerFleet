<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/snk-france-dark.png">
  <img src="docs/snk-france.png" alt="SNK France" width="280">
</picture>

# Minecraft Cloud Nodes

**Adds machines to a Minecraft network with one command, and gives them back with another**

*From the infrastructure of SNK France, a Minecraft server with 50,000 unique players, developed from 2021 to 2025*

[![Build](https://github.com/TwiDev/mc-cloud-nodes/actions/workflows/build.yml/badge.svg)](https://github.com/TwiDev/mc-cloud-nodes/actions/workflows/build.yml)
![Java 17](https://img.shields.io/badge/Java-17-b3151d)
![Hetzner Cloud](https://img.shields.io/badge/Hetzner-Cloud-d50c2d)

[Where it comes from](#where-it-comes-from) · [The problem](#the-problem) · [How it works](#how-it-works) ·
[Java API](#java-api) · [Security](#security) · [Getting started](#getting-started) ·
[About this release](#about-this-release)

</div>

```
> create basic cpx31
Node-2 created: 198.51.100.20, tunnel 192.168.2.2
> list
NODE     TEMPLATE   PUBLIC IP       TUNNEL IP     SERVER
Node-2   basic      198.51.100.20   192.168.2.2   basic-c19440c986fa45d8a6bdff21329e96a6
> delete 2
Node-2 deleted
```

## Where it comes from

### SNK France

**SNK France** was a French Minecraft server set in the world of *Attack on Titan*. Its name comes from the original
title, *Shingeki no Kyojin*. A large community grew around it, on Discord, on YouTube and in the game. It has now closed.

| 50,000 | 400+ | 8,000+ | 10,000 | 2021 – 2025 |
| :---: | :---: | :---: | :---: | :---: |
| unique players | players online at the same time at launch | commits in our private repositories | people on Discord | of development |

What players saw was a game. Behind it, there was a distributed system to design, build and operate:

- **A network, not a server.** The game ran on several Minecraft servers that had to behave as one. A player could move
  from one to another and find their items, squad, jobs and quests exactly as they left them.
- **Real traffic from the first day.** At launch, more than 400 players were connected at the same time. On Minecraft,
  every one of them sends actions many times per second, and any delay is felt immediately.
- **Data that people care about.** An item lost or duplicated is not a detail for someone who spent weeks earning it.

### My role

I am [TwiDev](https://github.com/TwiDev), a backend and infrastructure developer working mostly in Java. I was administrator and lead developer of SNK France from 2021 to 2025.

### The infrastructure

```mermaid
flowchart TB
    players(["Players"]) --> proxy

    subgraph cluster ["CloudNet cluster"]
        proxy["Proxy<br/>login and routing"]
        subgraph permanent ["Permanent machine"]
            core["Game servers<br/>+ in-house plugins"]
        end
        subgraph demand ["Machines on demand"]
            extra["Extra game servers<br/>+ in-house plugins"]
            replica[("Redis replica")]
        end
        proxy --> core
        proxy --> extra
        extra --- replica
    end

    subgraph services ["Shared services"]
        redis[("Redis<br/>cache and messages")]
        sync["<b>Inventory Sync</b><br/>inventories and chests"]
        sql[("MariaDB<br/>permanent data")]
        sync <--> redis
        sync --> sql
    end

    core <-->|Pub/Sub| redis
    extra <-->|Pub/Sub, GRE tunnel| redis
    redis -.->|replication| replica

    subgraph operations ["Operations"]
        dynamix["<b>Cloud Nodes</b><br/>creates and removes nodes"]
        hetzner["Hetzner Cloud API"]
        git["Private Git repositories"] --> jenkins["Jenkins<br/>build and deploy"]
        jenkins --> discord["Discord<br/>build reports"]
    end

    dynamix --> hetzner
    hetzner -.->|rents| demand
    dynamix -.->|tunnel and cluster entry| demand
    jenkins -.->|deploys| services

    classDef current fill:#b3151d,stroke:#5c0a0f,color:#ffffff
    classDef published stroke:#b3151d,stroke-width:3px
    class dynamix current
    class sync published
```

### What is published

Rather than leaving everything in private repositories, we decided to publish part of the code, to show what we built
and how. This repository is one of the two parts:

| Repository | What it does |
| --- | --- |
| **Cloud Nodes** (this one) | Rents, connects and gives back machines on Hetzner Cloud, with one command |
| [**Inventory Sync**](https://github.com/TwiDev/mc-inventory-sync) | Moves player inventories between servers without losing or duplicating items |

The game plugins and the internal libraries stay private.

## The problem

The game servers were managed by [CloudNet](https://cloudnetservice.eu/), which spreads them over the machines of a
cluster. The number of players of such a project varies a lot, and renting enough machines for the busiest hour means
paying for them all the time. Adding one by hand means ordering a server, opening a tunnel, setting up a firewall,
installing Java and Redis, copying files, editing addresses and declaring the machine to the cluster.

This tool does all of it, in a few seconds of the operator's time. It kept the name it had in production: **Dynamix**.

## How it works

### Overview

```mermaid
flowchart TB
    operator(["Operator"]) -->|commands| shell
    code(["Your Java code"]) --> manager

    subgraph master ["Master"]
        subgraph dynamix ["Dynamix"]
            shell["Shell"] --> manager["Node manager"]
            watcher["Watcher<br/>every 60 s"] --> manager
            manager --> provisioner["Provisioner<br/>writes the first boot script"]
            manager --> provider["Hetzner client"]
            manager --> membership["Cluster membership<br/>tunnel and CloudNet entry"]
            provisioner --> commands["Typed Linux commands"]
            membership --> commands
        end
        kernel["Linux network<br/>GRE, NAT, conntrack"]
        cloudnet["CloudNet master"]
        services[("Redis, SQL")]
    end

    api["Hetzner Cloud API"]

    subgraph node ["Node, created on demand"]
        gre["GRE tunnel, firewall"]
        agent["CloudNet node"] --> game["Minecraft servers"]
        replica[("Redis replica")]
    end

    provider -->|HTTPS| api
    api -.->|boots with cloud-init| node
    membership -->|runs| kernel
    membership -->|types in the console| cloudnet
    kernel <==>|tunnel| gre
    cloudnet <-.->|through the tunnel| agent
    services -.->|through the tunnel| replica
```

### Creating a node

```mermaid
sequenceDiagram
    actor O as Operator
    participant D as Dynamix
    participant H as Hetzner Cloud
    participant N as New node
    participant C as CloudNet

    O->>D: create basic cpx31
    rect rgba(128, 128, 128, 0.12)
        Note over D,H: Check, without changing anything
        D->>H: server type? SSH key? existing nodes?
        H-->>D: details
        D->>D: pick a free id, build the first boot script
    end
    rect rgba(128, 128, 128, 0.12)
        Note over D,N: Create
        D->>H: detach the volume of the template
        loop until the volume is free
            D->>H: is it done?
        end
        D->>H: create the server
        H->>N: boot
        H-->>D: public address
    end
    alt everything works
        D->>D: open the tunnel, add the NAT rule
        D->>C: cluster add Node-2
        D-->>O: Node-2 created
    else tunnel or console fails
        D->>D: close the tunnel
        D->>H: delete the server
        D-->>O: error, nothing left to pay
    end
    Note over N: Meanwhile, cloud-init runs
    N->>N: tunnel, firewall, Redis replica
    N->>N: copy the files, start CloudNet
    N->>C: join the cluster
```

### First boot

There is no script to maintain by hand. The [cloud-init](https://cloud-init.io/) document is built in Java from
independent steps, each with its own packages, files and commands:

```mermaid
flowchart LR
    tunnel["<b>Tunnel</b><br/>sysctl, ip"] --> firewall["<b>Firewall</b><br/>ufw"]
    firewall --> redis["<b>Redis replica</b><br/>apt, systemctl"]
    redis --> files["<b>Node files</b><br/>mount, cp"]
    files --> settings["<b>Settings</b><br/>sed"]
    settings --> start["<b>CloudNet</b><br/>screen, java"]
    start --> custom["Your own steps"]

    classDef optional stroke-dasharray: 5 5
    class custom optional
```

The first command that fails stops the script: a node with a broken tunnel or no firewall never starts CloudNet. The
command `preview` shows the whole document without creating anything, and
[here is what it looks like](src/test/resources/standard-node.yaml). An extract:

```yaml
  # Firewall
  - [ufw, default, allow, outgoing]
  - [ufw, default, deny, incoming]
  - [ufw, allow, 22/tcp]
  - [ufw, allow, proto, gre, from, 203.0.113.10]
  - [ufw, allow, in, 'on', gre1]
  - [ufw, allow, out, 'on', gre1]
  - [ufw, --force, enable]
```

### Private network

Each node has its own tunnel and its own tiny subnet. Its number is enough to know all its addresses.

```mermaid
flowchart LR
    subgraph master ["Master, 192.168.123.1"]
        nat["NAT rule<br/>gateway → 192.168.123.1"]
        services[("Redis, SQL, CloudNet")]
        nat --> services
    end
    subgraph n2 ["Node-2"]
        a["192.168.2.2"]
    end
    subgraph n3 ["Node-3"]
        b["192.168.3.2"]
    end
    a -->|"gre2, to 192.168.2.1"| nat
    b -->|"gre3, to 192.168.3.1"| nat
```

| | Node 2 | Node 3 | Node *n* |
| --- | --- | --- | --- |
| Name in the cluster | `Node-2` | `Node-3` | `Node-n` |
| Interface on the master | `gre2` | `gre3` | `gre` + *n* |
| Subnet | `192.168.2.0/30` | `192.168.3.0/30` | `192.168.n.0/30` |
| Master side, node side | `.1`, `.2` | `.1`, `.2` | `.1`, `.2` |

### Life of a node

```mermaid
stateDiagram-v2
    [*] --> Checked: create
    Checked --> [*]: invalid request
    Checked --> Ordered: server created at Hetzner
    Ordered --> Joined: tunnel open, declared to CloudNet
    Ordered --> [*]: failure, server deleted
    Joined --> [*]: delete
    Joined --> Vanished: server deleted from the Hetzner console
    Vanished --> [*]: noticed by the watcher, tunnel and cluster entry removed
```

## Java API

The shell is only a thin layer: everything it does is available from Java. Here is a template with one more step than
the standard ones, and a node created from it.

```java
ProvisioningStep monitoring = ProvisioningStep.of("Monitoring", (node, script) -> script
        .packages("prometheus-node-exporter")
        .run(Ufw.allowPort(new Port(9100), Ipv4Subnet.parse("198.51.100.0/24"))));

NodeTemplate event = NodeTemplate.named("event")
        .volume(101)
        .sshKey("admin")
        .cloudNetTask("Event")
        .step(monitoring)
        .build();

DynamixConfig config = DynamixConfig.load(Path.of("dynamix.properties"), System.getenv())
        .withTemplate(event);

try (Dynamix dynamix = Dynamix.start(config)) {
    Node node = dynamix.nodes().create("event", "cpx31");
    dynamix.nodes().delete(node.id());
}
```

| Type | Role |
| --- | --- |
| [`Dynamix`](src/main/java/fr/twidev/dynamix/Dynamix.java) | Entry point of the API |
| [`NodeTemplate`](src/main/java/fr/twidev/dynamix/provisioning/NodeTemplate.java) | Blueprint of a node: volume, SSH key, CloudNet task, steps |
| [`ProvisioningStep`](src/main/java/fr/twidev/dynamix/provisioning/ProvisioningStep.java) | One stage of the first boot, given everything known about the node |
| [`CloudInit`](src/main/java/fr/twidev/dynamix/cloudinit/CloudInit.java) | Builder of the first boot script: packages, files, commands |
| [`Command`](src/main/java/fr/twidev/dynamix/command/Command.java) | A system command. [`command.linux`](src/main/java/fr/twidev/dynamix/command/linux) has one class per program |

Both ends of a tunnel come from the same code. `Ip.openTunnel(...)` returns the commands that open one end: the master
runs them right away, and the node finds them in its script.

## Security

| Risk | Answer |
| --- | --- |
| A value is taken for shell syntax | Commands are lists of words, on the master and in cloud-init. Neither goes through a hand-written shell line |
| A value hides a second command | Addresses, ports, node ids, template names and CloudNet tasks are types that refuse anything unexpected |
| A secret ends up in a log | Secrets have their own type, printed as `********`. `preview` never receives the real ones |
| A secret is visible to other programs | Commands started by Dynamix do not inherit its environment, where the token is |
| A secret is readable on the node | Files wait in memory, visible to root only, then are installed with their final owner and mode |
| The node is exposed to the Internet | Everything is closed but SSH, which can be limited to some addresses, and the tunnel from the master. Password logins are off |
| A node alters the files of the next ones | The volume is mounted read-only |

## Design choices

- **No local state.** A node is a Hetzner server carrying a few labels. Dynamix can be restarted at any time without
  losing track of anything.
- **Failing is cheap.** Everything that can be checked is checked first. After that, a failure undoes what was done.
- **Nodes do not know where the services are.** They talk to their gateway, and the master redirects them. Moving Redis
  changes one setting on the master and nothing on the nodes.
- **An unreachable API is not an empty cluster.** If Hetzner does not answer, the watcher waits instead of concluding
  that every node is gone.
- **Values have types.** An address is an `Ipv4Address`, a password is a `Secret`, a node id is a `NodeId`. What is
  invalid is refused when it is read, not when it is used.
- **Packages depend on each other in one direction only.** Network and command types know nothing about nodes, and
  nodes know nothing about Hetzner.
- **Hetzner is a detail.** The rest of the code only knows a small
  [`CloudProvider`](src/main/java/fr/twidev/dynamix/cloud/CloudProvider.java) interface, which also makes it testable.

## Getting started

You need Java 17 and Maven 3.8 or later.

```bash
mvn verify                                          # builds and tests target/dynamix.jar

cp dynamix.example.properties dynamix.properties    # addresses, volume, SSH key
cp .env.example .env                                # secrets
set -a; . ./.env; set +a

java -jar target/dynamix.jar
```

The tests need neither a Hetzner account nor special rights. Running Dynamix for real requires a Linux master with
root access, `iproute2`, `iptables`, `conntrack` and `screen`, with the CloudNet console running in a `screen` session.

### Commands

| Command | Effect |
| --- | --- |
| `create <template> <server type>` | Creates a node, for example `create basic cpx31` |
| `preview <template> <server type>` | Shows the first boot script of the next node, without creating it |
| `delete <node id>` | Removes the node from the cluster and deletes its server |
| `list [template]` | Lists the nodes |
| `types` | Lists the Hetzner server types |
| `help`, `exit` | Shows the help, quits (the nodes keep running) |

### Configuration

Settings are explained in [`dynamix.example.properties`](dynamix.example.properties). Set `DYNAMIX_CONFIG` to use
another path. Secrets are only read from the environment:

| Variable | Content |
| --- | --- |
| `HCLOUD_TOKEN` | Hetzner Cloud API token, with write access |
| `DYNAMIX_REDIS_PASSWORD` | Password of the Redis master, passed on to the replicas |

The volume of a template must hold three directories: `dyna` (CloudNet), `snk` (the internal services) and `data`
(their settings). In these files, `%dyna_ip%`, `%dyna_node%`, `%dyna_memory%` and `%master_ip%` stand for the values of
the node.

### API documentation

Every package, type and method is documented, internal ones included, and an undocumented element fails the build.
Generate the pages, then open `target/site/apidocs/index.html`:

```bash
mvn compile javadoc:javadoc
```

## Project layout

```
src/main/java/fr/twidev/dynamix
├── Dynamix              the API
├── DynamixApplication   the command line application
├── cli                  operator shell and its commands
├── lifecycle            creation, deletion and supervision of the nodes
├── provisioning         templates and steps of the first boot
├── cloudinit            cloud-init documents
├── cluster              master side: tunnels and CloudNet entries
├── cloudnet             commands of the CloudNet console
├── command              system commands
│   └── linux            one class per program: ip, ufw, apt, screen...
├── cloud                what Dynamix expects from a cloud provider
│   └── hetzner          its implementation for Hetzner Cloud
├── config               settings and their validation
├── node                 ids, links and address plan
├── network              addresses, subnets, ports, tunnels
└── common               secrets, memory sizes, paths, errors
```

## Limitations

- A Hetzner volume can only be attached to one server. Wait until a node has finished its first boot before creating
  another one from the same template.
- The user data of a server contains the Redis password. Anyone who becomes root on a node can read it.
- Only Debian 12 is supported, as the steps rely on its packages.
- GRE tunnels are not encrypted.
- Scaling is manual: an operator decides when to add or remove a node.

## About this release

Dynamix was one of the later parts of the SNK France infrastructure, first run in December 2024. Before publication, the
code was reviewed and largely restructured, so it is not the exact code that ran in production:

- every credential and address of the real infrastructure was removed, and the Git history starts from scratch;
- the main class and the server manager were split into small components with a single job;
- the first boot script, a YAML file filled in by text replacement, became the Java API described above;
- bugs were fixed: deleted servers were never detected, the volume was used while still locked, a failed creation left
  a paid server behind, and NAT rules were never removed;
- tests were added.

## Credits

Developed by [TwiDev](https://github.com/TwiDev) for SNK France.

<sub>SNK France was a fan project. It was not affiliated with Mojang, nor with the authors and publishers of
*Attack on Titan*.</sub>
