import shop.PriceData;
import shop.Product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RamStoredPriceList implements shop.PriceList {

    private Map<Product, PriceData> prices;

    public RamStoredPriceList(Map<Product, PriceData> prices) {
        this.prices = prices;
    }

    @Override
    public PriceData calculatePrice(Product product, LocalDateTime time) {
        return prices.get(product);
    }

    @Override
    public List<Product> getAllSelledProducts() {
        return new ArrayList<>(prices.keySet());
    }
}
