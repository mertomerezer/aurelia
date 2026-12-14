package model;

import java.time.LocalDateTime;

public class Payment{

    private int paymentId;
    private int tableNumber;
    private double paymentAmount;
    private LocalDateTime paidAt;


    public Payment(int paymentId,int tableNumber,double paymentAmount,LocalDateTime paidAt){
        this.paymentId=paymentId;
        this.tableNumber=tableNumber;
        this.paymentAmount=paymentAmount;
        this.paidAt=paidAt;
    }

    public int getPaymentId(){
        return paymentId;
    }

    public int getTableNumber(){
        return tableNumber;
    }

    public double getPaymentAmount(){
        return paymentAmount;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}