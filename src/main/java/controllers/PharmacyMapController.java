package controllers;

import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ResourceBundle;

public class PharmacyMapController implements Initializable {

    @FXML private WebView   webView;
    @FXML private TextField tfCity;
    @FXML private Label     lblStatus;

    private WebEngine engine;

    // Tunisian cities coordinates
    private static final double[][] CITIES = {
            {36.8065, 10.1815}, // Tunis
            {34.7406, 10.7603}, // Sfax
            {35.8256, 10.6369}, // Sousse
            {35.7643, 10.8113}, // Monastir
    };

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        engine = webView.getEngine();

        // ── Set a real browser user agent ────────────────────────────────────
        engine.setUserAgent(
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                        "AppleWebKit/537.36 (KHTML, like Gecko) " +
                        "Chrome/120.0.0.0 Safari/537.36"
        );

        engine.setJavaScriptEnabled(true);

        // ── Load the map HTML ────────────────────────────────────────────────
        URL mapUrl = getClass().getResource("/map.html");
        if (mapUrl != null) {
            engine.load(mapUrl.toExternalForm());
        }

        // ── Log state changes ────────────────────────────────────────────────
        engine.getLoadWorker().stateProperty().addListener((obs, o, n) -> {
            if (n == Worker.State.SUCCEEDED) {
                System.out.println("Map loaded successfully");
            } else if (n == Worker.State.FAILED) {
                System.err.println("Map load FAILED: " + engine.getLocation());
            }
        });
    }

    @FXML private void searchTunis()    { moveMap(36.8065, 10.1815, "Tunis"); }
    @FXML private void searchSfax()     { moveMap(34.7406, 10.7603, "Sfax"); }
    @FXML private void searchSousse()   { moveMap(35.8256, 10.6369, "Sousse"); }
    @FXML private void searchMonastir() { moveMap(35.7643, 10.8113, "Monastir"); }

    @FXML
    private void searchCity() {
        String city = tfCity.getText().trim();
        if (city.isEmpty()) return;
        lblStatus.setText("🔍 Recherche de " + city + "...");

        new Thread(() -> {
            try {
                String encoded = URLEncoder.encode(city + ", Tunisia",
                        StandardCharsets.UTF_8);
                String apiUrl = "https://nominatim.openstreetmap.org/search"
                        + "?q=" + encoded + "&format=json&limit=1";

                HttpClient client = HttpClient.newHttpClient();
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(java.net.URI.create(apiUrl))
                        .header("User-Agent", "GestionTherapeutique/1.0")
                        .build();

                HttpResponse<String> resp =
                        client.send(req, HttpResponse.BodyHandlers.ofString());
                String body = resp.body();

                if (body.contains("\"lat\"")) {
                    double lat = parseJsonDouble(body, "lat");
                    double lon = parseJsonDouble(body, "lon");
                    javafx.application.Platform.runLater(() -> {
                        moveMap(lat, lon, city);
                        tfCity.clear();
                    });
                } else {
                    javafx.application.Platform.runLater(() ->
                            lblStatus.setText("❌ Ville introuvable : " + city));
                }
            } catch (Exception e) {
                javafx.application.Platform.runLater(() ->
                        lblStatus.setText("❌ Erreur réseau"));
                System.err.println("Geocoding error: " + e.getMessage());
            }
        }).start();
    }

    private void moveMap(double lat, double lon, String cityName) {
        engine.executeScript(
                "map.setView([" + lat + "," + lon + "], 15);" +
                        "document.getElementById('loader').style.display='flex';" +
                        "loadPharmacies(" + lat + "," + lon + ");"
        );
        lblStatus.setText("📍 " + cityName);
    }

    private double parseJsonDouble(String json, String key) {
        String search = "\"" + key + "\":\"";
        int idx = json.indexOf(search);
        if (idx == -1) {
            search = "\"" + key + "\":";
            idx = json.indexOf(search);
            if (idx == -1) return 0;
            idx += search.length();
        } else {
            idx += search.length();
        }
        int end = json.indexOf("\"", idx);
        if (end == -1) end = json.indexOf(",", idx);
        if (end == -1) end = json.indexOf("}", idx);
        return Double.parseDouble(
                json.substring(idx, end).replace("\"", "").trim());
    }
}