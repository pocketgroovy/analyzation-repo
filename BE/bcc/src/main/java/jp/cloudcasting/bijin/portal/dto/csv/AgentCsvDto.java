package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.Agency;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.sql.Timestamp;

/**
 * 代理店 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class AgentCsvDto {
    private Long id;
    private String AgencyName;
    private String AgencyKana;
    private String AgencyCode;
    private String email;
    private String password;
    private boolean deleteFlag;
    private Byte type;
    private Timestamp created;
    private long version;
    private int clientCount;
    private int modelCount;
    private int castsApplicationCount;
    private int castsDesignationCount;
    private int castsEstablishmentOfferCount;
    private int castsMonthlyEstablishmentOfferCount;
    private int clientsApplicationCount;
    private int clientsDesignationCount;
    private int clientsEstablishmentOfferCount;
    private int clientsMonthlyEstablishmentOfferCount;

    public AgentCsvDto(Agency agency) {
        this(
                agency.getId(),
                agency.getAgencyName(),
                agency.getAgencyKana(),
                agency.getAgencyCode(),
                agency.getEmail(),
                agency.getPassword(),
                agency.getDeleteFlag(),
                agency.getType(),
                agency.getCreated(),
                agency.getVersion(),
                agency.getClients() != null ? agency.getClients().size() : 0,
                agency.getModels() != null ? agency.getModels().size() : 0,
                agency.getAgentManageCount() != null ? agency.getAgentManageCount().getCastsApplicationCount() : 0,
                agency.getAgentManageCount() != null ? agency.getAgentManageCount().getCastsDesignationCount() : 0,
                agency.getAgentManageCount() != null ? agency.getAgentManageCount().getCastsApplicationEstablishmentCount() + agency.getAgentManageCount().getCastsDesignationEstablishmentCount() : 0,
                agency.getAgentManageCount() != null ? agency.getAgentManageCount().getCastsMonthlyApplicationEstablishmentCount() + agency.getAgentManageCount().getCastsMonthlyDesignationEstablishmentCount() : 0,
                agency.getAgentManageCount() != null ? agency.getAgentManageCount().getClientsRecruitmentCount() : 0,
                agency.getAgentManageCount() != null ? agency.getAgentManageCount().getClientsDesignationCount() : 0,
                agency.getAgentManageCount() != null ? agency.getAgentManageCount().getClientsRecruitmentEstablishmentCount() + agency.getAgentManageCount().getClientsDesignationEstablishmentCount() : 0,
                agency.getAgentManageCount() != null ? agency.getAgentManageCount().getClientsMonthlyRecruitmentEstablishmentCount() + agency.getAgentManageCount().getClientsMonthlyDesignationEstablishmentCount() : 0
        );
    }

}