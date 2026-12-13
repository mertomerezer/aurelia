package service;

import java.time.LocalDate;

import model.DailyReport;
import model.Order;
import model.Payment;
import persistence.PaymentFileManager;
import persistence.DailyReportPdfFileManager;
import structures.OrderList;
import structures.OrderListNode;
import structures.PaymentLinkedList;
import structures.PaymentNode;

public class DailyReportService {
    private final OrderService orderService;
    private final PaymentFileManager paymentFileManager = new PaymentFileManager();
    private final DailyReportPdfFileManager pdfFileManager = new DailyReportPdfFileManager();

    public DailyReportService(OrderService orderService) {
        if (orderService == null) {
            throw new IllegalArgumentException("Sipariş servisi boş olamaz.");
        }
        this.orderService = orderService;
    }
    public DailyReport generateReport(LocalDate reportDate, String paymentFilePath) {
        if (reportDate == null || paymentFilePath == null || paymentFilePath.length() == 0) {
            return null;
        }

        PaymentLinkedList payments = paymentFileManager.loadPayments(paymentFilePath);
        if (payments == null) {
            return null;
        }

        int paymentCount = 0;
        int paidOrderCount = 0;
        double totalCollected = 0.0;
        StringBuilder paymentDetails = new StringBuilder();
        PaymentNode paymentNode = payments.getHead();

        while (paymentNode != null) {
            Payment payment = paymentNode.getPayment();

            if (payment.getPaidAt().toLocalDate().equals(reportDate)) {
                paymentCount++;
                totalCollected += payment.getPaymentAmount();

                int ordersForPayment = 0;
                OrderList orders = orderService.getOrdersSortedByCreatedAt();
                OrderListNode orderNode = orders.getHead();

                while (orderNode != null) {
                    Order order = orderNode.getOrder();
                    if (order.getPaymentId() == payment.getPaymentId()) {
                        paidOrderCount++;
                        ordersForPayment++;
                    }
                    orderNode = orderNode.getNext();
                }

                if (paymentDetails.length() > 0) {
                    paymentDetails.append('\n');
                }
                paymentDetails.append("Ödeme #")
                        .append(payment.getPaymentId())
                        .append(" | Masa ")
                        .append(payment.getTableNumber())
                        .append(" | ")
                        .append(payment.getPaidAt().toLocalTime().withNano(0))
                        .append(" | ")
                        .append(String.format(java.util.Locale.forLanguageTag("tr-TR"), "%,.2f TL", payment.getPaymentAmount()))
                        .append(" | ")
                        .append(ordersForPayment)
                        .append(" sipariş");
            }

            paymentNode = paymentNode.getNext();
        }

        return new DailyReport(
                reportDate,
                paymentCount,
                paidOrderCount,
                totalCollected,
                paymentDetails.toString());
    }

    public boolean exportToPdf(DailyReport report, String filePath) {
        return pdfFileManager.saveReport(report, filePath);
    }

    public String getLastPdfErrorMessage() {
        return pdfFileManager.getLastErrorMessage();
    }
}
