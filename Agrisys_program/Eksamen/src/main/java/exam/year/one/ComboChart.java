/* Johannes */
package exam.year.one;

import javafx.collections.FXCollections;
import javafx.scene.chart.*;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class ComboChart extends VBox {

    private HBox hbox;
    private Label comboText;
    private ComboBox<String> comboBox;
    private XYChart<String, Number> chart;
    private List<XYChart.Series<String, Number>> seriesList;

    public ComboChart(ComboDTO dto) {
        if (dto.comboNames.size() != dto.data.size()) {
            throw new IllegalArgumentException("Navne og dataserier skal have samme længde");
        }

        this.seriesList = dto.data;

        comboBox = new ComboBox<>(FXCollections.observableArrayList(dto.comboNames));
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel(dto.xLabel);
        yAxis.setLabel(dto.yLabel);
        chart = (dto.bar) ? new BarChart<>(xAxis,yAxis) : new LineChart<>(xAxis,yAxis);
        chart.setTitle(dto.title);
        chart.setLegendVisible(false);
        this.hbox = new HBox();
        this.comboText = new Label();
        this.comboText.setText(dto.comboText);

        // Håndter valg i combobox med index (de to lister er paralelle)
        comboBox.setOnAction(event -> updateChart(comboBox.getSelectionModel().getSelectedIndex()));

        // Start med første element
        comboBox.getSelectionModel().selectFirst();
        updateChart(0);

        // Placer label og combobox i hbox, placer så hbox og chart i this
        hbox.getChildren().addAll(comboText,comboBox);
        this.setSpacing(10);
        this.getChildren().addAll(hbox, chart);
    }

    private void updateChart(int index) {
        chart.getData().clear();
        if (index >= 0 && index < seriesList.size()) {
            chart.getData().add(seriesList.get(index));
        }
    }
}

