package service;

import model.CafeTable;
import structures.CafeTableList;
import persistence.TableFileManager;

import java.io.IOException;


public class TableService {
    private CafeTableList tableList;
    private final TableFileManager fileManager = new TableFileManager();

    public TableService(CafeTableList tableList) {
        if (tableList == null) {
            throw new IllegalArgumentException("Masa Listesi Boş Olamaz");
        }
        this.tableList = tableList;
    }

    public boolean addTable(CafeTable table) {
        return tableList.addTable(table);
    }


    public boolean addTableAndSave(CafeTable table, String filePath) throws IOException {
        if (!addTable(table)) {
            return false;
        }
        try {
            saveToFile(filePath);
            return true;
        } catch (IOException exception) {
            removeTable(table.getTableNumber());
            throw exception;
        }
    }


    public CafeTable findByTableNumber(int tableNumber) {
        return tableList.findByTableNumber(tableNumber);
    }

    public boolean removeTable(int tableNumber) {
        return tableList.removeTable(tableNumber);
    }

    public boolean setTableOccupied(int tableNumber, boolean occupied) {
        return tableList.setTableOccupied(tableNumber, occupied);
    }

    public int getTableCount() {
        return tableList.getTableCount();
    }


    public CafeTable getTableAt(int index) {
        return tableList.getTableAt(index);

    }

    //Dosya İşlemleri Servisi
    public void loadFromFile(String filePath) throws IOException {
        tableList = fileManager.loadTables(filePath);
    }

    public void saveToFile(String filePath) throws IOException {
        fileManager.saveTable(tableList, filePath);
    }

    public boolean setTableOccupiedAndSave(int tableNumber, boolean occupiedNew, String filePath) throws IOException {
        CafeTable table = findByTableNumber(tableNumber);

        if (table == null) {
            return false;
        }
        boolean occupiedOld = table.isOccupied();

        if (!setTableOccupied(tableNumber, occupiedNew)) {
            return false;
        }
        try {
            saveToFile(filePath);
            return true;
        } catch (IOException e) {
            setTableOccupied(tableNumber, occupiedOld);
            throw e;
        }

    }

}
