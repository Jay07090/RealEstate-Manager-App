import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.collections.*;
import javafx.beans.property.*;
import java.io.*;
import java.util.*;
import java.util.stream.*;

public class MainFrame {

    private Stage stage;
    private List<House> listings = new ArrayList<>();
    private List<Integer> favouriteIds = new ArrayList<>();
    private TableView<HouseRow> listTable  = new TableView<>();
    private TableView<HouseRow> favTable   = new TableView<>();
    private Label statusLabel;

    // Search controls
    private TextField searchField;
    private ComboBox<String> typeCombo, priceCombo;

    // ── JavaFX observable row model ───────────────────────────────────────────
    public static class HouseRow {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty  type, location, parking;
        private final SimpleDoubleProperty  price;
        private final SimpleIntegerProperty bedrooms;
        private final SimpleDoubleProperty  area;

        public HouseRow(House h) {
            id       = new SimpleIntegerProperty(h.getId());
            type     = new SimpleStringProperty(h.getType());
            location = new SimpleStringProperty(h.getLocation());
            price    = new SimpleDoubleProperty(h.getPrice());
            bedrooms = new SimpleIntegerProperty(h.getBedrooms());
            area     = new SimpleDoubleProperty(h.getAreaSqFt());
            parking  = new SimpleStringProperty(h.hasParking() ? "Yes" : "No");
        }

        public int    getId()       { return id.get(); }
        public String getType()     { return type.get(); }
        public String getLocation() { return location.get(); }
        public double getPrice()    { return price.get(); }
        public int    getBedrooms() { return bedrooms.get(); }
        public double getArea()     { return area.get(); }
        public String getParking()  { return parking.get(); }

        public SimpleIntegerProperty idProperty()       { return id; }
        public SimpleStringProperty  typeProperty()     { return type; }
        public SimpleStringProperty  locationProperty() { return location; }
        public SimpleDoubleProperty  priceProperty()    { return price; }
        public SimpleIntegerProperty bedroomsProperty() { return bedrooms; }
        public SimpleDoubleProperty  areaProperty()     { return area; }
        public SimpleStringProperty  parkingProperty()  { return parking; }
    }

    public MainFrame(Stage stage) {
        this.stage = stage;
        loadData();
        seedData();
    }

