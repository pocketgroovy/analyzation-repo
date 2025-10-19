package jp.cloudcasting.bijin.portal;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import jp.cloudcasting.bijin.common.entity.Agency_;
import jp.cloudcasting.bijin.common.entity.Subscriber_;

import javax.persistence.metamodel.SingularAttribute;
import java.io.File;
import java.util.*;

/**
 * 定数定義クラス
 */
public class Constants {

    public static class CompanyDetail {
        public static final String ADDRESS =
                "〒153-0064\n"
                + "東京都目黒区下目黒1-2-18\n"
                + "横河ビルヂング2F\n";
        public static final String ADDRESS_WITH_TAB =
                "　〒153-0064\n"
                + "　東京都目黒区下目黒1-2-18\n"
                + "　横河ビルヂング2F\n";
    }

    /**
     * 描画関連
     */
    public static class View {
        /** 1ページのアイテム数 */
        public static final int SIZE_PER_PAGE = 20;

        /** ページネーションリンク最大数 */
        public static final int PAGE_LINK_MAX_NUM = 5;

        public static final String BREAK_LINE_TAG_HTML = "<br/>";
    }

    /**
     * クレジットカード
     */
    public static class CreditCard {
        public static final int NUMBER_MIN_LEN = 11;
        public static final int NUMBER_MAX_LEN = 16;
        public static final int SECURITY_MIN_LEN = 3;
        public static final int SECURITY_MAX_LEN = 4;
        public static final int LIMIT_YEAR_MAX = 99;
    }

    /**
     * 共通
     */
    public static class Common {
        /** 消費税（％） */
        public static final double TAX = 10.0;

    	/** アカウント種別 */
        public static class AccountType {

            /** システム */
        	public static final byte SYSTEM_ACCOUNT_ID = -1;

            /** 管理者 */
        	public static final byte ADMIN_ACCOUNT_ID = 0;

            /** クライアント */
        	public static final byte CLIENT_ACCOUNT_ID = 1;

        	/** 応募者 */
            public static final byte SUBSCRIBER_ACCOUNT_ID = 2;

            /** オーガナイザー */
        	public static final byte ORGANIZER_ACCOUNT_ID = 3;

        	/** タレント */
        	public static final byte TALENT_ACCOUNT_ID = 4;

        	/** インフルエンサー */
        	public static final byte INFLUENCER_ACCOUNT_ID = 5;

        	/** アスリート */
        	public static final byte ATHLETE_ACCOUNT_ID = 6;

        	/** アーティスト */
            public static final byte ARTIST_ACCOUNT_ID = 7;

            /** エージェンシー */
            public static final byte AGENCY_ACCOUNT_ID = 8;
        }

    }

    /**
     * User
     */
    public static class User {

        /** name 最大 */
        public static final int ACCOUNT_NAME_MAX_LENGTH = 40;

        /** password 最大 */
        public static final int PASS_MAX_LENGTH = 20;

        /** password 最小 */
        public static final int PASS_MIN_LENGTH = 8;

        /** name 最大長 */
        public static final int NAME_MAX_LENGTH = 20;

        /** zip 最大長 */
        public static final int ZIP_MAX_LENGTH = 8;

        /** roots 最大長 */
        public static final int ROOTS_MAX_LENGTH = 30;

        /** address 最大長 */
        public static final int ADDRESS_MAX_LENGTH = 128;

        /** tel fax 最大長 */
        public static final int TEL_FAX_MAX_LENGTH = 13;

        /** email 最大長 */
        public static final int EMAIL_MAX_LENGTH = 254;

        /** プロフィール詳細 最大長 */
        public static final int PROFILE_DETAILS = 1000;

        /** URL 最大長 */
        public static final int URL_LENGTH = 255;

        public static class Role {

            /** 管理者権限 */
            public static final String ADMIN = "ROLE_ADMIN";

            /** 管理者権限 */
            public static final String SUPER_ADMIN = "ROLE_SUPER_ADMIN";

            /** 管理者権限 */
            public static final String MANAGE_ADMIN = "ROLE_MANAGE_ADMIN";

            /** 管理者権限 */
            public static final String USER = "ROLE_USER";

            /** 管理者権限 */
            public static final byte ROLE_MAX = 0;

            public static final String MODEL = "ROLE_MODEL";

            /** クライアント権限 */
            public static final String CLIENT = "ROLE_CLIENT";

            public static final String ORGANIZER = "ROLE_ORGANIZER";

            /*+ アライアンス権限 */
            public static final String ALLIANCE = "ROLE_ALLIANCE";

        }

        public static final boolean USER_INVALID = false;

        public static final boolean USER_EFFECTIVENESS = true;


        public static Map<String, Byte> TYPE_ID =
            Collections.unmodifiableMap(new LinkedHashMap<String, Byte>() {
            {
                put("事務局", (byte)0);
                put("クライアント", (byte)1);
                put("モデル", (byte)2);
                put("オーガナイザー", (byte)3);
                put("タレント/著名人", (byte)4);
                put("インフルエンサー", (byte)5);
                put("専門家/スペシャリスト", (byte)6);
                put("アーティスト", (byte)7);
            }
        });

    }


    /**
     * ログイン前
     */
    public static class PreLogin {

        public static class Meta {
            public static final String TITLE_DEFAULT_VALUE = "日本最大級のタレント・モデルの【仕事依頼・講師依頼サイト】クラウドキャスティング｜CLOUDCASTING";
            // public static final String DISCRIPTION_DEFAULT_VALUE = "14,500人超のキャストへ仕事依頼や出演依頼が無料で行えます。講演会講師、フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。";
            public static final String KEYWORD_DEFAULT_VALUE = "CM制作,番組出演,講師,講演会,イベント出演,SNSマーケティング,オーディション,タレント,芸能人,モデル,インフルエンサー,専門家";
        }
    }
    /**
     * クライアント
     */
    public static class Client {

