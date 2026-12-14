package app.orders;

import model.Order;
import model.OrderItem;
import model.OrderItemStatus;
import model.OrderStatus;
import service.PaymentResult;
import service.PaymentService;
import service.OrderService;
import structures.OrderItemNode;
import structures.OrderListNode;

import java.time.LocalDateTime;
import java.util.Objects;


public final class OrderStore {
    public enum Status {
        NEW("Yeni"), PREPARING("Hazırlanıyor"), READY("Hazır"),
        DELIVERED("Teslim edildi"), CANCELLED("İptal");

        private final String label;
        Status(String label) { this.label = label; }
        public String label() { return label; }
    }

    public record ProductEntry(int productId, String productName, int quantity, double unitPrice) { }
    public record ItemSnapshot(long id, String productName, int quantity, double unitPrice, Status status) { }
    public record TableSnapshot(int tableNumber, LocalDateTime lastOrderAt, ItemSnapshot[] items) {
        public TableSnapshot { items = items.clone(); }
        @Override public ItemSnapshot[] items() { return items.clone(); }
    }

    private final OrderService orderService;
    private final String orderFilePath;
    private final PaymentService paymentService;
    private final String paymentFilePath;

    public OrderStore(
            OrderService orderService,
            String orderFilePath,
            PaymentService paymentService,
            String paymentFilePath) {
        this.orderService = Objects.requireNonNull(orderService, "orderService");
        this.orderFilePath = Objects.requireNonNull(orderFilePath, "orderFilePath");
        this.paymentService = Objects.requireNonNull(paymentService, "paymentService");
        this.paymentFilePath = Objects.requireNonNull(paymentFilePath, "paymentFilePath");
        if (!orderService.loadOrdersFromFile(orderFilePath)) {
            throw new IllegalStateException("Sipariş dosyası okunamadı: " + orderFilePath);
        }
    }

    public synchronized PaymentResult payTable(int tableNumber) {
        return paymentService.payTable(tableNumber, orderFilePath, paymentFilePath);
    }

    public synchronized boolean submitOrder(int tableNumber, ProductEntry[] products) {
        if (tableNumber < 1 || products == null || products.length == 0) return false;
        // Validate the whole cart before changing the service, so a bad row cannot
        // leave a partially created order behind.
        for (ProductEntry product : products) {
            if (product == null || product.productId() <= 0 || product.productName() == null
                    || product.productName().isBlank() || product.quantity() < 1
                    || product.unitPrice() < 0 || !Double.isFinite(product.unitPrice())) {
                return false;
            }
        }
        Order openOrder = orderService.findOpenForTable(tableNumber);
        boolean created = openOrder == null;
        if (created) {
            openOrder = orderService.createOrder(nextOrderId(), tableNumber, LocalDateTime.now());
            if (openOrder == null) return false;
        }

        for (ProductEntry product : products) {
            for (int unit = 0; unit < product.quantity(); unit++) {
                OrderItem item = new OrderItem(product.productId(), product.productName(), 1, product.unitPrice());
                boolean added = created
                        ? orderService.addItemToOrder(openOrder.getOrderId(), item)
                        : orderService.addItemToOpenOrderForTable(tableNumber, item);
                if (!added) return false;
            }
        }

        if (created && !orderService.submitOrder(openOrder.getOrderId())) return false;
        return save();
    }

    public synchronized TableSnapshot[] getTableOrders() {
        return snapshots(false);
    }

    public synchronized TableSnapshot[] getOpenTableOrders() {
        return snapshots(true);
    }

    private TableSnapshot[] snapshots(boolean openOnly) {
        int orderCount = 0;
        OrderListNode countNode = orderService.getOrdersSortedByCreatedAt().getHead();
        while (countNode != null) {
            if (!countNode.getOrder().isPaid()
                    && (!openOnly || isOpen(countNode.getOrder().getStatus()))
                    && countNode.getOrder().hasItems()) orderCount++;
            countNode = countNode.getNext();
        }
        TableSnapshot[] result = new TableSnapshot[orderCount];
        int resultIndex = 0;
        OrderListNode orderNode = orderService.getOrdersSortedByCreatedAt().getHead();
        while (orderNode != null) {
            Order order = orderNode.getOrder();
            if (!order.isPaid() && (!openOnly || isOpen(order.getStatus()))) {
                int itemCount = 0;
                OrderItemNode countItems = order.getItemsHead();
                while (countItems != null) { itemCount++; countItems = countItems.getNext(); }
                ItemSnapshot[] items = new ItemSnapshot[itemCount];
                int itemIndex = 0;
                OrderItemNode itemNode = order.getItemsHead();
                while (itemNode != null) {
                    OrderItem item = itemNode.getItem();
                    items[itemIndex++] = new ItemSnapshot(item.getItemId(), item.getProductName(), item.getQuantity(),
                            item.getUnitPrice(), fromBackend(item.getStatus()));
                    itemNode = itemNode.getNext();
                }
                if (items.length > 0) result[resultIndex++] = new TableSnapshot(order.getTableNumber(), order.getCreatedAt(), items);
            }
            orderNode = orderNode.getNext();
        }
        if (resultIndex == result.length) return result;
        TableSnapshot[] compact = new TableSnapshot[resultIndex];
        System.arraycopy(result, 0, compact, 0, resultIndex);
        return compact;
    }

    public synchronized void clearTableOrders(int tableNumber) {
        // Keep completed orders in the backend for reporting; open-order queries omit them.
    }

    public synchronized boolean advanceItem(int tableNumber, long itemId) {
        if (itemId <= 0 || itemId > Integer.MAX_VALUE) return false;
        return orderService.advanceOrderItemStatus((int) itemId) && save();
    }

    public synchronized boolean markItemDelivered(int tableNumber, long itemId) {
        if (itemId <= 0 || itemId > Integer.MAX_VALUE) return false;
        return orderService.deliverOrderItem((int) itemId) && save();
    }

    public synchronized boolean cancelItem(int tableNumber, long itemId) {
        if (itemId <= 0 || itemId > Integer.MAX_VALUE) return false;
        return orderService.cancelOrderItem((int) itemId) && save();
    }

    private int nextOrderId() {
        int next = 1;
        OrderListNode node = orderService.getOrdersSortedByCreatedAt().getHead();
        while (node != null) {
            next = Math.max(next, node.getOrder().getOrderId() + 1);
            node = node.getNext();
        }
        return next;
    }

    private boolean save() {
        return orderService.saveOrdersToFile(orderFilePath);
    }

    private boolean isOpen(OrderStatus status) {
        return status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED;
    }

    private Status fromBackend(OrderItemStatus status) {
        return switch (status) {
            case NEW -> Status.NEW;
            case PREPARING -> Status.PREPARING;
            case READY -> Status.READY;
            case DELIVERED -> Status.DELIVERED;
            case CANCELLED -> Status.CANCELLED;
        };
    }
}
