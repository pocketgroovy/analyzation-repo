package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.crypto.Crypto;
import jp.cloudcasting.bijin.portal.util.ConvertDateFormatUtil;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@ToString
public class SubscriberCsvDto {
    private Long id;
    private Long jobId;
    private String profileCode;
    private String AgencyCode;
    private String imagePath;
    private byte subscriberStatus;
    private String nickname;
    private String tel;
    private String freeAnswer1;
    private String freeAnswer2;
    private String freeAnswer3;
    private String freeAnswer4;
    private String freeAnswer5;
    private String picture1;
    private String picture2;
    private String movie; //HBLAB 20210319 Add video label
    private Date registerDatetime;
    private Date workEndDatetime;
    private String remarks;
    private Integer appearanceFee;
    private Boolean increaseFlag;
    private Integer addFee;
    private Integer castServiceCommission;
    
    private Integer totalFee;

    private byte typeId;
    private Date operationStartDatetime;
    private Date operationEndDatetime;
    private String videoUrl;


    public SubscriberCsvDto(Long id, Long jobId, String profileCode, String AgencyCode, String imagePath, byte subscriberStatus, String nickname, String tel, String freeAnswer1, String freeAnswer2, String freeAnswer3, String freeAnswer4, String freeAnswer5, String picture1, String picture2, String movie, Date registerDatetime, Date workEndDatetime, String remarks, Integer appearanceFee, Byte increaseFlag, Integer addFee, Integer castServiceCommission, byte typeId, Date operationStartDatetime, Date operationEndDatetime, String videoUrl) {
        this(
                id,
                jobId,
                profileCode,
                AgencyCode,
                imagePath,
                subscriberStatus,
                nickname != null ? Crypto.decrypt(nickname) : "",
                tel != null ? Crypto.decrypt(tel) : "",
                freeAnswer1,
                freeAnswer2,
                freeAnswer3,
                freeAnswer4,
                freeAnswer5,
                picture1,
                picture2,
                movie, //HBLAB 20210319 Add video label
                registerDatetime,
                workEndDatetime,
                remarks,
                appearanceFee != null ? appearanceFee : 0,
                increaseFlag != null ? increaseFlag == 1 ? true : false : null,
                addFee != null ? addFee : 0,
                castServiceCommission != null ? castServiceCommission : 0,
                calcTotalFee(appearanceFee, increaseFlag, addFee),
                typeId,
                operationStartDatetime,
                operationEndDatetime,
                videoUrl
        );
    }
    
    private static Integer calcTotalFee(Integer appearanceFee, Byte increaseFlag, Integer addFee) {
        Integer totalFee = appearanceFee;
        if (totalFee != null && increaseFlag != null && addFee != null) {
            if (increaseFlag == 1) {
                totalFee += addFee;
            } else {
                totalFee -= addFee;
            }
        }
        return totalFee;
    }
}
