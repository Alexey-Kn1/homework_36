package shop;

public class ProductsFilter {
    protected String name;
    protected String description;
    protected String producer;
    protected Integer maxPrice;

    protected ProductsFilter(String name, String description, String producer, Integer maxCost) {
        this.name = name;
        this.description = description;
        this.producer = producer;
        this.maxPrice = maxCost;
    }

    protected ProductsFilter() {
        this(null, null, null, null);
    }
}
