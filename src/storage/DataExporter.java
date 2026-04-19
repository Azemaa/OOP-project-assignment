package storage;

import models.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataExporter {

    public void exportProductsCsv(List<Product> products, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("id,name,price,stock,type,extra1,extra2");
            writer.newLine();

            for (Product p : products) {
                if (p instanceof PhysicalProduct ph) {
                    writer.write(String.format("%s,%s,%.2f,%d,Physical,%.2f,%s",
                            p.getId(), p.getName(), p.getPrice(), p.getStock(),
                            ph.getWeightKg(), ph.getCategory()));
                } else if (p instanceof DigitalProduct d) {
                    writer.write(String.format("%s,%s,%.2f,%d,Digital,%s,%.2f",
                            p.getId(), p.getName(), p.getPrice(), p.getStock(),
                            d.getDownloadUrl(), d.getFileSizeMb()));
                }
                writer.newLine();
            }

            System.out.println("  Exported " + products.size() + " products to " + filePath);
        } catch (IOException e) {
            System.out.println("  Export error: " + e.getMessage());
        }
    }

    public List<Product> importProductsCsv(String filePath) {
        List<Product> products = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("  File not found: " + filePath);
            return products;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split(",");

                if (p.length < 7) continue;

                if (p[4].equalsIgnoreCase("Physical")) {
                    products.add(new PhysicalProduct(p[0], p[1],
                            Double.parseDouble(p[2]), Integer.parseInt(p[3]),
                            Double.parseDouble(p[5]), p[6]));
                } else if (p[4].equalsIgnoreCase("Digital")) {
                    products.add(new DigitalProduct(p[0], p[1],
                            Double.parseDouble(p[2]), Integer.parseInt(p[3]),
                            p[5], Double.parseDouble(p[6])));
                }
            }
            System.out.println("  Imported " + products.size() + " products from " + filePath);
        } catch (IOException e) {
            System.out.println("  Import error: " + e.getMessage());
        }

        return products;
    }

    public void exportProductsJson(List<Product> products, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("[\n");
            for (int i = 0; i < products.size(); i++) {
                Product p = products.get(i);
                writer.write("  {\n");
                writer.write("    \"id\": \"" + p.getId() + "\",\n");
                writer.write("    \"name\": \"" + p.getName() + "\",\n");
                writer.write(String.format("    \"price\": %.2f,%n", p.getPrice()));
                writer.write("    \"stock\": " + p.getStock() + ",\n");
                writer.write("    \"type\": \"" + p.getType() + "\"\n");
                writer.write("  }");
                if (i < products.size() - 1) writer.write(",");
                writer.newLine();
            }
            writer.write("]\n");
            System.out.println("  Exported to JSON: " + filePath);
        } catch (IOException e) {
            System.out.println("  Export error: " + e.getMessage());
        }
    }
}
