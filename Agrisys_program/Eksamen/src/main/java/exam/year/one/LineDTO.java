/* Johannes */
package exam.year.one;

import javafx.scene.chart.XYChart;

import java.util.ArrayList;

public class LineDTO implements DataTransferObject {
    public ArrayList<XYChart.Series<String, Number>> data;
    public String title;
    public Boolean enabled;
    public String xLabel;
    public String yLabel;
    public boolean scroll;

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
