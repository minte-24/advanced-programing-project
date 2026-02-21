package edu.hu.cafeteria.controller;

import edu.hu.cafeteria.model.MealSlot;
import edu.hu.cafeteria.service.DatabaseService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import java.util.List;

public class WeeklyScheduleController {

  @FXML
  private GridPane weeklyGrid;

  private DatabaseService databaseService;
  private final String[] days = { "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday" };

  @FXML
  public void initialize() {
    databaseService = new DatabaseService();
    refreshWeeklyView();
  }

  @FXML
  private void refreshWeeklyView() {
    if (weeklyGrid == null)
      return;
    weeklyGrid.getChildren().clear();
    weeklyGrid.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 20;");

    List<MealSlot> slots = databaseService.getAllMealSlots();

    // Header Row (Row 0): DAYS / MEALS | Slot 1 | Slot 2 ...
    Label dayTimeHeader = new Label("DAYS / MEALS");
    dayTimeHeader.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #95a5a6; -fx-padding: 15;");
    weeklyGrid.add(dayTimeHeader, 0, 0);

    for (int i = 0; i < slots.size(); i++) {
      MealSlot slot = slots.get(i);
      VBox slotHeader = new VBox(2);
      slotHeader.setAlignment(Pos.CENTER);
      slotHeader
          .setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8; -fx-padding: 12; -fx-min-width: 120;");

      Label name = new Label(slot.getSlotName());
      name.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c3e50;");

      Label time = new Label(slot.getStartTime() + " - " + slot.getEndTime());
      time.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");

      slotHeader.getChildren().addAll(name, time);
      weeklyGrid.add(slotHeader, i + 1, 0);
    }

    // Rows (1-7): Day Name | Cell | Cell | Cell ...
    for (int dayIdx = 0; dayIdx < days.length; dayIdx++) {
      // Day Label (Column 0)
      Label dayLabel = new Label(days[dayIdx]);
      dayLabel.setStyle(
          "-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #2c3e50; -fx-padding: 20; -fx-min-width: 120;");
      weeklyGrid.add(dayLabel, 0, dayIdx + 1);

      // Populate Slots for this day
      for (int slotIdx = 0; slotIdx < slots.size(); slotIdx++) {
        VBox cell = createSimpleVisualCell(slots.get(slotIdx));
        weeklyGrid.add(cell, slotIdx + 1, dayIdx + 1);
      }
    }
  }

  private VBox createSimpleVisualCell(MealSlot slot) {
    VBox vbox = new VBox();
    vbox.setAlignment(Pos.CENTER);

    boolean isFull = slot.getCurrentCount() >= slot.getMaxCapacity();

    // Ultra-simple visual style for Admin (same as student)
    String baseStyle = "-fx-background-radius: 25; -fx-padding: 12 20; -fx-min-width: 110; -fx-alignment: center; ";
    Label statusLabel = new Label();
    statusLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

    if (isFull) {
      vbox.setStyle(baseStyle + "-fx-background-color: #ffebee;");
      statusLabel.setText("FULL");
      statusLabel.setStyle(statusLabel.getStyle() + "-fx-text-fill: #f44336;");
    } else {
      vbox.setStyle(baseStyle + "-fx-background-color: #e8f5e9;");
      statusLabel.setText("OPEN");
      statusLabel.setStyle(statusLabel.getStyle() + "-fx-text-fill: #4caf50;");
    }

    vbox.getChildren().add(statusLabel);

    // Small hint for capacity below label
    Label hint = new Label(slot.getCurrentCount() + "/" + slot.getMaxCapacity());
    hint.setStyle("-fx-font-size: 9px; -fx-text-fill: #bdc3c7;");
    vbox.getChildren().add(hint);

    return vbox;
  }
}