        public static final String MACHINE_DEPENDENT_CHARACTER = "ｱｲｳｴｵｶｷｸｹｺｻｼｽｾｿﾀﾁﾂﾃﾄﾅﾆﾇﾈﾉﾊﾋﾌﾍﾎﾏﾐﾑﾒﾓﾔﾕﾖﾗﾘﾙﾚﾛﾜｦﾝｧｨｩｪｫｯｬｭｮｰ｡｢｣､･ｰﾞﾟ①②③④⑤⑥⑦⑧⑨⑩⑪⑫⑬⑭⑮⑯⑰⑱⑲⑳㉑㉒㉓㉔㉕㉖㉗㉘㉙㉚㉛㉜㉝㉞㉟㊱㊲㊳㊴㊵㊶㊷㊸㊹㊺㊻㊼㊽㊾㊿⓫⓬⓭⓮⓯⓰⓱⓲⓳⓴⓿❶❷❸❹❺❻❼❽❾❿㊤㊥㊦㊧㊨㊊㊋㊌㊍㊎㊏㊐㊚㊛㊤㊥㊦㊧㊨㋐㋑㋒㋓㋔㋕㋖㋗㋘㋙㋚㋛㋜㋝㋞㋟㋠㋡㋢㋣㋤㋥㋦㋧㋨㋩㋪㋫㋬㋭㋮㋯㋰㋱㋲㋳㋴㋵㋶㋷㋸㋹㋺㋻㋼㋽㋾〶㉄㉅㉆㉇㊑㊒㊓㊔㊕㊖㊗㊘㊙㊜㊝㊞㊟㊠㊡㊢㊣㊩㊪㊫㊬㊭㊮㊯㊰🉐🉑𝠩𝠸𝠹𝠼𝢑𞅏㈠㈡㈢㈣㈤㈥㈦㈧㈨㈩㈪㈫㈬㈭㈮㈯㈰㈱㈲㈳㈴㈵㈶㈷㈸㈹㈺㈻㈼㈽㈾㈿㉀㉁㉂㉃⑴⑵⑶⑷⑸⑹⑺⑻⑼⑽⑾⑿⒀⒁⒂⒃⒄⒅⒆⒇⒜⒝⒞⒟⒠⒡⒢⒣⒤⒥⒦⒧⒨⒩⒪⒫⒬⒭⒮⒯⒰⒱⒲⒳⒴⒵ⅠⅡⅢⅣⅤⅥⅦⅧⅨⅩⅪⅫⅬⅭⅮⅯⅰⅱⅲⅳⅴⅵⅶⅷⅸⅹⅺⅻⅼⅽⅾⅿ⅓⅔⅕⅖⅗⅘⅙⅚⅛⅜⅝⅞⅟⑴⑵⑶⑷⑸⑹⑺⑻⑼⑽⑾⑿⒀⒁⒂⒃⒄⒅⒆⒇⒈⒉⒊⒋⒌⒍⒎⒏⒐⒑⒒⒓⒔⒕⒖⒗⒘⒙⒚⒛ⒶⒷⒸⒹⒺⒻⒼⒽⒾⒿⓀⓁⓂⓃⓄⓅⓆⓇⓈⓉⓊⓋⓌⓍⓎⓏⓐⓑⓒⓓⓔⓕⓖⓗⓘⓙⓚⓛⓜⓝⓞⓟⓠⓡⓢⓣⓤⓥⓦⓧⓨⓩ⓪㊀㊁㊂㊃㊄㊅㊆㊇㊈㊉㊊㊋㊌㊍㊎㊏㊐㊑㊒㊓㊔㊕㊖㊗㊘㊙㊚㊛㊜㊝㊞㊟㊠㊡㊢㊣㊤㊥㊦㊧㊨㊩㊪㊫㊬㊭㊮㊯㊰㋀㋁㋂㋃㋄㋅㋆㋇㋈㋉㋊㋋㋿㌀㌁㌂㌃㌄㌅㌆㌇㌈㌉㌊㌋㌌㌍㌎㌏㌐㌑㌒㌓㌔㌕㌖㌗㌘㌙㌚㌛㌜㌝㌞㌟㌠㌡㌢㌣㌤㌥㌦㌧㌨㌩㌪㌫㌬㌭㌮㌯㌰㌱㌲㌳㌴㌵㌶㌷㌸㌹㌺㌻㌼㌽㌾㌿㍀㍁㍂㍃㍄㍅㍆㍇㍈㍉㍊㍋㍌㍍㍎㍏㍐㍑㍒㍓㍔㍕㍖㍗㍘㍙㍚㍛㍜㍝㍞㍟㍠㍡㍢㍣㍤㍥㍦㍧㍨㍩㍪㍫㍬㍭㍮㍯㍰㍱㍲㍳㍴㍵㍶㍻㍼㍽㍾㍿㎀㎁㎂㎃㎄㎅㎆㎇㎈㎉㎊㎋㎌㎍㎎㎏㎐㎑㎒㎓㎔㎕㎖㎗㎘㎙㎚㎛㎜㎝㎞㎟㎠㎡㎢㎣㎤㎥㎦㎧㎨㎩㎪㎫㎬㎭㎮㎯㎰㎱㎲㎳㎴㎵㎶㎷㎸㎹㎺㎻㎼㎽㎾㎿㏀㏁㏂㏃㏄㏅㏆㏇㏈㏉㏊㏋㏌㏍㏎㏏㏐㏑㏒㏓㏔㏕㏖㏗㏘㏙㏚㏛㏜㏝㏠㏡㏢㏣㏤㏥㏦㏧㏨㏩㏪㏫㏬㏭㏮㏯㏰㏱㏲㏳㏴㏵㏶㏷㏸㏹㏺㏻㏼㏽㏾纊褜鍈銈蓜俉炻昱棈鋹曻彅丨仡仼伀伃伹佖侒侊侚侔俍偀倢俿倞偆偰偂傔僴僘兊兤冝冾凬刕劜劦勀勛匀匇匤卲厓厲叝﨎咜咊咩哿喆坙坥垬埈埇﨏塚增墲夋奓奛奝奣妤妺孖寀甯寘寬尞岦岺峵崧嵓﨑嵂嵭嶸嶹巐弡弴彧德忞恝悅悊惞惕愠惲愑愷愰憘戓抦揵摠撝擎敎昀昕昻昉昮昞昤晥晗晙晴晳暙暠暲暿曺朎朗杦枻桒柀栁桄棏﨓楨﨔榘槢樰橫橆橳橾櫢櫤毖氿汜沆汯泚洄涇浯涖涬淏淸淲淼渹湜渧渼溿澈澵濵瀅瀇瀨炅炫焏焄煜煆煇凞燁燾犱犾猤猪獷玽珉珖珣珒琇珵琦琪琩琮瑢璉璟甁畯皂皜皞皛皦益睆劯砡硎硤硺礰礼神祥禔福禛竑竧靖竫箞精絈絜綷綠緖繒罇羡羽茁荢荿菇菶葈蒴蕓蕙蕫﨟薰蘒﨡蠇裵訒訷詹誧誾諟諸諶譓譿賰賴贒赶﨣軏﨤逸遧郞都鄕鄧釚釗釞釭釮釤釥鈆鈐鈊鈺鉀鈼鉎鉙鉑鈹鉧銧鉷鉸鋧鋗鋙鋐﨧鋕鋠鋓錥錡鋻﨨錞鋿錝錂鍰鍗鎤鏆鏞鏸鐱鑅鑈閒隆﨩隝隯霳霻靃靍靏靑靕顗顥飯飼餧館馞驎髙髜魵魲鮏鮱鮻鰀鵰鵫鶴鸙黑♠♡♢♣♤♥♦♧⩵⩶≝≞≟≎≏⪮≐⩦≑≓⩷≔≕⩴≖≗≘≙≚≛⩮≜⩬⩭⩱⩲≢⩧∭⨌∮∯∰∱∲∳⨍⨎⨏⨐⨑⨒⨓⨔⨕⨖⨗⨘⨙⨚⨛⨜⨋∑∛∜⟂⫡⦜∟⊾⦝⊿⋂⋃⬅➡⬆⬇⇦⇨⇧⇩⇆⇄⇅⇵☜☞☝☟☎ˌˈʃ„‚〠";

