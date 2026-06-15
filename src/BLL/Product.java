package BLL;

public class Product {

    private int id;
    private String sku;
    private String name;
    private String asinAmazon;
    private Integer categoryId;       // can be null if no category assigned
    private String categoryName;      // helper field filled when listing
    private int minStock;
    private boolean critical;

    public Product() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAsinAmazon() { return asinAmazon; }
    public void setAsinAmazon(String asinAmazon) { this.asinAmazon = asinAmazon; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public int getMinStock() { return minStock; }
    public void setMinStock(int minStock) { this.minStock = minStock; }

    public boolean isCritical() { return critical; }
    public void setCritical(boolean critical) { this.critical = critical; }
}
