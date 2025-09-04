package shop;

public class ProductOutOfStockException extends ShopException {
    private final Product product;
    private final int stock;
    private final int ordered;

    public ProductOutOfStockException(Product product, int stock, int ordered) {
        super(String.format("not enough stock for product '%s'; stock: %d; ordered: %d", product.getName(), stock, ordered));
        this.product = product;
        this.ordered = ordered;
        this.stock = stock;
    }

    public Product getProduct() {
        return product;
    }

    public int getStock() {
        return stock;
    }

    public int getOrderedQuantity() {
        return ordered;
    }
}
