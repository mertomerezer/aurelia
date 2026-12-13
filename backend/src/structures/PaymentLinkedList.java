package structures;

import model.Payment;

public class PaymentLinkedList{
    private PaymentNode head;
    private PaymentNode tail;
    private int size;

    public PaymentLinkedList(){
        size = 0;
        head = null;
        tail = null;
    }

    public PaymentNode getHead(){
        return head;

    }

    public int getSize(){
        return size;
    }

    public boolean addPayment(Payment payment){
        if(payment == null){
            return false;
        }

        if (findPaymentById(payment.getPaymentId())!=null){
            return false;
        }


        PaymentNode temp = new PaymentNode(payment);

        if(head==null){
            head = temp;
            tail = temp;
        }else{
             tail.setNext(temp);
             tail = temp;
        }

        size++;
        return true;
    }

    public Payment findPaymentById(int paymentId){
        PaymentNode temp = head;

        while(temp!=null){
            if(paymentId == temp.getPayment().getPaymentId()){
                return temp.getPayment();
            }

            temp = temp.getNext();
        }

        return null;

    }


}