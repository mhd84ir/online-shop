# online-shop

Phase 1, part 2 of the Software Design Principles project: the domain model of an online shop,
implemented in Java 17 with in-memory storage and a terminal (CLI) front end.

## Layers

| Package | Role |
|---|---|
| `org.example.model` | entities, value objects, enums and domain exceptions; every rule that depends only on the state of one object |
| `org.example.service` | use cases (`UserService`, `ProductService`, `OrderService`, ...), access control, in-memory collections, the `PaymentGateway` interface |
| `org.example.cli` | terminal screens (`*Commands`), `ConsoleIO`, `ViewFormatter` |
| `org.example.Main` | composition root: builds the services and screens, loads sample data, starts the CLI |

Dependencies point one way: `cli` -> `service` -> `model`.

## Run

```
mvn -q package
java -jar target/online-shop-1.0-SNAPSHOT.jar
```

Without Maven:

```
javac --release 17 -encoding UTF-8 -d out $(find src/main/java -name '*.java')
java -cp out org.example.Main
```

Sample accounts: manager `manager@shop.ir` / `Manager1234`, customer `customer@shop.ir` / `Customer1234`.

## Simulated payment gateway

The result depends on the last four digits of the 16-digit card number:
`0000` = insufficient balance (failed payment), `9999` = the bank confirms a different amount (rejected by the shop),
anything else = success.
