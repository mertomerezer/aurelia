package service;

import model.OrderStatus;
import structures.OrderList;
import structures.OrderQueue;
import model.Order;
import java.time.LocalDateTime;
import model.OrderItem;
import model.OrderItemStatus;
import persistence.OrderFileManager;
import structures.OrderListNode;
import structures.KitchenItemTaskQueue;
import model.KitchenItemTask;
import structures.KitchenItemTaskNode;

public class OrderService {
    private final OrderList orderList;
    private final OrderQueue kitchenQueue;
    private final OrderFileManager orderFileManager;
    private final KitchenItemTaskQueue kitchenItemTaskQueue;
    private KitchenItemTaskNode activeKitchenTasksHead;
    private KitchenItemTaskNode activeKitchenTasksTail;
    private int nextOrderItemId = 1;

    public OrderService() {
        this.orderList = new OrderList();
        this.kitchenQueue = new OrderQueue();
        this.orderFileManager = new OrderFileManager();
        this.kitchenItemTaskQueue = new KitchenItemTaskQueue();
    }

    public Order createOrder(int orderId, int tableNumber, LocalDateTime createdAt) {

        if (orderId <= 0 || tableNumber <= 0 || createdAt == null || hasOpenOrderForTable(tableNumber)) {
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

    public boolean saveOrdersToFile(String filePath) {
        return orderFileManager.saveOrders(orderList, kitchenItemTaskQueue, activeKitchenTasksHead, filePath);
    }

    public boolean loadOrdersFromFile(String filePath) {
        if (!orderFileManager.loadOrders(
                orderList, kitchenItemTaskQueue, filePath)) {
            return false;
        }
        activeKitchenTasksHead = null;
        activeKitchenTasksTail = null;
        nextOrderItemId = 1;
        kitchenQueue.clear();

        OrderListNode current = orderList.getHead();

        while (current != null) {
            Order order = current.getOrder();
            structures.OrderItemNode itemNode = order.getItemsHead();
            while (itemNode != null) {
                OrderItem item = itemNode.getItem();
                if (item.getItemId() <= 0) {
                    item.setItemId(nextOrderItemId);
                }
                nextOrderItemId = Math.max(nextOrderItemId, item.getItemId() + 1);
                itemNode = itemNode.getNext();
            }

            if (order.getStatus() == OrderStatus.QUEUED
                    || (order.getStatus() == OrderStatus.PREPARING
                    && !order.isMainPreparationComplete())) {
                order.setStatus(OrderStatus.QUEUED);

                if (!kitchenQueue.enqueue(order)) {
                    return false;
                }
            } else if (order.getStatus() == OrderStatus.PREPARING
                    && order.isMainPreparationComplete()
                    && !order.hasPendingKitchenItemTasks()) {
                order.setStatus(OrderStatus.READY);
            }
            current = current.getNext();
        }

        return true;
    }

    public boolean hasOpenOrderForTable(int tableNumber) {
        if (tableNumber <= 0) {
            return false;
        }

        return orderList.hasOpenOrderForTable(tableNumber);
    }

    public Order findOpenForTable(int tableNumber) {
        if (tableNumber <= 0) {
            return null;
        }

        return orderList.findOpenOrderForTable(tableNumber);
    }

    public  boolean addItemToOpenOrderForTable(int tableNumber, OrderItem item) {
        Order order = findOpenForTable(tableNumber);

        if (order == null || item == null) {
            return  false;
        }

        return addItemToOrder(order.getOrderId(), item);
    }

    public Order takeNextOrderForKitchen() {
        Order order = kitchenQueue.dequeue();

        if (order  == null) {
            return null;
        }

        order.setStatus(OrderStatus.PREPARING);
        return order;
    }

    public KitchenItemTask takeNextKitchenItemTask() {
        KitchenItemTask task = kitchenItemTaskQueue.dequeue();

        while (task != null) {
            Order order = findOrderById(task.getOrderId());

            if (order != null && order.getStatus() != OrderStatus.CANCELLED && order.getStatus() != OrderStatus.DELIVERED) {
               KitchenItemTaskNode activeNode = new KitchenItemTaskNode(task);

               if (activeKitchenTasksHead == null) {
                   activeKitchenTasksHead = activeNode;
                   activeKitchenTasksTail = activeNode;
               } else {
                   activeKitchenTasksTail.setNext(activeNode);
                   activeKitchenTasksTail = activeNode;
               }

                return task;
            }

            task = kitchenItemTaskQueue.dequeue();
        }

        return null;
    }

    public boolean completeKitchenItemTask(KitchenItemTask task) {
        if (task == null) {
            return false;
        }

        KitchenItemTaskNode previous = null;
        KitchenItemTaskNode current = activeKitchenTasksHead;

        while (current != null && current.getTask() != task) {
            previous = current;
            current = current.getNext();
        }

        if (current == null) {
            return false;
        }

        if (previous == null) {
            activeKitchenTasksHead = current.getNext();
        } else {
            previous.setNext(current.getNext());
        }

        if (current == activeKitchenTasksTail) {
            activeKitchenTasksTail = previous;
        }

        if (activeKitchenTasksHead == null) {
            activeKitchenTasksTail = null;
        }

        Order order = findOrderById(task.getOrderId());

        if (order == null || order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.DELIVERED) {
            return false;
        }

        order.completePendingKitchenItemTask();
        return true;
    }

    private int reduceActiveKitchenTaskQuantity(int orderId, int productId, int quantityToReduce) {
        if (quantityToReduce <= 0) {
            return 0;
        }

        int remainingReduction = quantityToReduce;
        int reducedQuantity = 0;
        KitchenItemTaskNode current = activeKitchenTasksHead;

        while (current != null && remainingReduction > 0) {
            KitchenItemTask task = current.getTask();

            if (task.getOrderId() == orderId && task.getItem().getProductId() == productId && !task.isCancelled()) {
                int taskQuantity = task.getItem().getQuantity();

                if (taskQuantity <= remainingReduction) {
                    task.cancel();
                    remainingReduction -= taskQuantity;
                    reducedQuantity += taskQuantity;
                } else {
                    task.getItem().setQuantity(taskQuantity - remainingReduction);
                    reducedQuantity += remainingReduction;
                    remainingReduction = 0;
                }
            }

            current = current.getNext();
        }

        return reducedQuantity;
    }

    private void cancelActiveKitchenTasksForItem(int orderId, int productId) {
        KitchenItemTaskNode current = activeKitchenTasksHead;

        while (current != null) {
            KitchenItemTask task = current.getTask();

            if (task.getOrderId() == orderId && task.getItem().getProductId() == productId) {
                task.cancel();
            }

            current = current.getNext();
        }
    }

    public boolean advanceOrderStatus(int orderId) {
        Order order = findOrderById(orderId);

        if (order == null) {
            return false;
        }

        if (order.getStatus() == OrderStatus.PREPARING) {
             order.completeMainPreparation();
             return true;
        }

        if (order.getStatus() == OrderStatus.READY) {
            if (order.hasPendingKitchenItemTasks()) {
                return false;
            }

            order.setStatus(OrderStatus.DELIVERED);
            return true;
        }

        return false;
    }

    private void cancelKitchenItemTasksForOrder(int orderId) {
        kitchenItemTaskQueue.removeTasksByOrderId(orderId);

        KitchenItemTaskNode current = activeKitchenTasksHead;

        while (current != null) {
            KitchenItemTask task = current.getTask();

            if (task.getOrderId() == orderId) {
                task.cancel();
            }

            current = current.getNext();
        }
    }
    public boolean cancelOrder(int orderId) {
        Order order = findOrderById(orderId);

        if (order == null) {
            return false;
        }

        if (order.getStatus() == OrderStatus.RECEIVED) {
            cancelKitchenItemTasksForOrder(orderId);
            order.setStatus(OrderStatus.CANCELLED);
            return true;
        }

        if (order.getStatus() == OrderStatus.QUEUED) {
            if (!kitchenQueue.removeOrderById(orderId)) {
                return false;
            }

            cancelKitchenItemTasksForOrder(orderId);
            order.setStatus(OrderStatus.CANCELLED);
            return true;
        }

        if (order.getStatus() == OrderStatus.PREPARING) {
            cancelKitchenItemTasksForOrder(orderId);
            order.setStatus(OrderStatus.CANCELLED);
            return true;
        }

        if (order.getStatus() == OrderStatus.READY) {
            cancelKitchenItemTasksForOrder(orderId);
            order.setStatus(OrderStatus.CANCELLED);
            return true;
        }

        return false;
    }
    public boolean addItemToOrder(int orderId, OrderItem item) {
        Order order = findOrderById(orderId);

        if (order == null
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.CANCELLED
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

        if (item.getItemId() <= 0) {
            item.setItemId(nextOrderItemId++);
        }
        if (order.getStatus() == OrderStatus.PREPARING || order.getStatus() == OrderStatus.READY) {
            KitchenItemTask task = new KitchenItemTask(orderId, item);

            if (!kitchenItemTaskQueue.enqueue(task)) {
                return false;
            }

            if (!order.addItem(item)) {
                return false;
            }

            order.addPendingKitchenItemTask();
            return true;
        }

        return order.addItem(item);
    }

    public OrderItem findOrderItemById(int itemId) {
        if (itemId <= 0) return null;
        OrderListNode orderNode = orderList.getHead();
        while (orderNode != null) {
            structures.OrderItemNode itemNode = orderNode.getOrder().getItemsHead();
            while (itemNode != null) {
                if (itemNode.getItem().getItemId() == itemId) return itemNode.getItem();
                itemNode = itemNode.getNext();
            }
            orderNode = orderNode.getNext();
        }
        return null;
    }

    public Order findOrderForItem(int itemId) {
        OrderListNode orderNode = orderList.getHead();
        while (orderNode != null) {
            structures.OrderItemNode itemNode = orderNode.getOrder().getItemsHead();
            while (itemNode != null) {
                if (itemNode.getItem().getItemId() == itemId) return orderNode.getOrder();
                itemNode = itemNode.getNext();
            }
            orderNode = orderNode.getNext();
        }
        return null;
    }

    public boolean advanceOrderItemStatus(int itemId) {
        OrderItem item = findOrderItemById(itemId);
        Order order = findOrderForItem(itemId);
        if (item == null || order == null || item.getStatus() == OrderItemStatus.CANCELLED
                || item.getStatus() == OrderItemStatus.DELIVERED) return false;
        if (item.getStatus() == OrderItemStatus.NEW) item.setStatus(OrderItemStatus.PREPARING);
        else if (item.getStatus() == OrderItemStatus.PREPARING) item.setStatus(OrderItemStatus.READY);
        else return false;
        refreshOrderStatus(order);
        return true;
    }

    public boolean deliverOrderItem(int itemId) {
        OrderItem item = findOrderItemById(itemId);
        Order order = findOrderForItem(itemId);
        if (item == null || order == null || item.getStatus() != OrderItemStatus.READY) return false;
        item.setStatus(OrderItemStatus.DELIVERED);
        refreshOrderStatus(order);
        return true;
    }

    public boolean cancelOrderItem(int itemId) {
        OrderItem item = findOrderItemById(itemId);
        Order order = findOrderForItem(itemId);
        if (item == null || order == null || item.getStatus() == OrderItemStatus.CANCELLED
                || item.getStatus() == OrderItemStatus.DELIVERED) return false;
        item.setStatus(OrderItemStatus.CANCELLED);
        refreshOrderStatus(order);
        return true;
    }

    private void refreshOrderStatus(Order order) {
        boolean hasNew = false;
        boolean hasPreparing = false;
        boolean hasReady = false;
        boolean hasDelivered = false;
        structures.OrderItemNode node = order.getItemsHead();
        while (node != null) {
            switch (node.getItem().getStatus()) {
                case NEW -> hasNew = true;
                case PREPARING -> hasPreparing = true;
                case READY -> hasReady = true;
                case DELIVERED -> hasDelivered = true;
                case CANCELLED -> { }
            }
            node = node.getNext();
        }
        if (hasNew) order.setStatus(OrderStatus.QUEUED);
        else if (hasPreparing) order.setStatus(OrderStatus.PREPARING);
        else if (hasReady) order.setStatus(OrderStatus.READY);
        else if (hasDelivered) order.setStatus(OrderStatus.DELIVERED);
        else order.setStatus(OrderStatus.CANCELLED);
    }

    public boolean removeItemFromOrder(int orderId, int productId) {
        Order order = findOrderById(orderId);

        if (order == null
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.CANCELLED
                || productId <= 0) {
            return false;
        }

        OrderItem item = order.findItemByProductId(productId);

        if (item == null) {
            return false;
        }

        if (!order.removeItemByProductId(productId)) {
            return false;
        }

        cancelActiveKitchenTasksForItem(orderId, productId);

        int removedTaskCount =
                kitchenItemTaskQueue.removeTasksByOrderAndProductId(orderId, productId);

        int index = 0;
        while (index < removedTaskCount) {
            order.completePendingKitchenItemTask();
            index++;
        }

        return true;
    }

    public boolean updateItemQuantity(int orderId, int productId, int newQuantity) {
        Order order = findOrderById(orderId);

        if (order == null
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.CANCELLED
                || productId <= 0
                || newQuantity <= 0) {
            return false;
        }

        OrderItem item = order.findItemByProductId(productId);

        if (item == null) {
            return false;
        }

        int quantityDifference = newQuantity - item.getQuantity();

        if (quantityDifference > 0
                && (order.getStatus() == OrderStatus.PREPARING
                || order.getStatus() == OrderStatus.READY)) {
            OrderItem additionalItem = new OrderItem(
                    item.getProductId(),
                    item.getProductName(),
                    quantityDifference,
                    item.getUnitPrice()
            );

            KitchenItemTask task = new KitchenItemTask(orderId, additionalItem);

            if (!kitchenItemTaskQueue.enqueue(task)) {
                return false;
            }

            order.addPendingKitchenItemTask();
        }

        if (quantityDifference < 0
                && (order.getStatus() == OrderStatus.PREPARING
                || order.getStatus() == OrderStatus.READY)) {
            int amountToReduce = -quantityDifference;

            int activeReduced = reduceActiveKitchenTaskQuantity(orderId, productId, amountToReduce);

            int remainingReduction = amountToReduce - activeReduced;

            if (remainingReduction > 0) {

                int removedTaskCount = kitchenItemTaskQueue.reducePendingTaskQuantity(orderId, productId, remainingReduction);

                int index = 0;
                while (index < removedTaskCount) {
                    order.completePendingKitchenItemTask();
                    index++;
                }
            }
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

    public OrderList findOrdersByTableNumber(int tableNumber) {
        return orderList.findOrdersByTableNumber(tableNumber);
    }

    public OrderList findOrdersByStatus(OrderStatus status) {
        return orderList.findOrdersByStatus(status);
    }

    public OrderList getOrdersSortedByCreatedAt() {
        return orderList.getOrdersSortedByCreatedAt();
    }

     public String getOrderItemsText(int orderId) {
        Order order = findOrderById(orderId);

        if (order == null) {
            return null;
        }

        return order.getItemsText();
     }
}
