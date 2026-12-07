package structures;

import model.KitchenItemTask;

public class KitchenItemTaskQueue {
    private KitchenItemTaskNode front;
    private KitchenItemTaskNode rear;

    public boolean enqueue(KitchenItemTask task) {
        if (task == null) {
            return false;
        }

        KitchenItemTaskNode newNode = new KitchenItemTaskNode(task);

        if (front == null) {
            front = newNode;
            rear = newNode;
        } else {
            rear.setNext(newNode);
            rear = newNode;
        }

        return true;
    }

    public KitchenItemTask dequeue() {
        if (front == null) {
            return null;
        }

        KitchenItemTask task = front.getTask();
        front = front.getNext();

        if (front == null) {
            rear = null;
        }

        return task;
    }

    public KitchenItemTask peek() {
        if (front == null) {
            return null;
        }

        return front.getTask();
    }

    public int removeTasksByOrderAndProductId(int orderId, int productId) {
        int removedCount = 0;
        KitchenItemTaskNode previous = null;
        KitchenItemTaskNode current = front;

        while (current != null) {
            KitchenItemTask task = current.getTask();

            if (task.getOrderId() == orderId
                    && task.getItem().getProductId() == productId) {
                if (previous == null) {
                    front = current.getNext();
                } else {
                    previous.setNext(current.getNext());
                }

                if (current == rear) {
                    rear = previous;
                }

                current = current.getNext();
                removedCount++;
            } else {
                previous = current;
                current = current.getNext();
            }
        }

        if (front == null) {
            rear = null;
        }

        return removedCount;
    }

    public int removeTasksByOrderId(int orderId) {
        if (orderId <= 0) {
            return 0;
        }

        int removeCount = 0;
        KitchenItemTaskNode previous = null;
        KitchenItemTaskNode current = front;

        while (current != null) {
            KitchenItemTask task = current.getTask();

            if (task.getOrderId() == orderId) {
                if (previous == null) {
                    front = current.getNext();
                } else {
                    previous.setNext(current.getNext());
                }

                if (current == rear) {
                    rear = previous;
                }

                current = current.getNext();
                removeCount++;
            } else {
                previous = current;
                current = current.getNext();
            }
        }

        if (front == null) {
            rear = null;
        }

        return removeCount;
    }

    public int reducePendingTaskQuantity(
            int orderId, int productId, int quantityToReduce) {
        if (orderId <= 0 || productId <= 0 || quantityToReduce <= 0) {
            return 0;
        }

        int remainingReduction = quantityToReduce;
        int removedTaskCount = 0;
        KitchenItemTaskNode previous = null;
        KitchenItemTaskNode current = front;

        while (current != null && remainingReduction > 0) {
            KitchenItemTask task = current.getTask();

            if (task.getOrderId() == orderId
                    && task.getItem().getProductId() == productId) {
                int taskQuantity = task.getItem().getQuantity();

                if (taskQuantity <= remainingReduction) {
                    remainingReduction -= taskQuantity;

                    if (previous == null) {
                        front = current.getNext();
                    } else {
                        previous.setNext(current.getNext());
                    }

                    if (current == rear) {
                        rear = previous;
                    }

                    current = current.getNext();
                    removedTaskCount++;
                } else {
                    task.getItem().setQuantity(
                            taskQuantity - remainingReduction);
                    remainingReduction = 0;
                }
            } else {
                previous = current;
                current = current.getNext();
            }
        }

        if (front == null) {
            rear = null;
        }

        return removedTaskCount;
    }

    public KitchenItemTaskNode getFront() {
        return front;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public void replaceWith(KitchenItemTaskQueue source) {
        if (source == null || source == this) {
            return;
        }

        this.front = source.front;
        this.rear = source.rear;
    }
}