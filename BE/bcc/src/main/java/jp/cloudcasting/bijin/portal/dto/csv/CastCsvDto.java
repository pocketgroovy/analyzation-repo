package jp.cloudcasting.bijin.portal.dto.csv;

import jp.cloudcasting.bijin.common.entity.ModelCsv;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.Objects;

/**
 * キャストCSV DTO
 */
@Data
@AllArgsConstructor
@ToString
public class CastCsvDto {

    private static final String URL_TWITTER = "https://x.com/";
    private static final String URL_INSTAGRAM = "https://www.instagram.com/";
    private static final String URL_TIKTOK = "https://www.tiktok.com/@";

    private String profileCode;
    private String agencyCode;
    private String name;
    private String email;
    private String lastName;
    private String firstName;
    private String lastNameKana;
    private String firstNameKana;
    private Date birthdate;
    private String gender;
    private String zip;
    private Byte currentPrefecturesId;
    private String address1;
    private String address2;
    private Byte prefectureId;
    private String tel;
    private String occupation;
    private String occupationDetail;
    private String hasMarriage;
    private String hasChild;
    private Short height;
    private Short weight;
    private Byte bust;
    private Byte waist;
    private Byte hip;
    private String shoeSize;
    private String performance;
    private String experience;
    private String productionAffiliation;
    private String youtubeUrl;
    private String twitterAffiliation;
    private String twitterAccountUrl;
    private String twitterFollowerCount;
    private String instagramAffiliation;
    private String instagramAccountUrl;
    private Integer instagramFollowerCount;
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokAccountUrl;
    private Integer tiktokFollowerCount;
    private String blogUrl;
    private String lineAffiliation;
    private Byte averageEvaluation;
    private Integer averageResponseTime;
    private Timestamp created;
    private Timestamp lastLogin;
    private String isOpenProfile;
    private Integer applicationCount;
    private Integer designationCount;
    private Integer applicationEstablishmentCount;
    private Integer designationEstablishmentCount;
    private String myAppeal;
    private String catchCopy;
    private String priority;
    private String websiteTitleFirst;
    private String websiteUrlFirst;
    private String websiteFollowerCountFirst;
    private String websiteTitleSecond;
    private String websiteUrlSecond;
    private String websiteFollowerCountSecond;
    private String websiteTitleThird;
    private String websiteUrlThird;
    private String websiteFollowerCountThird;
    private String websiteTitleFourth;
    private String websiteUrlFourth;
    private String websiteFollowerCountFourth;
    private String websiteTitleFifth;
    private String websiteUrlFifth;
    private String websiteFollowerCountFifth;
    private String userMemo;
    private Boolean mailMagazine;


