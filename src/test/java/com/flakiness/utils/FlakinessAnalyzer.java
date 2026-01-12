package com.flakiness.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.TestNG;
import org.testng.xml.XmlClass;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlTest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility to run tests multiple times and analyze failure patterns
 */
public class FlakinessAnalyzer {
    private static final Logger logger = LoggerFactory.getLogger(FlakinessAnalyzer.class);

    public static void main(String[] args) {
        String testClassName = args.length > 0 ? args[0] : "com.flakiness.tests.flaky.FlakyWaitConditionsTest";
        int iterations = args.length > 1 ? Integer.parseInt(args[1]) : 5;

        logger.info("Starting Flakiness Analysis for: {} over {} iterations", testClassName, iterations);

        Map<String, TestResult> results = new HashMap<>();

        for (int i = 1; i <= iterations; i++) {
            logger.info("Iteration {}/{}", i, iterations);
            runTest(testClassName, results);
        }

        printReport(testClassName, iterations, results);
    }

    private static void runTest(String className, Map<String, TestResult> results) {
        TestNG testng = new TestNG();
        XmlSuite suite = new XmlSuite();
        suite.setName("FlakinessAnalysisSuite");

        XmlTest test = new XmlTest(suite);
        test.setName("FlakinessAnalysisTest");

        List<XmlClass> classes = new ArrayList<>();
        classes.add(new XmlClass(className));
        test.setXmlClasses(classes);

        List<XmlSuite> suites = new ArrayList<>();
        suites.add(suite);
        testng.setXmlSuites(suites);
        testng.setUseDefaultListeners(false);

        // Capture results
        TestListener listener = new TestListener(results);
        testng.addListener(listener);

        testng.run();
    }

    private static void printReport(String className, int iterations, Map<String, TestResult> results) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FLAKINESS ANALYSIS REPORT");
        System.out.println("Target Class: " + className);
        System.out.println("Total Iterations: " + iterations);
        System.out.println("=".repeat(60));

        results.forEach((method, stats) -> {
            double failureRate = (double) stats.failures / stats.total * 100;
            System.out.printf("\nMethod: %-40s\n", method);
            System.out.printf("  Passes:   %d\n", stats.passes);
            System.out.printf("  Failures: %d\n", stats.failures);
            System.out.printf("  Failure Rate: %.1f%%\n", failureRate);

            if (!stats.errorMessages.isEmpty()) {
                System.out.println("  Top Error Types:");
                stats.errorMessages.entrySet().stream()
                        .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                        .limit(3)
                        .forEach(entry -> System.out.printf("    - %s (%d times)\n", entry.getKey(), entry.getValue()));
            }

            // Simple diagnosis
            String diagnosis = diagnose(stats, failureRate);
            System.out.println("  Diagnosis: " + diagnosis);
        });
        System.out.println("=".repeat(60) + "\n");
    }

    private static String diagnose(TestResult stats, double failureRate) {
        if (failureRate == 0)
            return "✅ STABLE - No issues detected.";
        if (failureRate == 100)
            return "❌ BROKEN - Consistent failure (likely a bug or environmental issue).";

        boolean hasTimeouts = stats.errorMessages.keySet().stream().anyMatch(msg -> msg.contains("Timeout"));
        boolean hasStale = stats.errorMessages.keySet().stream().anyMatch(msg -> msg.contains("Stale"));
        boolean hasInterrupted = stats.errorMessages.keySet().stream().anyMatch(msg -> msg.contains("intercepted"));

        if (hasTimeouts && failureRate > 20)
            return "⚠️ HIGH FLAKINESS - Likely timing-based race condition or slow environment.";
        if (hasStale)
            return "⚠️ STALENESS - Likely missing re-fetch logic after DOM re-renders.";
        if (hasInterrupted)
            return "⚠️ UI OVERLAP - Likely elements blocking each other (check viewport/resolution).";

        return "⚠️ RANDOM FLAKINESS - Needs manual investigation.";
    }

    private static class TestResult {
        int passes = 0;
        int failures = 0;
        int total = 0;
        Map<String, Integer> errorMessages = new HashMap<>();
    }

    private static class TestListener extends org.testng.TestListenerAdapter {
        private final Map<String, TestResult> results;

        public TestListener(Map<String, TestResult> results) {
            this.results = results;
        }

        @Override
        public void onTestSuccess(org.testng.ITestResult tr) {
            TestResult stats = results.computeIfAbsent(tr.getName(), k -> new TestResult());
            stats.passes++;
            stats.total++;
        }

        @Override
        public void onTestFailure(org.testng.ITestResult tr) {
            TestResult stats = results.computeIfAbsent(tr.getName(), k -> new TestResult());
            stats.failures++;
            stats.total++;
            String error = tr.getThrowable().getClass().getSimpleName();
            stats.errorMessages.put(error, stats.errorMessages.getOrDefault(error, 0) + 1);
        }
    }
}
