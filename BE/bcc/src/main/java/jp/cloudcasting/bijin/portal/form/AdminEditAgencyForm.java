package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.AgencyDto;
import lombok.*;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * 代理店編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class AdminEditAgencyForm extends RecordForm<Agency, AgencyDto> {
	
    public AdminEditAgencyForm() {
        super(Agency.class, AgencyDto.class);
    }

    public AdminEditAgencyForm(Agency src) {
        this();

        id = src.getId();
        agencyName = src.getAgencyName();
        agencyKana = src.getAgencyKana();
        deleteFlag = src.getDeleteFlag();
        version = src.getVersion();
        type = src.getType();
        password = src.getPassword();
        email = src.getEmail();
        createCastListFlg = src.getCreateCastListFlg();
        castListImg = src.getCastListImg();
        displayCastPanelFlg = src.getDisplayCastPanelFlg();
        castPanelImg = src.getCastPanelImg();
        description = src.getDescription();
        clientLogoImg = src.getClientLogoImg();
        catchPhrase = src.getCatchPhrase();
        aboutLede = src.getAboutLede();
        clientAboutImg1 = src.getClientAboutImg1();
        clientAboutImg2 = src.getClientAboutImg2();
        linkedProductionCode = src.getLinkedProductionCode();
        authorityLevel = src.getAuthorityLevel();
        clientBackgroundImg = src.getClientBackgroundImg();
        clientRegistrationScreenFlg = src.getClientRegistrationScreenFlg();
        tagId = src.getTagId();
    }
    
    private Long id;
        
	@NotEmpty
	@Length(max = Constants.Agency.AGENCY_NAME_MAX_LENGTH)
	private String agencyName;
	
	@NotEmpty
	@Length(max = Constants.Agency.AGENCY_KANA_MAX_LENGTH)
	private String agencyKana;
    
	private boolean deleteFlag;

    private String password;
    
    private String email;
    
    private Long version;
    
    private Byte type;
    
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

    private byte clientRegistrationScreenFlg;

    private Integer tagId;

    private Byte testFlg;
}