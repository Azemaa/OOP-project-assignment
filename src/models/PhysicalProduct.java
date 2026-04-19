package models;

public class PhysicalProduct extends Product {

    private double weightKg;
    private String category;

    public PhysicalProduct(String id, String name, double price, int stock,
                           double weightKg, String category) {
        super(id, name, price, stock);
        this.weightKg = weightKg;
        this.category = category;
    }

    public double getWeightKg() { return weightKg; }
    public void setWeightKg(double weightKg) { this.weightKg = weightKg; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    @Override
    public String getType() {
        return "Physical";
    }

    @Override
    public String toFileLine() {
        return String.format("PHYSICAL|%s|%s|%.2f|%d|%.2f|%s",
                getId(), getName(), getPrice(), getStock(), weightKg, category);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | %.2f kg | %s", weightKg, category);
    }
}
