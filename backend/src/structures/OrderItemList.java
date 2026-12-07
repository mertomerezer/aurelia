package structures;

import model.OrderItem;

public class OrderItemList {
    private OrderItemNode head;
    private OrderItemNode tail;

    public boolean addItem(OrderItem item) {
        if (item == null) {
            return false;
        }

        OrderItemNode newNode = new OrderItemNode(item);

        if (head == null) {
            head = newNode;
            tail = newNode;
        }else {
            tail.setNext(newNode);
            tail = newNode;
        }

        return true;
    }

    public void printItems() {
        if (head == null) {
            System.out.println("Sipariş kalemi yok.");
            return;
        }

        OrderItemNode current = head;
        while (current != null) {
            System.out.println(current.getItem());
            current = current.getNext();
        }
    }

    public OrderItem findItemByProductId(int productId) {
        OrderItemNode current = head;

        while (current != null) {
            if (current.getItem().getProductId() == productId) {
                return current.getItem();
            }

            current = current.getNext();
        }

        return null;
    }

    public boolean removeItemByProductId(int productId) {
        OrderItemNode previous = null;
        OrderItemNode current = head;

        while (current != null && current.getItem().getProductId() != productId) {
            previous = current;
            current = current.getNext();
        }

        if (current == null) {
            return false;
        }

        if (previous == null) {
            head = current.getNext();
        } else {
            previous.setNext(current.getNext());
        }

        if (current == tail) {
            tail = previous;
        }

        if (head == null) {
            tail = null;
        }

        return true;
    }

    public double calculateTotal() {
        double total = 0.0;
        OrderItemNode current = head;

        while (current != null)  {
            OrderItem item = current.getItem();
            total += item.getUnitPrice() * item.getQuantity();
            current = current.getNext();
        }

        return total;
    }

    public String getItemsText() {
        if (head == null) {
            return "Sipariş kalemi yok.";
        }

        String result = "";
        OrderItemNode current = head;

        while (current != null) {
            result += current.getItem().toString() + "\n";
            current = current.getNext();
        }

        return result;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public OrderItemNode getHead() {
        return head;
    }
}
