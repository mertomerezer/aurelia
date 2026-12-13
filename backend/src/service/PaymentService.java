package service;

import java.time.LocalDateTime;

import model.Order;
import model.OrderItem;
import model.OrderItemStatus;
import model.OrderStatus;
import model.Payment;
import persistence.PaymentFileManager;
import structures.OrderItemNode;
import structures.OrderList;
import structures.OrderListNode;
import structures.PaymentLinkedList;
import structures.PaymentNode;

public class PaymentService {
    private final OrderService orderService;
    private final PaymentFileManager paymentFileManager = new PaymentFileManager();

    private PaymentLinkedList payments = new PaymentLinkedList();
    private boolean paymentsLoaded;

    public PaymentService(OrderService orderService) {
        if (orderService == null) {
            throw new IllegalArgumentException("Sipariş servisi boş olamaz.");
        }

        this.orderService = orderService;
    }

    public boolean loadPaymentsFromFile(String filePath) {
        paymentsLoaded = false;

        PaymentLinkedList loadedPayments =
                paymentFileManager.loadPayments(filePath);

        if (loadedPayments == null) {
            return false;
        }

        payments = loadedPayments;
        paymentsLoaded = true;
        return true;
    }

    public PaymentResult payTable(
            int tableNumber,
            String ordersFilePath,
            String paymentsFilePath) {

        if (tableNumber <= 0
                || ordersFilePath == null
                || ordersFilePath.length() == 0
                || paymentsFilePath == null
                || paymentsFilePath.length() == 0
                || !paymentsLoaded) {
            return failure("Ödeme bilgileri geçersiz veya ödeme geçmişi yüklenmemiş.");
        }

        OrderList tableOrders =
                orderService.findOrdersByTableNumber(tableNumber);
        OrderListNode orderNode = tableOrders.getHead();

        boolean hasUnpaidOrders = false;
        double totalAmount = 0.0;

        while (orderNode != null) {
            Order order = orderNode.getOrder();

            if (!order.isPaid() && order.getStatus() != OrderStatus.CANCELLED) {
                if (order.getStatus() != OrderStatus.DELIVERED) {
                    return failure("Masadaki tüm siparişler teslim edilmeden ödeme alınamaz.");
                }

                hasUnpaidOrders = true;
                OrderItemNode itemNode = order.getItemsHead();

                while (itemNode != null) {
                    OrderItem item = itemNode.getItem();

                    if (item.getStatus() != OrderItemStatus.CANCELLED) {
                        if (item.getStatus() != OrderItemStatus.DELIVERED) {
                            return failure("Masadaki tüm ürünler teslim edilmeden ödeme alınamaz.");
                        }

                        totalAmount += item.getUnitPrice() * item.getQuantity();
                    }

                    itemNode = itemNode.getNext();
                }
            }

            orderNode = orderNode.getNext();
        }

        if (!hasUnpaidOrders) {
            return failure("Masada ödenecek sipariş bulunamadı.");
        }

        if (totalAmount <= 0
                || Double.isNaN(totalAmount)
                || Double.isInfinite(totalAmount)) {
            return failure("Ödeme tutarı geçersiz.");
        }

        int paymentId = findNextPaymentId();

        if (paymentId <= 0) {
            return failure("Yeni ödeme numarası oluşturulamadı.");
        }

        Payment payment = new Payment(
                paymentId,
                tableNumber,
                totalAmount,
                LocalDateTime.now());

        PaymentLinkedList updatedPayments = copyPaymentsWith(payment);

        if (updatedPayments == null) {
            return failure("Ödeme kaydı oluşturulamadı.");
        }

        if (!paymentFileManager.savePayments(
                updatedPayments, paymentsFilePath)) {
            paymentFileManager.savePayments(payments, paymentsFilePath);
            return failure("Ödeme dosyaya kaydedilemedi.");
        }

        setPaymentIdForUnpaidOrders(tableOrders, paymentId);

        if (!orderService.saveOrdersToFile(ordersFilePath)) {
            rollbackPaymentId(tableOrders, paymentId);

            boolean ordersRestored =
                    orderService.saveOrdersToFile(ordersFilePath);
            boolean paymentsRestored =
                    paymentFileManager.savePayments(payments, paymentsFilePath);

            if (!ordersRestored || !paymentsRestored) {
                return failure("Kayıt başarısız oldu; dosyaları kontrol etmek gerekiyor.");
            }

            return failure("Siparişler kaydedilemedi; ödeme geri alındı.");
        }

        payments = updatedPayments;
        return new PaymentResult(true, "Ödeme başarıyla alındı.", payment);
    }

    private int findNextPaymentId() {
        int maximumId = 0;
        PaymentNode current = payments.getHead();

        while (current != null) {
            int currentId = current.getPayment().getPaymentId();

            if (currentId > maximumId) {
                maximumId = currentId;
            }

            current = current.getNext();
        }

        if (maximumId == Integer.MAX_VALUE) {
            return -1;
        }

        return maximumId + 1;
    }

    private PaymentLinkedList copyPaymentsWith(Payment newPayment) {
        PaymentLinkedList copy = new PaymentLinkedList();
        PaymentNode current = payments.getHead();

        while (current != null) {
            if (!copy.addPayment(current.getPayment())) {
                return null;
            }

            current = current.getNext();
        }

        if (!copy.addPayment(newPayment)) {
            return null;
        }

        return copy;
    }

    private void setPaymentIdForUnpaidOrders(
            OrderList tableOrders,
            int paymentId) {
        OrderListNode current = tableOrders.getHead();

        while (current != null) {
            Order order = current.getOrder();

            if (!order.isPaid()
                    && order.getStatus() != OrderStatus.CANCELLED) {
                order.setPaymentId(paymentId);
            }

            current = current.getNext();
        }
    }

    private void rollbackPaymentId(
            OrderList tableOrders,
            int paymentId) {
        OrderListNode current = tableOrders.getHead();

        while (current != null) {
            Order order = current.getOrder();

            if (order.getPaymentId() == paymentId) {
                order.setPaymentId(0);
            }

            current = current.getNext();
        }
    }
    private PaymentResult failure(String message) {
        return new PaymentResult(false, message, null);
    }
}