        /** alliance indification code 同盟識別コード */
        public static final int ALLIANCE_INDIFICATION_CODE_MAX_LENGTH = 20;

        /** client name 最大長 */
        public static final int CLIENT_NAME_MAX_LENGTH = 40;

        /** name 最大長 */
        public static final int NAME_MAX_LENGTH = 20;

        /** staffDivision 最大長 */
        public static final int DIVISION_MAX_LENGTH = 20;

        /** staffPosition 最大長 */
        public static final int POSITION_MAX_LENGTH = 20;

        /** zip 最大長 */
        public static final int ZIP_MAX_LENGTH = 8;

        /** address 最大長 */
        public static final int ADDRESS_MAX_LENGTH = 128;

        /** tel fax 最大長 */
        public static final int TEL_FAX_MAX_LENGTH = 13;

        /** emergency contact max length */
        public static final int EMERGENCY_CONTACT_MAX_LENGTH = 15;

        /** email 最大長 */
        public static final int EMAIL_MAX_LENGTH = 254;

        /** castFeeRatio 最大値 */
        public static final int RATIO_MAX_SIZE = 100;

        public static final int RATIO_MIN_SIZE = 1;

        /** 法人略語利用フラグ */
        public enum UsageCorporateAbbreviation{
            NONE((byte)0),
            HEAD((byte)1),
            END((byte)2);

            private final byte id;

            private UsageCorporateAbbreviation(final byte id) {
                this.id = id;
            }

            public byte get() {
                return id;
            }
        }

        public static final String[] INDUSTRY_GROUP_LIST = new String[] {"", "農林・林業", "漁業", "鉱業・採石業・砂利採取業", "建設業", "製造業", "電気・ガス・熱供給・水道業", "情報通信業", "運輸業・郵便業", "卸売業・小売業", "金融業・保険業", "不動産業・物品賃貸業", "学術研究・専門・技術サービス業", "宿泊業・飲食サービス業", "生活関連サービス業・娯楽業", "教育・学習支援業", "医療・福祉", "複合サービス事業", "サービス業（他に分類されないもの）", "公務（他に分類されるものを除く）", "分類不能の産業"};

        public static final String[] INDUSTRY_TYPE_LIST = new String[] {"",
                "農業", "林業", "漁業（水産養殖業を除く）", "水産養殖業", "鉱業・採石業・砂利採取業", "総合工事業",
                "職別工事業（設備工事業を除く）", "設備工事業", "食料品製造業", "飲料・たばこ・飼料製造業", "繊維工業",
                "木材・木製品製造業（家具を除く）", "家具・装備品製造業", "家具・装備品パルプ・紙・紙加工品製造業", "印刷・同関連業",
                "化学工業", "石油製品・石炭製品製造業", "プラスチック製品製造業（別掲を除く）", "ゴム製品製造業",
                "なめし革・同製品・毛皮製造業", "窯業・土石製品製造業", "鉄鋼業", "非鉄金属製造業", "金属製品製造業",
                "はん用機械器具製造業", "生産用機械器具製造業", "業務用機械器具製造業", "電子部品・デバイス・電子回路製造業",
                "電気機械器具製造業", "情報通信機械器具製造業", "輸送用機械器具製造業", "その他の製造業", "電気業", "ガス業", "熱供給業",
                "水道業", "通信業", "放送業", "情報サービス業", "インターネット附随サービス業", "映像・音声・文字情報制作業",
                "鉄道業", "道路旅客運送業", "道路貨物運送業", "水運業", "航空運輸業", "倉庫業", "運輸に附帯するサービス業",
                "郵便業（信書便事業を含む）", "各種商品卸売業", "繊維・衣服等卸売業", "飲食料品卸売業", "建築材料・鉱物・金属材料等卸売業",
                "機械器具卸売業", "その他の卸売業", "各種商品小売業", "織物・衣服・身の回り品小売業", "飲食料品小売業", "機械器具小売業",
                "その他の小売業", "無店舗小売業", "銀行業", "協同組織金融業", "貸金業・クレジットカード業等非預金信用機関",
                "金融商品取引業・商品先物取引業", "補助的金融業等", "保険業（保険媒介代理業・保険サービス業を含む）", "不動産取引業",
                "不動産賃貸業・管理業", "物品賃貸業", "学術・開発研究機関", "専門サービス業（他に分類されないもの）", "広告業",
                "技術サービス業（他に分類されないもの）", "宿泊業", "飲食店", "持ち帰り・配達飲食サービス業", "洗濯・理容・美容・浴場業",
                "その他の生活関連サービス業", "娯楽業", "学校教育", "その他の教育・学習支援業", "医療業", "保健衛生", "社会保険・社会福祉・介護事業",
                "郵便局", "協同組合（他に分類されないもの）", "廃棄物処理業", "自動車整備業", "機械等修理業（別掲を除く）", "職業紹介・労働者派遣業",
                "その他の事業サービス業", "政治・経済・文化団体", "宗教", "その他のサービス業", "外国公務", "国家公務", "地方公務", "分類不能の産業"
        };

        public static final String[] MATERIAL_IN_INDUSTRY_LIST = new String[] {"", "アパレル・ファッション用品", "美容品・コスメ", "食品", "スポーツ・フィットネス用品", "学習教材", "家具・インテリア・雑貨", "ペット・動物・ペット用品", "子供用品", "ガジェット・精密機器", "雑誌・本", "日用品", "旅行関連", "飲食店・娯楽・宿泊施設", "その他"};
    }

    /**
     * モデル
     */
    public static class Model {

        /** name 最大長 */
        public static final int NAME_MAX_LENGTH = 40;

        /** zip 最大長 */
        public static final int ZIP_MAX_LENGTH = 8;

        /** zip1(ハイフン前3桁) 最大長 */
        public static final int ZIP1_MAX_LENGTH = 3;

        /** zip2(ハイフン後4桁) 最大長 */
        public static final int ZIP2_MAX_LENGTH = 4;

        /** address 最大長 */
        public static final int ADDRESS_MAX_LENGTH = 128;

        /** tel fax 最大長 */
        public static final int TEL_FAX_MAX_LENGTH = 11;

        /** email 最大長 */
        public static final int EMAIL_MAX_LENGTH = 254;

        /** キャッチコピー 最大長 */
        public static final int CATCH_COPY_MAX_LENGTH = 30;

        /** 自己PR 最大長 */
        public static final int MYAPPEAL_MAX_LENGTH = 2500;

        /** プロダクション名 最大長 */
        public static final int PRODUCTION_NAME_MAX_LENGTH = 50;

        /** Twitterユーザーネーム 最大長 */
        public static final int TWITTER_USERNAME_MAX_LENGTH = 15;

        /** Instagramユーザーネーム 最大長 */
        public static final int INSTAGRAM_USERNAME_MAX_LENGTH = 30;
        
        /** youtube channerlID 最大長 */
        public static final int YOUTUBE_CHANNEL_URL_MAX_LENGTH = 255;
        
