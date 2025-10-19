package jp.cloudcasting.bijin.portal.model.calculator.object;

public class OptionUseImagePromoteEvent extends CalculatorComponent {
    private boolean isChoose;

    public OptionUseImagePromoteEvent(int id, String name, double value, boolean isChoose) {
        super(id, name, value);
        this.isChoose = isChoose;
    }

    public boolean isChoose() {
        return isChoose;
    }
}
