package jp.cloudcasting.bijin.portal.form;

import jp.cloudcasting.bijin.common.entity.Genretag;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.dto.GenretagDto;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotEmpty;

import java.sql.Timestamp;


/**
 * メッセージ登録フォーム
 */
@Setter
@Getter
@ToString
@EqualsAndHashCode(callSuper = true)
public class CreateGenretagForm extends RecordForm<Genretag, GenretagDto> {
	    public CreateGenretagForm() {
	        super(Genretag.class, GenretagDto.class);
	    }

	@NotEmpty
	@Length(max = Constants.Genretag.GENRETAG_NAME_MAX_LENGTH)
    private String name;

	private String mainImg;

	private Integer displayAreaPublic=0;
	private Integer displayAreaCastManagement=0;
	private Integer displayAreaCandidateList=0;
	private Integer displayAreaSearch=0;

	private Byte negativeFlag;

	private Long userId;

	private Timestamp regdate=new Timestamp(System.currentTimeMillis());
}
