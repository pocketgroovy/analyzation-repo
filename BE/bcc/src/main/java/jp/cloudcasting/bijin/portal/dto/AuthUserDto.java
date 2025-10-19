package jp.cloudcasting.bijin.portal.dto;

import java.io.Serializable;
import java.util.Objects;

import jp.cloudcasting.bijin.common.entity.UserForLogin;
import lombok.Value;
import jp.cloudcasting.bijin.common.entity.Agency;
import jp.cloudcasting.bijin.common.entity.AllianceCustomCommon;
import jp.cloudcasting.bijin.portal.EnterpriseConstants;
import org.apache.commons.lang3.StringUtils;

@Value
public class AuthUserDto implements Serializable{
    UserForLogin user;
    Agency agency;
    boolean superUser;
    boolean manageUser;
    Integer adminRole;
    String subdomain;
    AllianceCustomCommon allianceCustomCommon;

    public AuthUserDto(UserForLogin user, Integer adminRole) {
        this.user = user;
        this.agency = null;
        this.superUser = false;
        this.manageUser = false;
        this.adminRole = adminRole;
        this.subdomain = "";
        this.allianceCustomCommon = null;
    }

    public AuthUserDto(UserForLogin user) {
        this.user = user;
        this.agency = null;
        this.superUser = false;
        this.manageUser = false;
        this.adminRole = null;
        this.subdomain = "";
        this.allianceCustomCommon = null;
    }

    // Alliance
    public AuthUserDto(UserForLogin user, String subdomain, AllianceCustomCommon allianceCustomCommon) {
        this.user = user;
        this.agency = null;
        this.superUser = false;
        this.manageUser = false;
        this.adminRole = null;
        this.subdomain = subdomain;
        this.allianceCustomCommon = allianceCustomCommon;
    }

    public AuthUserDto(Agency agency){
        this.user = new UserForLogin(agency.getAgencyName(), null, agency.getEmail(), (byte)3, (byte)1);
        this.agency = agency;
        this.superUser = false;
        this.manageUser = false;
        this.adminRole = null;
        this.subdomain = "";
        this.allianceCustomCommon = null;
    }
    
    public AuthUserDto(Agency agency, UserForLogin user){
        this.user = user;
        this.agency = agency;
        this.superUser = false;
        this.manageUser = false;
        this.adminRole = null;
        this.subdomain = "";
        this.allianceCustomCommon = null;
    }

    public boolean isProduction() {
        // 3がプロダクション 8がagency
        if (Objects.nonNull(this.user)) {
            return this.user.getTypeId() == (byte)3;
        } else {
            return false;
        }
    }

    public boolean isAgency() {
        if (Objects.nonNull(this.user)) {
            return this.user.getTypeId() == (byte)8;
        } else {
            return false;
        }
    }

    public boolean isAlliance() {
        return StringUtils.isNotEmpty(this.subdomain);
    }

    public boolean isLowAgency() {
        return (this.isAgency() && this.agency.getAuthorityLevel() == EnterpriseConstants.Agency.AUTHORITY_LOW);
    }

    public boolean isHighAgency() {
        return (this.isAgency() && this.agency.getAuthorityLevel() == EnterpriseConstants.Agency.AUTHORITY_HIGH);
    }


}
