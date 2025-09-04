import shop.Cart;
import shop.OrderNotFoundByNumberException;
import shop.Position;
import shop.PriceData;
import shop.Product;
import shop.ProductOutOfStockException;
import shop.ProductsFilterBuilder;
import shop.Shop;
import shop.ShopException;
import shop.TooBigQuantityInRefund;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Консольный интерфейс магазина.
public class ShopCli implements Cli {
    private Shop shop;
    private List<Product> lastListed;
    private boolean exit;
    private Cart cart;

    public ShopCli(Shop shop) {
        this.shop = shop;

        lastListed = null;

        cart = shop.getCart();
    }

    @Override
    public String getHelloMessage() {
        return "Консольная имитация интернет-магазина. Описание команд см. в README.md.";
    }

    @Override
    public void execute(CommandLineParser commandLine, PrintStream output) {
        String command = commandLine.parseCommand();
        List<String> argumentsWithoutOptionsNames;
        int productNumber;
        int quantity;
        Product product;

        switch (command) {
            case "exit":
                exit = true;
                break;

            case "list":
                commandLine.parseArguments();

                ProductsFilterBuilder filterBuilder = new ProductsFilterBuilder();

                String nameFilter = commandLine.get("name", null);
                String descriptionFilter = commandLine.get("description", null);
                String producerFilter = commandLine.get("producer", null);
                int maxPriceFilter = commandLine.get("max-price", Integer.MIN_VALUE);
                boolean filtered = false;

                if (nameFilter != null) {
                    filterBuilder.filterByName(nameFilter);
                    filtered = true;
                }

                if (descriptionFilter != null) {
                    filterBuilder.filterByDescription(descriptionFilter);
                    filtered = true;
                }

                if (producerFilter != null) {
                    filterBuilder.filterByProducer(producerFilter);
                    filtered = true;
                }

                if (maxPriceFilter != Integer.MIN_VALUE) {
                    filterBuilder.filterByMaxPrice(maxPriceFilter);
                    filtered = true;
                }

                List<Position> list = shop.getAvailableToBuyProducts(filterBuilder.build());

                if (lastListed == null) {
                    lastListed = new ArrayList<>();
                } else {
                    lastListed.clear();
                }

                if (list.isEmpty()) {
                    if (filtered) {
                        output.println("ничего не найдено");
                    } else {
                        output.println("магазин пуст");
                    }
                } else {
                    for (int i = 0; i < list.size(); i++) {
                        Position pos = list.get(i);
                        product = pos.getProduct();
                        PriceData priceData = pos.getPriceData();

                        output.printf(
                                "%d. %s | %s | %s : %d руб./%s%s\n",
                                i + 1,
                                product.getName(),
                                product.getProducer(),
                                product.getDescription(),
                                priceData.price,
                                product.getMeasurePoint(),
                                priceData.discount > 0 ? String.format(" по скидке в %d%% - %d руб./%s!", priceData.discount, priceData.calculateWithDiscount(), product.getMeasurePoint()) : ""
                        );

                        lastListed.add(product);
                    }
                }

                break;

            case "cart":
                String subcommand = commandLine.parseCommand();

                commandLine.parseArguments();

                switch (subcommand) {
                    case "add":
                        if (lastListed == null) {
                            output.println("сначала нужно ввести команду list, чтобы получить список товаров;\nпотом можно вызывать cart add <номер товара в полученном списке> <количество>");

                            break;
                        }

                        argumentsWithoutOptionsNames = commandLine.getArgumentsWithoutOptionsNames();

                        if (argumentsWithoutOptionsNames.size() != 2) {
                            output.println("ожидается 2 аргумента: номер товара из последнего перечисления (команда list) и его количество");

                            break;
                        }

                        productNumber = Integer.parseInt(argumentsWithoutOptionsNames.get(0));
                        quantity = Integer.parseInt(argumentsWithoutOptionsNames.get(1));

                        if (productNumber < 1 || productNumber > lastListed.size()) {
                            output.println("в последнем перечислении (команда list) нет товара с таким номером");

                            break;
                        }

                        product = lastListed.get(productNumber - 1);

                        cart.add(product, quantity);

                        output.printf("товар \"%s\" добавлен в количестве %d %s\n", product.getName(), quantity, product.getMeasurePoint());

                        break;
                    case "remove":
                        if (lastListed == null) {
                            output.println("сначала нужно ввести команду list, чтобы получить список товаров;\nпотом можно вызывать cart remove <номер товара в полученном списке> <количество>");

                            break;
                        }

                        argumentsWithoutOptionsNames = commandLine.getArgumentsWithoutOptionsNames();

                        if (argumentsWithoutOptionsNames.size() != 2) {
                            output.println("ожидается 2 аргумента: номер товара из последнего перечисления (команда list) и его количество");

                            break;
                        }

                        productNumber = Integer.parseInt(argumentsWithoutOptionsNames.get(0));
                        quantity = Integer.parseInt(argumentsWithoutOptionsNames.get(1));

                        if (productNumber < 1 || productNumber > lastListed.size()) {
                            output.println("в последнем перечислении (команда list) нет товара с таким номером");

                            break;
                        }

                        product = lastListed.get(productNumber - 1);

                        cart.remove(product, quantity);

                        output.printf("товар \"%s\" убран из корзины в количестве %d %s\n", product.getName(), quantity, product.getMeasurePoint());

                        break;
                    case "list":
                        if (cart.isEmpty()) {
                            output.println("корзина пуста");
                        } else {
                            output.println("корзина:");

                            output.println(cart.toString());

                            output.printf("итого: %d руб.\n", cart.total());
                        }

                        break;
                    case "clean":
                        cart = shop.getCart();
                        output.println("корзина очищена");
                        break;
                    default:
                        output.printf("неизвестная подкоманда: \"%s\"\nожидается одна из подкоманд: add, remove, list, clean\n", subcommand);
                }

                break;

            case "buy":
                if (cart.isEmpty()) {
                    output.println("корзина пуста, нечего покупать");

                    break;
                }

                try {
                    String cartContains = cart.toString();

                    int orderNumber = shop.buy(cart);

                    output.printf("покупка оформлена;\nномер заказа: %d (он может понадобиться при возврате товара)\nсписок купленного:\n%s\n", orderNumber, cartContains);
                } catch (ProductOutOfStockException e) {
                    output.printf(
                            "товара \"%s\" есть в наличии только %d %s, а в корзине %d %s\n",
                            e.getProduct().getName(),
                            e.getStock(),
                            e.getProduct().getMeasurePoint(),
                            e.getOrderedQuantity(),
                            e.getProduct().getMeasurePoint()
                    );
                }

                break;

            case "refund":
                commandLine.parseArguments();

                if (lastListed == null) {
                    output.println("сначала нужно ввести команду list, чтобы получить список товаров;\nпотом можно вызывать refund <номер товара в полученном списке> <количество>");

                    break;
                }

                argumentsWithoutOptionsNames = commandLine.getArgumentsWithoutOptionsNames();

                if (argumentsWithoutOptionsNames.size() != 3) {
                    output.println("ожидается 3 аргумента: номер заказа, номер товара из последнего перечисления (команда list) и его количество");

                    break;
                }

                int orderNumber = Integer.parseInt(argumentsWithoutOptionsNames.get(0));
                productNumber = Integer.parseInt(argumentsWithoutOptionsNames.get(1));
                quantity = Integer.parseInt(argumentsWithoutOptionsNames.get(2));

                if (productNumber < 1 || productNumber > lastListed.size()) {
                    output.println("в последнем перечислении (команда list) нет товара с таким номером");

                    break;
                }

                product = lastListed.get(productNumber - 1);

                Map<Product, Integer> refundCollection = new HashMap<>();

                refundCollection.put(product, quantity);

                try {
                    shop.refund(orderNumber, refundCollection);

                    output.printf("оформлен возврат товара \"%s\" в количестве %d %s (заказ %d)\n", product.getName(), quantity, product.getMeasurePoint(), orderNumber);
                } catch (TooBigQuantityInRefund e) {
                    output.printf(
                            "в заказе не было такого кол-ва товара \"%s\": %d %s (в заказе только %d %s)\n",
                            e.getProduct().getName(),
                            e.getQuantityRefund(),
                            e.getProduct().getMeasurePoint(),
                            e.getQuantityOrdered(),
                            e.getProduct().getMeasurePoint()
                    );
                } catch (OrderNotFoundByNumberException e) {
                    output.println("не найден заказ с таким номером");
                } catch (ShopException e) {
                    throw new RuntimeException(e);
                }

                break;

            case "":
                break;
            default:
                output.printf("неизвестная команда: \"%s\"\nожидается одна из команд: cart, list, refund, buy\n", command);
        }
    }

    @Override
    public boolean finished() {
        return exit;
    }
}
