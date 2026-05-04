package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class MainLayoutController implements Initializable {

    @FXML private StackPane contentPane;
    @FXML private Label     lblPageTitle;
    @FXML private Label     lblDate;
    @FXML private Button    btnNavDashboard;
    @FXML private Button    btnNavSuivi;
    @FXML private Button    btnNavPrescription;
    @FXML private Button    btnNavMap;
    @FXML private Button    btnNavCalendar;
    @FXML private Button    btnNavStock;          // ← NEW

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd MMMM yyyy",
                        java.util.Locale.FRENCH)));
        loadPage("/Dashboard.fxml", "Tableau de bord", btnNavDashboard);
    }

    @FXML private void showDashboard() {
        loadPage("/Dashboard.fxml", "Tableau de bord", btnNavDashboard);
    }

    @FXML private void showSuivi() {
        loadPage("/SuiviList.fxml", "Suivi Thérapeutique", btnNavSuivi);
    }

    @FXML private void showPrescriptions() {
        loadPage("/PrescriptionList.fxml", "Prescriptions Médicales", btnNavPrescription);
    }

    @FXML private void showMap() {
        loadPage("/PharmacyMap.fxml", "Carte des Pharmacies", btnNavMap);
    }

    @FXML private void showCalendar() {
        loadPage("/CalendarView.fxml", "Calendrier des Suivis", btnNavCalendar);
    }

    @FXML private void showStockChecker() {           // ← NEW
        loadPage("/StockChecker.fxml", "Vérificateur de Stock", btnNavStock);
    }

    private void loadPage(String fxml, String title, Button active) {
        try {
            Parent page = FXMLLoader.load(getClass().getResource(fxml));
            contentPane.getChildren().setAll(page);
            lblPageTitle.setText(title);

            // Reset all nav items then activate the selected one
            for (Button b : new Button[]{
                    btnNavDashboard, btnNavSuivi, btnNavPrescription,
                    btnNavMap, btnNavCalendar, btnNavStock}) {
                if (b != null) b.getStyleClass().remove("nav-active");
            }
            active.getStyleClass().add("nav-active");

        } catch (IOException e) {
            System.err.println("Navigation error: " + e.getMessage());
        }
    }
}
