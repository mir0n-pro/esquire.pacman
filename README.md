# Esquire pacMan 2.0

pacMan is the demonstration domain of [Esquire](https://github.com/mir0n-pro/esquire.services). Its first
entity is the account, and its commands move money between accounts. Its second entity is the user group: a list of users
who are under one organization.

Esquire knows two things on its own: organizations and users. Everything else belongs to a domain, and a domain is
code outside the framework. This repository is the example of one. A project with another domain, for example contracts
or devices, can read it and write its own in the same places.

The example is small on purpose. It is not an accounting product.

---

## What is here

| Project | Description |
|---|---|
| [pacMan.lib](pacMan.lib) | The library the Esquire services load: the account and the user group, their queries, and their audit |
| [pacMan](pacMan) | The account service over HTTP |
| [paacMan](paacMan) | The same account service over the message bus |
| [pacPack](pacPack) | The service of the user groups, over HTTP; over the message bus as an option |
| [blinkyPostern](blinkyPostern) | The gate of the blinky application: money commands over a WebSocket |
| [blinky](blinky) | The blinky application: a Java client of that socket, and its command line |
| [hauberk](hauberk) | The load tests, with the accounts |

The deployments of the whole system, Esquire with pacMan, are here too: `compose` and `compose-compact` for docker, and
`k8s`, `k8s-compact`, `k8s-oci`, and `k8s-oci-compact` for Kubernetes.

### What is in the library

| Piece | Where |
|---|---|
| the class that answers for the domain | `PacBiz` |
| the account and its database row | `EsqAcct`, `EsqAcctJpa` |
| the user group and its database row | `EsqUserGroup`, `EsqUserGroupJpa` |
| the family names and the kind numbers | `PacKinds` |
| the permission for money commands | `PacPermissions` |
| the names of the operations | `PacManConstants` |
| the audit that the services of pacMan write themselves | `PacKeepDirector` |
| the queries, for Postgres and Oracle | `META-INF/biz` |
| the audit statements, for Postgres and Oracle | `META-INF/audit` |

A service names the class and the query folder in its configuration:

```yaml
esquire:
  biz:
    module: pro.mir0n.esquire.pacMan.PacBiz
    queries: biz
```

The service does not start if the two do not match.

---

## Installation

**The jars.** You need Java 24 and Maven. pacMan is built on three products: Esquire's common library
(`esquire-common`), [Herald](https://github.com/mir0n-pro/herald), and
[Armoury](https://github.com/mir0n-pro/armoury). Maven takes them from GitHub Packages. GitHub asks for a token there,
also for a public package, so your Maven settings need a `<server>` for each of the three: `armoury`, `herald`, and
`esquire`. A jar that is in your local Maven repository already is used first.

```
mvn clean install
```

**The images.** The Esquire services are not built here. The library is added to their images,
`esquire.<service>-mock`, which are built in [esquire.services](https://github.com/mir0n-pro/esquire.services). When
they are there, `build.all.bat` builds the jars, puts the domain on the images, and builds the services of pacMan. It
builds the frontend too, from the folder `explorer2` next to this one.

**The pipeline.** Every push builds and tests the domain. A push to a sprint branch brings the whole system up on a local
machine and runs the browser tests. A merge into `develop` deploys it to the public site, after a person approves.
[The CI/CD page](https://github.com/mir0n-pro/esquire.services/blob/develop2/doc/Esquire.GitHubActions.md) of
esquire.services describes all of it.

---

## Release History

**[release_notes.txt](doc/release_notes.txt)**: the release notes, newest first.

**[report_v2.0.6.md](doc/reports/report_v2.0.6.md)**: the report of this release.

---

## Documentation

[Esquire domain customization](https://github.com/mir0n-pro/esquire.services/blob/develop2/doc/Esquire.DomainCustomization.md)
describes what a domain has to implement, with pacMan as its example.
