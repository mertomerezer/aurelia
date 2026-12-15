package persistence;


import model.Product;
import model.ProductCategory;
import structures.ProductLinkedList;
import structures.ProductNode;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;



public class ProductFileManager {


    public ProductLinkedList loadProducts(String filePath) {
        ProductLinkedList productList = new ProductLinkedList();



        File productFile = new File(filePath);

        if (!productFile.exists()) {
            System.out.println("Ürün dosyası bulunamadı, boş liste ile başlanıyor.");
            return productList;
        }



        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;


            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }


                String[] parts = line.split(",");


                if (parts.length != 5) {
                    System.out.println("Bozuk satır atlandı (satır " + lineNumber + "): eksik veya fazla alan var.");
                    continue;
                }

                try {

                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    ProductCategory category = ProductCategory.valueOf(parts[2]);
                    double price = Double.parseDouble(parts[3]);

                    String availableText = parts[4];

                    if (!availableText.equals("true") && !availableText.equals("false")) {

                        System.out.println("Bozuk satır atlandı (satır " + lineNumber + "): stok değeri true veya false olmalı.");
                        continue;
                    }

                    boolean isAvailable = Boolean.parseBoolean(parts[4]);



                    if (id <= 0
                            || name.trim().isEmpty()
                            || !name.matches("[\\p{L}]+(?: [\\p{L}]+)*")
                            || price <= 0
                            || price > 10000
                            || Double.isNaN(price)
                            || Double.isInfinite(price)) {

                        System.out.println("Bozuk satır atlandı (satır " + lineNumber + "): id, ad veya fiyat geçersiz.");
                        continue;
                    }

                    Product product = new Product(id, name, category, price, isAvailable);
                    productList.addProduct(product);

                } catch (NumberFormatException exception) {
                    System.out.println("Bozuk satır atlandı (satır " + lineNumber + "): sayı okunamadı.");
                } catch (IllegalArgumentException exception) {
                    System.out.println("Bozuk satır atlandı (satır " + lineNumber + "): geçersiz kategori.");
                }
            }


        } catch (IOException exception) {
            System.out.println("Dosya okunamadı: " + exception.getMessage());


            return null;
        }


        return productList;

    }



    public boolean saveProducts(ProductLinkedList productList, String filePath) {



        File productFile = new File(filePath);
        File parentFolder = productFile.getParentFile();

        if (parentFolder != null && !parentFolder.exists()) {

            boolean isFolderCreated = parentFolder.mkdirs();


            if (!isFolderCreated) {
                System.out.println("Klasör oluşturulamadı: " + parentFolder.getPath());
                return false;
            }
        }



        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            ProductNode temp = productList.getHead();


            while (temp != null) {

                Product product = temp.getProduct();

                writer.write(product.getId() + ","
                        + product.getName() + ","
                        + product.getCategory().name() + ","
                        + product.getPrice() + ","
                        + product.isAvailable());

                writer.newLine();
                temp = temp.getNext();
            }

        }
        catch (IOException exception) {

            System.out.println("Dosyaya yazılamadı: " + exception.getMessage());
            return false;
        }

        return true;

    }



}
