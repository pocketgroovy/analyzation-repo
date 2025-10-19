package jp.cloudcasting.bijin.portal.dto;

import lombok.*;

import java.util.List;

@Data
public class ModelSearchParamDto {
    private List<Byte> regionIdList;
    private Integer minAge;
    private Integer maxAge;
    private Integer minHeight;
    private Integer maxHeight;
    private Integer minInstagramFollower;
    private Integer maxInstagramFollower;
    private Integer minTwitterFollower;
    private Integer maxTwitterFollower;
    private Integer minTiktokFollower;
    private Integer maxTiktokFollower;
    private Integer minYoutubeFollower;
    private Integer maxYoutubeFollower;
    private List<String> genderList;
    private List<String> countryList;
    private List<Long> currentPrefectureList;
    private List<Long> bornPrefectureList;
    private String keyword;
    private Byte searchType;
    private List<Long> tags;
    private String sortColumn;
    private String order;
    private Long regectTag;
    private Boolean isYoutubeUrl;
    private List<String> occupationList;
    private List<String> performanceList;
    private Integer pageNumber;
    private Integer pageSize;
    private Integer belong;

    public ModelSearchParamDto() {
    }

    // use for /home/search
    public ModelSearchParamDto(List<Byte> regionIdList, Integer minAge, Integer maxAge, Integer minHeight, Integer maxHeight, Integer minInstagramFollower, Integer maxInstagramFollower, Integer minTwitterFollower, Integer maxTwitterFollower, Integer minTiktokFollower, Integer maxTiktokFollower, Integer minYoutubeFollower, Integer maxYoutubeFollower, List<String> genderList, List<String> countryList, List<Long> currentPrefectureList, List<Long> bornPrefectureList, String keyword, Byte searchType, List<Long> tags, String sortColumn, String order, Long regectTag, Integer pageNumber, Integer pageSize) {
        this.regionIdList = regionIdList;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
        this.minInstagramFollower = minInstagramFollower;
        this.maxInstagramFollower = maxInstagramFollower;
        this.minTwitterFollower = minTwitterFollower;
        this.maxTwitterFollower = maxTwitterFollower;
        this.minTiktokFollower = minTiktokFollower;
        this.maxTiktokFollower = maxTiktokFollower;
        this.minYoutubeFollower = minYoutubeFollower;
        this.maxYoutubeFollower = maxYoutubeFollower;
        this.genderList = genderList;
        this.countryList = countryList;
        this.currentPrefectureList = currentPrefectureList;
        this.bornPrefectureList = bornPrefectureList;
        this.keyword = keyword;
        this.searchType = searchType;
        this.tags = tags;
        this.sortColumn = sortColumn;
        this.order = order;
        this.regectTag = regectTag;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    // use for /cast/search

    public ModelSearchParamDto(Integer minAge, Integer maxAge, Integer minHeight, Integer maxHeight, Integer minInstagramFollower, Integer maxInstagramFollower, Integer minTwitterFollower, Integer maxTwitterFollower, Integer minTiktokFollower, Integer maxTiktokFollower, Integer minYoutubeFollower, Integer maxYoutubeFollower, List<String> genderList, List<String> countryList, List<Long> currentPrefectureList, List<Long> bornPrefectureList, String keyword, Byte searchType, List<Long> tags, String sortColumn, String order, Boolean isYoutubeUrl, List<String> occupationList, List<String> performanceList, Integer pageNumber, Integer pageSize, Integer belong) {
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
        this.minInstagramFollower = minInstagramFollower;
        this.maxInstagramFollower = maxInstagramFollower;
        this.minTwitterFollower = minTwitterFollower;
        this.maxTwitterFollower = maxTwitterFollower;
        this.minTiktokFollower = minTiktokFollower;
        this.maxTiktokFollower = maxTiktokFollower;
        this.minYoutubeFollower = minYoutubeFollower;
        this.maxYoutubeFollower = maxYoutubeFollower;
        this.genderList = genderList;
        this.countryList = countryList;
        this.currentPrefectureList = currentPrefectureList;
        this.bornPrefectureList = bornPrefectureList;
        this.keyword = keyword;
        this.searchType = searchType;
        this.tags = tags;
        this.sortColumn = sortColumn;
        this.order = order;
        this.isYoutubeUrl = isYoutubeUrl;
        this.occupationList = occupationList;
        this.performanceList = performanceList;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.belong = belong;
    }
}
