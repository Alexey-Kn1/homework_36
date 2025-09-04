import shop.Product;

import java.util.Map;

public class RamStoredWarehouse implements shop.Warehouse {
    private Map<Product, Integer> stocks;

    public RamStoredWarehouse(Map<Product, Integer> stocks) {
        this.stocks = stocks;
    }

    @Override
    public int getStock(Product product) {
        return stocks.getOrDefault(product, 0);
    }

    @Override
    public void put(Product product, int quantity) {
        stocks.merge(product, quantity, Integer::sum);
    }

    @Override
    public void take(Product product, int quantity) {
        stocks.merge(product, quantity * -1, Integer::sum);
    }
}
