package shop;

public class Position {
    private Product product;
    private PriceData priceData;

    public Position(Product product, PriceData priceData) {
        this.priceData = priceData;
        this.product = product;
    }

    public Product getProduct() {
        return product;
    }

    public PriceData getPriceData() {
        return priceData;
    }
}
