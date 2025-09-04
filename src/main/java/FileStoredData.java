import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import shop.PriceData;
import shop.Product;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

// Класс, необходимый для записи и чтения всех необходимых программе данных (остатки товара/цены/список товаров).
// Структура данных построена под формат JSON. Если хранить данные в мапах с ключом типа Product, это не сработает,
// т. к. у JSON ключ может состоять только их оного поля.
public class FileStoredData {
    private Map<String, PriceData> prices;
    private Map<String, Integer> stocks;
    private Set<Product> products;

    public FileStoredData() {
        prices = new HashMap<>();
        stocks = new HashMap<>();
        products = new HashSet<>();
    }

    public Map<Product, Integer> getStocks() {
        Map<Product, Integer> res = new HashMap<>();

        for (Product p : products) {
            Integer stock = stocks.getOrDefault(p.getArticle(), null);

            if (stock == null) {
                continue;
            }

            res.put(p, stock);
        }

        return res;
    }

    public Map<Product, PriceData> getPrices() {
        Map<Product, PriceData> res = new HashMap<>();

        for (Product p : products) {
            PriceData priceData = prices.getOrDefault(p.getArticle(), null);

            if (priceData == null) {
                continue;
            }

            res.put(p, priceData);
        }

        return res;
    }

    // Преобразование к формату, подходящему для записи в JSON.
    public void put(Map<Product, Integer> stocks, Map<Product, PriceData> prices) {
        this.stocks.clear();

        for (Map.Entry<Product, Integer> stockEntry : stocks.entrySet()) {
            products.add(stockEntry.getKey());

            this.stocks.put(stockEntry.getKey().getArticle(), stockEntry.getValue());
        }

        this.prices.clear();

        for (Map.Entry<Product, PriceData> priceDataEntry : prices.entrySet()) {
            products.add(priceDataEntry.getKey());

            this.prices.put(priceDataEntry.getKey().getArticle(), priceDataEntry.getValue());
        }
    }

    public static void save(FileStoredData data, String filePath) throws IOException {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();

        String serialized = gson.toJson(data);

        try (FileWriter w = new FileWriter(filePath)) {
            w.write(serialized);
        }
    }

    public static FileStoredData load(String filePath) throws IOException {
        StringBuilder builder = new StringBuilder();

        try (FileReader r = new FileReader(filePath)) {
            while (r.ready()) {
                builder.append((char) r.read());
            }
        }

        Gson gson = new Gson();

        return gson.fromJson(builder.toString(), FileStoredData.class);
    }
}
