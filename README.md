# LHM Cost Estimation

CP6UA19O Applied Software Engineering – Assignment 2  
Faris Raffi | 33151122

A Java console application for the Estimate Treatment Costs use case from Assignment 1. It calculates standard and insurance-adjusted estimates, checks treatment charges, records client decisions and keeps earlier estimate versions when changes are requested.

## Project requirements

- JDK 17 or later
- Apache NetBeans with Maven support

The NetBeans project is located in the folder containing `pom.xml`. Clean and Build compiles the application and runs the tests. The Run action starts the console application.

Equivalent Maven commands:

```sh
mvn clean test
mvn clean package
java -jar target/LHMCostEstimation-1.0-SNAPSHOT.jar
```

## Project structure

| Package or folder | Purpose |
|---|---|
| `data` | Treatment courses, items, clients and practitioner |
| `estimation` | Estimate creation, revision, history and decisions |
| `charges` | Treatment charge types and Bridge abstraction |
| `pricing` | Standard and insurance-adjusted calculators |
| `src/test/java` | JUnit tests |
| `docs` | Business rules, design notes and verification records |

## Sample scenarios

| Scenario | Expected outcome |
|---|---|
| Standard pricing | GBP 1,175.00 |
| Insurance-adjusted pricing | GBP 1,200.00 |
| Missing operation fee | Estimate not saved |
| Standard estimate with consultation quantity increased from 2 to 3 | Revised total of GBP 1,250.00 |
| Invalid revision | Original estimate is retained |

The sample clients and charges are fictional. Estimate history is held in memory for the current session.

## Verification

The existing Maven and JUnit verification records show 48 tests passing, with no failures or errors. The OCL constraints are in `docs/business-rules.ocl` and the Java rule mapping is in `docs/OCL-to-Java.md`. The OCL rules are enforced through Java validation; the OCL file has not been executed in a model checker.

The design notes explain how the implementation relates to the Assignment 1 model, including the additional adapter, presenter and status types.
