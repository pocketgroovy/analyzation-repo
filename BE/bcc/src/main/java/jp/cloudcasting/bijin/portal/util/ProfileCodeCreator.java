package jp.cloudcasting.bijin.portal.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.codec.binary.Hex;

import jp.cloudcasting.bijin.common.entity.User;


final public class ProfileCodeCreator {

	private ProfileCodeCreator () {}

	public static String create (final User user, final int modelCount) {
        //モデルテーブルの数を取得
        int count = modelCount;
        //テーブル数を４桁にフォーマット（４桁に満たない場合は先頭に０を追加）
        String countStr = String.format("%04d", count);
        //フォーマットしたテーブル数をbase64でエンコード
        String encoded = Base64.getEncoder().encodeToString(countStr.getBytes());

        //base64にエンコードしたテーブル数から=を削除
        String equal = "=";
        Pattern p = Pattern.compile(equal);
        Matcher m = p.matcher(encoded);
        String result = m.replaceAll("");

        //userのハッシュとモデルの仮登録のタイムスタンプとテーブル数を結合
        String hashStr = Integer.toHexString(user.hashCode()) + user.getCreated() + count;

        MessageDigest md;
        String profileCode = null;
        try {
            //結合したものを利用してsha1でハッシュを生成
            md = MessageDigest.getInstance("SHA-1");
            md.update(hashStr.getBytes());
            //プロフィールコード生成
            profileCode = result + String.valueOf(Hex.encodeHex(md.digest(hashStr.getBytes()))).substring(0, 4);
        } catch (NoSuchAlgorithmException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

		return profileCode;
	}
}
