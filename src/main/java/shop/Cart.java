package shop;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Cart implements Cloneable {
    private PriceList priceList;
    private Map<Product, Integer> nomenclature;

    public Cart(PriceList priceList) {
        this(priceList, new HashMap<>());
    }

    protected Map<Product, Integer> getQuantityByProducts() {
        return nomenclature;
    }

    private Cart(PriceList priceList, Map<Product, Integer> nomenclature) {
        this.priceList = priceList;

        this.nomenclature = nomenclature;
    }

    public int total() {
        int res = 0;

        for (Map.Entry<Product, Integer> row : nomenclature.entrySet()) {
            PriceData priceData = priceList.calculatePrice(row.getKey(), LocalDateTime.now());

            res += row.getValue() * priceData.calculateWithDiscount();
        }

        return res;
    }

    public void add(Product product, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(String.format("product quantity should be positive (received %d for '%s')", quantity, product.getName()));
        }

        nomenclature.merge(product, quantity, Integer::sum);
    }

    public void remove(Product product, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(String.format("product quantity should be positive (received %d for '%s')", quantity, product.getName()));
        }

        nomenclature.compute(product, (k, v) -> (v == null ? 0 : v) - quantity);
    }

    public Map<Product, Integer> getNomenclature() {
        return new HashMap<>(nomenclature);
    }

    public boolean isEmpty() {
        for (Map.Entry<Product, Integer> row : nomenclature.entrySet()) {
            if (row.getValue() > 0) {
                return false;
            }
        }

        return true;
    }

    @Override
    protected Object clone() {
        return new Cart(priceList, new HashMap<>(nomenclature));
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();

        boolean first = true;

        for (Map.Entry<Product, Integer> row : nomenclature.entrySet()) {
            if (row.getValue() <= 0) {
                continue;
            }

            if (!first) {
                builder.append("\n");
            }

            Product p = row.getKey();

            builder.append(String.format("%s - %d %s", p.getName(), row.getValue(), p.getMeasurePoint()));

            first = false;
        }

        return builder.toString();
    }
}
