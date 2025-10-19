package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.Client;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;
import java.util.Date;

@Data
@AllArgsConstructor
@ToString
public class OrganizerCsvDto {
    private String name;
    private String agencyCode;
    private String email;
    private Date created;
    private int castsApplicationCount;
    private int castsDesignationCount;
    private int castsEstablishmentOfferCount;
    private int castsMonthlyEstablishmentOfferCount;
    private Timestamp lastLogin;

    public OrganizerCsvDto(Client organizer) {
        this(
                organizer.getUser().getName(),
                organizer.getAgencyCode(),
                organizer.getUser().getEmail(),
                organizer.getUser().getCreated(),
                organizer.getOrganizerManageCount() != null ? organizer.getOrganizerManageCount().getCastsApplicationCount() : 0,
                organizer.getOrganizerManageCount() != null ? organizer.getOrganizerManageCount().getCastsDesignationCount() : 0,
                organizer.getOrganizerManageCount() != null ? organizer.getOrganizerManageCount().getCastsApplicationEstablishmentCount() + organizer.getOrganizerManageCount().getCastsDesignationEstablishmentCount() : 0,
                organizer.getOrganizerManageCount() != null ? organizer.getOrganizerManageCount().getCastsMonthlyApplicationEstablishmentCount() + organizer.getOrganizerManageCount().getCastsMonthlyDesignationEstablishmentCount() : 0,
                organizer.getUser().getLastLogin()
        );
    }
}
