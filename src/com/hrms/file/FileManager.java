package com.hrms.file;

import com.hrms.datastructures.DataManager;
import com.hrms.datastructures.HuffmanCompressor;
import com.hrms.models.Employee;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class FileManager {

    private HuffmanCompressor compressor;

    public FileManager() {
        this.compressor = new HuffmanCompressor();
    }

    public void saveToFile(DataManager database, File targetFile) throws IOException {
        List<Employee> employees = database.getAllEmployees();
        StringBuilder sb = new StringBuilder();
        for (Employee emp : employees) {
            sb.append(emp.toString()).append("\n");
        }

        String dataString = sb.toString();
        if (dataString.isEmpty()) {
            throw new IOException("No records to save.");
        }

        // Compress
        byte[] compressedData = compressor.compress(dataString);

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(targetFile))) {
            oos.writeObject(compressor);
            oos.writeInt(compressor.getEncodedBits());
            oos.writeObject(compressedData);
        }
    }

    public void loadFromFile(DataManager database, File file) throws IOException, ClassNotFoundException {
        if (!file.exists()) {
            return; // No previous data
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            this.compressor = (HuffmanCompressor) ois.readObject();
            int bitLength = ois.readInt();
            byte[] compressedData = (byte[]) ois.readObject();

            String decompressedStr = compressor.decompress(compressedData, bitLength);
            
            database.clear();
            if (!decompressedStr.isEmpty()) {
                String[] lines = decompressedStr.split("\n");
                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        Employee emp = Employee.fromString(line);
                        if (emp != null) {
                            database.addEmployee(emp);
                        }
                    }
                }
            }
        }
    }

    public void exportToReadableText(DataManager database, File targetFile) throws IOException {
        List<Employee> employees = database.getAllEmployees();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile))) {
            writer.write("ID,Name,Department,Role,Salary\n");
            for (Employee emp : employees) {
                writer.write(emp.getId() + "," + emp.getName() + "," + emp.getDepartment() + "," + emp.getRole() + "," + emp.getSalary() + "\n");
            }
        }
    }

    public void importFromReadableText(DataManager database, File file) throws IOException {
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip header
                }
                if (line.trim().isEmpty()) continue;

                Employee emp = Employee.fromString(line);
                if (emp != null) {
                    database.addEmployee(emp);
                }
            }
        }
    }
}
