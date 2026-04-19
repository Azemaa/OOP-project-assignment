package models;

public class DigitalProduct extends Product {

    private String downloadUrl;
    private double fileSizeMb;

    public DigitalProduct(String id, String name, double price, int stock,
                          String downloadUrl, double fileSizeMb) {
        super(id, name, price, stock);
        this.downloadUrl = downloadUrl;
        this.fileSizeMb = fileSizeMb;
    }

    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }

    public double getFileSizeMb() { return fileSizeMb; }
    public void setFileSizeMb(double fileSizeMb) { this.fileSizeMb = fileSizeMb; }

    @Override
    public String getType() {
        return "Digital";
    }

    @Override
    public String toFileLine() {
        return String.format("DIGITAL|%s|%s|%.2f|%d|%s|%.2f",
                getId(), getName(), getPrice(), getStock(), downloadUrl, fileSizeMb);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | %.1f MB | %s", fileSizeMb, downloadUrl);
    }
}
