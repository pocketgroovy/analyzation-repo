package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.ModelSimple;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * キャストCSV 参考報酬 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class CastCsvReferenceDto {
    private long userId;
    private String profileCode;
    private String name;
    private Date birthdate;
    private Short height;
    private Short weight;
    private Byte bust;
    private Byte waist;
    private Byte hip;
    private String shoeSize;
    private String performance;
    private String experience;
    private Integer twitterFollowerCount;
    private Integer instagramFollowerCount;
    private Byte avgEvaluation;
    private Integer averageResponseTime;
    private int designationEstablishmentCount;
    private String performanceReward;


    public CastCsvReferenceDto(ModelSimple model) {

        this(
                model.getUserId(),
                model.getProfileCode(),
                model.getUser().getName(),
                model.getBirthdate(),
                model.getHeight(),
                model.getWeight(),
                model.getBust(),
                model.getWaist(),
                model.getHip(),
                model.getShoeSize(),
                model.getPerformance(),
                model.getExperience(),
                model.getTwitterFollowerCount(),
                model.getInstagramFollowerCount(),
                model.getAvgEvaluation(),
                model.getAverageResponseTime(),
                model.getCastUseCount() != null ? model.getCastUseCount().getDesignationEstablishmentCount() : 0,
                model.getPerformanceReward()
        );
    }

}