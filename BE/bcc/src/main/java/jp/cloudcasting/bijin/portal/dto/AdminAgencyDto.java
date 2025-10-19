package jp.cloudcasting.bijin.portal.dto;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Setter;
import lombok.ToString;

/**
 * 代理店 DTO
 */
@Data
@AllArgsConstructor
@ToString
public class AdminAgencyDto {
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
    private Integer clientCount;
    private Integer modelCount;
    private Integer activeModelCount;
    private boolean createCastListFlg;
    private String castListImg;
    private boolean displayCastPanelFlg;
    private String castPanelImg;
    private String description;
    private String clientLogoImg;
    private String catchPhrase;
    private String aboutLede;
    private String clientAboutImg1;
    private String clientAboutImg2;
    private String linkedProductionCode;
    private byte authorityLevel;
    private String clientBackgroundImg;
    private Long userId;
    private byte clientRegistrationScreenFlg;
    private Integer tagId;
    @Setter
    private List<Integer> currentTagIds;
    private Byte testFlg;

    public AdminAgencyDto(Agency agency) {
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
        		agency.getClients().size(),
                agency.getModels().size(),
        		countModel(agency.getModels()),
        		agency.getCreateCastListFlg(),
        		agency.getCastListImg(),
                agency.getDisplayCastPanelFlg(),
                agency.getCastPanelImg(),
                agency.getDescription(),
                agency.getClientLogoImg(),
                agency.getCatchPhrase(),
                agency.getAboutLede(),
                agency.getClientAboutImg1(),
                agency.getClientAboutImg2(),
                agency.getLinkedProductionCode(),
                agency.getAuthorityLevel(),
                agency.getClientBackgroundImg(),
                agency.getUserId(),
                agency.getClientRegistrationScreenFlg(),
                agency.getTagId(),
                new ArrayList<Integer>(),
                null
        );
    }

    private static Integer countModel(Set<Model> model){
        Integer count = 0;
        for(Iterator<Model> iterator=model.iterator(); iterator.hasNext(); ){
            if(iterator.next().getUser().getUserStatus() == 1) count++;
        }
        return count;
    }

    private static Integer countClient(Set<Client> client){
        Integer count = 0;
        for(Iterator<Client> iterator=client.iterator(); iterator.hasNext(); ){
            if(iterator.next().getUser().getUserStatus() == 1) count++;
        }
        return count;
    }

}