# Business rules and OCL implementation

Task 2 of the ASE2 brief requires business rules expressed in OCL, correct preconditions and postconditions, navigation and multiplicities, and software implementing those constraints. The marking guide allocates 5 marks to the OCL specification and 5 to the implementation and explanation.

The constraints in business-rules.ocl use the refined A1 logical model. UML Decimal corresponds to OCL Real and Java BigDecimal; Java's ordered lists correspond to OCL Sequence. The status property is String at the public interface, backed internally by EstimateStatus. Association roles use the Java model's property names. The OCL helper validFor(insurance) is a Boolean expression, implemented by checking whether TreatmentItem.chargeErrors(insurance) is empty.

## Rule mapping

| Rule | OCL contract | Java enforcement | Example test |
|---|---|---|---|
| BR1: required relationships and multiplicities | Named invariants on TreatmentCourse, TreatmentItem, TreatmentCharge, EstimateLine and CostEstimate | Non-null constructors and calculator setter; checkedItems, CostEstimate constructor and saveEstimate enforce item/line counts, unique IDs and the owning course | courseRequiresOneOrMoreItemsAndBothActors; estimateRequiresAtLeastOneLineAndNonnegativeLineAmount |
| BR2: positive quantity and complete nonnegative charges | validFor helper; validateCharges postcondition; calculateBaseAmount pre/post | TreatmentItem.chargeErrors, requireValidCharges and calculateBaseAmount; CostEstimationSystem.validateCharges | missingUnitFeeAndProviderFeeAreRejected; insuranceRequiresKnownSurchargeButStandardDoesNot; zeroAndNegativeQuantityAreRejected |
| BR3: correct price and total | Standard and insurance calculator pre/post; updateAmount pre/post; CorrectTotal invariant; SumOfRoundedLines postcondition | BigDecimal multiplication, addition and HALF_UP per line; CostEstimate.calculateTotal and final totalAmount | standardIncludesProviderFeeButNotInsuranceSurcharge; insuranceIncludesBothApplicableAdditionalCharges; storedTotalEqualsSumOfIndividuallyRoundedLines |
| BR4: creation only when pricing is valid | estimateTreatmentCosts pre/post | Check no existing estimate, validate charges and createEstimate; saveEstimate appends a new pending estimate | createsItemisedStandardEstimateAndRecordsAgreement; missingPricePreventsEstimateAndApproval |
| BR5: independently stored revisions | reviseEstimate pre/post; @pre; append(result) | requireCurrentPending, checkedItems, createEstimate and saveEstimate preserve earlier versions while appending a new one | repeatedRevisionsKeepHistoryAndRequireFreshAgreement; missingPriceInRevisionDoesNotChangeOriginalVersionOrPlan; emptyRevisionAndDuplicateItemIdsAreRejected |
| BR6: valid client decisions | recordClientDecision, recordDecision and decideOnEstimate pre/post | ClientDecision enum and current-version guard; additional validation on agreement; mark final state only for AGREED or DECLINED | declineIsRecordedAndEstimateStaysUnapproved; outdatedVersionCannotBeAcceptedOrRevised; invalidClientDecisionIsRejected; reviseIsAnActionAndDoesNotFinaliseEstimate |

## Navigation and multiplicities

| A1 association / multiplicity | OCL representation |
|---|---|
| Course → one client and one practitioner (1) | Each is a single-valued reference, required to be defined: `not self.client.oclIsUndefined()` and `not self.practitioner.oclIsUndefined()`. |
| Course → treatment items (1..*) | `self.treatmentItems->size() >= 1`; every item reference is defined and item IDs are unique. |
| Course → estimates (0..*) | The sequence may be empty or grow without a fixed upper bound; `self.estimates->forAll(e \| e.courseId = self.courseId)` ensures ownership. |
| Estimate → estimate lines (1..*) | `self.estimateLines->size() >= 1`; each line reference must be defined. |
| EstimateLine → one TreatmentItem (1) | `not self.treatmentItem.oclIsUndefined()`. |
| TreatmentItem → one TreatmentCharge (1) | `not self.treatmentCharge.oclIsUndefined()`. |
| TreatmentCharge → one ICostCalculator (1) | `not self.calculator.oclIsUndefined()`. |

Dot navigation accesses a single property or operation. Arrow notation accesses collection operations such as size(), forAll(), isUnique(), collect(), last() and sum(). The single-valued ends have a maximum of one by their declared type; the 0..* estimate history intentionally has no lower bound beyond zero.

## Preconditions and postconditions

Each operation contract is introduced by context and the model operation signature. A precondition specifies what must hold before a successful call; a postcondition specifies what is true after normal completion. Invariants hold for valid model instances. result refers to the returned value of a query or operation with a return type, and @pre refers to a property value at operation entry. Void operations use named pre/post conditions without result.

Example: the revision postcondition uses

```ocl
c.estimates = c.estimates@pre->append(result)
```

This requires every prior history entry to stay in order and the new estimate to be appended, rather than simply comparing the number of estimates. The old version must become SUPERSEDED, retain its total and differ from the new pending version. Unknown identifiers are rejected in Java during lookup; these contracts describe normal completion using known identifiers.

## Financial precision and missing prices

The correct total is the sum of already-rounded estimate-line amounts. The amount of each line is rounded to two decimal places with HALF_UP; totalAmount is calculated once, stored as a final BigDecimal and retained when a revision is created. For example, two raw line amounts of 10.005 become 10.01 each; their total is 20.02, not 20.01. OCL round() chooses the larger of equally close integers, matching HALF_UP for nonnegative values after multiplying by 100 and dividing by 100.

Zero is a known price. An undefined required fee is missing. Draft treatment items may have missing fees; any item included in a saved estimate must satisfy validFor(). The insurance surcharge is required when insurance is selected and optional for standard pricing. Invalid calls are rejected with Java exceptions; a failed estimate or revision does not create a new record.

## Syntax reference

- CP6UA19O Assignment 2 brief, Task 2 and marking guide, pp. 3–4.
- CP6UA19O Module Study Guide, A2 assessment criteria, p. 7.
- Class diagram teaching notes, *2 Class diagram – Sep26*, pp. 18–19 (navigation and association multiplicities).
- Object Management Group (2014), *Object Constraint Language*, version 2.4, clauses 7, 11 and 12. https://www.omg.org/spec/OCL/2.4/PDF

The OCL syntax has been checked against the official specification and the available assignment requirements. The dedicated module OCL lecture slides were not available. Java guards implement the rules and JUnit verifies the behaviours; the OCL file has not been executed in an OCL model checker.
