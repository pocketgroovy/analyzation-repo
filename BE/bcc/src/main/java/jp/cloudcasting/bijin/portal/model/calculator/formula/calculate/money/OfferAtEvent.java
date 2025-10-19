package jp.cloudcasting.bijin.portal.model.calculator.formula.calculate.money;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class OfferAtEvent implements IMethodOfCalculating {
    private int estimatedSalaryBelow;
    private int estimatedSalaryAbove;
    private double constraintTimeFactor;
    private int travelExpenseFactor;
    private int amountOfTravelExpense;
    private double mediaAttractionFactor;
    private double useImageToPromoteEventFactor;

    @Override
    public Double calculateRemunerationBelow() {
        Double salary =
                this.estimatedSalaryBelow + (this.estimatedSalaryBelow * this.constraintTimeFactor) +
                        (this.amountOfTravelExpense * this.travelExpenseFactor) +
                        (this.estimatedSalaryBelow * this.mediaAttractionFactor) +
                        (this.estimatedSalaryBelow * this.useImageToPromoteEventFactor);
        return salary;
    }

    @Override
    public Double calculateRemunerationAbove() {
        Double salary =
                this.estimatedSalaryAbove + (this.estimatedSalaryAbove * this.constraintTimeFactor) +
                        (this.amountOfTravelExpense * this.travelExpenseFactor) +
                        (this.estimatedSalaryAbove * this.mediaAttractionFactor) +
                        (this.estimatedSalaryAbove * this.useImageToPromoteEventFactor);
        return salary;
    }
}
