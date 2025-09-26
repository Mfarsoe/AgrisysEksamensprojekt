/* Johannes */
package exam.year.one;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.text.Font;

public class ViewFactory {

    public Node createView(DataTransferObject dto) {
        // her skal der testes for enabled!
        if (!dto.isEnabled()) return null;

        if (dto instanceof BarDTO bar) {
            return createBarChart(bar);
        } else if (dto instanceof LabelDTO lbl) {
            return createLabel(lbl);
        } else if (dto instanceof PieDTO pie) {
            return createPieChart(pie);
        } else if (dto instanceof LineDTO line) {
            return createLineChart(line);
        } else if (dto instanceof AreaDTO area) {
            return createAreaChart(area);
        } else if (dto instanceof ComboDTO combo) {
            return createComboChart(combo);
        } else {
            throw new IllegalArgumentException("Unknown DTO-type: " + dto.getClass());
        }
    }

    private Node createBarChart(BarDTO dto) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel(dto.xLabel);
        yAxis.setLabel(dto.yLabel);
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(dto.title);
        chart.setLegendVisible(false);
        chart.setCategoryGap(5);
        for (XYChart.Series<String, Number> xy : dto.data) {
            chart.getData().addAll(xy);
        }

        if (dto.scroll) {
            scrollPrepping(chart, xAxis);
            ScrollPane scrollPane = new ScrollPane(chart);
            scrollPane.setFitToHeight(true);
            scrollPane.setFitToWidth(false);
            return scrollPane;
        } else {
            xAxis.setTickLabelFont(Font.font("System", 10));
            return chart;
        }
    }

    private Node createLabel(LabelDTO dto) {
        Label lbl = new Label();
        lbl.setText(String.format("%-30s %10s", dto.title, dto.val));
        return lbl;
    }

    private Node createPieChart(PieDTO dto) {
        PieChart chart = new PieChart();
        chart.setTitle(dto.title);
        chart.setData(dto.data);
        chart.setLegendVisible(false);
        return chart;
    }

    private Node createLineChart(LineDTO dto) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel(dto.xLabel);
        yAxis.setLabel(dto.yLabel);
        LineChart<String, Number> chart = new LineChart<>(xAxis,yAxis);
        chart.setCreateSymbols(false);
        chart.setTitle(dto.title);
        chart.setLegendVisible(false);
        xAxis.setTickLabelFont(Font.font("System", 10));
        for (XYChart.Series<String, Number> xy : dto.data) {
            chart.getData().addAll(xy);
        }

        if (dto.scroll) {
            scrollPrepping(chart, xAxis);
            ScrollPane scrollPane = new ScrollPane(chart);
            scrollPane.setFitToHeight(true);
            scrollPane.setFitToWidth(false);
            return scrollPane;
        } else {
            return chart;
        }
    }

    private Node createComboChart(ComboDTO dto) {
        return new ComboChart(dto);
    }

    private Node createAreaChart(AreaDTO dto) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel(dto.xLabel);
        yAxis.setLabel(dto.yLabel);
        AreaChart<String, Number> chart = new AreaChart<>(xAxis,yAxis);
        chart.setCreateSymbols(false);
        chart.setTitle(dto.title);
        chart.setLegendVisible(false);
        xAxis.setTickLabelFont(Font.font("System", 10));
        for (XYChart.Series<String, Number> xy : dto.data) {
            chart.getData().addAll(xy);
        }
        return chart;
    }

    private void scrollPrepping(XYChart<String, Number> chart, CategoryAxis xAxis) {
        chart.setMinWidth(2500);
        chart.getXAxis().setTickLabelsVisible(false);

        Label titleLabel = (Label) chart.lookup(".chart-title");
        if (titleLabel != null) {
            titleLabel.setAlignment(Pos.CENTER_LEFT);
            titleLabel.setMaxWidth(Double.MAX_VALUE);
            titleLabel.setTranslateX(350);
        }

        Label xAxisLabel = (Label) xAxis.lookup(".axis-label");
        if (xAxisLabel != null) {
            xAxisLabel.setAlignment(Pos.CENTER_LEFT);
            xAxisLabel.setMaxWidth(Double.MAX_VALUE);
            xAxisLabel.setTranslateX(350);
        }
    }

}
