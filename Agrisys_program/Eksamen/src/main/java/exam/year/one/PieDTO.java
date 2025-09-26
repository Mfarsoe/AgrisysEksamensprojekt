/* Johannes */
package exam.year.one;

import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;

public class PieDTO implements DataTransferObject {
    public ObservableList<PieChart.Data> data;
    public String title;
    public Boolean enabled;

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
