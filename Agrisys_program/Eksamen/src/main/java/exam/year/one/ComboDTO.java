/* Johannes */
package exam.year.one;

import javafx.scene.chart.XYChart;

import java.util.ArrayList;

public class ComboDTO implements DataTransferObject {
    public ArrayList<XYChart.Series<String, Number>> data;
    public ArrayList<String> comboNames;
    public String title;
    public Boolean enabled;
    public String xLabel;
    public String yLabel;
    public String comboText;
    public boolean bar;

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
