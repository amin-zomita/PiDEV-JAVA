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
    @FXML private Button    btnNavDashboard;      // ✅ new
    @FXML private Button    btnNavSuivi;
    @FXML private Button    btnNavPrescription;
    @FXML private Button btnNavMap;
    @FXML private Button btnNavCalendar;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblDate.setText(LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd MMMM yyyy",
                        java.util.Locale.FRENCH)));

        // ✅ Default page is now Dashboard
        loadPage("/Dashboard.fxml", "Tableau de bord",
                btnNavDashboard, btnNavSuivi,
                btnNavPrescription, btnNavMap, btnNavCalendar);
    }

    @FXML
    private void showDashboard() {        // ✅ new
        loadPage("/Dashboard.fxml", "Tableau de bord",
                btnNavDashboard, btnNavSuivi,
                btnNavPrescription, btnNavMap, btnNavCalendar);
    }

    @FXML
    private void showSuivi() {
        loadPage("/SuiviList.fxml", "Suivi Thérapeutique",
                btnNavSuivi, btnNavDashboard,
                btnNavPrescription, btnNavMap, btnNavCalendar);
    }

    @FXML
    private void showPrescriptions() {
        loadPage("/PrescriptionList.fxml", "Prescriptions Médicales",
                btnNavPrescription, btnNavDashboard,
                btnNavSuivi, btnNavMap, btnNavCalendar);

    }

    @FXML
    private void showMap() {
        loadPage("/PharmacyMap.fxml", "Carte des Pharmacies",
                btnNavMap, btnNavDashboard,
                btnNavSuivi, btnNavPrescription, btnNavCalendar);
    }

    @FXML
    private void showCalendar() {
        loadPage("/CalendarView.fxml", "Calendrier des Suivis",
                btnNavCalendar, btnNavDashboard,
                btnNavSuivi, btnNavPrescription, btnNavMap);
    }

    // ✅ Now accepts varargs — one active, any number of inactives
    private void loadPage(String fxml, String title,
                          Button active, Button... inactives) {
        try {
            Parent page = FXMLLoader.load(getClass().getResource(fxml));
            contentPane.getChildren().setAll(page);
            lblPageTitle.setText(title);
            active.getStyleClass().add("nav-active");
            for (Button b : inactives) b.getStyleClass().remove("nav-active");
        } catch (IOException e) {
            System.err.println("Navigation error: " + e.getMessage());
        }
    }
}