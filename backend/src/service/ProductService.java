package service;

import model.Product;
import model.ProductCategory;
import persistence.ProductFileManager;
import structures.ProductLinkedList;
import structures.ProductNode;
import java.io.File;

public class ProductService {

    private ProductLinkedList productList;
    private ProductFileManager fileManager;


    private String lastErrorMessage;

    public ProductService() {
        productList = new ProductLinkedList();
        fileManager = new ProductFileManager();
        lastErrorMessage = "";
    }


    public String getLastErrorMessage() {
        return lastErrorMessage;
    }


    public Product[] getAllProducts() {
        return convertListToArray(productList);
    }


    public Product[] getProductsByCategory(ProductCategory targetCategory) {
        ProductLinkedList filteredList = productList.filterProductsCategory(targetCategory);
        return convertListToArray(filteredList);
    }


    public Product findProductById(int targetId) {
        ProductNode temp = productList.getHead();

        while (temp != null) {
            if (temp.getProduct().getId() == targetId) {
                return temp.getProduct();
            }

            temp = temp.getNext();
        }

        return null;
    }



    public Product searchProductByName(String targetName) {

        return productList.searchProduct(targetName);
    }



    public Product[] getProductsSortedByPrice() {

        productList.sortProductsPrice();
        return convertListToArray(productList);
    }



    public Product[] getProductsSortedByName() {

        productList.sortProductsName();
        return convertListToArray(productList);
    }

    public boolean addProduct(int id, String name, ProductCategory category,
                              double price, boolean isAvailable) {

        validateProduct(id, name, category, price);

        if (findProductById(id) != null) {
            return false;
        }

        Product newProduct = new Product(id, name.trim(), category, price, isAvailable);
        productList.addProduct(newProduct);

        return true;
    }

    public boolean updateProduct(int targetId, String newName, ProductCategory newCategory,
                                 double newPrice, boolean newAvailable) {

        validateProduct(targetId, newName, newCategory, newPrice);

        if (findProductById(targetId) == null) {
            return false;
        }

        productList.updateProduct(targetId, newName.trim(), newCategory, newPrice, newAvailable);

        return true;
    }

    public boolean removeProduct(int targetId) {
        validateId(targetId);

        if (findProductById(targetId) == null) {
            return false;
        }

        productList.removeProduct(targetId);

        return true;
    }


    public boolean loadFromFile(String filePath) {

        lastErrorMessage = "";


        File productFile = new File(filePath);

       
        if (!productFile.exists()) {
            productList = new ProductLinkedList();
            return true;
        }

        ProductLinkedList loadedList = fileManager.loadProducts(filePath);


        if (loadedList == null) {

            lastErrorMessage = "Ürün dosyası okunamadı.";
            return false;
        }

        productList = loadedList;
        return true;
    }


    public boolean saveToFile(String filePath) {

        lastErrorMessage = "";

        boolean isSaved = fileManager.saveProducts(productList, filePath);

        if (!isSaved) {
            lastErrorMessage = "Ürün dosyası kaydedilemedi.";
        }

        return isSaved;
    }



    private void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Ürün numarası 0'dan büyük olmalı.");
        }
    }

    private void validateProduct(int id, String name, ProductCategory category, double price) {
        validateId(id);

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Ürün adı boş olamaz.");
        }

        if (!name.matches("[\\p{L}]+(?: [\\p{L}]+)*")) {
            throw new IllegalArgumentException(
                    "Ürün adı yalnızca harflerden oluşmalı; kelimeler arasında tek boşluk kullanılmalı.");
        }


        if (name.contains(",")) {
            throw new IllegalArgumentException("Ürün adında virgül olamaz.");
        }


        if (name.contains("\n") || name.contains("\r")) {
            throw new IllegalArgumentException("Ürün adında alt satıra geçiş olamaz.");
        }

        if (category == null) {
            throw new IllegalArgumentException("Ürün kategorisi seçilmeli.");
        }

        if (price <= 0) {
            throw new IllegalArgumentException("Ürün fiyatı 0'dan büyük olmalı.");
        }


        if (Double.isNaN(price) || Double.isInfinite(price)) {
            throw new IllegalArgumentException("Ürün fiyatı geçerli bir sayı olmalı.");
        }

        if (price > 10000) {
            throw new IllegalArgumentException("Ürün fiyatı 10.000 TL'den fazla olamaz.");
        }
    }


    private Product[] convertListToArray(ProductLinkedList list) {
        int count = 0;
        ProductNode temp = list.getHead();

        while (temp != null) {
            count++;
            temp = temp.getNext();
        }

        Product[] productArray = new Product[count];

        temp = list.getHead();
        int index = 0;

        while (temp != null) {
            productArray[index] = temp.getProduct();
            index++;
            temp = temp.getNext();
        }

        return productArray;
    }
}
