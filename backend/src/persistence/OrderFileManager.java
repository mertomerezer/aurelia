package persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

import model.Order;
import model.OrderItem;
import model.OrderStatus;
import model.KitchenItemTask;
import structures.OrderItemNode;
import structures.OrderList;
import structures.OrderListNode;
import structures.KitchenItemTaskQueue;
import structures.KitchenItemTaskNode;

public class OrderFileManager {

    public boolean saveOrders(
            OrderList orderList,
            KitchenItemTaskQueue kitchenItemTaskQueue,
            KitchenItemTaskNode activeKitchenTasksHead,
            String filePath) {
        if (orderList == null
                || kitchenItemTaskQueue == null
                || filePath == null
                || filePath.length() == 0) {
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            OrderListNode currentOrderNode = orderList.getHead();

            while (currentOrderNode != null) {
                Order order = currentOrderNode.getOrder();

                writer.write("ORDER|"
                        + order.getOrderId() + "|"
                        + order.getTableNumber() + "|"
                        + order.getCreatedAt() + "|"
                        + order.getStatus().name() + "|"
                        + order.isMainPreparationComplete());
                writer.newLine();

                OrderItemNode currentItemNode = order.getItemsHead();

                while (currentItemNode != null) {
                    OrderItem item = currentItemNode.getItem();

                    writer.write("ITEM|"
                            + order.getOrderId() + "|"
                            + item.getProductId() + "|"
                            + item.getProductName() + "|"
                            + item.getQuantity() + "|"
                            + item.getUnitPrice());
                    writer.newLine();

                    currentItemNode = currentItemNode.getNext();
                }

                currentOrderNode = currentOrderNode.getNext();
            }

            KitchenItemTaskNode currentTaskNode = kitchenItemTaskQueue.getFront();

            while (currentTaskNode != null) {
                KitchenItemTask task = currentTaskNode.getTask();
                OrderItem item = task.getItem();

                writer.write("TASK|"
                        + task.getOrderId() + "|"
                        + item.getProductId() + "|"
                        + item.getProductName() + "|"
                        + item.getQuantity() + "|"
                        + item.getUnitPrice());
                writer.newLine();

                currentTaskNode = currentTaskNode.getNext();
            }

            currentTaskNode = activeKitchenTasksHead;

            while (currentTaskNode != null) {
                KitchenItemTask task = currentTaskNode.getTask();

                if (!task.isCancelled()) {
                    OrderItem item = task.getItem();

                    writer.write("TASK|"
                            + task.getOrderId() + "|"
                            + item.getProductId() + "|"
                            + item.getProductName() + "|"
                            + item.getQuantity() + "|"
                            + item.getUnitPrice());
                    writer.newLine();
                }

                currentTaskNode = currentTaskNode.getNext();
            }

            return true;
        } catch (IOException exception) {
            return false;
        }
    }

    public boolean loadOrders(
            OrderList orderList,
            KitchenItemTaskQueue kitchenItemTaskQueue,
            String filePath) {
        if (orderList == null
                || kitchenItemTaskQueue == null
                || filePath == null
                || filePath.length() == 0) {
            return false;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().length() == 0) {
                    continue;
                }

                String[] parts = line.split("\\|");

                if (parts[0].equals("ORDER")) {
                    if (parts.length != 6) {
                        return false;
                    }

                    int orderId = Integer.parseInt(parts[1]);
                    int tableNumber = Integer.parseInt(parts[2]);
                    LocalDateTime createdAt = LocalDateTime.parse(parts[3]);
                    OrderStatus status = OrderStatus.valueOf(parts[4]);

                    Order order = new Order(
                            orderId, tableNumber, createdAt, status);

                    boolean mainPreparationComplete = Boolean.parseBoolean(parts[5]);

                    order.setMainPreparationComplete(mainPreparationComplete);

                    if (!orderList.addOrder(order)) {
                        return false;
                    }

                } else if (parts[0].equals("ITEM")) {
                    if (parts.length != 6) {
                        return false;
                    }

                    int orderId = Integer.parseInt(parts[1]);
                    int productId = Integer.parseInt(parts[2]);
                    String productName = parts[3];
                    int quantity = Integer.parseInt(parts[4]);
                    double unitPrice = Double.parseDouble(parts[5]);

                    Order order = orderList.findOrderById(orderId);

                    if (order == null) {
                        return false;
                    }

                    OrderItem item = new OrderItem(
                            productId,
                            productName,
                            quantity,
                            unitPrice
                    );

                    if (!order.addItem(item)) {
                        return false;
                    }

                } else if (parts[0].equals("TASK")) {
                    if (parts.length != 6) {
                        return false;
                    }

                    int orderId = Integer.parseInt(parts[1]);
                    int productId = Integer.parseInt(parts[2]);
                    String productName = parts[3];
                    int quantity = Integer.parseInt(parts[4]);
                    double unitPrice = Double.parseDouble(parts[5]);

                    Order order = orderList.findOrderById(orderId);

                    if (order == null) {
                        return false;
                    }

                    OrderItem item = new OrderItem(
                            productId,
                            productName,
                            quantity,
                            unitPrice
                    );

                    KitchenItemTask task =
                            new KitchenItemTask(orderId, item);

                    if (!kitchenItemTaskQueue.enqueue(task)) {
                        return false;
                    }

                    order.addPendingKitchenItemTask();

                } else {
                    return false;
                }
            }

            return true;
        } catch (IOException | RuntimeException exception) {
            return false;
        }
    }
}