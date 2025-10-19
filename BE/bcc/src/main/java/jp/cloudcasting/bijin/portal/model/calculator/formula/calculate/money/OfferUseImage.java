package jp.cloudcasting.bijin.portal.model.calculator.formula.calculate.money;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class OfferUseImage implements IMethodOfCalculating {
    private int estimatedSalaryBelow;
    private int estimatedSalaryAbove;
    private double constraintTimeUseImageFactor;
    private double monopolisticCompetitionFactor;
    private double scopeOfUseFactor;
    private double operatingTimeFactor;

    @Override
    public Double calculateRemunerationBelow() {
        Double salary =
                (this.estimatedSalaryBelow * this.constraintTimeUseImageFactor * this.monopolisticCompetitionFactor) -
                        (this.estimatedSalaryBelow * this.constraintTimeUseImageFactor * this.monopolisticCompetitionFactor * this.scopeOfUseFactor) +
                        (this.estimatedSalaryBelow * this.operatingTimeFactor);
        return salary;
    }

    @Override
    public Double calculateRemunerationAbove() {
        Double salary =
                (this.estimatedSalaryAbove * this.constraintTimeUseImageFactor * this.monopolisticCompetitionFactor) -
                        (this.estimatedSalaryAbove * this.constraintTimeUseImageFactor * this.monopolisticCompetitionFactor * this.scopeOfUseFactor) +
                        (this.estimatedSalaryAbove * this.operatingTimeFactor);
        return salary;
    }
}