    public void show() {
        stage.setTitle("Real Estate Listing Manager — OOP Project BE04000231");
        stage.setWidth(1080);
        stage.setHeight(700);
        stage.setMinWidth(800);
        stage.setMinHeight(560);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F5F4;");
        root.setTop(buildTopBar());
        root.setCenter(buildTabPane());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("style.css") != null
            ? "style.css" : "");
        stage.setScene(scene);
        stage.show();
    }

    // ── Top Bar ───────────────────────────────────────────────────────────────
    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 20, 12, 20));
        bar.setStyle("-fx-background-color: white; -fx-border-color: #DCDCDA; -fx-border-width: 0 0 1 0;");

        Label title = new Label("Real Estate Listing Manager");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1A1A18;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label("OOP Project — BE04000231");
        badge.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B6B67; " +
            "-fx-background-color: #EEEDE9; -fx-padding: 4 12 4 12; " +
            "-fx-background-radius: 20;");

        bar.getChildren().addAll(title, spacer, badge);
        return bar;
    }

    // ── Tab Pane ──────────────────────────────────────────────────────────────
    private TabPane buildTabPane() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: #F5F5F4;");

        Tab t1 = new Tab("  Listings  ",    buildListingsTab());
        Tab t2 = new Tab("  Mortgage Calc  ", buildCalcTab());
        Tab t3 = new Tab("  Favourites  ",  buildFavsTab());
        Tab t4 = new Tab("  Add Listing  ", buildAddTab());

        tabs.getTabs().addAll(t1, t2, t3, t4);
        return tabs;
    }

    // ── Status Bar ────────────────────────────────────────────────────────────
    private HBox buildStatusBar() {
        HBox bar = new HBox();
        bar.setPadding(new Insets(4, 14, 4, 14));
        bar.setStyle("-fx-background-color: white; -fx-border-color: #DCDCDA; -fx-border-width: 1 0 0 0;");
        statusLabel = new Label("Ready — " + listings.size() + " properties loaded");
        statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B6B67;");
        bar.getChildren().add(statusLabel);
        return bar;
    }

    // ── Listings Tab ──────────────────────────────────────────────────────────
    private VBox buildListingsTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #F5F5F4;");

        // Search bar
        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(10, 14, 10, 14));
        searchBar.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
            "-fx-border-color: #DCDCDA; -fx-border-radius: 8; -fx-border-width: 0.5;");

        searchField = new TextField();
        searchField.setPromptText("Search by location...");
        searchField.setPrefWidth(180);
        searchField.setStyle(inputStyle());
        searchField.setOnAction(e -> applyFilter());

        typeCombo  = new ComboBox<>(FXCollections.observableArrayList("All Types","Apartment","Villa"));
        priceCombo = new ComboBox<>(FXCollections.observableArrayList("Any Price","Under ₹30L","Under ₹50L","Under ₹80L"));
        typeCombo.getSelectionModel().selectFirst();
        priceCombo.getSelectionModel().selectFirst();
        styleCombo(typeCombo); styleCombo(priceCombo);

        Button searchBtn = primaryBtn("Search");
        Button resetBtn  = outlineBtn("Reset");
        searchBtn.setOnAction(e -> applyFilter());
        resetBtn.setOnAction(e -> {
            searchField.clear();
            typeCombo.getSelectionModel().selectFirst();
            priceCombo.getSelectionModel().selectFirst();
            applyFilter();
        });

        searchBar.getChildren().addAll(
            label("Location:"), searchField,
            label("Type:"),     typeCombo,
            label("Price:"),    priceCombo,
            searchBtn, resetBtn
        );

        // Table
        listTable = buildTable();
        VBox.setVgrow(listTable, Priority.ALWAYS);
        refreshListTable(listings);

        // Action buttons
        HBox actions = new HBox(10);
        actions.setPadding(new Insets(6, 0, 0, 0));

        Button saveBtn = primaryBtn("Save to Favourites");
        Button calcBtn = outlineBtn("Calculate EMI");
        Button delBtn  = dangerBtn("Remove Listing");

        saveBtn.setOnAction(e -> {
            HouseRow row = listTable.getSelectionModel().getSelectedItem();
            if (row == null) { toast("Please select a property first.", false); return; }
            if (favouriteIds.contains(row.getId())) { toast("Already in favourites!", false); return; }
            House h = findById(row.getId());
            if (h == null) return;
            favouriteIds.add(h.getId());
            try { FileManager.saveFavourite(h); toast("Saved: " + h.getLocation(), true); }
            catch (IOException ex) { toast("Error saving: " + ex.getMessage(), false); }
        });

        calcBtn.setOnAction(e -> {
            HouseRow row = listTable.getSelectionModel().getSelectedItem();
            if (row == null) { toast("Please select a property first.", false); return; }
            showEMIDialog(row.getPrice(), row.getLocation());
        });

        delBtn.setOnAction(e -> {
            HouseRow row = listTable.getSelectionModel().getSelectedItem();
            if (row == null) { toast("Please select a property first.", false); return; }
            listings.removeIf(h -> h.getId() == row.getId());
            applyFilter();
            toast("Listing removed.", true);
        });

        actions.getChildren().addAll(saveBtn, calcBtn, delBtn);
        root.getChildren().addAll(searchBar, listTable, actions);
        return root;
    }

    // ── Mortgage Calculator Tab ───────────────────────────────────────────────
    private ScrollPane buildCalcTab() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(28, 36, 28, 36));
        card.setMaxWidth(500);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
            "-fx-border-color: #DCDCDA; -fx-border-radius: 12; -fx-border-width: 0.5;");

        Label heading = new Label("EMI Calculator");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1A1A18;");
        Label formula = new Label("Formula: M = P × r(1+r)ⁿ / [(1+r)ⁿ − 1]");
        formula.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B6B67;");

        TextField fPrincipal = calcField("4500000");
        TextField fDown      = calcField("900000");
        TextField fRate      = calcField("8.5");
        TextField fYears     = calcField("20");

        GridPane form = new GridPane();
        form.setHgap(14); form.setVgap(12);
        form.addRow(0, formLabel("Property Price / Loan Amount (₹):"), fPrincipal);
        form.addRow(1, formLabel("Down Payment (₹):"),                 fDown);
        form.addRow(2, formLabel("Annual Interest Rate (%):"),         fRate);
        form.addRow(3, formLabel("Loan Tenure (Years):"),              fYears);
        GridPane.setHgrow(fPrincipal, Priority.ALWAYS);
        GridPane.setHgrow(fDown,      Priority.ALWAYS);
        GridPane.setHgrow(fRate,      Priority.ALWAYS);
        GridPane.setHgrow(fYears,     Priority.ALWAYS);

        Button calcBtn = primaryBtn("  Calculate EMI  ");
        calcBtn.setStyle(calcBtn.getStyle() + "-fx-font-size: 14px; -fx-font-weight: bold;");

        // Result grid
        GridPane result = new GridPane();
        result.setHgap(12); result.setVgap(10);
        result.setPadding(new Insets(16));
        result.setStyle("-fx-background-color: #E6F1FB; -fx-background-radius: 8;");
        result.setVisible(false);

        Label[] rLabels = {
            metricBox("Monthly EMI", "—"),
            metricBox("Total Payment", "—"),
            metricBox("Total Interest", "—"),
            metricBox("Loan Amount", "—")
        };
        result.add(rLabels[0], 0, 0);
        result.add(rLabels[1], 1, 0);
        result.add(rLabels[2], 0, 1);
        result.add(rLabels[3], 1, 1);

        calcBtn.setOnAction(e -> {
            try {
                double P    = Double.parseDouble(fPrincipal.getText().trim());
                double D    = Double.parseDouble(fDown.getText().trim());
                double rate = Double.parseDouble(fRate.getText().trim());
                int years   = Integer.parseInt(fYears.getText().trim());
                if (P <= 0 || rate <= 0 || years <= 0)
                    throw new InvalidPropertyException("Values must be positive.");
                double loan = Math.max(P - D, 0);
                double r    = rate / 100.0 / 12.0;
                int    n    = years * 12;
                double emi  = loan * r * Math.pow(1+r,n) / (Math.pow(1+r,n) - 1);
                double total    = emi * n;
                double interest = total - loan;

                rLabels[0].setText(fmt("Monthly EMI", emi));
                rLabels[1].setText(fmt("Total Payment", total));
                rLabels[2].setText(fmt("Total Interest", interest));
                rLabels[3].setText(fmt("Loan Amount", loan));
                result.setVisible(true);
                toast("EMI calculated successfully.", true);
            } catch (InvalidPropertyException ex) {
                toast(ex.getMessage(), false);
            } catch (NumberFormatException ex) {
                toast("Please enter valid numeric values.", false);
            }
        });

        card.getChildren().addAll(heading, formula, new Separator(), form, calcBtn, result);

        StackPane center = new StackPane(card);
        center.setPadding(new Insets(30));
        center.setStyle("-fx-background-color: #F5F5F4;");

        ScrollPane scroll = new ScrollPane(center);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: #F5F5F4; -fx-background: #F5F5F4;");
        return scroll;
    }

    // ── Favourites Tab ────────────────────────────────────────────────────────
    private VBox buildFavsTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(16));
        root.setStyle("-fx-background-color: #F5F5F4;");

        Label heading = new Label("Saved Homes");
        heading.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #6B6B67;");

        favTable = buildTable();
        VBox.setVgrow(favTable, Priority.ALWAYS);
        refreshFavTable();

        HBox actions = new HBox(10);
        actions.setPadding(new Insets(6, 0, 0, 0));
        Button refreshBtn = outlineBtn("Refresh");
        Button removeBtn  = dangerBtn("Remove from Favourites");
        refreshBtn.setOnAction(e -> refreshFavTable());
        removeBtn.setOnAction(e -> {
            HouseRow row = favTable.getSelectionModel().getSelectedItem();
            if (row == null) { toast("Select a property to remove.", false); return; }
            favouriteIds.remove(Integer.valueOf(row.getId()));
            refreshFavTable();
            toast("Removed from favourites.", true);
        });
        actions.getChildren().addAll(refreshBtn, removeBtn);
        root.getChildren().addAll(heading, favTable, actions);
        return root;
    }

    // ── Add Listing Tab ───────────────────────────────────────────────────────
    private ScrollPane buildAddTab() {
        VBox card = new VBox(14);
        card.setPadding(new Insets(28, 36, 28, 36));
        card.setMaxWidth(520);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
            "-fx-border-color: #DCDCDA; -fx-border-radius: 12; -fx-border-width: 0.5;");

        Label heading = new Label("Add New Property Listing");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1A1A18;");

        TextField fLoc   = calcField("e.g. Ahmedabad");
        TextField fPrice = calcField("e.g. 4500000");
        TextField fBeds  = calcField("e.g. 3");
        TextField fArea  = calcField("e.g. 1200");
        ComboBox<String> fType = new ComboBox<>(FXCollections.observableArrayList("Apartment","Villa"));
        ComboBox<String> fPark = new ComboBox<>(FXCollections.observableArrayList("Yes","No"));
        fType.getSelectionModel().selectFirst();
        fPark.getSelectionModel().selectFirst();
        styleCombo(fType); styleCombo(fPark);
        fType.setMaxWidth(Double.MAX_VALUE);
        fPark.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(14); form.setVgap(12);
        form.addRow(0, formLabel("Location / City:"),  fLoc);
        form.addRow(1, formLabel("Property Type:"),    fType);
        form.addRow(2, formLabel("Price (₹):"),        fPrice);
        form.addRow(3, formLabel("Bedrooms:"),         fBeds);
        form.addRow(4, formLabel("Area (sqft):"),      fArea);
        form.addRow(5, formLabel("Parking:"),          fPark);
        ColumnConstraints c1 = new ColumnConstraints(180);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(c1, c2);

        Button addBtn = primaryBtn("  Add Listing  ");
        addBtn.setStyle(addBtn.getStyle() + "-fx-font-size: 14px; -fx-font-weight: bold;");

        addBtn.setOnAction(e -> {
            String loc  = fLoc.getText().trim();
            String type = fType.getValue();
            boolean pk  = "Yes".equals(fPark.getValue());
            try {
                if (loc.isEmpty()) throw new InvalidPropertyException("Location cannot be empty.");
                double price = Double.parseDouble(fPrice.getText().trim());
                int    beds  = Integer.parseInt(fBeds.getText().trim());
                double area  = Double.parseDouble(fArea.getText().trim());
                int    newId = listings.stream().mapToInt(House::getId).max().orElse(100) + 1;
                House h = new House(newId, loc, price, type, beds, area, pk);
                listings.add(h);
                try { FileManager.saveListings(listings); } catch (IOException ex) {}
                fLoc.clear(); fPrice.clear(); fBeds.clear(); fArea.clear();
                applyFilter();
                toast("Listing added: " + loc + " (" + type + ")", true);
            } catch (InvalidPropertyException ex) {
                toast(ex.getMessage(), false);
            } catch (NumberFormatException ex) {
                toast("Please enter valid numbers for Price, Beds, and Area.", false);
            }
        });

        card.getChildren().addAll(heading, new Separator(), form, addBtn);

        StackPane center = new StackPane(card);
        center.setPadding(new Insets(30));
        center.setStyle("-fx-background-color: #F5F5F4;");

        ScrollPane scroll = new ScrollPane(center);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: #F5F5F4; -fx-background: #F5F5F4;");
        return scroll;
    }

    // ── Table Builder ─────────────────────────────────────────────────────────
    private TableView<HouseRow> buildTable() {
        TableView<HouseRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
            "-fx-border-color: #DCDCDA; -fx-border-radius: 8; -fx-border-width: 0.5;");

        table.getColumns().addAll(
            col("ID",         "id",       70),
            col("Type",       "type",     100),
            col("Location",   "location", 130),
            col("Price (₹)",  "price",    120),
            col("Beds",       "bedrooms", 60),
            col("Area (sqft)","area",     100),
            col("Parking",    "parking",  80)
        );
        return table;
    }

    @SuppressWarnings("unchecked")
    private <T> TableColumn<HouseRow, T> col(String title, String prop, int width) {
        TableColumn<HouseRow, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(width);
        c.setStyle("-fx-alignment: CENTER-LEFT;");
        return c;
    }

    private void refreshListTable(List<House> list) {
        ObservableList<HouseRow> rows = FXCollections.observableArrayList();
        list.forEach(h -> rows.add(new HouseRow(h)));
        listTable.setItems(rows);
        setStatus(list.size() + " propert" + (list.size()==1?"y":"ies") + " shown");
    }

    private void refreshFavTable() {
        ObservableList<HouseRow> rows = FXCollections.observableArrayList();
        listings.stream()
            .filter(h -> favouriteIds.contains(h.getId()))
            .forEach(h -> rows.add(new HouseRow(h)));
        favTable.setItems(rows);
    }

    private void applyFilter() {
        String loc  = searchField.getText().trim().toLowerCase();
        String type = typeCombo.getValue().equals("All Types") ? "" : typeCombo.getValue();
        int maxP = switch (priceCombo.getSelectionModel().getSelectedIndex()) {
            case 1 -> 3000000; case 2 -> 5000000; case 3 -> 8000000; default -> Integer.MAX_VALUE;
        };
        List<House> filtered = listings.stream().filter(h ->
            (loc.isEmpty()  || h.getLocation().toLowerCase().contains(loc)) &&
            (type.isEmpty() || h.getType().equals(type)) &&
            h.getPrice() <= maxP
        ).collect(Collectors.toList());
        refreshListTable(filtered);
    }

    // ── EMI Dialog ────────────────────────────────────────────────────────────
    private void showEMIDialog(double price, String location) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Mortgage Calculator — " + location);
        dialog.setHeaderText("Property Price: ₹" + String.format("%,.0f", price));

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField fRate  = calcField("8.5");
        TextField fYears = calcField("20");
        TextField fDown  = calcField(String.format("%.0f", price * 0.2));

        grid.addRow(0, formLabel("Down Payment (₹):"),    fDown);
        grid.addRow(1, formLabel("Annual Rate (%):"),      fRate);
        grid.addRow(2, formLabel("Tenure (Years):"),       fYears);

        Label resultLabel = new Label();
        resultLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #185FA5; -fx-font-weight: bold;");
        grid.add(resultLabel, 0, 3, 2, 1);

        Button calc = primaryBtn("Calculate");
        calc.setOnAction(e -> {
            try {
                double D    = Double.parseDouble(fDown.getText().trim());
                double r    = Double.parseDouble(fRate.getText().trim()) / 100.0 / 12.0;
                int    n    = Integer.parseInt(fYears.getText().trim()) * 12;
                double loan = Math.max(price - D, 0);
                double emi  = loan * r * Math.pow(1+r,n) / (Math.pow(1+r,n) - 1);
                resultLabel.setText(String.format(
                    "Monthly EMI: ₹%,.0f  |  Total: ₹%,.0f  |  Interest: ₹%,.0f",
                    emi, emi*n, (emi*n) - loan));
            } catch (NumberFormatException ex) {
                resultLabel.setText("Invalid input.");
            }
        });
        grid.add(calc, 0, 4, 2, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void loadData() {
        try {
            List<House> loaded = FileManager.loadListings();
            if (!loaded.isEmpty()) { listings = loaded; return; }
        } catch (Exception ignored) {}
    }

    private void seedData() {
        if (!listings.isEmpty()) return;
        listings.addAll(Arrays.asList(
            new House(101,"Ahmedabad",4500000,"Apartment",3,1200,true),
            new House(102,"Surat",    7800000,"Villa",    4,2500,true),
            new House(103,"Mumbai",   9500000,"Apartment",2,950, false),
            new House(104,"Pune",     5200000,"Villa",    3,1800,true),
            new House(105,"Ahmedabad",3100000,"Apartment",2,850, false),
            new House(106,"Surat",    6200000,"Apartment",3,1100,true),
            new House(107,"Bangalore",8800000,"Villa",    4,2200,true),
            new House(108,"Jaipur",   3800000,"Apartment",2,780, false)
        ));
    }

    private House findById(int id) {
        return listings.stream().filter(h -> h.getId() == id).findFirst().orElse(null);
    }

    private void toast(String msg, boolean success) {
        if (statusLabel != null) {
            statusLabel.setText("  " + (success ? "✔" : "✘") + "  " + msg);
            statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " +
                (success ? "#0F6E56" : "#A32D2D") + ";");
        }
    }

    private void setStatus(String msg) {
        if (statusLabel != null) {
            statusLabel.setText("  " + msg);
            statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6B6B67;");
        }
    }

    // ── UI Component Factories ────────────────────────────────────────────────
    private Button primaryBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #185FA5; -fx-text-fill: white; " +
            "-fx-background-radius: 6; -fx-font-size: 13px; -fx-padding: 7 16 7 16; -fx-cursor: hand;");
        b.setOnMouseEntered(e -> b.setStyle(b.getStyle().replace("#185FA5","#0C447C")));
        b.setOnMouseExited( e -> b.setStyle(b.getStyle().replace("#0C447C","#185FA5")));
        return b;
    }

    private Button outlineBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: white; -fx-text-fill: #1A1A18; " +
            "-fx-border-color: #DCDCDA; -fx-border-width: 0.5; -fx-border-radius: 6; " +
            "-fx-background-radius: 6; -fx-font-size: 13px; -fx-padding: 7 16 7 16; -fx-cursor: hand;");
        return b;
    }

    private Button dangerBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: #FCEBEB; -fx-text-fill: #A32D2D; " +
            "-fx-border-color: #F09595; -fx-border-width: 0.5; -fx-border-radius: 6; " +
            "-fx-background-radius: 6; -fx-font-size: 13px; -fx-padding: 7 16 7 16; -fx-cursor: hand;");
        return b;
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B6B67;");
        return l;
    }

    private Label formLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 13px; -fx-text-fill: #6B6B67;");
        l.setMinWidth(180);
        return l;
    }

    private TextField calcField(String def) {
        TextField tf = new TextField(def);
        tf.setStyle(inputStyle());
        return tf;
    }

    private String inputStyle() {
        return "-fx-background-color: #F5F5F4; -fx-border-color: #DCDCDA; " +
            "-fx-border-width: 0.5; -fx-border-radius: 6; -fx-background-radius: 6; " +
            "-fx-font-size: 13px; -fx-padding: 7 10 7 10;";
    }

    private void styleCombo(ComboBox<?> c) {
        c.setStyle("-fx-background-color: #F5F5F4; -fx-border-color: #DCDCDA; " +
            "-fx-border-width: 0.5; -fx-border-radius: 6; -fx-background-radius: 6; " +
            "-fx-font-size: 13px;");
    }

    private Label metricBox(String label, String value) {
        Label l = new Label(label + "\n" + value);
        l.setStyle("-fx-font-size: 13px; -fx-text-fill: #0C447C; -fx-font-weight: bold;");
        l.setMinWidth(180);
        return l;
    }

    private String fmt(String label, double val) {
        return label + "\n₹" + String.format("%,.0f", val);
    }
}
