package jp.cloudcasting.bijin.portal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

import jp.cloudcasting.bijin.common.entity.ClientHeaderInfo;

/**
 * クライアント ヘッダー用情報
 * DTO
 */
@Data
@AllArgsConstructor
@ToString
public class ClientHeaderInfoDto {

    private long id;
    private String token;
    private String name;
    private String url;
    private byte userStatus;
    private String icon;
    private String email;
    private String companyName;

    public ClientHeaderInfoDto(ClientHeaderInfo client) {
        this.id = client.getId();
        this.token = client.getToken();
        this.name = client.getName();
        this.url = client.getUrl();
        this.userStatus = client.getUserStatus();
        this.icon = client.getIcon();
        this.email = client.getEmail();
        this.companyName = this.getCompanyName(client.getName(), client.getUsageCorporateAbbreviation(), client.getCorporateAbbreviation());
    }

    private String getCompanyName(String name, byte usageCorporateAbbreviation, String corporateAbbreviation) {

        if (usageCorporateAbbreviation == (byte)1) {
            return corporateAbbreviation + name;
        }

        if (usageCorporateAbbreviation == (byte)2) {
            return name + corporateAbbreviation;
        }

        return name;        
    }
    				
 }