        /** Instagramユーザーネーム 最大長 */
        public static final int TIKTOK_USER_ID_MAX_LENGTH = 24;

        /** 活動経験 最大長 */
        public static final int EXRERIENCE_MAX_LENGTH = 100;

        /** 職業詳細 最大長 */
        public static final int OCCUPATION_DETAIL_MAX_LENGTH = 250;

        /** 身長 最大長 */
        public static final int HEIGHT_MAX_LENGTH = 3;

        /** 足のサイズ 最大長 */
        public static final int SHOE_SIZE_MAX_LENGTH = 4;

        /** 職業 プルダウン */
        public static final String[] OCCUPATION_LIST = new String[]{"未就学児","小学生","中学生","高校生","短大生","大学生","大学院生","専門学校生","会社員","主婦・家事手伝い","パート・アルバイト","自営業","その他"};

        /** 口座番号 最大長 */
        public static final int BANK_ACCOUNT_NUMBER_MAX_LENGTH = 7;

        private static final int MINIMUM_POSIBLE_AGE = 20;

        /**
         * check boxの表示に使用するアイテム
         */
       public static Map<String, Byte> PREFECTURES =
          Collections.unmodifiableMap(new LinkedHashMap<String, Byte>() {
          {
            put("全国", (byte)0);
            put("北海道", (byte)1);
            put("青森県", (byte)2);
            put("岩手県", (byte)3);
            put("宮城県", (byte)4);
            put("秋田県", (byte)5);
            put("山形県", (byte)6);
            put("福島県", (byte)7);
            put("茨城県", (byte)8);
            put("栃木県", (byte)9);
            put("群馬県", (byte)10);
            put("埼玉県", (byte)11);
            put("千葉県", (byte)12);
            put("東京都", (byte)13);
            put("神奈川県", (byte)14);
            put("新潟県", (byte)15);
            put("富山県", (byte)16);
            put("石川県", (byte)17);
            put("福井県", (byte)18);
            put("山梨県", (byte)19);
            put("長野県", (byte)20);
            put("岐阜県", (byte)21);
            put("静岡県", (byte)22);
            put("愛知県", (byte)23);
            put("三重県", (byte)24);
            put("滋賀県", (byte)25);
            put("京都府", (byte)26);
            put("大阪府", (byte)27);
            put("兵庫県", (byte)28);
            put("奈良県", (byte)29);
            put("和歌山県", (byte)30);
            put("鳥取県", (byte)31);
            put("島根県", (byte)32);
            put("岡山県", (byte)33);
            put("広島県", (byte)34);
            put("山口県", (byte)35);
            put("徳島県", (byte)36);
            put("香川県", (byte)37);
            put("愛媛県", (byte)38);
            put("高知県", (byte)39);
            put("福岡県", (byte)40);
            put("佐賀県", (byte)41);
            put("長崎県", (byte)42);
            put("熊本県", (byte)43);
            put("大分県", (byte)44);
            put("宮崎県", (byte)45);
            put("鹿児島県", (byte)46);
            put("沖縄県", (byte)47);
            put("青森", (byte)2);//県、府、都なしでも返すように追加
            put("岩手", (byte)3);
            put("宮城", (byte)4);
            put("秋田", (byte)5);
            put("山形", (byte)6);
            put("福島", (byte)7);
            put("茨城", (byte)8);
            put("栃木", (byte)9);
            put("群馬", (byte)10);
            put("埼玉", (byte)11);
            put("千葉", (byte)12);
            put("東京", (byte)13);
            put("神奈川", (byte)14);
            put("新潟", (byte)15);
            put("富山", (byte)16);
            put("石川", (byte)17);
            put("福井", (byte)18);
            put("山梨", (byte)19);
            put("長野", (byte)20);
            put("岐阜", (byte)21);
            put("静岡", (byte)22);
            put("愛知", (byte)23);
            put("三重", (byte)24);
            put("滋賀", (byte)25);
            put("京都", (byte)26);
            put("大阪", (byte)27);
            put("兵庫", (byte)28);
            put("奈良", (byte)29);
            put("和歌山", (byte)30);
            put("鳥取", (byte)31);
            put("島根", (byte)32);
            put("岡山", (byte)33);
            put("広島", (byte)34);
            put("山口", (byte)35);
            put("徳島", (byte)36);
            put("香川", (byte)37);
            put("愛媛", (byte)38);
            put("高知", (byte)39);
            put("福岡", (byte)40);
            put("佐賀", (byte)41);
            put("長崎", (byte)42);
            put("熊本", (byte)43);
            put("大分", (byte)44);
            put("宮崎", (byte)45);
            put("鹿児島", (byte)46);
            put("沖縄", (byte)47);
            put("", null);
          }
        });

        /**
         * check boxの表示に使用するアイテム
         */
       public static Map<String, String> CHECK_ITEMS =
          Collections.unmodifiableMap(new LinkedHashMap<String, String>() {
          {
            put("地上波番組", "地上波番組");
            put("雑誌・カタログ", "雑誌・カタログ");
            put("CM", "CM");
            put("ファッションショー", "ファッションショー");
            put("ドラマ・舞台", "ドラマ・舞台");
            put("ラジオ・MC", "ラジオ・MC");
            put("ミス〇〇", "ミス〇〇");
            put("サロンモデル", "サロンモデル");
            put("撮影会", "撮影会");
            put("ライブ/イベント", "ライブ/イベント");
            put("ライター", "ライター");
            put("モニター", "モニター");
            put("エキストラ", "エキストラ");
            put("なし", "なし");
          }
        });

        /**
         * radio buttonの表示に使用するアイテム
         */
       public static Map<String, Boolean>RADIO_ITEMS1  =
          Collections.unmodifiableMap(new LinkedHashMap<String, Boolean>() {
          {
            put("あり", true);
            put("なし", false);
          }
        });

        /**
         * radio buttonの表示に使用するアイテム
         */
       public static Map<String, String> RADIO_ITEMS2 =
          Collections.unmodifiableMap(new LinkedHashMap<String, String>() {
          {
            put("女性", "female");
            put("男性", "male");
            put("その他", "extra");
          }
        });

       public static final String[] STUDENT_TYPE_LIST = new String[] {"小学生", "中学生", "高校生", "短大生", "大学生", "大学院生", "専門学校生"};
    }

    /**
     * クライアント設定
     */
    public static class ClientSettlement {
        public enum AccountType{
            OTHER((byte)0),
            PAYPER((byte)1),
            FIXED_AMOUNT((byte)2);

            private final byte id;

            private AccountType(final byte id) {
                this.id = id;
            }

            public byte get() {
                return id;
            }
        }

        public enum PaymentType{
            OTHER((byte)0),
            CARD((byte)1),
            MANUAL((byte)2);

            private final byte id;

            private PaymentType(final byte id) {
                this.id = id;
            }

            public byte get() {
                return id;
            }
        }

        public static String[] ACCOUNT_TYPE_LIST = new String[]{"その他","従量","定額"};

