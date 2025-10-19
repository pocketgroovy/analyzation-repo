package jp.cloudcasting.bijin.portal.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.text.SimpleDateFormat;

@Data
@AllArgsConstructor
@ToString
public class RecommendCastDto {

	private long userId;
	private String name;
	private String profileCode;
	private String bmsImageHash1;
	private String catchCopy;
	private String gender;
	private int age;
	private short height;
	private Byte currentPrefecturesId;

	public RecommendCastDto(long userId, String name, String profileCode, String bmsImageHash1, String catchCopy, String gender, Date birthdate, short height, Byte currentPrefecturesId) {
		this.userId = userId;
		this.name = name;
		this.profileCode = profileCode;
		this.bmsImageHash1 = bmsImageHash1;
		this.catchCopy = catchCopy;
		this.gender = gender;
		this.age = calcAge(birthdate != null ? birthdate : new Date(), new Date());
		this.height = height;
		this.currentPrefecturesId = currentPrefecturesId;
	}

	public static int calcAge(Date birthday, Date now) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		return (Integer.parseInt(sdf.format(now)) - Integer.parseInt(sdf.format(birthday))) / 10000;
	}
}
