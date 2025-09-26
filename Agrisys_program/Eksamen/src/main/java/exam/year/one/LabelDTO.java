/* Johannes */
package exam.year.one;

public class LabelDTO implements DataTransferObject {
    public String title;
    public String val;
    public Boolean enabled;

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
