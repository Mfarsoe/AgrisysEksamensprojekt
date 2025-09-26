/* Johannes */
package exam.year.one;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Stream;

public class GuiController {
    private LoginSingletonModel logger;
    private HashMap<Button,StackPane> menuMap;
    private ViewFactory viewFactory;
    private Model model;
    private ArrayList<CheckBox> settingsCBs = new ArrayList<>();
    private boolean settingsChanged = false;
    private FileChooser fileChooser = new FileChooser();

    @FXML
    SplitPane splitPane;

    @FXML
    private VBox vboxHome, vboxHomeRight, vboxOneLeft, vboxOneRight , vboxTwoLeft, vboxTwoRight, vboxThreeLeft, vboxThreeRight, vboxFourLeft, vboxFourRight, vboxFiveLeft, vboxFiveRight,vboxSixLeft, vboxSixRight;

    @FXML
    private StackPane homeStack, stackOne, stackTwo, stackThree, stackFour, stackFive, stackSix;

    @FXML
    private Button btHome, btOne, btTwo, btThree, btFour, btFive, btSix, btLogout, importBtn, exportBtn;

    @FXML
    private Label importFeedback, exportFeedback, changeSettingFeedback;

    public void initialize() {
        menuMap = new HashMap<>();
        menuMap.put(btHome, homeStack);
        menuMap.put(btOne, stackOne);
        menuMap.put(btTwo, stackTwo);
        menuMap.put(btThree, stackThree);
        menuMap.put(btFour, stackFour);
        menuMap.put(btFive, stackFive);
        menuMap.put(btSix, stackSix);

        viewFactory = new ViewFactory();
        model = new Model();
        logger = LoginSingletonModel.getInstance();

        changeSettingFeedback = new Label();

        if (logger.isAdmin()) {
            setupSettings();
        }

        btSix.setVisible(logger.isAdmin());

        loadGUI();

        Platform.runLater(() -> {
            splitPane.setDividerPositions(0.15); // tallet angiver procent...
        });
    }

    @FXML
    public void handleMenuNavigation(ActionEvent event) {
        Button clicked = (Button) event.getSource();

        for (Map.Entry<Button, StackPane> entry : menuMap.entrySet()) {
            entry.getKey().setDisable(entry.getKey() == clicked);
            entry.getValue().setVisible(entry.getKey() == clicked);
        }
    }

    private void setupHome() {
        // Tilføj key numbers
        for (DataTransferObject dto : model.getKeyNumbers()) {
            vboxHome.getChildren().add(viewFactory.createView(dto));
        }

        // tilføj piechart under miss piggy
        vboxHomeRight.getChildren().add(viewFactory.createView(model.getSexDTO())); // KPI 6
    }

    private void setupPigOverview() {
        // Lav en liste med de relevante widgets ved at bruge model (til at få en DTO, og viewFactory):
        List<Node> widgets = Stream.of(
                model.getTotalFeedPrDayDTO(), // KPI 7
                model.getResponderCountByLocationDTO(), // KPI 4
                model.getFcrDistributionDTO(), // KPI 18
                model.getAvgDailyGainDistributionDTO() // KPI 19
                )
                .map(viewFactory::createView)
                .filter(Objects::nonNull)
                .toList();

        // placer dem i guien
        vboxOneLeft.getChildren().clear();
        vboxOneRight.getChildren().clear();

        int counter = 0;
        for (Node node : widgets) {
            if (counter % 2 == 0) {
                vboxOneLeft.getChildren().add(node);
            } else {
                vboxOneRight.getChildren().add(node);
            }
            counter++;
        }
    }

    private void setupIndividualPig() {
        // Lav en liste med de relevante widgets ved at bruge model (til at få en DTO, og viewFactory):
        List<Node> widgets = Stream.of(
                        model.getFcrDTO(), // KPI 1
                        model.getAvgFeedPrDayPrPigDTO(), // KPI 9
                        model.getAvgDailyGainPerResponderDTO(), // KPI 5
                        model.getTotalFeedPrDayPrPigDTO(), // KPI 10
                        model.getAvgDurationPerPigDTO() // KPI 14
                )
                .map(viewFactory::createView)
                .filter(Objects::nonNull)
                .toList();

        int counter = 0;
        for (Node node : widgets) {
            if (counter % 2 == 0) {
                vboxTwoLeft.getChildren().add(node);
            } else {
                vboxTwoRight.getChildren().add(node);
            }
            counter++;
        }
    }

