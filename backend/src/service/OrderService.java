package service;

import model.OrderStatus;
import structures.OrderList;
import structures.OrderQueue;
import model.Order;
import java.time.LocalDateTime;
import model.OrderItem;

public class OrderService {
    private final OrderList orderList;
    private final OrderQueue kitchenQueue;

    public OrderService() {
        this.orderList = new OrderList();
        this.kitchenQueue = new OrderQueue();
    }

    public Order createOrder(int orderId, int tableNumber, LocalDateTime createdAt) {

        if (orderId <= 0 || tableNumber <= 0 || createdAt == null) {
            return null;
        }

        Order order = new Order(orderId, tableNumber, createdAt, OrderStatus.RECEIVED);

        if (!orderList.addOrder(order)) {
            return null;
        }

        return order;
    }

    public boolean submitOrder(int orderId) {
        Order order = findOrderById(orderId);

        if (order == null || order.getStatus() != OrderStatus.RECEIVED || !order.hasItems()) {

            return false;
        }

        if (!kitchenQueue.enqueue(order)) {
            return false;
        }

        order.setStatus(OrderStatus.QUEUED);
        return true;
    }

    public Order findOrderById(int orderId) {
        return orderList.findOrderById(orderId);
    }

    public Order takeNextOrderForKitchen() {
        Order order = kitchenQueue.dequeue();

        if (order  == null) {
            return null;
        }

        order.setStatus(OrderStatus.PREPARING);
        return order;
    }

    public boolean advanceOrderStatus(int orderId) {
        Order order = findOrderById(orderId);

        if (order == null) {
            return false;
        }

        if (order.getStatus() == OrderStatus.PREPARING) {
             order.setStatus(OrderStatus.READY);
             return true;
        }

        if (order.getStatus() == OrderStatus.READY) {
            order.setStatus(OrderStatus.DELIVERED);
            return true;
        }

        return false;
    }

    public boolean cancelOrder(int orderId) {
        Order order = findOrderById(orderId);

        if (order == null) {
            return false;
        }

        if (order.getStatus() == OrderStatus.RECEIVED) {
            order.setStatus(OrderStatus.CANCELLED);
            return true;
        }

        if (order.getStatus() == OrderStatus.QUEUED) {
            if (!kitchenQueue.removeOrderById(orderId)) {
                return false;
            }

            order.setStatus(OrderStatus.CANCELLED);
            return true;
        }

        if (order.getStatus() == OrderStatus.PREPARING) {
            order.setStatus(OrderStatus.CANCELLED);
            return true;
        }

        return false;
    }
    public boolean addItemToOrder(int orderId, OrderItem item) {
        Order order = findOrderById(orderId);

        if (order == null
                || order.getStatus() == OrderStatus.DELIVERED
                || item == null
                || item.getProductId() <= 0
                || item.getProductName() == null
                || item.getProductName().length() == 0
                || item.getQuantity() <= 0
                || item.getUnitPrice() < 0
                || item.getUnitPrice() != item.getUnitPrice()
                || item.getUnitPrice() > Double.MAX_VALUE) {
            return false;
        }

        return order.addItem(item);
    }

    public boolean removeItemFromOrder(int orderId, int productId) {
        Order order = findOrderById(orderId);

        if (order == null
                || order.getStatus() == OrderStatus.DELIVERED
                || productId <= 0) {
            return false;
        }

        return order.removeItemByProductId(productId);
    }

    public boolean updateItemQuantity(int orderId, int productId, int newQuantity) {
        Order order = findOrderById(orderId);

        if (order == null
                || order.getStatus() == OrderStatus.DELIVERED
                || productId <= 0
                || newQuantity <= 0) {
            return false;
        }

        OrderItem item = order.findItemByProductId(productId);

        if (item == null) {
            return false;
        }

        item.setQuantity(newQuantity);
        return true;
    }

     public Double calculateOrderTotal(int orderId) {
        Order order = findOrderById(orderId);

        if (order == null) {
            return null;
        }

        return order.calculateTotal();
     }

     public String getOrderItemsText(int orderId) {
        Order order = findOrderById(orderId);

        if (order == null) {
            return null;
        }

        return order.getItemsText();
     }
}
