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

import model.Payment;
import structures.PaymentLinkedList;
import structures.PaymentNode;

public class PaymentFileManager {

    public boolean savePayments(PaymentLinkedList payments, String filePath) {
        if (payments == null || filePath == null || filePath.length() == 0) {
            return false;
        }

        File paymentFile = new File(filePath);
        File parentDirectory = paymentFile.getParentFile();

        if (parentDirectory != null
                && !parentDirectory.exists()
                && !parentDirectory.mkdirs()) {
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                        new FileOutputStream(paymentFile),
                        StandardCharsets.UTF_8))) {

            PaymentNode currentNode = payments.getHead();

            while (currentNode != null) {
                Payment payment = currentNode.getPayment();

                writer.write("ÖDEME|"
                        + payment.getPaymentId() + "|"
                        + payment.getTableNumber() + "|"
                        + payment.getPaymentAmount() + "|"
                        + payment.getPaidAt());
                writer.newLine();

                currentNode = currentNode.getNext();
            }

            return true;
        } catch (IOException exception) {
            return false;
        }
    }

    public PaymentLinkedList loadPayments(String filePath) {
        if (filePath == null || filePath.length() == 0) {
            return null;
        }

        PaymentLinkedList payments = new PaymentLinkedList();
        File paymentFile = new File(filePath);

        if (!paymentFile.exists()) {
            return payments;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(paymentFile),
                        StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().length() == 0) {
                    continue;
                }

                if (!line.startsWith("ÖDEME|")) {
                    return null;
                }

                int firstSeparator = line.indexOf('|');
                int secondSeparator = line.indexOf('|', firstSeparator + 1);
                int thirdSeparator = line.indexOf('|', secondSeparator + 1);
                int fourthSeparator = line.indexOf('|', thirdSeparator + 1);

                if (firstSeparator < 0
                        || secondSeparator < 0
                        || thirdSeparator < 0
                        || fourthSeparator < 0
                        || line.indexOf('|', fourthSeparator + 1) >= 0) {
                    return null;
                }

                int paymentId = Integer.parseInt(
                        line.substring(firstSeparator + 1, secondSeparator));
                int tableNumber = Integer.parseInt(
                        line.substring(secondSeparator + 1, thirdSeparator));
                double amount = Double.parseDouble(
                        line.substring(thirdSeparator + 1, fourthSeparator));
                LocalDateTime paidAt = LocalDateTime.parse(
                        line.substring(fourthSeparator + 1));

                Payment payment = new Payment(
                        paymentId, tableNumber, amount, paidAt);

                if (!payments.addPayment(payment)) {
                    return null;
                }
            }

            return payments;
        } catch (IOException | RuntimeException exception) {
            return null;
        }
    }
}