        public static String[] PAYMENT_TYPE_LIST = new String[]{"その他","カード決済","手動"};

        public static String[] PAYMENT_TYPE_SHOWING = new String[]{"その他","カード決済","請求書決済"};

    }


    /**
     * 案件
     */
    public static class Job {
        /** job name 最大長 */
        public static final int JOB_NAME = 100;

        public static final int CLIENT_DETAILS = 100;

        public static final int URL = 254;

        public static final int APPLICANT_COUNT = 3;

        public static final int CATCH_COPY = 50;

        public static final int IMG_CAPTION = 50;

        public static final int PLACE = 500;

        public static final int PLACE_MAX_LENGTH = 100;

        public static final int WORK_DETAILS = 500;

        public static final int WORK_DETAILS_MAX_LENGTH = 300;

        public static final int APPEARANCE_FEE = 7;

        public static final int TRANSPORTATION_FEE = 5;

        public static final int AGE = 3;

        public static final int NOTES = 500;

        public static final int SELECTION_METHOD = 300;

        public static final int FREE_QUESTION = 300;

        public static final int PICTURE_CAPTION = 50;

        /** 各項目共通 最大長 */
        public static final int COMMON_STR_MAX_LENGTH = 300;

        /** 案件詳細 最大長 */
        public static final int JOB_DETAILS = 2000;

        public static final int MOVIE_CAPTION = 100;

        /** 地方 */
        public static final String[] REGION = new String[]{"すべてのエリア","北海道・東北","関東","北陸・信越","東海","関西","中国","四国","九州・沖縄"};

        /** 地方 詳細*/
        public static final String[] REGION_DETAIL = new String[]{"北海道","東北","関東","中部","近畿","中国","四国","九州","沖縄","海外"};

        public static final String[] CLIENT_PREPARATION_TEXT = {"なし", "衣装", "ヘアメイク", "昼食", "宿泊施設", "機材", "PA エンジニア<", "マイク", "その他"};

        public static final String PREFACTURE_SELECT_ALL = "1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1";

        /** 地方わけ */
        public static int[] getPrefectureIdList(Integer regionValue){
            //int[] locAr = new int[]{0, 1, 3, 5, 7, 9, 11, 13, 15, 17, 19, 21, 23, 25, 27, 29, 31, 33, 35, 37, 39, 41, 43, 45, 47, 49, 51, 53, 55, 57, 59, 61, 63, 65, 67, 69, 71, 73, 75, 77, 79, 81, 83, 85, 87, 89, 91, 93};

            //北海道・東北
            if(regionValue == 1){
                return new int[]{1, 3, 5, 7, 9, 11, 13};

            //関東
            }else if(regionValue == 2){
                return new int[]{15, 17, 19, 21, 23, 25, 27};

            //中部
            }else if(regionValue == 3){
                return new int[]{29, 31, 33, 35, 37, 39, 41, 43, 45};

            //近畿
            }else if(regionValue == 4){
                return new int[]{47, 49, 51, 53, 55, 57, 59};

            //中国・四国
            }else if(regionValue == 5){
                return new int[]{61, 63, 65, 67, 69, 71, 73, 75, 77};

            //九州・沖縄
            }else if(regionValue == 6){
                return new int[]{79, 81, 83, 85, 87, 89, 91, 93};
            }else {
                return new int[0];
            }
        }

        /** 案件種別  */
        public static class Jobtype {

            public static final byte SUBSCRIBE = 0;
            public static final byte OFFER = 1;
        }

        /** 承認ステータス  */
        public static class  ApprovalStatus{

            /** 未承認 */
            public static final byte UNAPPROVED = 0;

            /** 申請中 */
            public static final byte APPLYING = 1;

            /** 承認済 */
            public static final byte APPROVEL = 2;

            /** 否認 */
            public static final byte DENIAL = 3;

            /** 取消 */
            public static final byte BLOCK = 4;


        }

        /** 公開ステータス */
        public static class PublicationStatus {

            /** 未公開 */
            public static final byte UNPUBLISHED = 0;

            /** 公開 */
            public static final byte PUBLICATION = 1;

            /** ブロック */
            //public static final byte BLOCK = 2;

        }

        /** 削除フラグ */
        public static class DeleteFlg {

            /** 削除しない */
            public static final boolean NOT_DELETE = false;

            /** 削除 */
            public static final boolean DELETE = true;

        }

    }

    /**
     * 応募者
     */
    public static class Subscriber {

    	/** shortname 最大長 */
        public static final int SHORT_NAME_MAX_LENGTH = 20;

        /** name 最大長 */
        public static final int NAME_MAX_LENGTH = 40;

        /** zip 最大長 */
        public static final int ZIP_MAX_LENGTH = 8;

        /** address 最大長 */
        public static final int ADDRESS_MAX_LENGTH = 200;

        /** freeQuestion 最大長 */
        public static final int FREEQUESTION_MAX_LENGTH = 1000;

        /** tel fax 最大長 */
        public static final int TEL_FAX_MAX_LENGTH = 13;

        /** email 最大長 */
        public static final int EMAIL_MAX_LENGTH = 250;

        //応募者決済ステータス
        public enum SettlementStatus{
            BEFORE((byte)0),
            SETTLEMENT_AFTER((byte)1),
            PASS_AFTER((byte)2);

            private final byte id;

            private SettlementStatus(final byte id) {
                this.id = id;
            }

            public byte get() {
                return id;
            }
        }


        /** 応募者ステータス  */
        public static class  SubscriberStatus{

        	/** 応募中 */
        	public static final byte APPLICANTS = 0;

        	/** 辞退 */
        	public static final byte REFUSAL = 1;

        	/** 合格 */
        	public static final byte PASS = 2;

        	/** 検討中 */
        	public static final byte SUBSTITUTE = 3;

        	/** 不合格 */
        	public static final byte NOT_PASS = 4;

        }
        /** 応募者ステータステキスト  */
        public static final int STATUS_TEXT_MAX_LENGTH = 30;
        
        /**
         * 応募者ステータステキスト
         */
        public static Map<Byte, String> SUBSCRIBER_STATUS_TEXT =
                Collections.unmodifiableMap(new LinkedHashMap<Byte, String>() {
                {
                  put((byte)0, "応募中");
                  put((byte)1, "辞退");
                  put((byte)2, "合格");
                  put((byte)3, "検討中");
                  put((byte)4, "不合格");
                }
              });

    }
    //決済設定
    public static class SettlementConfig{
        public enum Status{
            DISABLE((byte)0),
            ADMIN((byte)1);

            private final byte id;

            private Status(final byte id) {
                this.id = id;
            }

            public byte get() {
                return id;
            }
        }

    }

    // 決済
    public static class SettlementOrder{
        public enum Status{
            BEFORE((byte)0),
            AFTER((byte)1);

            private final byte id;

            private Status(final byte id) {
                this.id = id;
            }

            public byte get() {
                return id;
            }
        }

    }


    /**
     * オファー
     */
    public static class Offer {

    	public static final int NAME_LENGTH = 1000;

    	public static final int PLACE_LENGTH = 300;