    private void setupWarnings() {
        // 15
        if (model.getIsEnabledMap(15)) {
            Label lowfcr = new Label("Low FCR");
            lowfcr.setStyle("-fx-font-weight: bold");
            vboxThreeLeft.getChildren().add(lowfcr);
        }

        List<Node> widgets = model.getLowFcrDTO().stream() // KPI 15
                .map(viewFactory::createView)
                .filter(Objects::nonNull)
                .toList();

        for (Node n : widgets) {
            vboxThreeLeft.getChildren().add(n);
        }

        // 16
        if (model.getIsEnabledMap(16)) {
            Label feedalarm = new Label("\nFeed alarm");
            feedalarm.setStyle("-fx-font-weight: bold");
            vboxThreeLeft.getChildren().add(feedalarm);
        }

        List<Node> things = model.getFeedAlarmLabels().stream() // KPI 16
                .map(viewFactory::createView)
                .filter(Objects::nonNull)
                .toList();

        for (Node n : things) {
            vboxThreeLeft.getChildren().add(n);
        }

        // 17
        if (model.getIsEnabledMap(17)) {
            Label food = new Label("Low food consumption");
            food.setStyle("-fx-font-weight: bold");
            vboxThreeRight.getChildren().add(food);
        }

        List<Node> elements = model.getLowFeedConsumptionLabels().stream() // KPI 17
                .map(viewFactory::createView)
                .filter(Objects::nonNull)
                .toList();

        for (Node n : elements) {
            vboxThreeRight.getChildren().add(n);
        }
    }

    private void setupLocations() {
        // Lav en liste med de relevante widgets ved at bruge model (til at få en DTO, og viewFactory):
        List<Node> widgets = Stream.of(
                model.getFcrPrLocationDTO(), // KPI 3
                model.getFeedLineDTO(), // KPI 8
                model.getDailyVisitsByLocationDTO(), // KPI 11
                model.getAvgDurationPrLocationDTO()  // KPI 13
                )
                .map(viewFactory::createView)
                .filter(Objects::nonNull)
                .toList();

        int counter = 0;
        for (Node node : widgets) {
            if (counter % 2 == 0) {
                vboxFourLeft.getChildren().add(node);
            } else {
                vboxFourRight.getChildren().add(node);
            }
            counter++;
        }
    }

    private void setupSettings() {
        // Pig overview stacken
        Label overview = new Label("Pig overview");
        vboxSixLeft.getChildren().add(overview);
        for (int i : List.of(4,7,18,19)) {
            addCB(i);
        }

        // Individual pigs stacken
        Label individual = new Label("\nIndividual pigs");
        vboxSixLeft.getChildren().add(individual);
        for (int i : List.of(1,5,9,10,14)) {
            addCB(i);
        }

        // Warning stacken
        Label warning = new Label("\nWarnings");
        vboxSixLeft.getChildren().add(warning);
        for (int i : List.of(15,16,17)) {
            addCB(i);
        }

        // Location stacken
        Label location = new Label("\nLocations");
        vboxSixLeft.getChildren().add(location);
        for (int i : List.of(3,8,11,13)) {
            addCB(i);
        }

        // knappen til sidst
        Button saveBtn = new Button("Save changes");
        saveBtn.setOnAction(this::saveSettings);
        Region spacer = new Region(); // Region er bare et tomt felt som gør at der er luft mellem teksten og knappen
        spacer.setPrefHeight(30);
        vboxSixLeft.getChildren().addAll(spacer,changeSettingFeedback,saveBtn);
    }

