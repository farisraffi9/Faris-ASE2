package com.lhm.lhmcostestimation;

import com.lhm.lhmcostestimation.charges.*;
import com.lhm.lhmcostestimation.data.*;
import com.lhm.lhmcostestimation.estimation.CostEstimationSystem;
import com.lhm.lhmcostestimation.pricing.*;
import java.math.BigDecimal;
import java.util.List;


public final class DemoData {
    private DemoData() { }

    public static InMemoryTreatmentCourseAccess createCourses() {
        return createCourses(new ConsoleEstimatePresenter(System.out));
    }

    public static InMemoryTreatmentCourseAccess createCourses(EstimatePresenter presenter) {
        InMemoryTreatmentCourseAccess access = new InMemoryTreatmentCourseAccess();
        ContactPractitioner practitioner = new ContactPractitioner("CP-01", "Dr. Morgan", presenter);
        access.addCourse(course("TC-001", "CL-01", "Alex Taylor", practitioner, false, false));
        access.addCourse(course("TC-002", "CL-02", "Jordan Reed", practitioner, true, false));
        access.addCourse(course("TC-003", "CL-03", "Sam Ellis", practitioner, false, true));
        return access;
    }

    private static TreatmentCourse course(String id, String clientId, String name,
            ContactPractitioner practitioner, boolean insured, boolean missingPrice) {
        ICostCalculator calculator = new StandardCostCalculator();
        List<TreatmentItem> items = List.of(
            new TreatmentItem(id + "-01", "Consultation", 2, money("75.00"),
                    money("0.00"), money("10.00"), new ConsultationCharge(calculator)),
            new TreatmentItem(id + "-02", "Operation", 1, missingPrice ? null : money("800.00"),
                    money("100.00"), money("15.00"), new OperationCharge(calculator)),
            new TreatmentItem(id + "-03", "Vaccination", 1, money("50.00"),
                    money("0.00"), money("0.00"), new VaccinationCharge(calculator)),
            new TreatmentItem(id + "-04", "Medicine", 3, money("25.00"),
                    money("0.00"), money("0.00"), new MedicineCharge(calculator))
        );
        return new TreatmentCourse(id, new Client(clientId, name), practitioner, insured, items);
    }

    public static CostEstimationSystem createSystem(ITreatmentCourseAccess access) {
        return new CostEstimationSystem(access,
                new TreatmentChargeService(new StandardCostCalculator()),
                new TreatmentChargeService(new InsuranceAdjustedCalculator()));
    }

    private static BigDecimal money(String value) { return new BigDecimal(value); }
}
