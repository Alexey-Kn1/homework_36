package shop;

public class TooBigQuantityInRefund extends ShopException {
    private int quantityRefund;
    private int quantityOrdered;
    private Product product;

    public TooBigQuantityInRefund(Product product, int quantityRefund, int quantityOrdered) {
        super(String.format("too big refund of '%s': %d of %d", product.getName(), quantityRefund, quantityOrdered));
        this.quantityRefund = quantityRefund;
        this.quantityOrdered = quantityOrdered;
        this.product = product;
    }

    public int getQuantityRefund() {
        return quantityRefund;
    }

    public int getQuantityOrdered() {
        return quantityOrdered;
    }

    public Product getProduct() {
        return product;
    }
}