    	public static final int STATON_LENGTH = 20;

    	public static final int DATE_LENGTH = 10;

    	public static final int CONDITIONS_LENGTH = 300;

    	public static final int NOTES_LENGTH = 1000;

    	public static final int URL_LENGTH = 300;

    	public static final int HASHTAG_LENGTH = 100;

    	public static final int EVENT_TITLE_LENGTH = 300;

    	public static final int SPONSOR_LENGTH = 300;

    	public static final int TARGET_LENGTH = 300;

    	public static final int STATUS_TEXT_LENGTH = 100;

        /** オファーステータス  */
        public static class  OfferStatus{

            /** オファー中 */
            public static final byte OFFERING = 6;

            /** 成立 */
            public static final byte ESTABLISHMENT = 8;

            /** 成立 */
            public static final byte WAITING_PAYMENT = 9;

            /** 検討中 */
            public static final byte SUBSTITUTE = 7;

            /** 不成立 */
            public static final byte NOT_ESTABLISHMENT = 2;

            public static final byte ESTABLISHED_AND_SETTLED = 10;

            public static final byte NOT_PASS = 3;

            public static final byte FAIL = 4;

        }

        public static class OfferStatusMessage{
            public static String STATUS_FAIL = "［クラウドキャスティング］選考結果が発表されました。"
                    +"判定の結果【不成立】となりました。"
                    +"選考結果は「お仕事履歴」からご確認ください"
                    +"https://cloudcasting.jp/cast/login-form";
        }

    }


    /**
     * メッセージ
     */
    public static class Message {

    	/** メッセージ 最大長 */
        public static final int MESSAGE_MAX_LENGTH = 2000;

        /** 既読フラグ */
        public static class ReadFlg {

            /** 未読 */
            public static final boolean NOT_READ = false;

            /** 既読 */
            public static final boolean READ = true;

        }

    }

    /**
     * メール
     */
    public static class Mail {

        /** メール送信元 */
        public static final String SENDER = "cc-info@cloudcasting.jp";
        /** メール宛先(開発) */
        public static final String DESTINATION = "error@cloudcasting.jp";
        /** HBLAB ADD */
        public static final String SUBJECT = "【クラウドキャスティング】新しいメッセージを受信しました";

        public static final String RECEIVER_NOTICES_CLIENT_REGISTRATION = "client-register@cloudcasting.jp";

        public static final String SUBJECT_OF_CUSTOMER_REGISTRATION = "CLIENTが新規登録を完了しました";

    }

    /**
     * 入力関連
     */
    public static class Input {
        /**
         * 半角英数正規表現
         */
        public static final String REGEXP_ALPHANUMERIC = "^[a-zA-Z0-9-_]+$";

        /**
         * Eメール正規表現
         *
         * @see <a href="http://www.w3.org/TR/html5/forms.html#valid-e-mail-address">W3C valid-e-mail-address</a>
         */
        public static final String REGEXP_EMAIL = "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$";

        /**
         * 半角数値正規表現
         */
        public static final String REGEXP_NUMERIC = "^[0-9]+$";

        /**
         * 半角数値に-を加えた正規表現
         */
        public static final String REGEXP_TELNUMERIC = "^[0-9-]+$";

        /**
         * 郵便番号用正規表現
         */
        public static final String REGEXP_ZIPNUMERIC = "^\\d{3}-\\d{4}$";

        /**
         * URL用半角英数字・記号含む正規表現
         */
        public static final String REGEXP_URL = "^(https?|ftp)(:\\/\\/[-_.!~*\\'()a-zA-Z0-9;\\/?:\\@&=+\\$,%#]+)$";
    }

    /**
     * 代理店
     */
    public static class Agency {
        /** agency name 最大長 */
        public static final int AGENCY_NAME_MAX_LENGTH = 40;

        /** agency kana 最大長 */
        public static final int AGENCY_KANA_MAX_LENGTH = 40;

        /** agency code 最大長 */
        public static final int AGENCY_CODE_MAX_LENGTH = 4;

    }

    /**
     * ジャンルタグ
     */
    public static class Genretag {
        /** Genretag name 最大長 */
        public static final int GENRETAG_NAME_MAX_LENGTH = 20;

        /** ステータス */
        public static class Status {
            /** 有効 */
            public static final byte ACTIVE = 1;
        }
    }

    /**
     * ジャンルリスト
     */
    public static class Genre {

        /**
         * ジャンルタグリスト
         */
        public static Map<Long, String> GENRES =
                Collections.unmodifiableMap(new LinkedHashMap<Long, String>() {
                    {
                        put((long)1, "モデル");
                        put((long)2, "インフルエンサー");
                        put((long)3, "タレント・著名人");
                        put((long)4, "専門家・スペシャリスト");
                        put((long)5, "キャンペーンモデル");
                        put((long)6, "アーティスト");
                        put((long)7, "芸人");
                        put((long)8, "アスリート");
                        put((long)9, "ライター");
                        put((long)10, "声優");
                        put((long)11, "クリエイター");
                        put((long)12, "俳優・女優");
                        put((long)13, "DJ");

                    }
                });
    }

    /**
     * ＣＳＶファイル
     */
    public static class Csv {
        /**
         * CSV 最大サイズ
         */
        public static final int CSV_FILE_MAX_SIZE = 2 * 1024 * 1024;

        /**
         * CSV 設定可能タイプ
         */
        public static final Set<String> CSV_FILE_CONTENT_TYPES = ImmutableSet.of("text/csv", "application/vnd.ms-excel");

        /**
         * CSV 設定可能タイプ文字列
         */
        public static final String CSV_FILE_CONTENT_TYPES_STRING = String.join(",", CSV_FILE_CONTENT_TYPES);

        /**
         * CSV 代理店ヘッダーコラムー名
         */
        public static final Map<SingularAttribute, String> AGENCY_CSV_HEADERS = ImmutableMap.<SingularAttribute, String>builder()
                .put(Agency_.id, "代理店ID")
                .put(Agency_.agencyName, "代理店名")
                .put(Agency_.agencyKana, "代理店カナ")
                .put(Agency_.agencyCode, "代理店コード")
                .put(Agency_.deleteFlag, "削除フラグ")
                .put(Agency_.version, "バージョン（排他用）")
                .build();

