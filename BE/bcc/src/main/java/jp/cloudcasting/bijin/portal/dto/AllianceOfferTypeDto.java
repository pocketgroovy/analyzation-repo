package jp.cloudcasting.bijin.portal.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import jp.cloudcasting.bijin.common.entity.AllianceHasOfferType;


@Data
@AllArgsConstructor
@ToString
public class AllianceOfferTypeDto {

    private Long id;
    private String name;
    private String subdomain;
    private int hasOfferType;


    public AllianceOfferTypeDto (AllianceHasOfferType entity) {
        this(
            entity.getId(),
            entity.getName(),
            entity.getSubdomain(),
            entity.getHasOfferType()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubdomain() {
        return subdomain;
    }

    public void setSubdomain(String subdomain) {
        this.subdomain = subdomain;
    }

    public int getHasOfferType() {
        return hasOfferType;
    }

    public void setHasOfferType(int hasOfferType) {
        this.hasOfferType = hasOfferType;
    }
}
