package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Alliance;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.AllianceDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;

@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminCreateAllianceForm extends RecordForm<Alliance, AllianceDto> {
    public AdminCreateAllianceForm() {
        super(Alliance.class, AllianceDto.class);
    }

    @Length(max = Constants.Alliance.NAME_MAX_LENGTH)
    private String name;

    @Length(max = Constants.Alliance.SUBDOMAIN_MAX_LENGTH)
    private String subdomain;

    private int status;
}