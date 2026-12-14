
package app;

import gui.BankView;
import gui.DealerView;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MainController {

    private BorderPane root;

    private final BankView bankView = new BankView();

    // FIX: Connect the separate Car Dealer page.
    private final DealerView dealerView = new DealerView();

    public Parent createDashboard() {
        root = new BorderPane();
        root.setLeft(createSidebar());
        root.setCenter(createHomePage());
        return root;
    }

    // SIDEBAR
    private VBox createSidebar() {
        VBox sidebar = new VBox(25);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(240);

        Label brand = new Label("SIMULATE X");
        brand.getStyleClass().add("brand");

        Label menuTitle = new Label("WORKSPACE");
        menuTitle.setStyle(
                "-fx-text-fill: #718096; -fx-font-size: 10px;"
        );

        Button overviewButton = createNavButton("Overview", true);
        Button bankButton = createNavButton("Bank Simulation", false);
        Button dealerButton = createNavButton("Car Dealer", false);

        overviewButton.setOnAction(e -> {
            root.setCenter(createHomePage());

            setActiveButton(
                    overviewButton,
                    overviewButton,
                    bankButton,
                    dealerButton
            );
        });

        bankButton.setOnAction(e -> {
            root.setCenter(bankView.createView());

            setActiveButton(
                    bankButton,
                    overviewButton,
                    bankButton,
                    dealerButton
            );
        });

        dealerButton.setOnAction(e -> {
            // FIX: Open the actual Car Dealer simulation page.
            root.setCenter(dealerView.createView());

            setActiveButton(
                    dealerButton,
                    overviewButton,
                    bankButton,
                    dealerButton
            );
        });

        VBox navigation = new VBox(
                10,
                menuTitle,
                overviewButton,
                bankButton,
                dealerButton
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button settingsButton = createNavButton("Settings", false);

        sidebar.getChildren().addAll(
                brand,
                navigation,
                spacer,
                settingsButton
        );

        return sidebar;
    }

    private Button createNavButton(String text, boolean active) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");

        if (active) {
            button.getStyleClass().add("active");
        }

        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void setActiveButton(
            Button activeButton,
            Button overviewButton,
            Button bankButton,
            Button dealerButton) {

        overviewButton.getStyleClass().remove("active");
        bankButton.getStyleClass().remove("active");
        dealerButton.getStyleClass().remove("active");

        activeButton.getStyleClass().add("active");
    }

    // HOME PAGE
    private VBox createHomePage() {
        VBox page = new VBox(25);
        page.getStyleClass().add("page-content");

        Label welcome = new Label("Simulation Workspace");
        welcome.getStyleClass().add("page-title");

        Label description = new Label(
                "Manage, run and analyze your simulation models."
        );
        description.getStyleClass().add("page-subtitle");

        VBox header = new VBox(8, welcome, description);
        HBox cards = new HBox(20);

        VBox bankCard = createModuleCard(
                "Bank Simulation",
                "Explore customer arrivals, queues, service operations and performance.",
                () -> root.setCenter(bankView.createView())
        );

        VBox dealerCard = createModuleCard(
                "Car Dealer Simulation",
                "Analyze customer demand, inventory, orders and dealership profit.",
                // FIX: Open DealerView from the dashboard card too.
                () -> root.setCenter(dealerView.createView())
        );

        HBox.setHgrow(bankCard, Priority.ALWAYS);
        HBox.setHgrow(dealerCard, Priority.ALWAYS);

        cards.getChildren().addAll(bankCard, dealerCard);
        page.getChildren().addAll(header, cards);

        return page;
    }

    private VBox createModuleCard(
            String title,
            String description,
            Runnable openAction) {

        VBox card = new VBox(18);
        card.getStyleClass().add("module-card");

        Label cardTitle = new Label(title);
        cardTitle.getStyleClass().add("card-title");

        Label cardDescription = new Label(description);
        cardDescription.getStyleClass().add("card-description");
        cardDescription.setWrapText(true);

        Button openButton = new Button("Open Simulation");
        openButton.getStyleClass().add("primary-button");
        openButton.setOnAction(e -> openAction.run());

        card.setAlignment(Pos.TOP_LEFT);
        card.setPrefWidth(400);

        card.getChildren().addAll(
                cardTitle,
                cardDescription,
                openButton
        );

        return card;
    }
}