        /**
         * CSV 応募者ヘッダーコラムー名
         */
        public static final Map<SingularAttribute, String> SUBSCRIBER_CSV_HEADERS = ImmutableMap.<SingularAttribute, String>builder()
                .put(Subscriber_.id, "応募者ID")
                .put(Subscriber_.job, "案件")
                .put(Subscriber_.profileCode, "プロフィールコード(BMSより引用)")
                .put(Subscriber_.subscriberStatus, "応募者ステータス")
                .put(Subscriber_.subscriberStatusText, "応募者ステータステキスト")
                .put(Subscriber_.lastName, "氏")
                .put(Subscriber_.firstName, "名")
                .put(Subscriber_.nickname, "ニックネーム")
                .put(Subscriber_.age, "年齢")
                .put(Subscriber_.height, "身長")
                .put(Subscriber_.email, "メールアドレス")
                .put(Subscriber_.tel, "電話番号")
                .put(Subscriber_.zip, "郵便番号")
                .put(Subscriber_.address, "住所")
                .put(Subscriber_.freeAnswer1, "自由質問項目1回答")
                .put(Subscriber_.freeAnswer2, "自由質問項目2回答")
                .put(Subscriber_.freeAnswer3, "自由質問項目3回答")
                .put(Subscriber_.freeAnswer4, "自由質問項目4回答")
                .put(Subscriber_.freeAnswer5, "自由質問項目5回答")
                .put(Subscriber_.picture1, "写真1")
                .put(Subscriber_.picture2, "写真2")
                .put(Subscriber_.version, "バージョン（排他用）")
                .put(Subscriber_.registerDatetime, "登録日時")
                .build();

    }

    /**
     * キャストレポート
     */
    public static class Report {

    	public static class Attendance {
            /** 参加 */
            public static final byte PRESENCE = 1;

            /** 不参加 */
            public static final byte ABSENCE = 2;
    	}

    	public static class ReporterType {
            /** クライアント */
            public static final byte CLIENT = 1;

            /** キャスト */
            public static final byte CAST = 2;
    	}
    }

    /**
     * 通知
     */
    public static class Notice {

        /** タイトル 最大長 */
        public static final int TITLE_MAX_LENGTH = 100;

        /** メッセージ 最大長 */
        public static final int DETAIL_MAX_LENGTH = 2000;

        /** URL 最大長 */
        public static final int URL_MAX_LENGTH = 255;

    }

    /**
     * お知らせ
     */
    public static class Notification {
        public static Map<Byte, String> GENRE =
                Collections.unmodifiableMap(new LinkedHashMap<Byte, String>() {
                    {
                        put((byte)0, "ニュース");
                        put((byte)1, "お知らせ");
                        put((byte)2, "重要");
                    }
                });


    }


    /**
     * 画面表示用案件ステータス
     */
    public static class JobStatusCodes {
        /** 下書き */
        public static final int DISP_STATUS_DRAFT = 1;
        /** 取下げ */
        public static final int DISP_STATUS_WITHDRAWAL = 2;
        /** 事務局否認 */
        public static final int DISP_STATUS_DENIAL = 3;
        /** 申請中 */
        public static final int DISP_STATUS_APPLYING = 4;
        /** 承認済 */
        public static final int DISP_STATUS_APPROVED = 5;
        /** 募集中 */
        public static final int DISP_STATUS_WANTED = 6;
        /** 募集終了 */
        public static final int DISP_STATUS_POST_EXIT = 7;
        /** 未選考あり */
        public static final int DISP_STATUS_NOT_DECISION = 8;
        /** 未決済 */
        public static final int DISP_STATUS_OUTSTANDING = 9;
        /** キャスト評価待ち */
        public static final int DISP_STATUS_UNRATED = 10;
        /** 完了 */
        public static final int DISP_STATUS_DONE = 11;
        /** オファー中 */
        public static final int DISP_STATUS_IN_OFFER = 12;
        /** 不成立（キャスト） */
        public static final int DISP_STATUS_FAILURE_CAST = 13;
        /** 不成立（回答期限） */
        public static final int DISP_STATUS_FAILURE_EXPIRED = 14;
        /** キャスト承諾済み */
        public static final int DISP_STATUS_CONSENT = 15;
    }

    /**
     * castlist
     */
    public static class Castlist {
        /** 最大桁数 */
        // URLコード
        public static final int URLCODE_MIN_LENGTH = 3;
        public static final int URLCODE_MAX_LENGTH = 25;
        // Castlist名
        public static final int NAME_MAX_LENGTH = 255;
        public static final int CAPTION_MAX_LENGTH = 50;
        /** ※検索エンジン仕様により変更される可能性あり */
        // タイトル
        public static final int TITLE_MAX_LENGTH = 50;
        // ディスクリプション
        public static final int DESCRIPTION_MAX_LENGTH = 300;
        // 優先順位
        public static final int RANK_MAX_LENGTH = 6;
    }

    /**
     * スキル設定
     */
    public static class Skill {
        //タイトル
        public static final int TITLE_MAX_LENGTH = 40;
        //詳細
        public static final int DETAIL_MAX_LENGTH = 100;
        //注意事項
        public static final int CAUTION_MAX_LENGTH = 100;
    }

    /**
     * キャスト検索設定
     */
    public static class Search {

        public static class Method {

            // or
            public static final byte OR = 1;

            // and
            public static final byte AND = 2;

            // default
            public static final byte DEFAULT = OR;
        }

    }

    /**
     * クライアントアカウント
     */
    public static class ClientAccount {

        public static final String[] IMAGE_NAMES = { "icon" };

    }

    /**
     * クライアントアカウント申請
     */
    public static class ClientAccountRequest {

        public static final String HEADER =
        "---------------------------------------------------------------------\n"
                + "本メールは企業情報変更申請への自動返信です。\n"
                + "---------------------------------------------------------------------\n"
                + "\n"
                + "この度は企業情報変更申請ありがとうございました。\n"
                + "１～２営業日以内でご連絡致しますので、暫くお待ち下さい。\n"
                + "ご不明な点、送信内容に誤りなどございましたら、下記連絡先まで直接\n"
                + "お問い合わせください。\n";

        public static final String FOOTER =
        "******************************************\n"
                + "クラウドキャスティング事務局\n"
                + "平日10：00～19：00（土日祝日休み）\n"
                + "client-support@cloudcasting.jp\n"
                + "\n"
                + "BIJIN&Co.株式会社\n"
                + CompanyDetail.ADDRESS
                + "https://www.bijin-co.jp/\n"
                + "******************************************";

        public static String[] IMAGE_NAMES = { "identification1", "identification2", "identification3", "identification4" };

        public static String DIRCTORY = "tmp/client/account_change_reqest";

    }

    /**
     * OfferReject関連
     */
    public static class OfferReject{

        /**
         * [指名案件　拒否種別]の表示に使用するアイテム
         */
        public static Map<Byte, String> REJECT_TYPES =
            Collections.unmodifiableMap(new LinkedHashMap<Byte, String>() {
                {
                    put((byte)0, "選択してください");
                    put((byte)1, "スケジュール");
                    put((byte)2, "掲示報酬");
                    put((byte)3, "契約内容");
                    put((byte)4, "他社との契約");
                    put((byte)5, "企画趣旨");
                    put((byte)6, "その他");
                }
            });

        /**
         * [指名案件　希望時間タイプ]の表示に使用するアイテム
         */
        public static Map<Byte, String> PREFERRED_TIME_TYPES =
            Collections.unmodifiableMap(new LinkedHashMap<Byte, String>(){
                {
                    put((byte)0, "時間を選択");
                    put((byte)1, "時間指定なし");
                    put((byte)2, "6時〜12時");
                    put((byte)3, "12時〜18時");
                    put((byte)4, "18時〜24時");
                }
            });

    }
    /**
     * アライアンス
     */
    public static class Alliance {
        /** name 最大長 */
        public static final int NAME_MAX_LENGTH = 100;

