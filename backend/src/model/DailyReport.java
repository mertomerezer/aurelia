package model;

import java.time.LocalDate;

public class DailyReport {
    private final LocalDate reportDate;
    private final int paymentCount;
    private final int paidOrderCount;
    private final double totalCollected;
    private final String paymentDetails;

    public DailyReport(
            LocalDate reportDate,
            int paymentCount,
            int paidOrderCount,
            double totalCollected,
            String paymentDetails) {
        this.reportDate = reportDate;
        this.paymentCount = paymentCount;
        this.paidOrderCount = paidOrderCount;
        this.totalCollected = totalCollected;
        this.paymentDetails = paymentDetails;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public int getPaymentCount() {
        return paymentCount;
    }

    public int getPaidOrderCount() {
        return paidOrderCount;
    }

    public double getTotalCollected() {
        return totalCollected;
    }

    public String getPaymentDetails() {
        return paymentDetails;
    }
}
