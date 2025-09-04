package shop;

public class PriceData {
    public int price;
    public int discount;

    public PriceData(int price, int discount) {
        this.price = price;
        this.discount = discount;
    }

    public int calculateWithDiscount() {
        return price * (100 - discount) / 100;
    }
}