        /** subdomain 最大長 */
        public static final int SUBDOMAIN_MAX_LENGTH = 20;

        public static Map<String, Integer> SHOW_CAST_FLG =
                Collections.unmodifiableMap(new LinkedHashMap<String, Integer>() {
                    {
                        put("オフ", 0);
                        put("オン", 1);
                    }
                });
    }

    // hblab add 18/03/2021

    public static class OfferType {

        public static final int LABEL = 50;

        public static final int VALUE = 11;

        public static final int DESCRIPTION = 500;

        public static final int TAG_NAME = 50;

        public static final int ORDERNUM = 11;

    }

    // end hblab add 18/03/2021

    // hblab add 18/05/2021
    public static class RegexConstants {
        public static final String SELECT_ALL = ".*";

        public static final String PROFILE_CODE_PATTERN = "^[0-9a-zA-Z]+$";

        public static final String YOUTUBE_ID_PATTERN = "(?<=watch\\?v=|/videos/|youtu.be\\/|\\/v\\/|\\/e\\/|watch\\?v%3D|watch\\?feature=player_embedded&v=|%2Fvideos%2F|youtu.be%2F|%2Fv%2F)[^#\\&\\?\\n]*";
    }


    public static class CandidateFlags {
        public static String[] CANDIDATE_FLAGS = new String[]{"非候補者","候補者"};
    }
    // Hblab 2021/08/01 add label for send mail support
    public static class CastSupport {
        public static Map<Long, String> CONTACT_TYPE_LABEL = new HashMap<>();
        public static Map<String, String> PROFILE_IMAGE_LABEL = new HashMap<>();
        static {
            CONTACT_TYPE_LABEL.put(1L, "ログインIDを忘れてしまいました");
            CONTACT_TYPE_LABEL.put(2L, "プロフィール画像が登録出来ません");
            CONTACT_TYPE_LABEL.put(3L, "掲載中の【募集】オファーについて");
            CONTACT_TYPE_LABEL.put(4L, "【応募中】のオファーについて");
            CONTACT_TYPE_LABEL.put(5L, "メッセージの送信ができません");
            CONTACT_TYPE_LABEL.put(6L, "クライアント様からの連絡が来ません");
            CONTACT_TYPE_LABEL.put(7L, "SNSのDMに直接オファーがきました");
            CONTACT_TYPE_LABEL.put(8L, "その他");

            PROFILE_IMAGE_LABEL.put("image1", "【 メイン【顔アップ】画像 】");
            PROFILE_IMAGE_LABEL.put("image2", "【【全身】画像 】");
            PROFILE_IMAGE_LABEL.put("image3", "【【出演実績1】画像 】");
            PROFILE_IMAGE_LABEL.put("image4", "【【出演実績2】画像 】");
            PROFILE_IMAGE_LABEL.put("screenShot", "【 スクリーンショット 】");
        }

        public static String DIRECTORY = "tmp/cast_support/mail";
        public static String MAIL_TO = "cast-contact@cloudcasting.jp";
    }

 // hblab add 25/08/2021
    public static class OpenProvider{
        public static String PRE_REGISTER_REGISTRATION_ID = "register";
        public static String PRE_LOGIN_REGISTRATION_ID = "login";
        public static String PRE_CONNECT_REGISTRATION_ID = "connect";
        public static String PRE_AUTHORIZE_URL = "/oauth2/authorization/";
        public static String UNLINK_WITHLAB_TITLE = "Unlink with WithLab";
        public static String UNLINK_COMMON_TITLE = "Unlink with CommonID";
        public static String SESSION_AUTHORITIES_NAME = "OAUTH2_AUTHORITIES";
        public static String SESSION_DATA = "OIDC";
        public static String SESSION_AUTH = "AUTH";
        public static String URL_SESSION_NAME = "URL";
        public static String NONCE = "nonce";
    }
 // hblab add 25/08/2021

    /**
     * Emails, phone numbers, ...
     */
    public static class Contact {
        public static String CONTACT_PHONE_NUMBER_TYPE1 = "05038164240";
        public static String CONTACT_PHONE_NUMBER_TYPE2 = "050-3816-4240";
    }

    /**
     * Model like
     */
    public static class ModelLike {
        public static Byte ENABLED = 1;
        public static Byte DISABLED = 0;
    }

    /**
     * Countries value
     */
    public static class Country {
        public static String JAPAN = "JP";
    }

    /**
     * Format of date time
     */
    public static class DateTimeFormat {
        public static String OFFER_DEADLINE_FOR_REPLY = "yyyy/MM/dd HH:mm";
    }

    /**
     * Enterprise offer status text
     */
    public static class EnterpriseOfferStatusText {
        public static String UNSETTLED = "承諾（選考待ち）";
        public static String SETTLED = "成立（合格）";
        public static String CONSIDER = "キャスト検討中";
        public static String UNSUCCESS = "不成立";
        public static String NOT_EXPRIED = "回答待ち";
        public static String EXPRIED = "回答期限切れ";
        public static String NOT_PASS = "辞退";
        public static String SUBSTITUTE = "キャスト検討中";
        public static String CANCEL_BY_CAST = "キャスト都合キャンセル";
        public static String CANCEL_BY_CLIENT = "クライアント都合キャンセル";
    }

    /**
     * Enterprise subscriber status text
     */
    public static class EnterpriseSubscriberStatusText {
        public static String UNSETTLED = "決済待ち";
        public static String SETTLED = "起用確定";
        public static String CONSIDER = "検討中";
        public static String UNSUCCESS = "不採用";
        public static String CANCEL_BY_CAST = "キャスト都合キャンセル";
        public static String CANCEL_BY_CLIENT = "クライアント都合キャンセル";
    }

    /**
     * Auto message offer status
     */
    public static class AutoMessageOfferStatus {
        public static byte CONSIDER = 7;
        public static byte UNSUCCESS = 4;
        public static byte ACCEPT = 8;
        public static byte REFUSE = 3;
        public static byte ADMIN_REFUSE = 2;
        public static byte SETTLEMENT_COMPLETE = 10;
    }

    public static class CHARACTERS {
        public static String SPACE = " ";
        public static String BACK_SLASH = "\\";
        public static String FORWARD_SLASH = "/";
    }

    public static class Line {
        public static String LineNotification = "新しいメッセージを受信しました。ログインして「メッセージ」をご確認ください。メッセージ内容によっては返信が必要な場合があります。その際は＜至急ご返信＞をお願いします。https://cloudcasting.jp/cast/login-form";

    }

    public static class System {
        public static class Message {
            public static final Long SENDER_ID = 0L;
            public static final byte SENDER_TYPE = -1;
            public static final Long RECEIVER_ID = 0L;
            public static final byte RECEIVER_TYPE = -1;
            public static final byte DISPLAY_FLAG_TO_CLIENT = 1;
            public static final byte DISPLAY_FLAG_TO_CAST = 2;
        }
    }
}

