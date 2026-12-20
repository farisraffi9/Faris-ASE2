# Design notes

## Assignment 1 model

The selected use case is **Estimate Treatment Costs** (A1 Figures 1–3). The CostEstimationSystem keeps the six operations defined in the system class and principal component interface:

```java
TreatmentCourse getTreatmentCourse(String courseId);
boolean validateCharges(String courseId);
CostEstimate estimateTreatmentCosts(String courseId);
CostEstimate getEstimate(String estimateId);
CostEstimate reviseEstimate(String estimateId, List<TreatmentItem> updatedItems);
void recordClientDecision(String estimateId, String decision);
```

The 12 classes from Figure 2 are retained: Client, ContactPractitioner, TreatmentCourse, TreatmentItem, CostEstimationSystem, CostEstimate, EstimateLine, TreatmentCharge, ConsultationCharge, OperationCharge, VaccinationCharge and MedicineCharge. Figure 4 adds ICostCalculator and its two concrete calculators. Decimal maps to BigDecimal; Date maps to LocalDate.

Relationships:
- Each course has exactly one client, one practitioner, at least one treatment item and zero or more estimates.
- Each estimate has at least one estimate line, referencing one treatment item per line.
- Each treatment item has one charge type; each TreatmentCharge has one calculator.
- Estimates and their amounts are stored separately so a revision does not overwrite history.

## Component structure (A1 Figures 5.1–5.3)

| Component | Java package | Provided interface | Required interface |
|---|---|---|---|
| Treatment Data | data | ITreatmentCourseAccess | — |
| Cost Estimation | estimation | ICostEstimation | ITreatmentCourseAccess, ITreatmentCharge |
| Treatment Charges | charges | ITreatmentCharge | ICostCalculator |
| Pricing Rules | pricing | ICostCalculator | — |

Sequential composition: the system retrieves planned items, delegates charge calculation and creates estimate lines. Hierarchical composition: Cost Estimation uses the Treatment Charges service, which delegates to Pricing Rules. Additive composition is an optional packaging arrangement from the A1 model, not an additional feature. The four packages are logical components within one Java application.

## Bridge and pricing

The four concrete TreatmentCharge subclasses retain calculateCharge(item). The selected ICostCalculator is called through the abstraction. Standard pricing = quantity × unit fee + external fee; insurance pricing adds the applicable surcharge. Each final line is rounded to two decimal places (HALF_UP), then the total is the sum of the rounded lines.

TreatmentChargeService is an implementation adapter, not a new business entity from A1. The system depends on ITreatmentCharge and selects the standard or insurance service. The service calls calculateWithCalculator(), which uses the existing setCostCalculator() and calculateCharge() on the charge. This places the calculator-selection step of Figure 3 inside the adapter rather than the system class. The same charge can use either pricing rule; the previous default calculator is restored in finally. Synchronisation protects this selection and calculation, including overlapping calls on one charge.

## Implementation details beyond the A1 diagrams

| Detail | Reason |
|---|---|
| insuranceAdjusted on TreatmentCourse and CostEstimate | Select the pricing rule; retain the pricing basis for historic estimates. |
| PENDING and SUPERSEDED | Pending estimates await a decision; a successful revision supersedes the old version, preserving its original total. AGREED and DECLINED remain the final client decisions from A1. |
| EstimateStatus and ClientDecision enums | Restrict valid internal states/actions while preserving the original String operation signatures. |
| REVISE | A client action processed through reviseEstimate, not an estimate status or final recordDecision value. |
| Agreement validation | Price completeness is checked before calculation and again on agreement as an additional safeguard for risk R-01. |
| EstimatePresenter (interface added in A2) | Defines the presentation boundary; injected into ContactPractitioner so it does not depend on console I/O. |
| ConsoleEstimatePresenter (class added in A2) | Implements EstimatePresenter and prints the itemised estimate to the console. |
| InMemoryTreatmentCourseAccess, DemoData and console | Implement access, sample data and interaction without adding an unrelated use case. |

Neither EstimatePresenter nor ConsoleEstimatePresenter appears in the ASE1 class diagram (Figure 2). They are implementation additions: ContactPractitioner retains its original presentEstimate(estimate): void operation, which now delegates presentation to EstimatePresenter. ConsoleEstimatePresenter implements that interface. The new types isolate output formatting and make the presentation replaceable and testable; they do not introduce a new treatment use case, change the original domain relationships or replace the Bridge.

Missing charges prevent an approvable estimate. Failed revisions preserve the current version and allow correction. An agreed, declined or superseded version cannot be revised or approved again.

The in-memory repository and complete estimation workflow are designed for a single user/session, not production concurrent updates. Locks on Bridge selection do not make the entire application thread-safe. Persistent storage, access control, current provider prices and transactional updates would be required for deployment.
