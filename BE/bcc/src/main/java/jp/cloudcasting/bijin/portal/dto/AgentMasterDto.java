package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * Created by k-kato on 2017/04/17.
 */
@Data
@AllArgsConstructor
@ToString
public class AgentMasterDto {
    private AgencyDto agency;
    private UserDto organizer;

    public AgentMasterDto(Agency agency, User user){
        this.agency = (agency == null) ? null : new AgencyDto(agency);
        this.organizer = (user == null) ? null : new UserDto(user);
    }
}
