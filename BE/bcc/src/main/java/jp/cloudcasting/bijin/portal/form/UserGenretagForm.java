package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.ExtendWebsite;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.common.entity.Usergenretag;
import jp.cloudcasting.bijin.portal.dto.UsergenretagDto;
import lombok.*;

import java.util.List;

/**
 * キャスト編集フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class UserGenretagForm extends RecordForm<Usergenretag, UsergenretagDto> {
	    public UserGenretagForm() {
	        super(Usergenretag.class, UsergenretagDto.class);
	    }
	
	private long userId;
	
	private List<Long> tagId;
	
	private String agencyCode;

	private Long organizerId;
	
	private Model model;
	
	private String email;
	
	private String name;
	
	private Byte typeId;

	private String twitterName;
	
    private String youtubeChannelUrl;
    private Integer youtubeChannelRegisteredCount;
    private String tiktokUserId;
    private Integer tiktokFollowerCount;
	
	List<Long> castGenreList;
	List<ExtendWebsite> extendWebsite;
}
