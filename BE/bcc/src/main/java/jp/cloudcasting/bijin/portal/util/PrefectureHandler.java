package jp.cloudcasting.bijin.portal.util;

import jp.cloudcasting.bijin.common.enums.Prefecture;
import jp.cloudcasting.bijin.portal.Constants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

final public class PrefectureHandler {
//	public static final String[] PREFECTURES = Constants.Job.PREFECTURE;//TODO: ここへ引っ越す
	public static final String NULL_MEANING = "全国";
	public static int[] locAr = new int[]{0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 36, 38, 40, 42, 44, 46, 48, 50, 52, 54, 56, 58, 60, 62, 64, 66, 68, 70, 72, 74, 76, 78, 80, 82, 84, 86, 88, 90, 92};
	private static final int BINARY_SWITCH_STRING_LENGTH = (Prefecture.values().length - 1) * 2 - 1;
	/** 都道府県 */
	public static final String[] PREFECTURE = new String[]{"指定なし","北海道","青森県","岩手県","宮城県","秋田県","山形県","福島県","茨城県","栃木県","群馬県","埼玉県","千葉県","東京都","神奈川県","新潟県","富山県","石川県","福井県","山梨県","長野県","岐阜県","静岡県","愛知県","三重県","滋賀県","京都府","大阪府","兵庫県","奈良県","和歌山県","鳥取県","島根県","岡山県","広島県","山口県","徳島県","香川県","愛媛県","高知県","福岡県","佐賀県","長崎県","熊本県","大分県","宮崎県","鹿児島県","沖縄県"};

	private PrefectureHandler () {}

	public static List<String> getPrefecturesNameList (final String binarySwitchCsv) {
    	if (binarySwitchCsv.length() != BINARY_SWITCH_STRING_LENGTH) {
    		throw new IllegalArgumentException("String length was " + Integer.toString(binarySwitchCsv.length()) + "(not " + Integer.toString(BINARY_SWITCH_STRING_LENGTH) + ") [" + binarySwitchCsv + "].");
    	} else if (binarySwitchCsv.matches("[01,]*") == false) {
    		throw new IllegalArgumentException("Contains characters other than \"0\", \"1\" and \",\": [" + binarySwitchCsv + "].");
    	} else if (binarySwitchCsv.contains("1") == false) {
    		return null;
    	}

    	final List<String> prefectureNames = new ArrayList<>();
    	List<String> binaryStringValues = new ArrayList<String>(Arrays.asList(binarySwitchCsv.split(",")));

    	for (int i = 0; i < binaryStringValues.size(); i++) {
    		if (binaryStringValues.get(i).equals("1")) {
    			prefectureNames.add(Prefecture.getText((byte) (i + 1)));
    		}
    	}

    	return prefectureNames;
	}

	public static List<Byte> getPrefectureIdList(String targetPrefecturesBinarySwitchCsv){
		List<Byte> prefectureIdList = new ArrayList<Byte>();
		byte prefectureId = 0;

		for(int i = 0;i < 47;i++){
			if("1".equals(targetPrefecturesBinarySwitchCsv.substring(locAr[i], locAr[i] + 1))){
				if(i == 0){
					prefectureId = 1;
				}else{
					prefectureId = (byte)(locAr[i] - (i - 1));
				}
				prefectureIdList.add(prefectureId);
			}
		}

		return prefectureIdList;
	}

	public static String getPrefectureName(Byte prefectureId){
		if(prefectureId == null)prefectureId = 0;
		return PREFECTURE[prefectureId];
	}

	public static List<Integer> getRegionPrefectureIdList(int regionId){
		List<Integer> list = new ArrayList<>();
		if(regionId == 1){
			Collections.addAll(list,1,2,3,4,5,6,7);//北海道・東北
		}else if(regionId == 2){
			Collections.addAll(list,8,9,10,11,12,13,14);//関東
		}else if(regionId == 3){
			Collections.addAll(list,21,22,23,24);//東海
		}else if(regionId == 4){
			Collections.addAll(list,15,16,17,18,19,20);//北陸・信越
		}else if(regionId == 5){
			Collections.addAll(list,25,26,27,28,29,30);//関西
		}else if(regionId == 6){
			Collections.addAll(list,31,32,33,34,35,36,37,38,39);//中国・四国
		}else if(regionId == 7){
			Collections.addAll(list,40,41,42,43,44,45,46,47);//九州・沖縄
		}
		return list;
	}

    /**
     * 地域ID(リージョンID)から該当する都道府県IDリストを作成する。
     * @param regionId
     * @return
     */
	public static List<Integer> getPrefectureIdListByRegionId(int regionId){
		List<Integer> list = new ArrayList<>();
		if(regionId == 1){
			Collections.addAll(list,1,2,3,4,5,6,7);//北海道・東北
		}else if(regionId == 2){
			Collections.addAll(list,8,9,10,11,12,13,14);//関東
		}else if(regionId == 3){
			Collections.addAll(list,15,16,17,18,19,20,21,22,23);//中部
		}else if(regionId == 4){
			Collections.addAll(list,24,25,26,27,28,29,30);//近畿
		}else if(regionId == 5){
			Collections.addAll(list,31,32,33,34,35,36,37,38,39);//中国・四国
		}else if(regionId == 6){
			Collections.addAll(list,40,41,42,43,44,45,46,47);//九州・沖縄
		}
		return list;
	}

	/*
	 * カンマ区切りの都道府県リスト(0,0,1,0,0...)から該当するエリアのリストを作成
	 */
	public static List<Integer> getRegionListByPrefectureIds(String prefectureIds) {
		if (prefectureIds == null) {
			return new ArrayList<>();
		}
		String[] prefectureIdList = prefectureIds.split(",");
		List<Integer> returnList = new ArrayList<Integer>();
		for (int i = 1;i <= prefectureIdList.length; i++) {
			if ("1".equals(prefectureIdList[i - 1])) {
				if (i >= 1 && i <= 7) { // 北海道・東北
					returnList.add(1);
				} else if (i >= 8 && i <= 14) { // 関東
					returnList.add(2);
				} else if (i <= 15 && i <= 23) { // 中部
					returnList.add(3);
				} else if (i <= 24 && i <= 30) { // 近畿
					returnList.add(4);
				} else if (i <= 31 && i <= 39) { // 中国・四国
					returnList.add(5);
				} else if (i <= 40 && i <= 47) { // 九州・沖縄
					returnList.add(6);
				}
			}
		}
		// 重複する値を削除して返却
		return returnList.stream().distinct().collect(Collectors.toList());
	}
}