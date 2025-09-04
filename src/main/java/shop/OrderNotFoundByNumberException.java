package shop;

public class OrderNotFoundByNumberException extends ShopException {
    private final int orderNumber;

    public OrderNotFoundByNumberException(int orderNumber) {
        super(String.format("order with number '%d' not found", orderNumber));

        this.orderNumber = orderNumber;
    }

    public int getOrderNumber() {
        return orderNumber;
    }
}
