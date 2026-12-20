package com.lhm.lhmcostestimation;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConsoleWorkflowTest {
    private String runConsole(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(input);
                PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            LHMCostEstimation.run(scanner, out);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void standardEstimateCanBeAgreedFromConsole() {
        String output = runConsole("1\n1\n0\n");
        assertTrue(output.contains("Total estimated cost: GBP 1175.00"));
        assertTrue(output.contains("EST-001 | GBP 1175.00 | AGREED"));
        assertTrue(output.contains("Presented by: Dr. Morgan"));
    }

    @Test
    void insuredEstimateCanBeDeclinedFromConsole() {
        String output = runConsole("2\n3\n0\n");
        assertTrue(output.contains("Pricing: Insurance-adjusted"));
        assertTrue(output.contains("Total estimated cost: GBP 1200.00"));
        assertTrue(output.contains("EST-001 | GBP 1200.00 | DECLINED"));
        assertTrue(output.contains("Estimate remains unapproved."));
    }

    @Test
    void missingPriceIsReportedAndCannotBeAgreed() {
        String output = runConsole("3\n0\n0\n");
        assertTrue(output.contains("missing unit fee"));
        assertTrue(output.contains("No estimate saved."));
        assertFalse(output.contains("EST-001"));
        assertFalse(output.contains("Client decision recorded"));
    }

    @Test
    void missingPriceCanBeCorrectedAndEstimateAgreed() {
        String output = runConsole("3\n1\n800\n1\n0\n");
        assertTrue(output.contains("No estimate saved."));
        assertTrue(output.contains("EST-001 | GBP 1175.00 | AGREED"));
    }

    @Test
    void repeatedRevisionsAreShownInHistory() {
        String output = runConsole("1\n2\n1\n3\n75\n2\n1\n1\n75\n1\n0\n");
        assertTrue(output.contains("EST-001 | GBP 1175.00 | SUPERSEDED"));
        assertTrue(output.contains("EST-002 | GBP 1250.00 | SUPERSEDED"));
        assertTrue(output.contains("EST-003 | GBP 1100.00 | AGREED"));
    }

    @Test
    void rejectedRevisionDoesNotCreateASecondVersion() {
        String output = runConsole("1\n2\n1\n0\n75\n1\n0\n");
        assertTrue(output.contains("Revision not saved"));
        assertTrue(output.contains("The previous estimate remains unchanged."));
        assertTrue(output.contains("EST-001 | GBP 1175.00 | AGREED"));
        assertFalse(output.contains("EST-002"));
    }

    @Test
    void invalidMenuAndDecisionAreHandledThenClientCanContinue() {
        String output = runConsole("x\n1\n99\n1\n0\n");
        assertTrue(output.contains("Please select 0, 1, 2 or 3."));
        assertTrue(output.contains("Please select a valid decision."));
        assertTrue(output.contains("EST-001 | GBP 1175.00 | AGREED"));
    }

    @Test
    void exitingBeforeDecisionDoesNotRecordAgreement() {
        String output = runConsole("1\n0\n0\n");
        assertTrue(output.contains("Total estimated cost: GBP 1175.00"));
        assertFalse(output.contains("Client decision recorded"));
        assertTrue(output.contains("Session ended"));
    }
}
