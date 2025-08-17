import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import io.github.cdimascio.dotenv.Dotenv;

public class CurrencyConverter {
    private final HttpClient client;
    private final Gson gson;
    private final String apiKey;

    public CurrencyConverter() {
        this.client = HttpClient.newHttpClient();
        this.gson = new Gson();

        // Carrega a chave da API do .env
        Dotenv dotenv = Dotenv.load();
        this.apiKey = dotenv.get("EXCHANGE_RATE_API_KEY");

        if (this.apiKey == null || this.apiKey.isBlank()) {
            throw new IllegalStateException("API Key não encontrada! Verifique seu arquivo .env");
        }
    }

    public HttpRequest buildRequest(String baseCurrency) {
        String url = "https://v6.exchangerate-api.com/v6/" + apiKey + "/latest/" + baseCurrency;
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
    }

    public HttpResponse<String> sendRequest(HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public ExchangeRateResponse parseResponse(HttpResponse<String> response) {
        return gson.fromJson(response.body(), ExchangeRateResponse.class);
    }

    public void printFilteredRates(ExchangeRateResponse data) {
        String[] currencies = {"ARS", "BOB", "BRL", "CLP", "COP", "USD"};

        System.out.println("\n=== Taxas de câmbio disponíveis ===");
        for (String code : currencies) {
            Double rate = data.getConversion_rates().get(code);
            if (rate != null) {
                System.out.println(code + " → " + rate);
            }
        }
    }

    public double convertCurrency(ExchangeRateResponse data, String from, String to, double amount) {
        Double rateFrom = data.getConversion_rates().get(from);
        Double rateTo = data.getConversion_rates().get(to);

        if (rateFrom == null || rateTo == null) {
            throw new IllegalArgumentException("Moeda não suportada.");
        }

        // Converte valor -> USD -> destino
        double amountInUSD = amount / rateFrom;
        return amountInUSD * rateTo;
    }
}
