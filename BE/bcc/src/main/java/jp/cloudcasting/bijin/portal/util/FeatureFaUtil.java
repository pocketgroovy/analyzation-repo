package jp.cloudcasting.bijin.portal.util;

import java.util.Map;
import java.util.HashMap;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
 
@Component
public class FeatureFaUtil {
	private Map<String, String> tags;
	
	public FeatureFaUtil() {
		this.tags = new HashMap<String, String>() {{
			put("MjIxMzY5402", "トレーニングコーチ");
			put("MjIxMzc750f", "ボーリング");
			put("MjIxMzgac5e", "サッカー");
			put("MjIxMzk2c83", "野球");
			put("MjIxNDAf05a", "サッカー");
			put("MjIxNDE6a81", "ゴルフ");
			put("MjIxNDI5044", "陸上競技");
			put("MjIxNDMf83a", "ハンドバイク");
			put("MjIxNDQ9288", "ウエイトトレーニング");
			put("MjIxNDU98fd", "陸上");
			put("MjIxNDY8da6", "トライアスロン");
			put("MjIxNDccc67", "レスリング");
			put("MjIxNDg778e", "ハンドボール");
			put("MjIxNDk4e70", "サイクルロードレース");
			put("MjIxNTA9026", "フィンスイミング");
			put("MjIxNTEa5db", "サッカー");
			put("MjIxNTI6b7d", "オートレース");
			put("MjIxNTM533c", "サッカー");
			put("MjIxNTQ1802", "ハンドボール");
			put("MjIxNTUaf18", "マラソン");
			put("MjIxNTYc1a2", "トランポリン");
			put("MjIxNTcf133", "サッカー");
			put("MjIxNTgf7c0", "トライアスロン");
			put("MjIxNTkaf07", "ダブルダッチ");
			put("MjIxNjA96c8", "ダブルダッチ");
			put("MjIxNjE3207", "空手");
			put("MjIxNjI2a01", "ウルトラマラソン");
			put("MjIxNjM785b", "馬術");
			put("MjIxNjQfac3", "野球");
			put("MjIxNjU96b4", "水泳");
			put("MjIxNjY4132", "野球");
			put("MjIxNjc0ff0", "サッカー");
			put("MjIxNjg242e", "野球");
			put("MjIxNjk5762", "サッカー");
			put("MjIxNzA9b80", "野球");
			put("MjIxNzEaf9e", "テニス");
			put("MjIxNzIe550", "スキー");
			put("MjIxNzM7209", "アルペンスキー＆基礎スキー");
			put("MjIxNzQ1534", "車椅子バスケットボール");
			put("MjIxNzU9e3c", "ダブルダッチ");
			put("MjIxNzY1fa0", "水泳");
			put("MjIxNzc7943", "ケイリン");
			put("MjIxNzg5037", "フィンスイミング");
			put("MjIxNzk3de6", "JBBFボディフィットネス");
			put("MjIxODAb5e8", "モータースポーツ");
			put("MjIxODE272b", "スキー");
			put("MjIxODI2e5f", "陸上競技");
			put("MjIxODM5685", "ダブルダッチ");
			put("MjIxODQ2938", "競泳");
			put("MjIxODU14cc", "体操競技");
			put("MjIxODYc1da", "野球");
			put("MjIxODc77fd", "マラソン");
			put("MjIxODg9a92", "ケイリン");
			put("MjIxODk6e7f", "空手道");
			put("MjIxOTA91e2", "マラソン");
			put("MjIxOTEc98e", "スケート");
			put("MjIxOTI405e", "アイスホッケー");
			put("MjIxOTM590c", "スタンドアップパドルサーフィン");
			put("MjIxOTQ172b", "野球");
			put("MjIxOTU46be", "体操競技");
			put("MjIxOTYb6e2", "スーパーモタード");
			put("MjIxOTc7e3f", "水泳");
			put("MjIxOTga3c2", "ノルディックウォーキング");
			put("MjIxOTk7a1e", "アメリカンフットボール");
			put("MjIyMDAfe81", "パーソナルトレーナー");
			put("MjIyMDEdc73", "トレーナー");
			put("MjIyMDI97a8", "サッカー");
			put("MjIyMDMdc08", "相撲");
			put("MjIyMDQdcff", "野球");
			put("MjIyMDU542c", "野球");
			put("MjIyMDY0674", "アイスホッケー");
			put("MjIyMDc882c", "サッカー");
			put("MjIyMDg7083", "ダブルダッチ");
			put("MjIyMDkf06c", "ダブルダッチ");
			put("MjIyMTA01e4", "野球");
			put("MjIyMTE0b24", "フリースタイルスキー");
			put("MjIyMTI75cd", "野球");
			put("MjIyMTM34df", "野球");
			put("MjIyMTQd107", "バレーボール");
			put("MjIyMTU3d87", "ゴルフ");
			put("MjIyMTYce6c", "野球");
			put("MjIyMTc0724", "野球");
			put("MjIyMTg371a", "フィンスイミング");
			put("MjIyMTk4ef2", "ウォーキング");
			put("MjIyMjAf36b", "ウェイクボード");
			put("MjIyMjEbaf6", "ストリートダンス");
			put("MjIyMjI7158", "フリースタイルスキー エアリアル");
			put("MjIyMjM86fe", "マウンテンバイク");
			put("MjIyMjQ16c7", "ダブルダッチ");
			put("MjIyMjU2683", "サイクルロードレース");
			put("MjIyMjY8619", "スタンドアップパドルサーフィン");
			put("MjIyMjcb9ae", "ダブルダッチ");
			put("MjIyMjg6292", "アメリカンフットボール");
			put("MjIyMjk0357", "体操競技");
			put("MjIyMzA8d3d", "野球");
			put("MjIyMzE8d34", "ボクシング");
			put("MjIyMzI0df8", "相撲");
			put("MjIyMzM871b", "トレイルランニング");
			put("MjIyMzQ0e8f", "メンタルトレーニング");
			put("MjIyMzU1942", "ストリートワークアウト");
			put("MjIyMzY9e1f", "バレーボール");
			put("MjIyMzc05c7", "野球");
			put("MjIyMzgfdf1", "水球");
			put("MjIyMzk1fc5", "スキー");
			put("MjIyNDAdd57", "テニス");
			put("MjIyNDE4ab6", "メンタルトレーニング");
			put("MjIyNDI3f18", "陸上競技");
			put("MjIyNDM27d8", "ダブルダッチ");
			put("MjIyNDQc2eb", "コンディショニングトレーナー");
			put("MjIyNDU28e4", "フットサル");
			put("MjIyNDY21a7", "トレーナー");
			put("MjIyNDc1bf7", "ハンドボール");
			put("MjIyNDg1198", "トライアスロン");
			put("MjIyNDkd650", "野球");
			put("MjIyNTA431b", "カーリング");
			put("MjIyNTEeaeb", "障がい者陸上");
			put("MjIyNTIf265", "ビーチバレーボール");
			put("MjIyNTMcfc2", "車椅子バスケットボール");
		}};
	}
	
	public void setTags(Map<String, String> tags){
        this.tags = tags;
    }
     
    public Map<String, String> getTags(){
        return tags;
    }
}
