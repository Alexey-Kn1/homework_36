package shop;

public interface Warehouse {
    int getStock(Product product);
    void put(Product product, int quantity);
    void take(Product product, int quantity);
}
