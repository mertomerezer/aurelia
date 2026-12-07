package model;

public class KitchenItemTask {

    private final int orderId;
    private final OrderItem item;
    private boolean cancelled;

    public KitchenItemTask(int orderId, OrderItem item) {
        this.orderId = orderId;
        this.item = item;
    }

    public  int getOrderId() {
        return orderId;
    }

    public OrderItem getItem() {
        return item;
    }

    public void cancel() {
        cancelled = true;
    }

    public boolean isCancelled() {
        return cancelled;
    }
}
