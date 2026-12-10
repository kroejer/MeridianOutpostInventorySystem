package org.meridianoutpost.gui;

import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.meridianoutpost.model.*;
import org.meridianoutpost.repository.InventoryRepository;
import org.meridianoutpost.service.InventoryService;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class InventoryGui extends Application {
    private InventoryService service;
    private boolean dataLoaded = false;

    private ComboBox<Integer> inventorySelector;
    private Label slotsValueLabel;
    private ProgressBar slotsProgressBar;
    private Label weightValueLabel;
    private ProgressBar weightProgressBar;

    private ToggleButton allSlotsToggle;
    private ToggleButton equippedOnlyToggle;
    private TextField inventorySearchField;
    private TableView<InventorySlot> inventoryTable;
    private final ObservableList<InventorySlot> inventoryRows = FXCollections.observableArrayList();

    private Button equipButton;
    private Button unequipButton;
    private Button removeButton;

    private Label detailsNameLabel;
    private Label detailsDescLabel;
    private Label detailsStatsLabel;

    private TextField catalogSearchField;
    private ComboBox<String> catalogTypeFilter;
    private TableView<Item> catalogTable;
    private final ObservableList<Item> catalogRows = FXCollections.observableArrayList();
    private Spinner<Integer> addQuantitySpinner;
    private Button addItemButton;

    private Label statusLabel;

    public static void launchApp(String[] args) {
        Application.launch(InventoryGui.class, args);
    }

    @Override
    public void start(Stage stage) {
        service = new InventoryService(new InventoryRepository());
        try {
            service.loadData();
            dataLoaded = true;
        } catch (SQLException e) {
            showStartupError("Kunne ikke indlæse data fra databasen:\n" + e.getMessage());
            return;
        }

        BorderPane root = new BorderPane();
        root.setTop(buildHeader());
        root.setCenter(buildMainContent());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1260, 760);
        URL cssUrl = getClass().getResource("/styles/inventory.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Meridian Outpost — Inventory Management System");
        stage.setMinWidth(1020);
        stage.setMinHeight(640);
        stage.setScene(scene);

        initializeData();
        stage.show();
    }

    @Override
    public void stop() {
        if (dataLoaded && service != null) {
            try {
                service.saveData();
                System.out.println("Inventory data saved to database.");
            } catch (SQLException e) {
                System.err.println("Database error while saving data: " + e.getMessage());
            }
        }
    }

    private VBox buildHeader() {
        Label titleLabel = new Label("MERIDIAN OUTPOST");
        titleLabel.getStyleClass().add("app-title");

        Label subtitleLabel = new Label("Inventory Management System");
        subtitleLabel.getStyleClass().add("app-subtitle");

        VBox titleBox = new VBox(2, titleLabel, subtitleLabel);

        Label invLabel = new Label("Inventory ID:");
        inventorySelector = new ComboBox<>();
        inventorySelector.setPrefWidth(95);
        inventorySelector.setOnAction(e -> refreshInventoryView());

        Button unlockSlotsBtn = new Button("+ Unlock Slots");
        unlockSlotsBtn.setOnAction(e -> handleUnlockSlots());

        Button saveBtn = new Button("Gem til DB");
        saveBtn.getStyleClass().add("success-button");
        saveBtn.setOnAction(e -> handleManualSave());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topRow = new HBox(12, titleBox, spacer, invLabel, inventorySelector, unlockSlotsBtn, saveBtn);
        topRow.setAlignment(Pos.CENTER_LEFT);

        // Metrics row
        slotsValueLabel = new Label("0 / 0");
        slotsValueLabel.getStyleClass().add("metric-value");
        slotsProgressBar = new ProgressBar(0);
        slotsProgressBar.setMaxWidth(Double.MAX_VALUE);
        VBox slotsCard = new VBox(5, createMetricTitle("SLOTS BRUGT"), slotsValueLabel, slotsProgressBar);
        slotsCard.getStyleClass().add("metric-card");
        HBox.setHgrow(slotsCard, Priority.ALWAYS);

        weightValueLabel = new Label("0.00 / 60.00 kg");
        weightValueLabel.getStyleClass().add("metric-value");
        weightProgressBar = new ProgressBar(0);
        weightProgressBar.setMaxWidth(Double.MAX_VALUE);
        VBox weightCard = new VBox(5, createMetricTitle("SAMLET VÆGT"), weightValueLabel, weightProgressBar);
        weightCard.getStyleClass().add("metric-card");
        HBox.setHgrow(weightCard, Priority.ALWAYS);

        HBox metricsRow = new HBox(14, slotsCard, weightCard);

        VBox header = new VBox(12, topRow, metricsRow);
        header.getStyleClass().add("header-bar");
        return header;
    }

    private Label createMetricTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("metric-title");
        return label;
    }

    private SplitPane buildMainContent() {
        VBox inventoryPanel = buildInventoryPanel();
        VBox catalogPanel = buildCatalogPanel();

        SplitPane splitPane = new SplitPane(inventoryPanel, catalogPanel);
        splitPane.setDividerPositions(0.58);
        splitPane.setPadding(new Insets(14));
        return splitPane;
    }

    private VBox buildInventoryPanel() {
        Label title = new Label("Inventory Slots");
        title.getStyleClass().add("section-title");

        ToggleGroup filterGroup = new ToggleGroup();
        allSlotsToggle = new ToggleButton("Alle slots");
        allSlotsToggle.setToggleGroup(filterGroup);
        allSlotsToggle.setSelected(true);
        equippedOnlyToggle = new ToggleButton("Kun equipped");
        equippedOnlyToggle.setToggleGroup(filterGroup);

        filterGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) {
                oldVal.setSelected(true);
                return;
            }
            refreshInventoryTable();
        });

        inventorySearchField = new TextField();
        inventorySearchField.setPromptText("Søg i inventory...");
        inventorySearchField.textProperty().addListener((obs, oldVal, newVal) -> refreshInventoryTable());
        HBox.setHgrow(inventorySearchField, Priority.ALWAYS);

        HBox filterBar = new HBox(8, allSlotsToggle, equippedOnlyToggle, inventorySearchField);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        inventoryTable = new TableView<>(inventoryRows);
        inventoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        inventoryTable.setPlaceholder(new Label("Ingen items i dette inventory."));
        VBox.setVgrow(inventoryTable, Priority.ALWAYS);

        TableColumn<InventorySlot, Number> slotCol = new TableColumn<>("Slot");
        slotCol.setCellValueFactory(cell -> new SimpleIntegerProperty(
                cell.getValue().getSlotNumber() == null ? 0 : cell.getValue().getSlotNumber()));
        slotCol.setMinWidth(55);
        slotCol.setMaxWidth(65);

        TableColumn<InventorySlot, String> nameCol = new TableColumn<>("Item");
        nameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getItem().getName()));
        nameCol.setMinWidth(150);

        TableColumn<InventorySlot, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cell -> new SimpleStringProperty(formatItemType(cell.getValue().getItem().getItemType())));
        typeCol.setMinWidth(115);

        TableColumn<InventorySlot, Number> qtyCol = new TableColumn<>("Antal");
        qtyCol.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getQuantity()));
        qtyCol.setMinWidth(55);
        qtyCol.setMaxWidth(70);

        TableColumn<InventorySlot, String> weightCol = new TableColumn<>("Vægt (kg)");
        weightCol.setCellValueFactory(cell -> new SimpleStringProperty(
                String.format(Locale.US, "%.2f", cell.getValue().getTotalSlotWeight())));
        weightCol.setMinWidth(80);
        weightCol.setMaxWidth(95);

        TableColumn<InventorySlot, String> handCol = new TableColumn<>("Hånd");
        handCol.setCellValueFactory(cell -> {
            HandType ht = cell.getValue().getItem().getHandType();
            return new SimpleStringProperty(ht == null ? "-" : formatHandType(ht));
        });
        handCol.setMinWidth(85);
        handCol.setMaxWidth(105);

        TableColumn<InventorySlot, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isEquipped() ? "Equipped" : ""));
        statusCol.setMinWidth(80);
        statusCol.setMaxWidth(95);

        inventoryTable.getColumns().addAll(slotCol, nameCol, typeCol, qtyCol, weightCol, handCol, statusCol);

        inventoryTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSlot, selectedSlot) -> {
            updateInventoryButtons(selectedSlot);
            if (selectedSlot != null) {
                showItemDetails(selectedSlot.getItem());
            }
        });

        equipButton = new Button("Equip");
        equipButton.getStyleClass().add("primary-button");
        equipButton.setDisable(true);
        equipButton.setOnAction(e -> handleEquip());

        unequipButton = new Button("Unequip");
        unequipButton.setDisable(true);
        unequipButton.setOnAction(e -> handleUnequip());

        removeButton = new Button("Fjern fra inventory");
        removeButton.getStyleClass().add("danger-button");
        removeButton.setDisable(true);
        removeButton.setOnAction(e -> handleRemoveItem());

        HBox actionBar = new HBox(10, equipButton, unequipButton, removeButton);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        // Item details box
        detailsNameLabel = new Label("Vælg et item for at se detaljer");
        detailsNameLabel.getStyleClass().add("details-name");
        detailsDescLabel = new Label("");
        detailsDescLabel.getStyleClass().add("details-desc");
        detailsDescLabel.setWrapText(true);
        detailsStatsLabel = new Label("");
        detailsStatsLabel.getStyleClass().add("details-stats");
        detailsStatsLabel.setWrapText(true);

        VBox detailsBox = new VBox(4, detailsNameLabel, detailsDescLabel, detailsStatsLabel);
        detailsBox.getStyleClass().add("details-box");

        VBox panel = new VBox(10, title, filterBar, inventoryTable, actionBar, detailsBox);
        panel.getStyleClass().add("panel-card");
        return panel;
    }

    private VBox buildCatalogPanel() {
        Label title = new Label("Item Katalog (Tilføj til inventory)");
        title.getStyleClass().add("section-title");

        catalogSearchField = new TextField();
        catalogSearchField.setPromptText("Søg i katalog...");
        catalogSearchField.textProperty().addListener((obs, oldVal, newVal) -> refreshCatalogTable());
        HBox.setHgrow(catalogSearchField, Priority.ALWAYS);

        catalogTypeFilter = new ComboBox<>();
        catalogTypeFilter.getItems().add("Alle typer");
        for (ItemType type : ItemType.values()) {
            catalogTypeFilter.getItems().add(type.name());
        }
        catalogTypeFilter.setValue("Alle typer");
        catalogTypeFilter.setOnAction(e -> refreshCatalogTable());

        HBox filterBar = new HBox(8, catalogSearchField, catalogTypeFilter);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        catalogTable = new TableView<>(catalogRows);
        catalogTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        catalogTable.setPlaceholder(new Label("Ingen items fundet."));
        VBox.setVgrow(catalogTable, Priority.ALWAYS);

        TableColumn<Item, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cell -> new SimpleIntegerProperty(
                cell.getValue().getId() == null ? 0 : cell.getValue().getId()));
        idCol.setMinWidth(45);
        idCol.setMaxWidth(55);

        TableColumn<Item, String> nameCol = new TableColumn<>("Navn");
        nameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        nameCol.setMinWidth(140);

        TableColumn<Item, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cell -> new SimpleStringProperty(formatItemType(cell.getValue().getItemType())));
        typeCol.setMinWidth(105);

        TableColumn<Item, Number> weightCol = new TableColumn<>("Vægt");
        weightCol.setCellValueFactory(cell -> new SimpleDoubleProperty(
                cell.getValue().getWeight() == null ? 0.0 : cell.getValue().getWeight()));
        weightCol.setMinWidth(60);
        weightCol.setMaxWidth(75);

        TableColumn<Item, Number> stackCol = new TableColumn<>("Max Stack");
        stackCol.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getMaxStackable()));
        stackCol.setMinWidth(75);
        stackCol.setMaxWidth(85);

        catalogTable.getColumns().addAll(idCol, nameCol, typeCol, weightCol, stackCol);

        catalogTable.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, selectedItem) -> {
            updateAddControls(selectedItem);
            if (selectedItem != null) {
                showItemDetails(selectedItem);
            }
        });

        Label qtyLabel = new Label("Antal:");
        addQuantitySpinner = new Spinner<>(1, 1, 1);
        addQuantitySpinner.setEditable(true);
        addQuantitySpinner.setPrefWidth(80);
        addQuantitySpinner.setDisable(true);

        addItemButton = new Button("Tilføj til inventory");
        addItemButton.getStyleClass().add("primary-button");
        addItemButton.setDisable(true);
        addItemButton.setOnAction(e -> handleAddItem());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox addBar = new HBox(10, qtyLabel, addQuantitySpinner, spacer, addItemButton);
        addBar.setAlignment(Pos.CENTER_LEFT);

        VBox panel = new VBox(10, title, filterBar, catalogTable, addBar);
        panel.getStyleClass().add("panel-card");
        return panel;
    }

    private HBox buildStatusBar() {
        statusLabel = new Label("Klar. Ændringer gemmes automatisk til databasen når vinduet lukkes.");
        statusLabel.getStyleClass().add("status-info");

        HBox statusBar = new HBox(statusLabel);
        statusBar.getStyleClass().add("status-bar");
        statusBar.setAlignment(Pos.CENTER_LEFT);
        return statusBar;
    }

    private void initializeData() {
        List<Integer> ids = service.getInventoryIds();
        inventorySelector.getItems().setAll(ids);
        if (!ids.isEmpty()) {
            inventorySelector.setValue(ids.get(0));
        }
        refreshCatalogTable();
        refreshInventoryView();
    }

    private Integer getSelectedInventoryId() {
        return inventorySelector.getValue();
    }

    private void refreshInventoryView() {
        Integer invId = getSelectedInventoryId();
        if (invId == null) {
            inventoryRows.clear();
            return;
        }

        int usedSlots = service.showInventory(invId).size();
        int unlockedSlots = service.readUnlockedSlots(invId);
        double currentWeight = service.readInventoryWeight(invId);
        double maxWeight = service.readInventoryMaxWeight(invId);

        slotsValueLabel.setText(usedSlots + " / " + unlockedSlots);
        double slotRatio = unlockedSlots > 0 ? Math.min(1.0, (double) usedSlots / unlockedSlots) : 0.0;
        slotsProgressBar.setProgress(slotRatio);
        updateProgressBarStyle(slotsProgressBar, slotRatio);

        weightValueLabel.setText(String.format(Locale.US, "%.2f / %.2f kg", currentWeight, maxWeight));
        double weightRatio = maxWeight > 0 ? Math.min(1.0, currentWeight / maxWeight) : 0.0;
        weightProgressBar.setProgress(weightRatio);
        updateProgressBarStyle(weightProgressBar, weightRatio);

        refreshInventoryTable();
    }

    private void updateProgressBarStyle(ProgressBar bar, double ratio) {
        bar.getStyleClass().removeAll("progress-bar-warn", "progress-bar-danger");
        if (ratio >= 0.9) {
            bar.getStyleClass().add("progress-bar-danger");
        } else if (ratio >= 0.75) {
            bar.getStyleClass().add("progress-bar-warn");
        }
    }

    private void refreshInventoryTable() {
        Integer invId = getSelectedInventoryId();
        if (invId == null) {
            inventoryRows.clear();
            return;
        }

        InventorySlot previouslySelected = inventoryTable.getSelectionModel().getSelectedItem();
        Integer previousSlotNumber = previouslySelected != null ? previouslySelected.getSlotNumber() : null;

        List<InventorySlot> source = equippedOnlyToggle.isSelected()
                ? service.showEquippedItems(invId)
                : service.showInventory(invId);

        String query = inventorySearchField.getText() == null ? "" : inventorySearchField.getText().trim().toLowerCase();
        List<InventorySlot> filtered = source.stream()
                .filter(slot -> query.isEmpty() || slot.getItem().getName().toLowerCase().contains(query))
                .toList();

        inventoryRows.setAll(filtered);

        if (previousSlotNumber != null) {
            for (InventorySlot slot : inventoryRows) {
                if (previousSlotNumber.equals(slot.getSlotNumber())) {
                    inventoryTable.getSelectionModel().select(slot);
                    break;
                }
            }
        }
        updateInventoryButtons(inventoryTable.getSelectionModel().getSelectedItem());
    }

    private void refreshCatalogTable() {
        String query = catalogSearchField.getText() == null ? "" : catalogSearchField.getText().trim().toLowerCase();
        String selectedType = catalogTypeFilter.getValue();

        List<Item> filtered = service.getAllItems().stream()
                .filter(item -> selectedType == null || "Alle typer".equals(selectedType)
                        || (item.getItemType() != null && item.getItemType().name().equals(selectedType)))
                .filter(item -> query.isEmpty()
                        || item.getName().toLowerCase().contains(query)
                        || item.getDescription().toLowerCase().contains(query))
                .toList();

        catalogRows.setAll(filtered);
        updateAddControls(catalogTable.getSelectionModel().getSelectedItem());
    }

    private void updateInventoryButtons(InventorySlot selectedSlot) {
        if (selectedSlot == null) {
            equipButton.setDisable(true);
            unequipButton.setDisable(true);
            removeButton.setDisable(true);
            return;
        }

        removeButton.setDisable(false);
        equipButton.setDisable(selectedSlot.isEquipped() || !selectedSlot.getItem().isEquipable());
        unequipButton.setDisable(!selectedSlot.isEquipped());
    }

    private void updateAddControls(Item selectedItem) {
        if (selectedItem == null || getSelectedInventoryId() == null) {
            addQuantitySpinner.setDisable(true);
            addItemButton.setDisable(true);
            return;
        }

        int maxStack = selectedItem.getMaxStackable();
        SpinnerValueFactory.IntegerSpinnerValueFactory factory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, maxStack, 1);
        addQuantitySpinner.setValueFactory(factory);
        addQuantitySpinner.setDisable(!selectedItem.isStackable());
        addItemButton.setDisable(false);
    }

    private void showItemDetails(Item item) {
        if (item == null) {
            return;
        }
        detailsNameLabel.setText(item.getName() + "  (ID: " + item.getId() + " | " + formatItemType(item.getItemType()) + ")");
        detailsDescLabel.setText(item.getDescription());

        StringBuilder stats = new StringBuilder();
        stats.append(String.format(Locale.US, "Værdi: %.2f cr   |   Vægt: %.2f kg   |   Max stack: %d",
                item.getValue() == null ? 0.0 : item.getValue(),
                item.getWeight() == null ? 0.0 : item.getWeight(),
                item.getMaxStackable()));

        if (item instanceof WeaponItem w) {
            stats.append("   |   Damage: ").append(w.getDamage())
                    .append("   |   Energy Cells: ").append(w.getEnergyCellsCapacity())
                    .append("   |   Hånd: ").append(formatHandType(w.getHandType()));
            if (w.getTechTier() != null) {
                stats.append("   |   Tier: ").append(w.getTechTier());
            }
        } else if (item instanceof ToolItem t) {
            stats.append("   |   Durability: ").append(t.getDurability())
                    .append("   |   Hånd: ").append(formatHandType(t.getHandType()));
            if (t.getTechnologyTier() != null) {
                stats.append("   |   Tier: ").append(t.getTechnologyTier());
            }
        } else if (item instanceof ProtectiveEquipmentItem p) {
            stats.append("   |   Defense: ").append(p.getDefense())
                    .append("   |   Heat Res: ").append(p.getHeatResistance())
                    .append("   |   Cold Res: ").append(p.getColdResistance())
                    .append("   |   O2: ").append(p.getOxygenTankCapacity());
            if (p.getTechTier() != null) {
                stats.append("   |   Tier: ").append(p.getTechTier());
            }
        } else if (item instanceof MedicalItem m) {
            stats.append("   |   Health: +").append(m.getHealthGain())
                    .append("   |   Energy: +").append(m.getEnergyGain())
                    .append("   |   Dmg Reduction: ").append(m.getDamageReduction());
        } else if (item instanceof EnergyCellsItem e) {
            stats.append("   |   Capacity: ").append(e.getEnergyCapacity())
                    .append("   |   Cell Type: ").append(e.getEnergyCellType());
        } else if (item instanceof SpecialTechItem s) {
            stats.append("   |   Research Points: ").append(s.getResearchPointsRequired());
            if (s.getTechTier() != null) {
                stats.append("   |   Tier: ").append(s.getTechTier());
            }
        }

        detailsStatsLabel.setText(stats.toString());
    }

    private void handleAddItem() {
        Integer invId = getSelectedInventoryId();
        Item selectedItem = catalogTable.getSelectionModel().getSelectedItem();
        if (invId == null || selectedItem == null) {
            return;
        }

        try {
            addQuantitySpinner.commitValue();
            int quantity = addQuantitySpinner.getValue();
            service.addItemToInventory(invId, selectedItem, quantity);
            refreshInventoryView();
            setStatus("Tilføjede " + quantity + "x " + selectedItem.getName() + " til Inventory " + invId + ".", false);
        } catch (IllegalArgumentException | IllegalStateException e) {
            setStatus(e.getMessage(), true);
        }
    }

    private void handleRemoveItem() {
        Integer invId = getSelectedInventoryId();
        InventorySlot selectedSlot = inventoryTable.getSelectionModel().getSelectedItem();
        if (invId == null || selectedSlot == null) {
            return;
        }

        int slotNumber = selectedSlot.getSlotNumber();
        int quantity = selectedSlot.getQuantity();
        String itemName = selectedSlot.getItem().getName();

        try {
            if (quantity > 1) {
                Optional<Integer> amountOpt = askAmountDialog(
                        "Fjern item",
                        "Hvor mange " + itemName + " vil du fjerne fra slot " + slotNumber + "?",
                        1, quantity, quantity);
                if (amountOpt.isEmpty()) {
                    return;
                }
                int removeAmount = amountOpt.get();
                service.removeItemFromInventory(invId, slotNumber, removeAmount);
                refreshInventoryView();
                setStatus("Fjernede " + removeAmount + "x " + itemName + " fra slot " + slotNumber + ".", false);
            } else {
                service.removeItemFromInventory(invId, slotNumber);
                refreshInventoryView();
                setStatus("Fjernede " + itemName + " fra slot " + slotNumber + ".", false);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            setStatus(e.getMessage(), true);
        }
    }

    private void handleEquip() {
        Integer invId = getSelectedInventoryId();
        InventorySlot selectedSlot = inventoryTable.getSelectionModel().getSelectedItem();
        if (invId == null || selectedSlot == null) {
            return;
        }

        try {
            String result = service.equipItem(invId, selectedSlot.getSlotNumber());
            refreshInventoryView();
            boolean isWarning = result.startsWith("Unable") || result.startsWith("You are already") || result.startsWith("Item is not");
            setStatus(result, isWarning);
        } catch (IllegalArgumentException | IllegalStateException e) {
            setStatus(e.getMessage(), true);
        }
    }

    private void handleUnequip() {
        Integer invId = getSelectedInventoryId();
        InventorySlot selectedSlot = inventoryTable.getSelectionModel().getSelectedItem();
        if (invId == null || selectedSlot == null) {
            return;
        }

        try {
            String result = service.unequipItem(invId, selectedSlot.getSlotNumber());
            refreshInventoryView();
            setStatus(result, false);
        } catch (IllegalArgumentException | IllegalStateException e) {
            setStatus(e.getMessage(), true);
        }
    }

    private void handleUnlockSlots() {
        Integer invId = getSelectedInventoryId();
        if (invId == null) {
            return;
        }

        int currentUnlocked = service.readUnlockedSlots(invId);
        int maxAddable = 160 - currentUnlocked;
        if (maxAddable <= 0) {
            setStatus("Inventory " + invId + " har allerede maksimum (160 slots).", true);
            return;
        }

        Optional<Integer> amountOpt = askAmountDialog(
                "Unlock Slots",
                "Hvor mange ekstra slots vil du låse op til Inventory " + invId + "? (max " + maxAddable + ")",
                1, maxAddable, Math.min(10, maxAddable));

        if (amountOpt.isEmpty()) {
            return;
        }

        try {
            int additionalSlots = amountOpt.get();
            service.addAvailableSlots(invId, additionalSlots);
            refreshInventoryView();
            setStatus("Låste " + additionalSlots + " ekstra slots op i Inventory " + invId + ".", false);
        } catch (IllegalArgumentException | IllegalStateException e) {
            setStatus(e.getMessage(), true);
        }
    }

    private void handleManualSave() {
        try {
            service.saveData();
            setStatus("Inventory data blev gemt til databasen.", false);
        } catch (SQLException e) {
            setStatus("Databasefejl under lagring: " + e.getMessage(), true);
        }
    }

    private Optional<Integer> askAmountDialog(String title, String headerText, int min, int max, int initial) {
        Dialog<Integer> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(headerText);

        ButtonType confirmType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmType, ButtonType.CANCEL);

        Spinner<Integer> spinner = new Spinner<>(min, max, initial);
        spinner.setEditable(true);
        spinner.setPrefWidth(120);

        HBox content = new HBox(10, new Label("Antal:"), spinner);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(button -> {
            if (button == confirmType) {
                spinner.commitValue();
                return spinner.getValue();
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-ok", "status-error", "status-info");
        statusLabel.getStyleClass().add(isError ? "status-error" : "status-ok");
    }

    private void showStartupError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Databasefejl");
        alert.setHeaderText("Kunne ikke starte Meridian Outpost Inventory System");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String formatItemType(ItemType type) {
        if (type == null) {
            return "-";
        }
        return switch (type) {
            case TOOL -> "Tool";
            case PROTECTIVEEQUIPMENT -> "Protective Gear";
            case ENERGYCELLS -> "Energy Cells";
            case MEDICALSUPPLIES -> "Medical";
            case SPECIALTECHNOLOGY -> "Special Tech";
            case WEAPON -> "Weapon";
        };
    }

    private String formatHandType(HandType handType) {
        if (handType == null) {
            return "-";
        }
        return switch (handType) {
            case MAIN_HAND -> "Main Hand";
            case OFF_HAND -> "Off Hand";
            case TWO_HANDED -> "Two-Handed";
        };
    }
}
