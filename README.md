# Esquire pacMan 2.0

pacMan is the demonstration domain of [Esquire](https://github.com/mir0n-pro/esquire.services). Its entity is the
account, and its commands move money between accounts.

Esquire knows two things on its own: organizations and users. Everything else belongs to a domain, and a domain is
code outside the framework. This repository is the example of one. A project with another domain, for example contracts
or devices, can read it and write its own in the same places.

The example is small on purpose. It is not an accounting product.

---

## What is here

| Project | Description |
|---|---|
| [pacMan.lib](pacMan.lib) | The library the Esquire services load: the account, its queries, and its audit |

For v2.0.5 the library is the only project here. The two account services, `pacMan` and `paacMan`, and their deployment
files are still in [esquire.services](https://github.com/mir0n-pro/esquire.services). They are planned to move here.

### What is in the library

| Piece | Where |
|---|---|
| the class that answers for the domain | `PacBiz` |
| the entity and its database row | `EsqAcct`, `EsqAcctJpa` |
| the family name and the kind numbers | `PacKinds` |
| the permission for money commands | `PacPermissions` |
| the names of the operations | `PacManConstants` |
| the audit the account services write themselves | `PacKeepDirector` |
| the queries, for Postgres and Oracle | `META-INF/biz` |
| the audit statement, for Postgres and Oracle | `META-INF/audit` |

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

**The Esquire services build this project themselves.** Their `pom.xml` lists `../pacman` as a module. Clone this
repository next to `esquire.services`, into a folder named `pacman`, and build the services.

To build it alone: Java 24 and Maven. The library is built on Esquire's common library (`esquire-common`) and on
[Herald](https://github.com/mir0n-pro/herald)'s keep (`herald-datakeep`). Both must be in the local Maven repository
first.

`esquire-common` is not published. Build it from `esquire.services`, in that repository's folder:

```
mvn -pl common -am install
```

Then, in this folder:

```
mvn clean install
```

This builds one jar: `pro.mir0n.esquire:esquire-pacman-lib:2.0.5`.

---

## Release History

**[release_notes.txt](doc/release_notes.txt)**: the release notes, newest first.

**[report_v2.0.5.md](doc/reports/report_v2.0.5.md)**: the report of this release.

---

## Documentation

[Esquire domain customization](https://github.com/mir0n-pro/esquire.services/blob/develop2/doc/Esquire.DomainCustomization.md)
describes what a domain has to implement, with pacMan as its example.
