package jp.cloudcasting.bijin.portal.form;

import lombok.Data;
import lombok.ToString;

/**
 * 案件登録フォーム
 */
@Data
@ToString
public class ProtectorForm {
    
    private long modelId;

    private String protectorName;
    
    private String protectorEmail;
    
    private String protectorTel;
    
    private String protectorAddress;
    
}
