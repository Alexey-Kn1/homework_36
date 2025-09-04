package shop;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Shop {
    private Warehouse warehouse;
    private PriceList priceList;
    private List<Map<Product, Integer>> ordersHistory;

    public Shop(Warehouse warehouse, PriceList priceList) {
        this.warehouse = warehouse;
        this.priceList = priceList;
        ordersHistory = new ArrayList<>();
    }

    public Cart getCart() {
        return new Cart(priceList);
    }

    public List<Position> getAvailableToBuyProducts() {
        return getAvailableToBuyProducts(new ProductsFilter());
    }

    public List<Position> getAvailableToBuyProducts(ProductsFilter filter) {
        List<Product> nomenclature = priceList.getAllSelledProducts();
        LocalDateTime momentOfCalculatingPrices = LocalDateTime.now();
        List<Position> res = new ArrayList<>();

        for (Product product : nomenclature) {
            int stock = warehouse.getStock(product);

            if (stock > 0) {
                if (filter.name != null && !product.getName().toLowerCase().contains(filter.name.toLowerCase())) {
                    continue;
                }

                if (filter.description != null && !product.getDescription().toLowerCase().contains(filter.description.toLowerCase())) {
                    continue;
                }

                if (filter.producer != null && !product.getProducer().equalsIgnoreCase(filter.producer)) {
                    continue;
                }

                PriceData priceData = priceList.calculatePrice(product, momentOfCalculatingPrices);

                if (filter.maxPrice != null && priceData.calculateWithDiscount() > filter.maxPrice) {
                    continue;
                }

                res.add(
                        new Position(
                                product,
                                priceData
                        )
                );
            }
        }

        return res;
    }

    public void refund(int orderNumber, Map<Product, Integer> quantityByProducts) throws ShopException {
        if (orderNumber < 0 || orderNumber >= ordersHistory.size()) {
            throw new OrderNotFoundByNumberException(orderNumber);
        }

        Map<Product, Integer> quantityInOrder = ordersHistory.get(orderNumber);

        for (Map.Entry<Product, Integer> pair : quantityByProducts.entrySet()) {
            Product p = pair.getKey();
            int quantity = pair.getValue();
            Integer ordered = quantityInOrder.get(p);

            if (ordered == null) {
                ordered = 0;
            }

            if (ordered < quantity) {
                throw new TooBigQuantityInRefund(p, quantity, ordered);
            }
        }

        for (Map.Entry<Product, Integer> pair : quantityByProducts.entrySet()) {
            Product p = pair.getKey();
            int quantity = pair.getValue();

            quantityInOrder.compute(p, (k, ordered) -> (ordered == null ? 0 : ordered) - quantity);

            warehouse.put(p, quantity);
        }
    }

    public int buy(Cart cart) throws ProductOutOfStockException, IllegalArgumentException {
        Map<Product, Integer> quantityByProducts = cart.getQuantityByProducts();

        for (Map.Entry<Product, Integer> pair : quantityByProducts.entrySet()) {
            Product p = pair.getKey();
            int quantity = pair.getValue();

            if (quantity < 0) {
                throw new IllegalArgumentException(String.format("an attempt to buy negative (%d) quantity of product '%s'", quantity, p.getName()));
            }

            int stock = warehouse.getStock(p);

            if (stock < quantity) {
                throw new ProductOutOfStockException(p, stock, quantity);
            }
        }

        for (Map.Entry<Product, Integer> pair : quantityByProducts.entrySet()) {
            Product p = pair.getKey();
            int quantity = pair.getValue();

            warehouse.take(p, quantity);
        }

        int orderNumber = ordersHistory.size();

        ordersHistory.add(new HashMap<>(quantityByProducts));

        return orderNumber;
    }
}
