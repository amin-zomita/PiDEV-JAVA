package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import models.SuiviTherapeutique;
import services.ServiceSuiviTherapeutique;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class CalendarController implements Initializable {

    @FXML private GridPane calendarGrid;
    @FXML private GridPane dayHeaderGrid;
    @FXML private Label    lblMonthYear;

    private YearMonth currentMonth;
    private List<SuiviTherapeutique> allSuivis = new ArrayList<>();
    private final ServiceSuiviTherapeutique service = new ServiceSuiviTherapeutique();

    private static final String[] DAY_NAMES = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        currentMonth = YearMonth.now();
        loadSuivis();
        buildDayHeaders();
        buildCalendar();
    }

    private void loadSuivis() {
        try {
            allSuivis = service.afficherAll();
        } catch (SQLException e) {
            System.err.println("Calendar load error: " + e.getMessage());
        }
    }

    // ── Build Mon–Sun header row ─────────────────────────────────────────────
    private void buildDayHeaders() {
        dayHeaderGrid.getChildren().clear();
        dayHeaderGrid.getColumnConstraints().clear();

        for (int i = 0; i < 7; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setHgrow(Priority.ALWAYS);
            cc.setPercentWidth(100.0 / 7);
            dayHeaderGrid.getColumnConstraints().add(cc);

            Label lbl = new Label(DAY_NAMES[i]);
            lbl.setMaxWidth(Double.MAX_VALUE);
            lbl.setAlignment(Pos.CENTER);
            lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold;"
                    + "-fx-text-fill: #94A3B8; -fx-padding: 8 0;");
            dayHeaderGrid.add(lbl, i, 0);
        }
    }

    // ── Build the monthly calendar grid ─────────────────────────────────────
    private void buildCalendar() {
        calendarGrid.getChildren().clear();
        calendarGrid.getRowConstraints().clear();
        calendarGrid.getColumnConstraints().clear();

        // Month label
        lblMonthYear.setText(
                currentMonth.getMonth()
                        .getDisplayName(TextStyle.FULL, Locale.FRENCH).substring(0, 1).toUpperCase()
                        + currentMonth.getMonth()
                        .getDisplayName(TextStyle.FULL, Locale.FRENCH).substring(1)
                        + " " + currentMonth.getYear()
        );

        // Column constraints (7 equal columns)
        for (int i = 0; i < 7; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setHgrow(Priority.ALWAYS);
            cc.setPercentWidth(100.0 / 7);
            calendarGrid.getColumnConstraints().add(cc);
        }

        LocalDate firstDay = currentMonth.atDay(1);
        int startCol = firstDay.getDayOfWeek().getValue() - 1; // Mon=0
        int daysInMonth = currentMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();

        int row = 0;
        int col = startCol;

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentMonth.atDay(day);

            // Add row constraint when starting a new row
            if (col == 0 || day == 1) {
                RowConstraints rc = new RowConstraints();
                rc.setMinHeight(110);
                rc.setPrefHeight(110);
                calendarGrid.getRowConstraints().add(rc);
            }

            VBox cell = buildDayCell(date, day, today);
            calendarGrid.add(cell, col, row);

            col++;
            if (col == 7) {
                col = 0;
                row++;
            }
        }
    }

    // ── Build a single day cell ──────────────────────────────────────────────
    private VBox buildDayCell(LocalDate date, int day, LocalDate today) {
        VBox cell = new VBox(4);
        cell.setPadding(new Insets(6));
        cell.setMaxWidth(Double.MAX_VALUE);
        cell.setMaxHeight(Double.MAX_VALUE);

        boolean isToday = date.equals(today);
        boolean isWeekend = date.getDayOfWeek() == DayOfWeek.SATURDAY
                || date.getDayOfWeek() == DayOfWeek.SUNDAY;

        // Cell background
        String bg = isToday   ? "#EFF6FF"
                : isWeekend ? "#FAFAFA"
                  : "white";
        String border = isToday ? "#3B82F6" : "#F1F5F9";

        cell.setStyle(
                "-fx-background-color: " + bg + ";"
                        + "-fx-border-color: " + border + ";"
                        + "-fx-border-width: 1;"
        );

        // Day number label
        Label dayLbl = new Label(String.valueOf(day));
        dayLbl.setStyle(
                isToday
                        ? "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: white;"
                          + "-fx-background-color: #3B82F6; -fx-background-radius: 50%;"
                          + "-fx-min-width: 24; -fx-min-height: 24;"
                          + "-fx-max-width: 24; -fx-max-height: 24;"
                          + "-fx-alignment: center;"
                        : "-fx-font-size: 12px; -fx-text-fill: "
                          + (isWeekend ? "#94A3B8" : "#475569") + ";"
        );
        cell.getChildren().add(dayLbl);

        // Find suivis that span this date
        List<SuiviTherapeutique> matching = getSuivisForDate(date);
        for (SuiviTherapeutique s : matching) {
            Label tag = buildSuiviTag(s);
            cell.getChildren().add(tag);
        }

        return cell;
    }

    // ── Find all suivis active on a given date ───────────────────────────────
    private List<SuiviTherapeutique> getSuivisForDate(LocalDate date) {
        List<SuiviTherapeutique> result = new ArrayList<>();
        for (SuiviTherapeutique s : allSuivis) {
            if (s.getDateDebut() == null) continue;

            LocalDate debut = s.getDateDebut().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();

            LocalDate fin = s.getDateFin() != null
                    ? s.getDateFin().toInstant()
                      .atZone(ZoneId.systemDefault()).toLocalDate()
                    : debut.plusMonths(1); // fallback if no end date

            if (!date.isBefore(debut) && !date.isAfter(fin)) {
                result.add(s);
            }
        }
        return result;
    }

    // ── Build a colored suivi tag inside a day cell ──────────────────────────
    private Label buildSuiviTag(SuiviTherapeutique s) {
        String color = switch (s.getStatut()) {
            case "En cours" -> "#10B981";
            case "Planifié" -> "#3B82F6";
            case "Suspendu" -> "#F59E0B";
            case "Terminé"  -> "#64748B";
            default         -> "#94A3B8";
        };

        String textColor = switch (s.getStatut()) {
            case "En cours" -> "#065F46";
            case "Planifié" -> "#1E40AF";
            case "Suspendu" -> "#92400E";
            case "Terminé"  -> "#1E293B";
            default         -> "#475569";
        };

        String bgColor = switch (s.getStatut()) {
            case "En cours" -> "#D1FAE5";
            case "Planifié" -> "#DBEAFE";
            case "Suspendu" -> "#FEF3C7";
            case "Terminé"  -> "#F1F5F9";
            default         -> "#F8FAFC";
        };

        String name = s.getTypeSuivi().length() > 14
                ? s.getTypeSuivi().substring(0, 12) + "…"
                : s.getTypeSuivi();

        Label tag = new Label(name);
        tag.setMaxWidth(Double.MAX_VALUE);
        tag.setStyle(
                "-fx-background-color: " + bgColor + ";"
                        + "-fx-text-fill: " + textColor + ";"
                        + "-fx-border-color: " + color + ";"
                        + "-fx-border-width: 0 0 0 3;"
                        + "-fx-padding: 2 6;"
                        + "-fx-font-size: 10px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 0 4 4 0;"
                        + "-fx-cursor: hand;"
        );

        // Click → show suivi detail popup
        tag.setOnMouseClicked(e -> showSuiviDetail(s));

        return tag;
    }

    // ── Show detail popup on click ───────────────────────────────────────────
    private void showSuiviDetail(SuiviTherapeutique s) {
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
        String debut = s.getDateDebut() != null ? fmt.format(s.getDateDebut()) : "—";
        String fin   = s.getDateFin()   != null ? fmt.format(s.getDateFin())   : "—";

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Suivi Thérapeutique");
        alert.setHeaderText(s.getTypeSuivi());
        alert.setContentText(
                "Statut : " + s.getStatut() + "\n"
                        + "Début  : " + debut + "\n"
                        + "Fin    : " + fin   + "\n\n"
                        + "Objectif :\n" + s.getObjectifTherapeutique()
        );
        alert.showAndWait();
    }

    // ── Navigation ────────────────────────────────────────────────────────────
    @FXML private void prevMonth() {
        currentMonth = currentMonth.minusMonths(1);
        buildCalendar();
    }

    @FXML private void nextMonth() {
        currentMonth = currentMonth.plusMonths(1);
        buildCalendar();
    }

    @FXML private void goToday() {
        currentMonth = YearMonth.now();
        buildCalendar();
    }
}