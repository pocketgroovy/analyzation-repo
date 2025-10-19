package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.CandidateMemo;
import jp.cloudcasting.bijin.portal.dto.CandidateMemoDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.util.Date;

@Getter
@Setter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateMemoFrom extends RecordForm<CandidateMemo, CandidateMemoDto>{
    public CreateMemoFrom() {
        super(CandidateMemo.class, CandidateMemoDto.class);
    }

    private Long id;
    private Long subscriberId;
    private Long offerId;

    @Length(max = 500)
    private String memo;

    private Date registerDatetime;
    private Date updateDatetime;
}