    /* LOADING AF LOGIN-VIEW */
    @FXML
    public void logOut(ActionEvent event) {
        logger.setLoggedin(false);

        try {
            // Load login view
            Image icon = new Image(getClass().getResourceAsStream("/kermit.png"));
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login-view.fxml"));
            Parent root = loader.load();

            // Ny stage
            Stage loginStage = new Stage();
            loginStage.setScene(new Scene(root, 430, 250));
            loginStage.getIcons().add(icon);
            loginStage.show();

            // Luk guivinduet
            Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            currentStage.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addCB(int id) {
        CheckBox cb = new CheckBox(model.getTitleFromMap(id));
        cb.setSelected(model.getIsEnabledMap(id));
        cb.setId(String.valueOf(id));
        settingsCBs.add(cb);
        vboxSixLeft.getChildren().add(cb);
    }

    private void refreshGUI() {
        // slet alt
        vboxOneLeft.getChildren().clear();
        vboxOneRight.getChildren().clear();
        vboxTwoLeft.getChildren().clear();
        vboxTwoRight.getChildren().clear();
        vboxThreeLeft.getChildren().clear();
        vboxThreeRight.getChildren().clear();
        vboxFourLeft.getChildren().clear();
        vboxFourRight.getChildren().clear();

        // tilføj igen
        setupPigOverview();
        setupIndividualPig();
        setupWarnings();
        setupLocations();
    }

    private void loadGUI() {
        // slet alt
        vboxHome.getChildren().clear();
        vboxHomeRight.getChildren().clear();
        vboxOneLeft.getChildren().clear();
        vboxOneRight.getChildren().clear();
        vboxTwoLeft.getChildren().clear();
        vboxTwoRight.getChildren().clear();
        vboxThreeLeft.getChildren().clear();
        vboxThreeRight.getChildren().clear();
        vboxFourLeft.getChildren().clear();
        vboxFourRight.getChildren().clear();

        // tilføj
        setupHome();
        setupPigOverview();
        setupIndividualPig();
        setupWarnings();
        setupLocations();
    }

    /* Save settings */
    @FXML
    public void saveSettings(ActionEvent event) {
        for (CheckBox cb : settingsCBs) {
            // hvis settings allerede er ændret, så er der ingen grund til at tjekke mere
            if (settingsChanged) {
                model.setEnabledMap(Integer.parseInt(cb.getId()), cb.isSelected());
            } else if (model.getIsEnabledMap(Integer.parseInt(cb.getId())) != cb.isSelected()) {
                // Ellers tjek om cb er forskellig fra hashmap:
                model.setEnabledMap(Integer.parseInt(cb.getId()), cb.isSelected());
                settingsChanged = true;
            }
        }
        // Og så hvis settings er changed, så skal db-ændres via en model-funk og gui skal refreshes
        if (settingsChanged) {
            changeSettingFeedback.setText("Changes saved");
            refreshGUI();
            model.uploadKPIStatus();
            settingsChanged = false;
            clearTextAfterALittleWhile(changeSettingFeedback, 2);
        } else {
            changeSettingFeedback.setText("No changes made");
            clearTextAfterALittleWhile(changeSettingFeedback, 2);
        }
    }

    /* export - import */
    @FXML
    public void exportBtnClick() {
        fileChooser.setTitle("Export KPIs as csv-file");
        fileChooser.getExtensionFilters().clear();
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("csv", "*.csv")
        );
        File fileToSave = fileChooser.showSaveDialog(exportBtn.getScene().getWindow());
        if (fileToSave != null) {
            model.kpiExport(fileToSave);
            exportFeedback.setText(fileToSave.getName() + " saved as csv");
            clearTextAfterALittleWhile(exportFeedback, 2);
        } else {
            exportFeedback.setText("No file selected");
            clearTextAfterALittleWhile(exportFeedback, 2);
        }
    }

    @FXML
    public void importBtnClick() {
        importFeedback.setText("Processing...");
        fileChooser.setTitle("Import data from excel-file");
        fileChooser.getExtensionFilters().clear();
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Excel", "*.xlsx")
        );
        File fileToImport = fileChooser.showOpenDialog(importBtn.getScene().getWindow());
        if (fileToImport != null) {

            importFeedback.setText(model.importExcel(fileToImport));
            clearTextAfterALittleWhile(importFeedback, 8);
            loadGUI();
        } else {
            importFeedback.setText("No file selected");
            clearTextAfterALittleWhile(importFeedback, 2);
        }
    }

    private void clearTextAfterALittleWhile(Label label, int seconds) {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(seconds), e -> {
            label.setText("");
        }));
        timeline.setCycleCount(1);
        timeline.play();
    }
}