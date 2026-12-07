package app.orders;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Geçici uygulama içi sipariş deposu. Uygulama kapanınca kayıtlar sıfırlanır. */
public final class OrderStore {

    public enum Status {
        NEW("Yeni"),
        PREPARING("Hazırlanıyor"),
        READY("Hazır"),
        DELIVERED("Teslim edildi"),
        CANCELLED("İptal");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        public Status next() {
            return switch (this) {
                case NEW -> PREPARING;
                case PREPARING -> READY;
                default -> this;
            };
        }
    }

    public record ProductEntry(String productName, int quantity, double unitPrice) {
    }

    public record ItemSnapshot(long id, String productName, int quantity, double unitPrice, Status status) {
    }

    public record TableSnapshot(int tableNumber, LocalDateTime lastOrderAt, List<ItemSnapshot> items) {
        public TableSnapshot {
            items = List.copyOf(items);
        }
    }

    private static final class OrderItem {
        private final long id;
        private final String productName;
        private final int quantity;
        private final double unitPrice;
        private Status status = Status.NEW;

        private OrderItem(long id, String productName, int quantity, double unitPrice) {
            this.id = id;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        private ItemSnapshot snapshot() {
            return new ItemSnapshot(id, productName, quantity, unitPrice, status);
        }
    }

    private static final class TableOrder {
        private final int tableNumber;
        private final List<OrderItem> items = new ArrayList<>();
        private LocalDateTime lastOrderAt;

        private TableOrder(int tableNumber) {
            this.tableNumber = tableNumber;
        }

        private TableSnapshot snapshot() {
            return new TableSnapshot(
                    tableNumber,
                    lastOrderAt,
                    items.stream().map(OrderItem::snapshot).toList()
            );
        }
    }

    private final Map<Integer, TableOrder> tableOrders = new LinkedHashMap<>();
    private long nextItemId = 1;

    public synchronized void submitOrder(int tableNumber, List<ProductEntry> products) {
        if (tableNumber < 1) {
            throw new IllegalArgumentException("Masa numarası geçersiz.");
        }
        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("Sipariş en az bir ürün içermeli.");
        }

        LocalDateTime orderTime = LocalDateTime.now();
        TableOrder tableOrder = tableOrders.computeIfAbsent(tableNumber, TableOrder::new);
        for (ProductEntry product : products) {
            if (product == null || product.productName() == null || product.productName().isBlank()
                    || product.quantity() < 1 || product.unitPrice() < 0) {
                throw new IllegalArgumentException("Sipariş ürün bilgisi geçersiz.");
            }
            for (int unit = 0; unit < product.quantity(); unit++) {
                tableOrder.items.add(new OrderItem(
                        nextItemId++, product.productName(), 1, product.unitPrice()
                ));
            }
        }
        tableOrder.lastOrderAt = orderTime;
    }

    public synchronized List<TableSnapshot> getTableOrders() {
        return tableOrders.values().stream().map(TableOrder::snapshot).toList();
    }

    public synchronized void clearTableOrders(int tableNumber) {
        tableOrders.remove(tableNumber);
    }

    public synchronized boolean advanceItem(int tableNumber, long itemId) {
        OrderItem item = findItem(tableNumber, itemId);
        if (item == null || item.status == Status.READY
                || item.status == Status.CANCELLED || item.status == Status.DELIVERED) {
            return false;
        }
        item.status = item.status.next();
        return true;
    }

    public synchronized boolean markItemDelivered(int tableNumber, long itemId) {
        OrderItem item = findItem(tableNumber, itemId);
        if (item == null || item.status != Status.READY) {
            return false;
        }
        item.status = Status.DELIVERED;
        return true;
    }

    public synchronized boolean cancelItem(int tableNumber, long itemId) {
        OrderItem item = findItem(tableNumber, itemId);
        if (item == null || item.status == Status.CANCELLED || item.status == Status.DELIVERED) {
            return false;
        }
        item.status = Status.CANCELLED;
        return true;
    }

    private OrderItem findItem(int tableNumber, long itemId) {
        TableOrder tableOrder = tableOrders.get(tableNumber);
        if (tableOrder == null) {
            return null;
        }
        return tableOrder.items.stream().filter(item -> item.id == itemId).findFirst().orElse(null);
    }
}
