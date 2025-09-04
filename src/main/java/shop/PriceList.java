package shop;

import java.time.LocalDateTime;
import java.util.List;

public interface PriceList {
    PriceData calculatePrice(Product product, LocalDateTime time);

    List<Product> getAllSelledProducts();
}
