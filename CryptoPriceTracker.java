import java.io.FileWriter;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStreamReader;

public class CryptoPriceTracker {
    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Map<String, Object>> priceHistory = new ArrayList<>();
    private static final Gson gson = new Gson();
    private static final String API_URL = "https://api.coingecko.com/api/v3/simple/price?ids=%s&vs_currencies=usd";

    public static void main(String[] args) {
        Map<String, Double> cryptoPrices = new HashMap<>();
        boolean running = true;

        while (running) {
            System.out.println("\nCrypto Price Tracker Menu:");
            System.out.println("1. Add Cryptocurrency");
            System.out.println("2. Remove Cryptocurrency");
            System.out.println("3. View Current Prices");
            System.out.println("4. Track Prices (refresh every 10 sec)");
            System.out.println("5. View Price History");
            System.out.println("6. Export History to CSV");
            System.out.println("0. Exit");
            System.out.print("Choose option: ");
            int option = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (option) {
                case 1 -> {
                    System.out.print("Enter cryptocurrency ID (e.g., bitcoin, ethereum): ");
                    String crypto = scanner.nextLine().toLowerCase();
                    cryptoPrices.put(crypto, 0.0);
                    System.out.println(crypto + " added.");
                }
                case 2 -> {
                    System.out.print("Enter cryptocurrency ID to remove: ");
                    String crypto = scanner.nextLine().toLowerCase();
                    cryptoPrices.remove(crypto);
                    System.out.println(crypto + " removed.");
                }
                case 3 -> viewCurrentPrices(cryptoPrices);
                case 4 -> trackPrices(cryptoPrices);
                case 5 -> viewHistory();
                case 6 -> exportToCSV();
                case 0 -> {
                    running = false;
                    System.out.println("Exiting...");
                }
                default -> System.out.println("Invalid option! Try again.");
            }
        }
    }

    private static void viewCurrentPrices(Map<String, Double> cryptoPrices) {
        if (cryptoPrices.isEmpty()) {
            System.out.println("No cryptocurrencies added.");
            return;
        }
        try {
            Map<String, Map<String, Double>> prices = fetchPrices(cryptoPrices.keySet());
            for (String crypto : cryptoPrices.keySet()) {
                double price = prices.get(crypto).get("usd");
                cryptoPrices.put(crypto, price);
                System.out.println(crypto + ": $" + price);
            }
        } catch (Exception e) {
            System.out.println("Error fetching prices: " + e.getMessage());
        }
    }

    private static void trackPrices(Map<String, Double> cryptoPrices) {
        if (cryptoPrices.isEmpty()) {
            System.out.println("No cryptocurrencies added.");
            return;
        }
        System.out.println("Tracking prices... Press Ctrl+C to stop.");
        try {
            while (true) {
                Map<String, Map<String, Double>> prices = fetchPrices(cryptoPrices.keySet());
                Map<String, Object> record = new HashMap<>();
                record.put("time", new Date());
                for (String crypto : cryptoPrices.keySet()) {
                    double price = prices.get(crypto).get("usd");
                    cryptoPrices.put(crypto, price);
                    record.put(crypto, price);
                    System.out.println(crypto + ": $" + price);
                }
                priceHistory.add(record);
                Thread.sleep(10000); // 10 sec refresh
            }
        } catch (InterruptedException ignored) {
        } catch (Exception e) {
            System.out.println("Error fetching prices: " + e.getMessage());
        }
    }

    private static void viewHistory() {
        if (priceHistory.isEmpty()) {
            System.out.println("No price history yet.");
            return;
        }
        for (Map<String, Object> record : priceHistory) {
            System.out.println(record);
        }
    }

    private static void exportToCSV() {
        if (priceHistory.isEmpty()) {
            System.out.println("No data to export.");
            return;
        }
        try (FileWriter writer = new FileWriter("crypto_price_history.csv")) {
            // Header
            Set<String> keys = new LinkedHashSet<>();
            for (Map<String, Object> record : priceHistory) keys.addAll(record.keySet());
            writer.append(String.join(",", keys)).append("\n");

            // Data
            for (Map<String, Object> record : priceHistory) {
                List<String> row = new ArrayList<>();
                for (String key : keys) {
                    row.add(record.getOrDefault(key, "").toString());
                }
                writer.append(String.join(",", row)).append("\n");
            }
            System.out.println("Exported history to crypto_price_history.csv");
        } catch (IOException e) {
            System.out.println("Error exporting CSV: " + e.getMessage());
        }
    }

    private static Map<String, Map<String, Double>> fetchPrices(Set<String> cryptoIds) throws IOException {
        String ids = String.join(",", cryptoIds);
        URL url = new URL(String.format(API_URL, ids));
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        return gson.fromJson(new InputStreamReader(conn.getInputStream()),
                new TypeToken<Map<String, Map<String, Double>>>() {}.getType());
    }
}
