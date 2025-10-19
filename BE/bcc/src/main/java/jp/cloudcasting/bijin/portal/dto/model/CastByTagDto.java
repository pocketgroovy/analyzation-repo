package jp.cloudcasting.bijin.portal.dto.model;

import jp.cloudcasting.bijin.common.entity.CastByTag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@AllArgsConstructor
@ToString
public class CastByTagDto {

    private long userId;
    private String name;
    private String profileCode;
    private String bmsImageHash1;
    private String catchCopy;
 
    public CastByTagDto(CastByTag castByTag) {
        this(
            castByTag.getUserId(),
            castByTag.getName(),
            castByTag.getProfileCode(),
            changeUrlImageToIcon(castByTag.getBmsImageHash1()),
            castByTag.getCatchCopy()
        );
    }

    private static String changeUrlImageToIcon(String url) {

        if(url != null && url.indexOf("/model/") >= 0 && url.indexOf("smallImage") < 0){
            String[] arrUrl = url.split("/");
            String urlToIcon = "";
            for(int i = 0; i < arrUrl.length ; i++){
                if(i == arrUrl.length - 1){
                    urlToIcon += "smallImage/" +  arrUrl[i];
                } else {
                    urlToIcon += arrUrl[i] + '/';
                }
            }
            return urlToIcon;
        }
        return url;
    }

}


