package jp.cloudcasting.bijin.portal.model.calculator.object;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CastRank {
    private long id;
    private String rank;
    private double scores;
    private int estimatedSalaryBelow;
    private int estimatedSalaryAbove;
    private int travelExpense;
    private double useImageToPromoteEvent;
    private double follower;
}
