package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.CandidateMemo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@ToString
public class CandidateMemoDto {
    private Long id;
    private Long subscriberId;
    private Long offerId;
    private String memo;
    private Date registerDatetime;
    private Date updateDatetime;

    public CandidateMemoDto(CandidateMemo candidateMemo) {
        this(candidateMemo.getId()
                , candidateMemo.getSubscriberId()
                , candidateMemo.getOfferId()
                , candidateMemo.getMemo()
                , candidateMemo.getRegisterDatetime()
                , candidateMemo.getUpdateDatetime());
    }
}
