package persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import model.Order;
import model.OrderItem;
import model.OrderStatus;
import model.OrderItemStatus;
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

        File orderFile = new File(filePath);
        File parentDirectory = orderFile.getParentFile();

        if (parentDirectory != null && !parentDirectory.exists() && !parentDirectory.mkdirs()) {
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                        new FileOutputStream(filePath),
                        StandardCharsets.UTF_8))) {
            OrderListNode currentOrderNode = orderList.getHead();

            while (currentOrderNode != null) {
                Order order = currentOrderNode.getOrder();

                writer.write("ORDER|"
                        + order.getOrderId() + "|"
                        + order.getTableNumber() + "|"
                        + order.getCreatedAt() + "|"
                        + order.getStatus().name() + "|"
                        + order.isMainPreparationComplete() + "|"
                        + order.getPaymentId());
                writer.newLine();

                OrderItemNode currentItemNode = order.getItemsHead();

                while (currentItemNode != null) {
                    OrderItem item = currentItemNode.getItem();

                    writer.write("ITEM|"
                            + order.getOrderId() + "|"
                            + item.getItemId() + "|"
                            + item.getProductId() + "|"
                            + escapeField(item.getProductName()) + "|"
                            + item.getQuantity() + "|"
                            + item.getUnitPrice() + "|"
                            + item.getStatus().name());
                    writer.newLine();

                    currentItemNode = currentItemNode.getNext();
                }

                currentOrderNode = currentOrderNode.getNext();
            }

            KitchenItemTaskNode currentTaskNode = kitchenItemTaskQueue.getFront();

            while (currentTaskNode != null) {
                KitchenItemTask task = currentTaskNode.getTask();
                Order taskOrder = orderList.findOrderById(task.getOrderId());

                if (taskOrder != null
                        && taskOrder.getStatus() != OrderStatus.CANCELLED) {
                    OrderItem item = task.getItem();

                    writer.write("TASK|"
                            + task.getOrderId() + "|"
                            + item.getProductId() + "|"
                            + escapeField(item.getProductName()) + "|"
                            + item.getQuantity() + "|"
                            + item.getUnitPrice());
                    writer.newLine();
                }

                currentTaskNode = currentTaskNode.getNext();
            }

            currentTaskNode = activeKitchenTasksHead;

            while (currentTaskNode != null) {
                KitchenItemTask task = currentTaskNode.getTask();
                Order taskOrder = orderList.findOrderById(task.getOrderId());

                if (!task.isCancelled()
                        && taskOrder != null
                        && taskOrder.getStatus() != OrderStatus.CANCELLED) {
                    OrderItem item = task.getItem();

                    writer.write("TASK|"
                            + task.getOrderId() + "|"
                            + item.getProductId() + "|"
                            + escapeField(item.getProductName()) + "|"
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

        File orderFile = new File(filePath);

        OrderList loadedOrderList = new OrderList();
        KitchenItemTaskQueue loadedTaskQueue = new KitchenItemTaskQueue();

        if (!orderFile.exists()) {
            orderList.replaceWith(loadedOrderList);
            kitchenItemTaskQueue.replaceWith(loadedTaskQueue);
            return true;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(filePath),
                        StandardCharsets.UTF_8))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().length() == 0) {
                    continue;
                }

                String[] parts = splitEscapedFields(line);

                if (parts == null) {
                    return false;
                }
                if (parts[0].equals("ORDER")) {
                    if (parts.length != 6 && parts.length != 7) {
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

                    if (parts.length == 7) {
                        int paymentId = Integer.parseInt(parts[6]);
                        if (paymentId < 0) {
                            return false;
                        }
                        order.setPaymentId(paymentId);
                    }

                    if (!loadedOrderList.addOrder(order)) {
                        return false;
                    }

                } else if (parts[0].equals("ITEM")) {
                    if (parts.length != 6 && parts.length != 8) {
                        return false;
                    }

                    int orderId = Integer.parseInt(parts[1]);
                    int itemId = parts.length == 8 ? Integer.parseInt(parts[2]) : 0;
                    int productOffset = parts.length == 8 ? 1 : 0;
                    int productId = Integer.parseInt(parts[2 + productOffset]);
                    String productName = parts[3 + productOffset];
                    int quantity = Integer.parseInt(parts[4 + productOffset]);
                    double unitPrice = Double.parseDouble(parts[5 + productOffset]);

                    Order order = loadedOrderList.findOrderById(orderId);

                    if (order == null) {
                        return false;
                    }

                    OrderItemStatus itemStatus = parts.length == 8
                            ? OrderItemStatus.valueOf(parts[7])
                            : statusFromOrder(order.getStatus());
                    OrderItem item = new OrderItem(itemId, productId, productName, quantity, unitPrice, itemStatus);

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

                    Order order = loadedOrderList.findOrderById(orderId);

                    if (order == null) {
                        return false;
                    }

                    if (order.getStatus() == OrderStatus.CANCELLED) {
                        continue;
                    }
                    OrderItem item = new OrderItem(
                            productId,
                            productName,
                            quantity,
                            unitPrice
                    );

                    KitchenItemTask task = new KitchenItemTask(orderId, item);

                    if (!loadedTaskQueue.enqueue(task)) {
                        return false;
                    }

                    order.addPendingKitchenItemTask();

                } else {
                    return false;
                }
            }

            orderList.replaceWith(loadedOrderList);
            kitchenItemTaskQueue.replaceWith(loadedTaskQueue);
            return true;
        } catch (IOException | RuntimeException exception) {
            return false;
        }
    }
    private String escapeField(String value) {
        String result = "";
        int index = 0;

        while (index < value.length()) {
            char character = value.charAt(index);

            if (character == '\\') {
                result += "\\\\";
            } else if (character == '|') {
                result += "\\|";
            } else {
                result += character;
            }

            index++;
        }

        return result;
    }

    private String[] splitEscapedFields(String line) {
        String[] fields = new String[8];
        String value = "";
        int fieldIndex = 0;
        int index = 0;

        while (index < line.length()) {
            char character = line.charAt(index);

            if (character == '\\') {
                index++;

                if (index >= line.length()) {
                    return null;
                }

                char escapedCharacter = line.charAt(index);

                if (escapedCharacter != '\\' && escapedCharacter != '|') {
                    return null;
                }

                value += escapedCharacter;
            } else if (character == '|') {
                if (fieldIndex >= fields.length - 1) {
                    return null;
                }

                fields[fieldIndex] = value;
                fieldIndex++;
                value = "";
            } else {
                value += character;
            }

            index++;
        }

        if (fieldIndex < 1) {
            return null;
        }

        fields[fieldIndex] = value;
        String[] result = new String[fieldIndex + 1];
        System.arraycopy(fields, 0, result, 0, result.length);
        return result;
    }

    private OrderItemStatus statusFromOrder(OrderStatus status) {
        return switch (status) {
            case PREPARING -> OrderItemStatus.PREPARING;
            case READY -> OrderItemStatus.READY;
            case DELIVERED -> OrderItemStatus.DELIVERED;
            case CANCELLED -> OrderItemStatus.CANCELLED;
            default -> OrderItemStatus.NEW;
        };
    }
}
