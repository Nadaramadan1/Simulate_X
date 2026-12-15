
package gui;

import InventorySimulation.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class DealerView {

    private Label averageSellingProfitValue;
    private Label averageHoldingCostValue;
    private Label averageOrderingingCostValue;
    private Label averageNetProfitValue;
    private Label averageInventoryValue;
    private Label averageShowroomValue;
    private Label shortageDaysValue;
    private Label averageDemandValue;
    private Label averageLeadTimeValue;

    // FIX: Labels for theoretical vs experimental comparison.
    private Label comparisonDemandValue;
    private Label comparisonLeadTimeValue;

    private TableView<DailyDataRecord> table;


    private TextField daysField;
    private TextField reviewField;

    private BarChart<String, Number> demandSalesChart;
    private LineChart<String, Number> profitChart;
    private LineChart<String, Number> stockChart;

    private List<Integer> arrivals;
    private List<Integer> netProfit;
    private List<Order> orders;


    public Parent createView() {

        VBox page = new VBox(20);
        page.setPadding(new Insets(25));
        page.setStyle("-fx-background-color: #f5f7fb;");

        Label title = new Label("Car Dealer Simulation");
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold;");

        Label subtitle = new Label(
                "Manage inventory, showroom, demand and dealership performance."
        );

        daysField = new TextField("10");
        reviewField = new TextField("3");

        daysField.setPrefWidth(100);
        reviewField.setPrefWidth(100);

        HBox inputs = new HBox(
                15,
                new Label("Simulation Days:"),
                daysField,
                new Label("Review Period (N):"),
                reviewField
        );

        inputs.setAlignment(Pos.CENTER_LEFT);

        Button runButton = new Button("Run Simulation");
        runButton.setStyle(
                "-fx-background-color: #2563eb;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 20;"
        );

        runButton.setOnAction(e -> runSimulation());

        HBox actionRow = new HBox(runButton);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        GridPane statistics = createStatisticsGrid();

        // FIX: Create theoretical vs experimental comparison section.
        GridPane comparisonGrid = createComparisonGrid();

        demandSalesChart = createBarChart(
                "Daily Demand vs Cars Sold",
                "Day",
                "Number of Cars"
        );

        profitChart = createLineChart(
                "Daily Net Profit",
                "Day",
                "Net Profit (LE)"
        );

        stockChart = createLineChart(
                "Ending Inventory and Showroom",
                "Day",
                "Number of Cars"
        );

        VBox chartsSection = new VBox(15);

        Label chartsTitle = new Label("Simulation Charts");
        chartsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        chartsSection.getChildren().addAll(
                chartsTitle,
                demandSalesChart,
                profitChart,
                stockChart
        );

        table = new TableView<>();

        table.setPlaceholder(
                new Label("Run the simulation to see daily results.")
        );



        table.setPrefHeight(350);

        addColumn("Day", "day");
        addColumn("Arrived", "arrivedOrders");
        addColumn("BeginShow", "beginShow");
        addColumn("BeginInv", "beginInv");
        addColumn("Demand", "demand");
        addColumn("SoldShow", "soldShow");
        addColumn("SoldInv", "soldInv");
        addColumn("Sold", "totalSold");
        addColumn("Shortage", "shortage");
        addColumn("EndingInv", "endingInv");
        addColumn("EndingShow", "endingShow");
        addColumn("Lead Time", "leadTime");
        addColumn("Order Quantity", "orderQuantity");
        addColumn("Selling Profit", "sellingProfit");
        addColumn("Holding Cost", "holdingCost");
        addColumn("Order Cost", "orderCost");
        addColumn("Net Profit", "netProfit");

        VBox tableSection = new VBox(
                10,
                new Label("Daily Simulation Results"),
                table
        );

        page.getChildren().addAll(
                title,
                subtitle,
                new Separator(),
                inputs,
                actionRow,
                new Label("Simulation Statistics"),
                statistics,

                // FIX: Display theoretical and experimental averages.
                new Label("Theoretical vs Experimental Comparison"),
                comparisonGrid,

                chartsSection,
                tableSection
        );

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);

        return scrollPane;
    }

    // FIX: Create the comparison table.
    private GridPane createComparisonGrid() {

        GridPane grid = new GridPane();

        grid.setHgap(25);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));

        grid.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 10;"
        );

        Label metricHeader = new Label("Metric");
        Label theoreticalHeader = new Label("Theoretical");
        Label experimentalHeader = new Label("Experimental");

        metricHeader.setStyle("-fx-font-weight: bold;");
        theoreticalHeader.setStyle("-fx-font-weight: bold;");
        experimentalHeader.setStyle("-fx-font-weight: bold;");

        Label demandMetric = new Label("Average Daily Demand");
        Label leadTimeMetric = new Label("Average Lead Time");

        Label theoreticalDemand = new Label("1.36 cars");
        Label theoreticalLeadTime = new Label("1.85 days");

        comparisonDemandValue = new Label("-");
        comparisonLeadTimeValue = new Label("-");

        grid.add(metricHeader, 0, 0);
        grid.add(theoreticalHeader, 1, 0);
        grid.add(experimentalHeader, 2, 0);

        grid.add(demandMetric, 0, 1);
        grid.add(theoreticalDemand, 1, 1);
        grid.add(comparisonDemandValue, 2, 1);

        grid.add(leadTimeMetric, 0, 2);
        grid.add(theoreticalLeadTime, 1, 2);
        grid.add(comparisonLeadTimeValue, 2, 2);

        return grid;
    }

    private BarChart<String, Number> createBarChart(
            String title,
            String xLabel,
            String yLabel
    ) {

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);
        yAxis.setForceZeroInRange(true);

        BarChart<String, Number> chart =
                new BarChart<>(xAxis, yAxis);

        chart.setTitle(title);
        chart.setAnimated(false);
        chart.setLegendVisible(true);
        chart.setPrefHeight(300);
        chart.setCategoryGap(15);

        return chart;
    }

    private LineChart<String, Number> createLineChart(
            String title,
            String xLabel,
            String yLabel
    ) {

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xLabel);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yLabel);

        LineChart<String, Number> chart =
                new LineChart<>(xAxis, yAxis);

        chart.setTitle(title);
        chart.setAnimated(false);
        chart.setCreateSymbols(true);
        chart.setLegendVisible(true);
        chart.setPrefHeight(300);

        return chart;
    }

    private GridPane createStatisticsGrid() {

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        averageSellingProfitValue = new Label("-");
        averageHoldingCostValue = new Label("-");
        averageOrderingingCostValue = new Label("-");
        averageNetProfitValue = new Label("-");
        averageInventoryValue = new Label("-");
        averageShowroomValue = new Label("-");
        shortageDaysValue = new Label("-");
        averageDemandValue = new Label("-");
        averageLeadTimeValue = new Label("-");

        addStatistic(grid, 0, 0, "Average Selling Profit", averageSellingProfitValue);
        addStatistic(grid, 1, 0, "Average Holding Cost", averageHoldingCostValue);
        addStatistic(grid, 2, 0, "Average Ordering Cost", averageOrderingingCostValue);
        addStatistic(grid, 0, 1, "Average Net Profit", averageNetProfitValue);
        addStatistic(grid, 1, 1, "Average Ending Inventory", averageInventoryValue);
        addStatistic(grid, 2, 1, "Average Ending Showroom", averageShowroomValue);
        addStatistic(grid, 0, 2, "Shortage Days", shortageDaysValue);
        addStatistic(grid, 1, 2, "Experimental Average Demand", averageDemandValue);
        addStatistic(grid, 2, 2, "Experimental Average Lead Time", averageLeadTimeValue);

        return grid;
    }

    private void addStatistic(
            GridPane grid,
            int column,
            int row,
            String title,
            Label value
    ) {

        VBox card = new VBox(5);
        card.setPadding(new Insets(15));
        card.setPrefWidth(210);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #e2e8f0;" +
                        "-fx-border-radius: 10;"
        );

        Label heading = new Label(title);
        heading.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

        value.setStyle(
                "-fx-font-size: 19px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #1e293b;"
        );

        card.getChildren().addAll(heading, value);
        grid.add(card, column, row);
    }

    private void addColumn(String title, String property) {

        TableColumn<DailyDataRecord, Object> column =
                new TableColumn<>(title);

        column.setCellValueFactory(data -> {

            DailyDataRecord record = data.getValue();
            Object value;

            switch(property) {
                case "day":
                    value = record.getDay();
                    break;

                case "beginInv":
                    value = record.getBeginningInventory();
                    break;

                case "beginShow":
                    value = record.getBeginningShowroom();
                    break;

                case "demand":
                    value = record.getDemand();
                    break;

                case "soldInv":
                    value = record.getSoldFromInventory();
                    break;

                case "soldShow":
                    value = record.getSoldFromShowroom();
                    break;

                case "totalSold":
                    value = record.getTotalSold();
                    break;

                case "shortage":
                    value = record.getShortage();
                    break;

                case "endingInv":
                    value = record.getEndingInventory();
                    break;

                case "endingShow":
                    value = record.getEndingShowroom();
                    break;

                case "holdingCost":
                    value = record.getHoldingCost();
                    break;

                case "sellingProfit":
                    value = record.getSellingProfit();
                    break;

                case "arrivedOrders":
                    value = arrivals.get(record.getDay() - 1);
                    break;

                case "netProfit":
                    value = netProfit.get(record.getDay() - 1);
                    break;

                case "orderQuantity":
                    if (orders.get(record.getDay() - 1) != null) {
                        value = orders.get(record.getDay() - 1).getQuantity();
                    }
                    else { value = "-"; }
                    break;

                case "leadTime":
                    if (orders.get(record.getDay() - 1) != null) {
                        value = orders.get(record.getDay() - 1).getLeadTime();
                    }
                    else { value = "-"; }
                    break;

                case "orderCost":
                    if (orders.get(record.getDay() - 1) != null) {
                        value = "20000";
                    }
                    else { value = "-"; }
                    break;

                default:
                    value = "";
            }

            return new ReadOnlyObjectWrapper<>(value);
        });


        table.getColumns().add(column);
    }

    private void runSimulation() {

        try {

            int days = Integer.parseInt(daysField.getText().trim());
            int reviewPeriod = Integer.parseInt(reviewField.getText().trim());

            if (days <= 0 || reviewPeriod <= 0) {
                throw new IllegalArgumentException(
                        "Days and review period must be positive."
                );
            }

            int[] demandValues = {0, 1, 2, 3};
            double[] demandProbabilities = {0.20, 0.34, 0.36, 0.10};

            int[] leadTimeValues = {1, 2, 3};
            double[] leadTimeProbabilities = {0.40, 0.35, 0.25};

            OneDaySimulator manager =
                    new OneDaySimulator(3, 4);

            RandomGenerator demandGenerator =
                    new RandomGenerator(
                            demandValues,
                            demandProbabilities,
                            42L
                    );

            RandomGenerator leadTimeGenerator =
                    new RandomGenerator(
                            leadTimeValues,
                            leadTimeProbabilities,
                            24L
                    );

            OrderManager orderManager =
                    new OrderManager(reviewPeriod, leadTimeGenerator);

            CarDealerSimulator simulator =
                    new CarDealerSimulator(
                            manager,
                            demandGenerator,
                            orderManager
                    );

            simulator.runSimulation(days);

            List<DailyDataRecord> records = manager.getHistory();
            arrivals = simulator.getArrivalsPerDay();
            orders = simulator.getOrdersPerDay();
            netProfit = simulator.getNetProfitPerDay();

            table.getItems().setAll(records);



            averageSellingProfitValue.setText(
                    String.format("%,.2f LE", simulator.getAverageSellingProfit())
            );

            averageHoldingCostValue.setText(
                    String.format("%,.2f LE", simulator.getAverageHoldingCost())
            );

            averageOrderingingCostValue.setText(
                    String.format("%,.2f LE", simulator.getAverageOrderingCost(days))
            );

            averageNetProfitValue.setText(
                    String.format("%,.2f LE", simulator.getAverageNetProfit())
            );

            averageInventoryValue.setText(
                    String.format("%.2f cars", simulator.getAverageEndingInventory())
            );

            averageShowroomValue.setText(
                    String.format("%.2f cars", simulator.getAverageEndingShowroom())
            );

            shortageDaysValue.setText(
                    String.valueOf(simulator.getShortageDays())
            );

            averageDemandValue.setText(
                    String.format("%.2f cars", simulator.getAverageDemand())
            );

            averageLeadTimeValue.setText(
                    String.format("%.2f days", simulator.getAverageLeadTime())
            );

            // FIX: Update experimental comparison values after each run.
            comparisonDemandValue.setText(
                    String.format("%.2f cars", simulator.getAverageDemand())
            );

            // FIX: Avoid presenting zero as an average when no new lead times were sampled.
            double experimentalLeadTime = simulator.getAverageLeadTime();

            if (experimentalLeadTime > 0) {
                comparisonLeadTimeValue.setText(
                        String.format("%.2f days", experimentalLeadTime)
                );
            } else {
                comparisonLeadTimeValue.setText("N/A - No new orders");
            }

            updateCharts(records, simulator.getNetProfitPerDay());

        } catch (NumberFormatException ex) {

            showError("Please enter valid numbers.");

        } catch (Exception ex) {

            showError(
                    ex.getMessage() == null
                            ? "An unexpected error occurred."
                            : ex.getMessage()
            );
        }
    }

    private void updateCharts(
            List<DailyDataRecord> records,
            List<Integer> dailyProfits
    ) {

        demandSalesChart.getData().clear();
        profitChart.getData().clear();
        stockChart.getData().clear();

        XYChart.Series<String, Number> demandSeries =
                new XYChart.Series<>();
        demandSeries.setName("Demand");

        XYChart.Series<String, Number> soldSeries =
                new XYChart.Series<>();
        soldSeries.setName("Cars Sold");

        XYChart.Series<String, Number> profitSeries =
                new XYChart.Series<>();
        profitSeries.setName("Net Profit");

        XYChart.Series<String, Number> inventorySeries =
                new XYChart.Series<>();
        inventorySeries.setName("Inventory");

        XYChart.Series<String, Number> showroomSeries =
                new XYChart.Series<>();
        showroomSeries.setName("Showroom");

        for (int i = 0; i < records.size(); i++) {

            DailyDataRecord record = records.get(i);
            String dayLabel = "Day " + record.getDay();

            demandSeries.getData().add(
                    new XYChart.Data<>(dayLabel, record.getDemand())
            );

            soldSeries.getData().add(
                    new XYChart.Data<>(dayLabel, record.getTotalSold())
            );

            inventorySeries.getData().add(
                    new XYChart.Data<>(dayLabel, record.getEndingInventory())
            );

            showroomSeries.getData().add(
                    new XYChart.Data<>(dayLabel, record.getEndingShowroom())
            );

            if (i < dailyProfits.size()) {
                profitSeries.getData().add(
                        new XYChart.Data<>(dayLabel, dailyProfits.get(i))
                );
            }
        }

        demandSalesChart.getData().addAll(
                demandSeries,
                soldSeries
        );

        profitChart.getData().add(profitSeries);

        stockChart.getData().addAll(
                inventorySeries,
                showroomSeries
        );
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Simulation Error");
        alert.setHeaderText("Unable to run simulation");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
