package shop;

public class ProductsFilterBuilder {
    private String name;
    private String description;
    private String producer;
    private Integer maxPrice;

    public ProductsFilterBuilder() {
        name = null;
        description = null;
        producer = null;
        maxPrice = null;
    }

    public ProductsFilterBuilder filterByName(String nameSubstring) {
        name = nameSubstring;

        return this;
    }

    public ProductsFilterBuilder filterByDescription(String descriptionSubstring) {
        description = descriptionSubstring;

        return this;
    }

    public ProductsFilterBuilder filterByProducer(String producer) {
        this.producer = producer;

        return this;
    }

    public ProductsFilterBuilder filterByMaxPrice(int maxPrice) {
        this.maxPrice = maxPrice;

        return this;
    }

    public ProductsFilterBuilder notFilterByName() {
        name = null;

        return this;
    }

    public ProductsFilterBuilder notFilterByDescription() {
        description = null;

        return this;
    }

    public ProductsFilterBuilder notFilterByProducer() {
        this.producer = null;

        return this;
    }

    public ProductsFilterBuilder notFilterByMaxPrice() {
        this.maxPrice = null;

        return this;
    }

    public ProductsFilter build() {
        return new ProductsFilter(name, description, producer, maxPrice);
    }
}
