/*
 * Принципы:
 * S - класс Cart отвечает только за работу с корзиной, класс Shop - только за заказы, возвраты
 *     и поиск товара
 * O - классы не имеют открытых полей
 * L - иерархия в данном примере избыточна, а наследование от интерфейса вряд ли подходит под
 *     этот принцип, так что его тут нет
 * I - вместо единого интерфейса Database реализовано два:
 *     интерфейс Warehouse отвечает за хранение остатков, интерфейс PriceList - за расчёт цен и скидок
 * D - сущности Warehouse и PriceList реализованы в виде интерфейсов, а не в виде классов,
 *     это позволит позже в них добавлять новую логику (инвентаризацию, бонусные программы и т. п.),
 *     не меняя код самого магазина; Cli реализован в виде интерфейса, его реализация может быть изменена без
 *     изменений в функции Main.runCli()
 * */

import shop.PriceData;
import shop.Product;
import shop.Shop;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static final String DATA_FILE_PATH = "example_data.json";

    public static void main(String[] args) throws Exception {
        FileStoredData exampleData = FileStoredData.load(DATA_FILE_PATH);
        Map<Product, Integer> stocks = exampleData.getStocks();
        Map<Product, PriceData> prices = exampleData.getPrices();

        try {
            Cli shop = new ShopCli(new Shop(new RamStoredWarehouse(stocks), new RamStoredPriceList(prices)));

            runCli(shop);
        } finally {
            exampleData.put(stocks, prices);

            FileStoredData.save(exampleData, DATA_FILE_PATH); // Остатки товаров могли измениться, обновим данные в файле.
        }
    }

    private static void runCli(Cli cli) {
        Scanner sc = new Scanner(System.in);
        String helloMessage = cli.getHelloMessage();
        String command;

        if (!helloMessage.isEmpty()) {
            System.out.println(helloMessage);
        }

        while (!cli.finished()) {
            System.out.print("> ");

            try {
                command = sc.nextLine();
            } catch (NoSuchElementException ex) {
                // ввели Ctrl+D
                break;
            }

            cli.execute(new CommandLineParser(command), System.out);
        }
    }
}
