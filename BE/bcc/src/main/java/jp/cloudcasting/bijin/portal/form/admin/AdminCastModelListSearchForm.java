package jp.cloudcasting.bijin.portal.form.admin;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AdminCastModelListSearchForm {
    private String searchValue;
    private short minHeight;
    private short maxHeight;
    private Boolean searchProfileCode;
    private Boolean searchAddress;
    private Boolean searchNickName;
    private Boolean searchLastName;
    private Boolean searchFirstName;
    private Boolean searchAffiliation;
    private Boolean searchSnsUsername;
    private Boolean searchTel;
    private Integer pageNumber;
    private Integer pageSize;
    private String order;
    private String sortColumn;
    private String genderValue;
    private Byte userStatus;
}
