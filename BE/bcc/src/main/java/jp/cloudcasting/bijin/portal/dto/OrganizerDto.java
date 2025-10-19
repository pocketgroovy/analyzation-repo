package jp.cloudcasting.bijin.portal.dto;

import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

/**
 * オーガナイザー DTO
 */
@Data
@AllArgsConstructor
@ToString
public class OrganizerDto {
	private Long id;
    private String staffName;
    private String staffNameKana;
    private String staffDivision;
    private String staffPosition;
    private String url;
    private String tel;
    private String fax;
    private String zip;
    private Byte prefectureId;
    private String address1;
    private String address2;
    private Long version;
    private String name;
    private String kana;
    private String password;
    private String email;
    private Byte typeId;
    private Date lastLogin;
    private Byte userStatus;
    private String token;
    private Date created;
    private String agencyCode;
    private Long agencyId;
    private String agencyName;
    private String agencyKana;
    private long castCount;
    private long activeCastCount;
    private boolean displayCastFeeFlg;
    private int castFeeRatio;
    private boolean createCastListFlg;
    private String castListImg;
    private Integer industryGroup;
    private Integer industryType;
    private Integer materialInIndustry;
    private Byte testFlg;

    public OrganizerDto(Client client) {
    	this(
    			client.getUserId(),
        		client.getStaffName(),
        		client.getStaffNameKana(),
        		client.getStaffDivision(),
        		client.getStaffPosition(),
        		client.getUrl(),
        		client.getTel(),
        		client.getFax(),
        		client.getZip(),
        		client.getPrefectureId(),
        		client.getAddress1(),
        		client.getAddress2(),
        		client.getUser().getVersion(),
        		client.getUser().getName(),
        		client.getUser().getKana(),
        		client.getUser().getPassword(),
        		client.getUser().getEmail(),
        		client.getUser().getTypeId(),
        		client.getUser().getLastLogin(),
        		client.getUser().getUserStatus(),
        		client.getUser().getToken(),
        		client.getUser().getCreated(),
        		client.getAgencyCode(),
        		null,
        		null,
        		null,
                client.getModels() != null ? client.getModels().size() : 0,
        		countClient(client.getModels()),
        		client.getDisplayCastFeeFlg(),
        		client.getcastFeeRatio(),
        		client.getCreateCastListFlg(),
        		client.getCastListImg(),
                client.getIndustryGroup(),
                client.getIndustryType(),
                client.getMaterialInIndustry(),
                client.getTestFlg()
        );
    }

    private static long countClient(List<Model> model){
        long count = 0;
        for(Iterator<Model> iterator=model.iterator(); iterator.hasNext(); ){
            if(iterator.next().getUser().getUserStatus() == 1) count++;
        }
        return count;
    }
}