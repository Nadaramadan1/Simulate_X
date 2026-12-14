
package gui;

import BankSimulation.BankServiceSimulation;
import statistics.BankStatistics;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class BankView {

    private static final String[] QUEUES = {
            "Drive-in Teller Queue",
            "Inside Teller Queue",
            "Customer Service Queue"
    };

    private Label totalCustomersValue;
    private Label averageWaitValue;
    private Label utilizationValue;
    private Label simulationTimeValue;

    private TableView<QueueResult> queueTable;
    private BarChart<String, Number> waitingChart;
    private BarChart<String, Number> utilizationChart;
    private BarChart<String, Number> queueLengthChart;
    private TextArea resultsArea;

    // Main method used by MainController to display the Bank page.
    public Parent createView() {

        VBox page = new VBox(22);
        page.getStyleClass().add("page-content");

        Label title = new Label("Bank Simulation");
        title.getStyleClass().add("page-title");

        Label description = new Label(
                "Simulate customer arrivals, queues and service operations."
        );
        description.getStyleClass().add("page-subtitle");

        HBox statsCards = createSummaryCards();

        VBox controls = createSimulationControls();

        VBox tableSection = createQueueTable();

        VBox chartsSection = createChartsSection();

        TitledPane detailedReport = createDetailedReport();

        VBox resultsSection = new VBox(
                15,
                tableSection,
                chartsSection,
                detailedReport
        );

        page.getChildren().addAll(
                title,
                description,
                statsCards,
                controls,
                resultsSection
        );

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("page-scroll");

        VBox container = new VBox(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        return container;
    }

    // SUMMARY CARDS

    private HBox createSummaryCards() {

        HBox statsCards = new HBox(15);

        totalCustomersValue = new Label("0");
        averageWaitValue = new Label("0.00 min");
        utilizationValue = new Label("0.00%");
        simulationTimeValue = new Label("0.00 min");

        statsCards.getChildren().addAll(
                createStatCard("Total Customers", totalCustomersValue),
                createStatCard("Average Waiting Time", averageWaitValue),
                createStatCard("Server Utilization", utilizationValue),
                createStatCard("Simulation Time", simulationTimeValue)
        );

        return statsCards;
    }

    private VBox createStatCard(String label, Label valueLabel) {

        VBox card = new VBox(10);
        card.getStyleClass().add("stat-card");

        valueLabel.getStyleClass().add("stat-value");

        Label nameLabel = new Label(label);
        nameLabel.getStyleClass().add("stat-label");

        card.getChildren().addAll(valueLabel, nameLabel);

        HBox.setHgrow(card, Priority.ALWAYS);
        card.setPrefWidth(200);

        return card;
    }

    // SIMULATION CONTROLS

    private VBox createSimulationControls() {

        VBox controls = new VBox(12);
        controls.getStyleClass().add("module-card");

        Label controlsTitle = new Label("Simulation Settings");
        controlsTitle.getStyleClass().add("card-title");

        Label durationLabel = new Label(
                "Simulation Duration (minutes)"
        );

        TextField durationInput = new TextField("480");
        durationInput.setPromptText("Enter simulation duration");
        durationInput.setMaxWidth(300);

        Label scenarioLabel = new Label("Experiment Scenario");

        ComboBox<String> scenarioInput = new ComboBox<>();

        scenarioInput.getItems().addAll(
                "Baseline (1 server per channel)",
                "Add 1 Drive-in Teller",
                "Add 1 Inside Teller",
                "Add 1 Customer Service Employee"
        );

        scenarioInput.setValue("Baseline (1 server per channel)");
        scenarioInput.setMaxWidth(350);

        Button runButton = new Button("Run Simulation");
        runButton.getStyleClass().add("primary-button");

        runButton.setOnAction(e ->
                runSimulation(durationInput, scenarioInput)
        );

        controls.getChildren().addAll(
                controlsTitle,
                durationLabel,
                durationInput,
                scenarioLabel,
                scenarioInput,
                runButton
        );

        return controls;
    }

    private void runSimulation(
            TextField durationInput,
            ComboBox<String> scenarioInput) {

        try {

            double duration = Double.parseDouble(
                    durationInput.getText().trim()
            );

            if (duration <= 0 || !Double.isFinite(duration)) {
                throw new IllegalArgumentException(
                        "Duration must be a positive number."
                );
            }

            int driveInServers = 1;
            int insideServers = 1;
            int customerServiceServers = 1;

            String scenario = scenarioInput.getValue();

            if ("Add 1 Drive-in Teller".equals(scenario)) {
                driveInServers++;
            } else if ("Add 1 Inside Teller".equals(scenario)) {
                insideServers++;
            } else if ("Add 1 Customer Service Employee".equals(scenario)) {
                customerServiceServers++;
            }

            BankServiceSimulation simulation =
                    new BankServiceSimulation(
                            driveInServers,
                            insideServers,
                            customerServiceServers,
                            42L
                    );

            simulation.runSimulation(duration);

            BankStatistics statistics = simulation.getStatistics();

            updateSummaryCards(statistics);
            updateQueueTable(statistics);
            updateCharts(statistics);

            resultsArea.setText(buildBankReport(statistics));

        } catch (NumberFormatException ex) {

            showError(
                    "Invalid Duration",
                    "Please enter a valid number for simulation duration."
            );

        } catch (IllegalArgumentException | IllegalStateException ex) {

            showError("Simulation Error", ex.getMessage());
        }
    }

    // QUEUE PERFORMANCE TABLE

    private VBox createQueueTable() {

        VBox tableSection = new VBox(12);
        tableSection.getStyleClass().add("module-card");

        Label tableTitle = new Label("Queue Performance");
        tableTitle.getStyleClass().add("card-title");

        queueTable = new TableView<>();

        queueTable.setPlaceholder(
                new Label("Run the simulation to view queue statistics.")
        );

        queueTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        queueTable.setPrefHeight(190);

        TableColumn<QueueResult, String> queueColumn =
                new TableColumn<>("Queue");

        queueColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getQueue())
        );

        TableColumn<QueueResult, String> servedColumn =
                new TableColumn<>("Served");

        servedColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getServed())
        );

        TableColumn<QueueResult, String> waitColumn =
                new TableColumn<>("Avg. Wait");

        waitColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getWait())
        );

        TableColumn<QueueResult, String> maxColumn =
                new TableColumn<>("Max Queue");

        maxColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getMaxQueue())
        );

        TableColumn<QueueResult, String> probabilityColumn =
                new TableColumn<>("Wait Probability");

        probabilityColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().getProbability())
        );

        queueTable.getColumns().addAll(
                queueColumn,
                servedColumn,
                waitColumn,
                maxColumn,
                probabilityColumn
        );

        tableSection.getChildren().addAll(tableTitle, queueTable);

        return tableSection;
    }

    // CHARTS

    private VBox createChartsSection() {

        waitingChart = createBarChart(
                "Average Waiting Time by Queue",
                "Queue",
                "Waiting Time (minutes)"
        );

        utilizationChart = createBarChart(
                "Server Utilization by Queue",
                "Queue",
                "Utilization (%)"
        );

        utilizationChart.getYAxis().setAutoRanging(false);

        ((NumberAxis) utilizationChart.getYAxis()).setLowerBound(0);
        ((NumberAxis) utilizationChart.getYAxis()).setUpperBound(100);
        ((NumberAxis) utilizationChart.getYAxis()).setTickUnit(20);

        queueLengthChart = createBarChart(
                "Maximum Queue Length",
                "Queue",
                "Number of Customers"
        );

        VBox chartsSection = new VBox(15);
        chartsSection.getStyleClass().add("module-card");

        Label chartsTitle = new Label("Visual Performance Analysis");
        chartsTitle.getStyleClass().add("card-title");

        chartsSection.getChildren().addAll(
                chartsTitle,
                waitingChart,
                utilizationChart,
                queueLengthChart
        );

        return chartsSection;
    }

    private BarChart<String, Number> createBarChart(
            String title,
            String xAxisTitle,
            String yAxisTitle) {

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel(xAxisTitle);

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel(yAxisTitle);
        yAxis.setForceZeroInRange(true);

        BarChart<String, Number> chart =
                new BarChart<>(xAxis, yAxis);

        chart.setTitle(title);
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setCategoryGap(35);
        chart.setPrefHeight(300);
        chart.setMinHeight(260);

        return chart;
    }

    // UPDATE SUMMARY CARDS

    private void updateSummaryCards(BankStatistics stats) {

        totalCustomersValue.setText(
                String.valueOf(stats.getOverallCustomersServed())
        );

        averageWaitValue.setText(
                String.format(
                        "%.2f min",
                        stats.getOverallAverageWaitTime()
                )
        );

        double overallUtilization = stats.getServers().stream()
                .mapToDouble(server ->
                        server.getUtilization(stats.getTotalSimulationTime())
                )
                .average()
                .orElse(0.0);

        utilizationValue.setText(
                String.format("%.2f%%", overallUtilization)
        );

        simulationTimeValue.setText(
                String.format(
                        "%.2f min",
                        stats.getTotalSimulationTime()
                )
        );
    }

    // UPDATE QUEUE TABLE

    private void updateQueueTable(BankStatistics stats) {

        queueTable.setItems(FXCollections.observableArrayList(

                new QueueResult(
                        "Drive-in Teller",
                        stats.getTotalCustomerServed(QUEUES[0]),
                        stats.getAverageWaitTime(QUEUES[0]),
                        stats.getMaxQueueLength(QUEUES[0]),
                        stats.getProbabilityOfWaiting(QUEUES[0])
                ),

                new QueueResult(
                        "Inside Teller",
                        stats.getTotalCustomerServed(QUEUES[1]),
                        stats.getAverageWaitTime(QUEUES[1]),
                        stats.getMaxQueueLength(QUEUES[1]),
                        stats.getProbabilityOfWaiting(QUEUES[1])
                ),

                new QueueResult(
                        "Customer Service",
                        stats.getTotalCustomerServed(QUEUES[2]),
                        stats.getAverageWaitTime(QUEUES[2]),
                        stats.getMaxQueueLength(QUEUES[2]),
                        stats.getProbabilityOfWaiting(QUEUES[2])
                )
        ));
    }

    // UPDATE CHARTS

    private void updateCharts(BankStatistics stats) {

        XYChart.Series<String, Number> waitingSeries =
                new XYChart.Series<>();

        XYChart.Series<String, Number> utilizationSeries =
                new XYChart.Series<>();

        XYChart.Series<String, Number> queueLengthSeries =
                new XYChart.Series<>();

        String[] shortNames = {
                "Drive-in",
                "Inside Teller",
                "Customer Service"
        };

        for (int i = 0; i < QUEUES.length; i++) {

            String queue = QUEUES[i];

            waitingSeries.getData().add(
                    new XYChart.Data<>(
                            shortNames[i],
                            stats.getAverageWaitTime(queue)
                    )
            );

            utilizationSeries.getData().add(
                    new XYChart.Data<>(
                            shortNames[i],
                            stats.getAverageServerUtilization(queue)
                    )
            );

            queueLengthSeries.getData().add(
                    new XYChart.Data<>(
                            shortNames[i],
                            stats.getMaxQueueLength(queue)
                    )
            );
        }

        waitingChart.getData().setAll(waitingSeries);
        utilizationChart.getData().setAll(utilizationSeries);
        queueLengthChart.getData().setAll(queueLengthSeries);
    }

    // DETAILED REPORT

    private TitledPane createDetailedReport() {

        resultsArea = new TextArea(
                "Run a simulation to view the detailed report."
        );

        resultsArea.setEditable(false);
        resultsArea.setWrapText(true);
        resultsArea.setPrefRowCount(16);

        TitledPane detailedReport = new TitledPane(
                "Detailed Simulation Report",
                resultsArea
        );

        detailedReport.setExpanded(false);

        return detailedReport;
    }

    private String buildBankReport(BankStatistics stats) {

        StringBuilder report = new StringBuilder();

        report.append("BANK SIMULATION REPORT\n");
        report.append("====================================\n\n");

        report.append(String.format(
                "Total Customers Served: %d%n",
                stats.getOverallCustomersServed()
        ));

        report.append(String.format(
                "Total Simulation Time: %.2f minutes%n",
                stats.getTotalSimulationTime()
        ));

        report.append(String.format(
                "Overall Average Waiting Time: %.2f minutes%n%n",
                stats.getOverallAverageWaitTime()
        ));

        report.append("INTER-ARRIVAL STATISTICS\n");
        report.append("------------------------------------\n");

        report.append(String.format(
                "Experimental Average: %.2f minutes%n",
                stats.getAverageInterArrivalTime()
        ));

        report.append(String.format(
                "Theoretical Average: %.2f minutes%n%n",
                1.8
        ));

        for (String queue : QUEUES) {

            report.append(queue).append("\n");
            report.append("------------------------------------\n");

            report.append(String.format(
                    "Customers Served: %d%n",
                    stats.getTotalCustomerServed(queue)
            ));

            report.append(String.format(
                    "Average Waiting Time: %.2f min%n",
                    stats.getAverageWaitTime(queue)
            ));

            report.append(String.format(
                    "Maximum Waiting Time: %.2f min%n",
                    stats.getMaxWaitTime(queue)
            ));

            report.append(String.format(
                    "Maximum Queue Length: %d%n",
                    stats.getMaxQueueLength(queue)
            ));

            report.append(String.format(
                    "Probability of Waiting: %.2f%%%n",
                    stats.getProbabilityOfWaiting(queue)
            ));

            report.append(String.format(
                    "Average Service Time: %.2f min%n",
                    stats.getAverageServiceTime(queue)
            ));

            report.append(String.format(
                    "Average Server Utilization: %.2f%%%n",
                    stats.getAverageServerUtilization(queue)
            ));

            report.append(String.format(
                    "Average Server Idle Time: %.2f min%n",
                    stats.getAverageServerIdleTime(queue)
            ));

            report.append(String.format(
                    "Average Server Idle Percentage: %.2f%%%n%n",
                    stats.getAverageServerIdlePercentage(queue)
            ));
        }

        report.append("SERVICE TIME COMPARISON\n");
        report.append("------------------------------------\n");

        report.append(String.format(
                "Experimental Teller Service Time: %.2f min%n",
                stats.getAverageTellerServiceTime()
        ));

        report.append(String.format(
                "Theoretical Teller Service Time: %.2f min%n",
                3.3
        ));

        report.append(String.format(
                "Experimental Account Service Time: %.2f min%n",
                stats.getAverageCustomerServiceTime()
        ));

        report.append(String.format(
                "Theoretical Account Service Time: %.2f min%n",
                6.2
        ));

        return report.toString();
    }

    // ERROR DIALOG

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // TABLE ROW DATA

    public static class QueueResult {

        private final String queue;
        private final String served;
        private final String wait;
        private final String maxQueue;
        private final String probability;

        public QueueResult(
                String queue,
                int served,
                double wait,
                int maxQueue,
                double probability) {

            this.queue = queue;
            this.served = String.valueOf(served);
            this.wait = String.format("%.2f min", wait);
            this.maxQueue = String.valueOf(maxQueue);
            this.probability = String.format("%.2f%%", probability);
        }

        public String getQueue() {
            return queue;
        }

        public String getServed() {
            return served;
        }

        public String getWait() {
            return wait;
        }

        public String getMaxQueue() {
            return maxQueue;
        }

        public String getProbability() {
            return probability;
        }
    }
}
