package service;

import model.Payment;

public class PaymentResult {
    private boolean successful;
    private String message;
    private Payment payment;

    public PaymentResult(boolean successful,String message,Payment payment){
        this.successful=successful;
        this.message=message;
        this.payment=payment;

    }

    public boolean isSuccessful(){
        return successful;
    }

    public String getMessage(){
        return message;

    }

    public Payment getPayment(){
        return payment;
    }

}