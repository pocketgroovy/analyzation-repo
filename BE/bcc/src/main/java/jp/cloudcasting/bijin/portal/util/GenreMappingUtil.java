package jp.cloudcasting.bijin.portal.util;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * GenreMappingUtil created by suginohara
 */
public class GenreMappingUtil {

	public static List<Integer> getOfferTypeListFromCastGenreList(List<Integer> castGenreList) {
		List<Integer> offerTypeList = new ArrayList<Integer>();

		for (Integer i : castGenreList) {
			switch(i) {
				case 1: // モデル
					Collections.addAll(offerTypeList,1,2,3,5,7,8);
					break;
				case 2: // インフルエンサー
					Collections.addAll(offerTypeList,1,2,3,4,7,8);
					break;
				case 3: // タレント・著名人
					Collections.addAll(offerTypeList,1,2,3,5);
					break;
				case 4: // 専門家・スペシャリスト
					Collections.addAll(offerTypeList,1,2,3,4,5,8);
					break;
				case 5: // キャンペーンモデル
					Collections.addAll(offerTypeList,1,2,5,7,8);
					break;
				case 6: // アーティスト
					Collections.addAll(offerTypeList,2,3,5,6,7,8);
					break;
				case 7: // 芸人
					Collections.addAll(offerTypeList,1,2,3,5,8);
					break;
				case 8: // アスリート
					Collections.addAll(offerTypeList,1,2,3,5);
					break;
				case 9: // ライター
					Collections.addAll(offerTypeList,2,4);
					break;
				case 10: // 声優
					Collections.addAll(offerTypeList,1,2,6,7,8);
					break;
				case 11: // クリエイター
					Collections.addAll(offerTypeList,2,4,6,8);
					break;
				case 12: // 俳優・女優
					Collections.addAll(offerTypeList,1,3,5,7,8);
					break;
				case 13: // DJ
					Collections.addAll(offerTypeList,5,6,8);
					break;
				default :
					break;
			}
		}
		// 重複する要素を削除
		List<Integer> resultList = offerTypeList.stream().distinct().collect(Collectors.toList());
		return resultList;
	}

	public static List<Integer> getOfferTypeListFromCastGenreRelationList(List<String> castGenreList) {
		List<Integer> integerCastGenreList = new ArrayList<Integer>();
		for (String genreId : castGenreList) {
			if (genreId.length() > 0) {
				integerCastGenreList.add(new Long(genreId).intValue());
			}
		}
		return getOfferTypeListFromCastGenreList(integerCastGenreList);
	}
}
