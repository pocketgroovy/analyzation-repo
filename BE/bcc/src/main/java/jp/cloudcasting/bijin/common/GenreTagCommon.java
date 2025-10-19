package jp.cloudcasting.bijin.common;

import jp.cloudcasting.bijin.portal.dto.GenretagDto;

import java.util.List;

public class GenreTagCommon {
    /**
     * HBLAB 20210416 get black list tag
     * @param genretags
     * @return
     */
    public static String getBlacklistTagByDisplayAreaCastManagement(List<GenretagDto> genretags){
        StringBuilder genreTag = new StringBuilder();
        if (genretags != null) {

            for (GenretagDto genretagDto : genretags) {
                if (genretagDto.getDisplayAreaCastManagement() != null &&
                        genretagDto.getDisplayAreaCastManagement() != 0 &&
                        genretagDto.getNegativeFlag() != null &&
                        genretagDto.getNegativeFlag() == 1
                ) {
                    genreTag.append(genreTag.length() == 0 ? genretagDto.getName() : " , " + genretagDto.getName());
                }
            }
        }
        return genreTag.toString();
    }
}
