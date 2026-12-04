# Online Shop

**فروشگاه اینترنتی** — پروژه‌ی درس اصول طراحی نرم‌افزار، دانشگاه صنعتی امیرکبیر (دانشکده‌ی ریاضی و علوم کامپیوتر).
A console online shop written in Java 17 with Maven. Phase 1 modelled the domain and built the application;
phase 2 (this repository's history) documents it with UML diagrams and refactors it for the five SOLID principles.

## What the application does

Three kinds of users work in a terminal menu:

| Role | Can do |
|---|---|
| Guest | browse, search, filter and sort products; register; sign in; recover a password |
| Customer | everything a guest can, plus profile and addresses, cart, checkout, card payment (with retry), order history, product reviews |
| Store manager | products and categories, stock changes with history, all orders and their statuses |

All data lives in memory; it is lost when the program exits.

## Team

| Member | Student no. | Branch | Main work in phase 2 |
|---|---|---|---|
| Mohammad Hossein Dehghan (محمد حسین دهقان) | 40213415 | `member-1` | repository abstraction (DIP), service interfaces (ISP/DIP), `StockLedger` (SRP), regression tests, class / component / deployment diagrams, this README |
| Asal Abdali (عسل ابدالی) | 40213401 | `member-2` | payment gateway and result checks (SRP/OCP/LSP), pluggable filters and orderings (OCP), CLI menu refactor, object / activity / sequence diagrams |

The design document (`docs/Design_Document.pdf`) has the full task split on its first page.

## Repository structure

```
online-shop/
├── pom.xml                         Maven build (Java 17, JUnit 5)
├── src/main/java/org/example/
│   ├── Main.java                   starts the program
│   ├── ShopServices.java           composition root: the only place that knows the implementations
│   ├── model/                      entities, value objects, filters (model.filter), exceptions
│   ├── repository/                 repository interfaces; repository/memory: in-memory implementations
│   ├── service/                    role interfaces, payment gateways, result handler (service.payment: checks)
│   │   └── impl/                   the use-case implementations
│   └── cli/                        console screens: commands, views, role menus (cli.menu: Menu)
├── src/main/resources/             labels.properties (UI labels)
├── src/test/java/org/example/      JUnit 5 tests
└── docs/
    ├── Design_Document.tex / .pdf  the phase 2 design document
    ├── diagrams/                   TikZ sources of every UML diagram
    └── tools/                      scripts that generate the diagrams from the Java sources
```

## Build, test and run

Requirements: JDK 17 or newer and Maven 3.8 or newer.

```
mvn test                                   # run the tests
mvn package                                # build target/online-shop-1.0-SNAPSHOT.jar
java -jar target/online-shop-1.0-SNAPSHOT.jar
```

Sample accounts: manager `manager@shop.ir` / `Manager1234`, customer `customer@shop.ir` / `Customer1234`.

The simulated payment gateway decides by the last four digits of the 16-digit card number: `0000` means insufficient
balance (the payment fails and can be retried), `9999` means the bank confirmed a different amount (the shop rejects it),
anything else succeeds.

## Design in one minute

`cli` talks to small role interfaces in `service`; `service.impl` implements them on top of the `repository`
interfaces; `model` holds the rules that depend on one object. `ShopServices` wires the in-memory implementations
together, so replacing storage or the payment gateway touches that one class. The design document explains, per
SOLID principle, what was changed and why.

## Documentation

`docs/Design_Document.pdf` contains the diagrams (class, object, activity, component, deployment, sequence) and the
SOLID explanation. The diagrams are generated from the Java sources, and every relationship they draw is checked
against the code, so they cannot drift from it:

```
python3 docs/tools/gen_class_diagrams.py
python3 docs/tools/gen_architecture_diagrams.py
python3 docs/tools/gen_sequence_diagram.py
cd docs && xelatex Design_Document.tex && xelatex Design_Document.tex     # needs XeLaTeX with the xepersian package
```

## Working agreement

Branches: `main` (finished work), `develop` (integration), `member-1` and `member-2` (one per member), and
`feature/<topic>` branches that each member creates from their own branch.

- A feature branch is merged into its member branch with a pull request.
- A member branch is merged into `develop` with a pull request that the other member reviews and approves.
- `develop` is merged into `main` at the end. Nothing is merged into `develop` or `main` directly.

Commit messages: `<type>: <short summary>` with type one of `init`, `feat`, `fix`, `style`, `refactor`, `docs`, `chore`;
English, imperative mood, at most 72 characters, one logical change per commit.
