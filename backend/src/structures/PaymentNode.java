package structures;

import model.Payment;

public class PaymentNode{
    private Payment payment;
    private PaymentNode next;

    public PaymentNode(Payment payment){
        this.payment=payment;
        next=null;

    }


    public PaymentNode getNext(){
        return next;

    }

    public void setNext(PaymentNode next) {
        this.next = next;
    }

    public Payment getPayment() {
        return payment;
    }
}