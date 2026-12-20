# Testing and verification

The existing Maven test result is recorded in `verification/maven-clean-test.txt`. The same suite is available through the NetBeans Test action.

| Test suite | Tests | Purpose |
|---|---:|---|
| CostCalculatorTest | 11 | Standard and insurance totals, external fees, all four Bridge charge types, missing/negative fees, rounding and quantity |
| CostEstimationSystemTest | 18 | A1 main and alternative flows, history, revision validation, final decisions, multiplicities and defensive copying |
| TreatmentChargeServiceTest | 4 | Request-specific pricing, restoration after failure, shared charge concurrency and required calculator |
| InMemoryTreatmentCourseAccessTest | 3 | Duplicate IDs, lookup and null course |
| ConsoleWorkflowTest | 8 | User-visible creation, approval, rejection, revision, missing charges, invalid menu and exit |
| ActorAndEstimateStatusTest | 4 | Presentation delegation, typed lifecycle, client action validation and total rounding |
| Total | 48 | 0 failures, 0 errors, 0 skipped |

Test data: consultation 2 × 75, operation 800 + 100 external fee, vaccination 50 and medicine 3 × 25. Standard = 1175.00; insurance adds 10 and 15 = 1200.00. The third course deliberately lacks the operation fee.

## TDD example: isolated pricing selection

Requirement: selecting insurance for one calculation must not permanently replace the charge's standard calculator.
- Red: servicePricingDoesNotOverwriteChargeDefault was added and executed before implementing request-specific selection. Insurance amount was correct (275.00), but subsequent direct standard calculation incorrectly produced 275.00 instead of 250.00.
- Green: added calculateWithCalculator to perform selection and calculation together, with restoration in finally. The same test then passed.
- Further verification covers restoration on failure and concurrent standard/insurance requests using the same charge. The full regression suite passed.

The red/green outputs are recorded in verification/tdd-bridge-red.txt and verification/tdd-bridge-green.txt. This is a test-first cycle for the pricing isolation improvement; it does not establish that all earlier application code was originally developed test-first.

## Maintenance and sustainability

The Bridge and small interfaces reduce the changes needed for new pricing policies and provide testable boundaries. Validation and version history mitigate A1 risk R-01, but successful tests do not establish that provider rates are current. The console and fictional data are suitable for demonstration; real deployment would need accessible interfaces, privacy and access control, durable and transactional storage, measurement of energy use and cost, and current rate verification. These trade-offs relate to individual, social, economic, environmental and technical sustainability.
