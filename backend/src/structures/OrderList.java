package structures;

import model.Order;
import model.OrderStatus;

public class OrderList {
    private OrderListNode head;
    private OrderListNode tail;

    public boolean addOrder(Order order) {
        if (order == null || findOrderById(order.getOrderId()) != null) {
            return false;
        }

        OrderListNode newNode = new OrderListNode(order);

        if (head == null) {
            head = newNode;
            tail = newNode;
        }else {
            tail.setNext(newNode);
            tail = newNode;
        }

        return true;
    }

    public Order findOrderById(int orderId) {
        OrderListNode current = head;

        while (current != null) {
            if (current.getOrder().getOrderId() == orderId) {
                return current.getOrder();
            }
            current = current.getNext();
        }
        return null;
    }

    public OrderList findOrdersByTableNumber(int tableNumber) {
        OrderList result = new OrderList();
        OrderListNode current = head;

        while (current != null) {
            Order order = current.getOrder();

            if (order.getTableNumber() == tableNumber) {
                result.addOrder(order);
            }

            current = current.getNext();
        }

        return result;
    }

    public OrderList findOrdersByStatus(OrderStatus status) {
        OrderList result = new OrderList();

        if (status == null) {
            return result;
        }

        OrderListNode current = head;

        while (current != null) {
            Order order = current.getOrder();

            if (order.getStatus() == status) {
                result.addOrder(order);
            }

            current = current.getNext();
        }

        return result;
    }

    public OrderList getOrdersSortedByCreatedAt() {
        OrderList sortedOrders = new OrderList();
        OrderListNode current = head;

        while (current != null) {
            sortedOrders.insertOrderByCreatedAt(current.getOrder());
            current = current.getNext();
        }

        return sortedOrders;
    }

    private void insertOrderByCreatedAt(Order order) {
        OrderListNode newNode = new OrderListNode(order);

        if (head == null) {
            head = newNode;
            tail = newNode;
            return;
        }

        if (order.getCreatedAt().isBefore(head.getOrder().getCreatedAt())) {
            newNode.setNext(head);
            head = newNode;
            return;
        }

        OrderListNode current = head;

        while (current.getNext() != null
                && !order.getCreatedAt().isBefore(
                current.getNext().getOrder().getCreatedAt())) {
            current = current.getNext();
        }

        newNode.setNext(current.getNext());
        current.setNext(newNode);

        if (newNode.getNext() == null) {
            tail = newNode;
        }
    }

    public boolean hasOpenOrderForTable(int tableNumber) {
        OrderListNode current = head;

        while (current != null) {
            Order order = current.getOrder();

            if (order.getTableNumber() == tableNumber && order.getStatus() != OrderStatus.DELIVERED && order.getStatus() != OrderStatus.CANCELLED) {
                return true;
            }

            current = current.getNext();
        }
        return false;
    }

    public Order findOpenOrderForTable(int tableNumber) {
        if (tableNumber <= 0) {
            return null;
        }

        OrderListNode current = head;

        while (current != null) {
            Order order = current.getOrder();

            if (order.getTableNumber() == tableNumber && order.getStatus() != OrderStatus.DELIVERED && order.getStatus() != OrderStatus.CANCELLED) {
                return order;
            }

            current = current.getNext();
        }

        return null;
    }

    public void printOrders() {
        if (head == null) {
            System.out.println("Sipariş kaydı yok.");
            return;
        }

        OrderListNode current = head;

        while (current != null) {
            System.out.println(current.getOrder());
            current = current.getNext();
        }
    }

    public boolean isEmpty() {

        return head == null;
    }

    public OrderListNode getHead() {
        return head;
    }

    public void replaceWith(OrderList source) {
        if (source == null || source == this) {
            return;
        }

        this.head = source.head;
        this.tail = source.tail;
    }
}
