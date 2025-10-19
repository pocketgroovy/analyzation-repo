package jp.cloudcasting.bijin.portal.dto;

import lombok.Data;
import lombok.ToString;

/**
 * Created by t-iihara on 2017/10/27.
 */
@Data
@ToString
public class CalcAddFeeDto {

    private Long addFee;
    private Long subscriberId;

    public CalcAddFeeDto(Long addFee,Long subscriberId){
        this.addFee = addFee;
        this.subscriberId = subscriberId;
    }
}