    public CastCsvDto(ModelCsv model) {

             this(
                     model.getProfileCode(),
                     model.getAgencyCode() != null ? model.getAgencyCode() : "",
                     model.getName(),
                     model.getEmail(),
                     model.getLastName(),
                     model.getFirstName(),
                     model.getLastNameKana(),
                     model.getFirstNameKana(),
                     model.getBirthdate(),
                     model.getGender(),
                     model.getZip(),
                     model.getCurrentPrefecturesId(),
                     model.getAddress1() != null ? model.getAddress1() : "",
                     model.getAddress2() != null ? model.getAddress2() : "",
                     model.getPrefectureId(),
                     model.getTel(),
                     model.getOccupation(),
                     model.getOccupationDetail() != null ? model.getOccupationDetail() : "",
                     convertBoolean(model.getHasMarriage()),
                     convertBoolean(model.getHasChild()),
                     model.getHeight(),
                     model.getWeight(),
                     model.getBust(),
                     model.getWaist(),
                     model.getHip(),
                     model.getShoeSize(),
                     model.getPerformance(),
                     model.getExperience(),
                     convertBoolean(model.getProductionAffiliation()),
                     model.getYoutubeUrl(),
                     model.getTwitterAccessToken() != null ? convertBoolean(true) : convertBoolean(false),
                     model.getTwitterAccountName() != null ? URL_TWITTER + model.getTwitterAccountName() : "",
                     model.getTwitterFollowerCount() != null ? Integer.toString(model.getTwitterFollowerCount()) : "",
                     model.getInstagramAccountName() != null ? convertBoolean(true) : convertBoolean(false),
                     model.getInstagramAccount() != null ? URL_INSTAGRAM + model.getInstagramAccount() : "",
                     model.getInstagramFollowerCount(),
                     model.getYoutubeChannelUrl(),
                     model.getYoutubeChannelRegisteredCount(),
                     model.getTiktokUserId() != null ? URL_TIKTOK + model.getTiktokUserId() : "",
                     model.getTiktokFollowerCount(),
                     model.getBlogUrl(),
                     model.getLineAccessToken() != null ? convertBoolean(true) : convertBoolean(false),
                     model.getAverageEvaluation(),
                     model.getAverageResponseTime(),
                     model.getCreated(),
                     model.getLastLogin(),
                     model.getIsOpenProfile() == 1 ? convertBoolean(true) : convertBoolean(false),
            		 model.getApplicationCount() != null ? model.getApplicationCount() : 0,
            		 model.getDesignationCount() != null ? model.getDesignationCount() : 0,
            		 model.getApplicationEstablishmentCount() != null ? model.getApplicationEstablishmentCount() : 0,
            		 model.getDesignationEstablishmentCount() != null ? model.getDesignationEstablishmentCount() : 0,
            		 model.getMyAppeal(),
            		 model.getCatchCopy() != null ? model.getCatchCopy() : "",
                     setPriorityLevel(model.getPriority()),
                     StringUtils.isBlank(model.getWebsiteTitleList()) ? "" : getExtendWebsiteComponent(model.getWebsiteTitleList(), 0),
                     StringUtils.isBlank(model.getWebsiteUrlList()) ? "" : getExtendWebsiteComponent(model.getWebsiteUrlList(), 0),
                     StringUtils.isBlank(model.getWebsiteFollowerCountList()) ? "" : getExtendWebsiteComponent(model.getWebsiteFollowerCountList(), 0),
                     StringUtils.isBlank(model.getWebsiteTitleList()) ? "" : getExtendWebsiteComponent(model.getWebsiteTitleList(), 1),
                     StringUtils.isBlank(model.getWebsiteUrlList()) ? "" : getExtendWebsiteComponent(model.getWebsiteUrlList(), 1),
                     StringUtils.isBlank(model.getWebsiteFollowerCountList()) ? "" : getExtendWebsiteComponent(model.getWebsiteFollowerCountList(), 1),
                     StringUtils.isBlank(model.getWebsiteTitleList()) ? "" : getExtendWebsiteComponent(model.getWebsiteTitleList(), 2),
                     StringUtils.isBlank(model.getWebsiteUrlList()) ? "" : getExtendWebsiteComponent(model.getWebsiteUrlList(), 2),
                     StringUtils.isBlank(model.getWebsiteFollowerCountList()) ? "" : getExtendWebsiteComponent(model.getWebsiteFollowerCountList(), 2),
                     StringUtils.isBlank(model.getWebsiteTitleList()) ? "" : getExtendWebsiteComponent(model.getWebsiteTitleList(), 3),
                     StringUtils.isBlank(model.getWebsiteUrlList()) ? "" : getExtendWebsiteComponent(model.getWebsiteUrlList(), 3),
                     StringUtils.isBlank(model.getWebsiteFollowerCountList()) ? "" : getExtendWebsiteComponent(model.getWebsiteFollowerCountList(), 3),
                     StringUtils.isBlank(model.getWebsiteTitleList()) ? "" : getExtendWebsiteComponent(model.getWebsiteTitleList(), 4),
                     StringUtils.isBlank(model.getWebsiteUrlList()) ? "" : getExtendWebsiteComponent(model.getWebsiteUrlList(), 4),
                     StringUtils.isBlank(model.getWebsiteFollowerCountList()) ? "" : getExtendWebsiteComponent(model.getWebsiteFollowerCountList(), 4),
                     model.getUserMemo(),
                     model.getMailMagazine()
             );
    }

    public static String convertBoolean(Boolean check){
        if(check != null && check == true){
            return "あり";
        }else{
            return "なし";
        }
    }

    /**
     * 表示優先度
     */
    private static String setPriorityLevel(byte priority) {
        if (priority == (byte)4) {
            return "S";
        } else if (priority == (byte)3) {
            return "A";
        } else if (priority == (byte)2) {
            return "B";
        } else if (priority == (byte)1) {
            return "C";
        } else {
            return "";
        }
    }

    private static String getExtendWebsiteComponent(String extendWebsiteComponent, int index) {
        String[] ewComponentArray = extendWebsiteComponent.split(",");
        if (ewComponentArray.length - 1 >= index) {
            return ewComponentArray[index];
        }
        return "";
    }
}