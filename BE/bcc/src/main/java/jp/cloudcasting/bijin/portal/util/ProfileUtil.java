package jp.cloudcasting.bijin.portal.util;

import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class ProfileUtil {

	// エントリー可能プロフィール
	public static boolean isEntryAbleProfile(
		String name, 
		String bmsImageHash1,
		String myAppeal,
		String experience,
		String lastName, 
		String firstName, 
		String lastNameKana, 
		String firstNameKana, 
		String tel
	){

		// キャスト名
		if (StringUtils.isEmpty(name)) return false;
		// メイン画像【顔アップ】
		if (StringUtils.isEmpty(bmsImageHash1) || bmsImageHash1.contains("delete")) return false;
		// 自己PR
		if (StringUtils.isEmpty(myAppeal)) return false;
		// 活動経験（複数選択可）
		if (StringUtils.isEmpty(experience)) return false;
		// 本名 (姓)
		if (StringUtils.isEmpty(lastName)) return false;
		// 本名 (名)
		if (StringUtils.isEmpty(firstName)) return false;
		// 本名 (セイ)
		if (StringUtils.isEmpty(lastNameKana)) return false;
		// 本名 (メイ)
		if (StringUtils.isEmpty(firstNameKana)) return false;
		// 電話番号
		if (StringUtils.isEmpty(tel)) return false;

		return true;
	}

}
