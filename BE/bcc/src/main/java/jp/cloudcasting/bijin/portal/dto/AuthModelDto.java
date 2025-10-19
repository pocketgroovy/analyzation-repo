package jp.cloudcasting.bijin.portal.dto;

import jp.cloudcasting.bijin.common.entity.Client;
import jp.cloudcasting.bijin.common.entity.Model;
import jp.cloudcasting.bijin.portal.Constants;
import jp.cloudcasting.bijin.portal.service.DatabaseService;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.apache.commons.lang3.StringUtils;

@Data
@AllArgsConstructor
public class AuthModelDto implements Serializable{
	private String email;
	private String profileCode;
	private byte passLevel;
	private String lastname;
	private String firstname;
	private String nickname;
	private Byte age;
	private String tel;
	private String zipcode;
	private String address;
	private int height;
	private String imagePath;
	private Long userId;
	private ModelItemsCountDto itemCount;
	private String agencyCode; //production所属の場合
	private boolean displayCastFeeFlg;
	private int castFeeRatio;
	private boolean inProduction;
	private Long productionId;
	private Byte currentPrefecturesId;


	public AuthModelDto(Model model) {
		this(
				//TODO
				model.getUser().getEmail(),
				model.getProfileCode(),
				(byte)2,
				model.getLastName(),
				model.getFirstName(),
				model.getUser().getName(),
				model.getBirthdate() != null ? (byte)calcAge(model.getBirthdate(),new Date()) : null,
				model.getTel(),
				model.getZip(),
				model.getAddress2() != null ? model.getAddress1() + model.getAddress2() : model.getAddress1(),
				model.getHeight(),
				model.getBmsImageHash1(),
				model.getUser().getId(),
				null,
				null,
				true,
				Constants.Client.RATIO_MAX_SIZE,
				model.getUserByOrganizerId() == null ? false : model.getUserByOrganizerId().getTypeId() == 3,
				model.getUserByOrganizerId() == null ? null : model.getUserByOrganizerId().getId(),
				model.getCurrentPrefecturesId()
		);
	}
	
	public AuthModelDto(Model model, Client client) {
		this(
				//TODO
				model.getUser().getEmail(),
				model.getProfileCode(),
				(byte)2,
				model.getLastName(),
				model.getFirstName(),
				model.getUser().getName(),
				model.getBirthdate() != null ? (byte)calcAge(model.getBirthdate(),new Date()) : null,
				model.getTel(),
				model.getZip(),
				model.getAddress2() != null ? model.getAddress1() + model.getAddress2() : model.getAddress1(),
				model.getHeight(),
				model.getBmsImageHash1(),
				model.getUser().getId(),
				null,
				client != null? client.getAgencyCode() : null,
				client != null? client.getDisplayCastFeeFlg() :true,
				client != null? client.getcastFeeRatio(): Constants.Client.RATIO_MAX_SIZE,
				model.getUserByOrganizerId() == null ? false : model.getUserByOrganizerId().getTypeId() == 3,
				model.getUserByOrganizerId() == null ? null : model.getUserByOrganizerId().getId(),
				model.getCurrentPrefecturesId()
		);
	}
	
	public static int calcAge(Date birthday, Date now) {
	    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
	    return (Integer.parseInt(sdf.format(now)) - Integer.parseInt(sdf.format(birthday))) / 10000;
	}

}
