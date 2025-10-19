package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;

import jp.cloudcasting.bijin.common.entity.Genretag;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.ModelLight;
import jp.cloudcasting.bijin.common.enums.Prefecture;
import jp.cloudcasting.bijin.portal.Constants;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.sql.Date;

/**
 * 特集ページDTO
 */
@Data
@AllArgsConstructor
@ToString
public class FeatureCastDto {
    private long userId;
    private String name;
    private String profileCode;
    private String bmsImageHash1;
    private String currentPrefecture;
    private String currentPrefecureGroup;
	private String myAppeal;
	private String gender;
	private Date birthdate;

    public FeatureCastDto(Model model) {
        this(
        		model.getUserId(),
        		model.getUser().getName(),
        		model.getProfileCode(),
        		model.getBmsImageHash1(),
				Prefecture.getText(model.getCurrentPrefecturesId()),
        		getPrefectureGroup(model.getCurrentPrefecturesId()),
				model.getMyAppeal(),
				model.getGender(),
				model.getBirthdate()
        );
    }
    public FeatureCastDto(ModelLight model) {
        this(
        		model.getUserId(),
        		model.getName(),
        		model.getProfileCode(),
        		model.getBmsImageHash1(),
        		Prefecture.getText(model.getCurrentPrefecturesId()),
        		getPrefectureGroup(model.getCurrentPrefecturesId()),
				model.getMyAppeal(),
				model.getGender(),
				model.getBirthdate()
        );
    }
   
    private static String getPrefectureGroup(int currentPrefectureId){
    	
    	if( 1 == currentPrefectureId){
    		return Constants.Job.REGION_DETAIL[0]; //北海道
    	} else if( 2 <= currentPrefectureId && currentPrefectureId < 8){
    		return Constants.Job.REGION_DETAIL[1]; //東北
    	} else if( 8 <= currentPrefectureId && currentPrefectureId < 15){
    		return Constants.Job.REGION_DETAIL[2]; //関東
    	} else if( 15 <=  currentPrefectureId && currentPrefectureId< 24){
    		return Constants.Job.REGION_DETAIL[3]; //中部
    	} else if( 24 <= currentPrefectureId && currentPrefectureId < 31){
    		return Constants.Job.REGION_DETAIL[4];//関西
    	} else if( 31 <= currentPrefectureId && currentPrefectureId < 36){
    		return Constants.Job.REGION_DETAIL[5];//中国
    	} else if( 36 <= currentPrefectureId && currentPrefectureId < 40){
    		return Constants.Job.REGION_DETAIL[6];//四国
    	} else if( 40 <= currentPrefectureId && currentPrefectureId < 47){
    		return Constants.Job.REGION_DETAIL[7];//九州
    	}else if( 47 == currentPrefectureId){
    		return Constants.Job.REGION_DETAIL[8];//沖縄
    	} else {
    		return Constants.Job.REGION_DETAIL[9];//海外
    	}
    }
}