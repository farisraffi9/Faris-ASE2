package com.lhm.lhmcostestimation;

import com.lhm.lhmcostestimation.data.*;
import com.lhm.lhmcostestimation.estimation.*;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class LHMCostEstimation {
    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            run(input, System.out);
        }
    }

    public static void run(Scanner input, PrintStream out) {
        ICostEstimation system = DemoData.createSystem(
                DemoData.createCourses(new ConsoleEstimatePresenter(out)));
        out.println("LH MEDICAL COMPANY - ESTIMATE TREATMENT COSTS");
        out.println("Demonstration only: fictional clients and charges.");
        while (true) {
            out.println("\nSelect a planned treatment course");
            out.println("1. TC-001 - Standard pricing");
            out.println("2. TC-002 - Insurance-adjusted pricing");
            out.println("3. TC-003 - Missing operation fee");
            out.println("0. Exit");
            String option = read(input, out, "Choice: ");
            if (option == null || option.equals("0")) break;
            String courseId = switch (option) {
                case "1" -> "TC-001";
                case "2" -> "TC-002";
                case "3" -> "TC-003";
                default -> null;
            };
            if (courseId == null) {
                out.println("Please select 0, 1, 2 or 3.");
                continue;
            }
            try {
                reviewCourse(input, out, system, courseId);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                out.println(ex.getMessage());
            }
        }
        out.println("Session ended. Demonstration records are stored in memory only.");
    }

    private static void reviewCourse(Scanner input, PrintStream out, ICostEstimation system, String courseId) {
        TreatmentCourse course = system.getTreatmentCourse(courseId);
        out.println("\nCourse: " + courseId + " | Client: " + course.getClient().getFullName()
                + " | Practitioner: " + course.getPractitioner().getName());
        CostEstimate estimate = course.getLatestEstimate();

        if (estimate == null) {

            if (!system.validateCharges(courseId)) {
                try {
                    system.estimateTreatmentCosts(courseId);
                } catch (IllegalArgumentException ex) {
                    out.println(ex.getMessage());
                }
                out.println("No estimate saved. Check the missing charge with the provider.");
                String fix = read(input, out, "Enter 1 to enter a verified operation fee, or 0 to return: ");
                if (!"1".equals(fix)) return;
                String price = read(input, out, "Verified operation fee (GBP): ");
                if (price == null) return;
                List<TreatmentItem> updated = new ArrayList<>(course.listTreatmentItems());
                for (int i = 0; i < updated.size(); i++) {
                    TreatmentItem item = updated.get(i);
                    if (item.getUnitFee() == null || item.getUnitFee().signum() < 0) {
                        updated.set(i, item.withPricing(item.getQuantity(), new BigDecimal(price)));
                    }
                }
                course.correctPlannedItems(updated);
            }
            estimate = system.estimateTreatmentCosts(courseId);
        }
        course.getPractitioner().presentEstimate(estimate);

        while (estimate.getEstimateStatus() == EstimateStatus.PENDING) {
            out.println("\nClient decision");
            out.println("1. Agree");
            out.println("2. Request changes");
            out.println("3. Decline");
            out.println("0. Return to courses");
            String choice = read(input, out, "Choice: ");
            if (choice == null || choice.equals("0")) return;
            ClientDecision decision = switch (choice) {
                case "1" -> ClientDecision.AGREED;
                case "2" -> ClientDecision.REVISE;
                case "3" -> ClientDecision.DECLINED;
                default -> null;
            };
            if (decision == null) {
                out.println("Please select a valid decision.");
                continue;
            }
            decision = ClientDecision.fromCode(
                    course.getClient().decideOnEstimate(estimate, decision.name()));
            if (decision == ClientDecision.REVISE) {
                try {
                    List<TreatmentItem> updated = requestRevision(input, out, course);
                    if (updated == null) continue;
                    estimate = system.reviseEstimate(estimate.getEstimateId(), updated);
                    out.println("Revision saved separately. Client must review the new estimate.");
                    course.getPractitioner().presentEstimate(estimate);
                } catch (IllegalArgumentException | IllegalStateException ex) {
                    out.println("Revision not saved: " + ex.getMessage());
                    out.println("The previous estimate remains unchanged.");
                }
            } else {
                system.recordClientDecision(estimate.getEstimateId(), decision.name());
                out.println("Client decision recorded: " + estimate.getStatus());
                out.println(estimate.getEstimateStatus() == EstimateStatus.AGREED
                        ? "Estimate and agreement saved against " + courseId + "."
                        : "Estimate remains unapproved.");
            }
        }
        out.println("\nEstimate history (course " + courseId + ")");
        for (CostEstimate saved : course.getEstimates()) {
            out.println(saved.getEstimateId() + " | GBP "
                    + saved.getTotalAmount().toPlainString() + " | " + saved.getStatus());
        }
    }

    private static List<TreatmentItem> requestRevision(Scanner input, PrintStream out, TreatmentCourse course) {
        List<TreatmentItem> items = new ArrayList<>(course.listTreatmentItems());
        out.println("Select the planned item to revise:");
        for (int i = 0; i < items.size(); i++) {
            out.println((i + 1) + ". " + items.get(i).getDescription());
        }
        String option = read(input, out, "Item number (0 to cancel): ");
        if (option == null || option.equals("0")) return null;
        int index = Integer.parseInt(option) - 1;
        if (index < 0 || index >= items.size()) {
            throw new IllegalArgumentException("Invalid item number.");
        }
        TreatmentItem old = items.get(index);
        String quantity = read(input, out, "New quantity (currently " + old.getQuantity() + "): ");
        if (quantity == null) return null;
        String unitFee = read(input, out, "New verified unit fee, GBP (currently " + old.getUnitFee() + "): ");
        if (unitFee == null) return null;
        items.set(index, old.withPricing(Integer.parseInt(quantity), new BigDecimal(unitFee)));
        return items;
    }

    private static String read(Scanner input, PrintStream out, String prompt) {
        out.print(prompt);
        return input.hasNextLine() ? input.nextLine().trim() : null;
    }
}
