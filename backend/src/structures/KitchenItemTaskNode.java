package structures;

import model.KitchenItemTask;

public class KitchenItemTaskNode {
    private final KitchenItemTask task;
    private KitchenItemTaskNode next;

    public KitchenItemTaskNode(KitchenItemTask task) {
        this.task = task;
        this.next = null;
    }

    public KitchenItemTask getTask() {
        return task;
    }

    public KitchenItemTaskNode getNext()  {
        return next;
    }

    public void setNext(KitchenItemTaskNode next) {
        this.next = next;
    }
}
