package jp.cloudcasting.bijin.portal;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;
/**
 * エンタープライズ用定数定義クラス
 */
public class EnterpriseConstants {

    public static class URL {

        public static final String REQUEST_MAPPING_ROOT = "";
        public static final String REQUEST_MAPPING_HOME = "home";
        public static final String REQUEST_MAPPING_INFO = "info";
        public static final String REQUEST_MAPPING_UPDATE = "update";
        public static final String REQUEST_MAPPING_CREATE_OFFER = "create-offer";
        public static final String REQUEST_MAPPING_OFFER_RECRUIT = "offer-recruit";
        public static final String REQUEST_MAPPING_OFFER_NOMINATE = "offer-nominate";
        public static final String REQUEST_MAPPING_CAST_LIST = "cast-list";
        public static final String REQUEST_MAPPING_CAST_TAG = "cast-tag";
        public static final String REQUEST_MAPPING_CAST_CSV = "cast-csv";
        public static final String REQUEST_MAPPING_ENTRY = "entry";
        public static final String REQUEST_MAPPING_ENTRY_OFFER = "entry-offer";

        public static final String REQUEST_MAPPING_ENTRY_SUGGESTION = "entry-suggestion";
        public static final String REQUEST_MAPPING_ENTRY_SUBSCRIBE = "entry-subscribe";
        public static final String REQUEST_MAPPING_ENTRY_NOMINATE = "entry-nominate";
        public static final String REQUEST_MAPPING_OFFER_HISTORY = "offer-history";
        public static final String REQUEST_MAPPING_MESSAGE_CAST = "message-cast";
        public static final String REQUEST_MAPPING_MESSAGE_CLIENT = "message-client";
        public static final String REQUEST_MAPPING_OFFER_DETAIL = "message-client/offer-detail";
        public static final String REQUEST_MAPPING_MESSAGE_DETAIL = "message-client/message-detail";
        public static final String REQUEST_MAPPING_REPORT = "message-client/report";
        public static final String REQUEST_MAPPING_DRAFT_DETAIL = "message-client/{jobId}/{modelId}/draft/draft-detail/{snsPostDraftId}";
        public static final String REQUEST_MAPPING_IMAGE_DRAFT = "message-client/{jobId}/{modelId}/draft/{snsPostDraftId}/image";
        public static final String REQUEST_MAPPING_MOVIE_DRAFT = "message-client/{jobId}/{modelId}/draft/{snsPostDraftId}/movie";
        public static final String REQUEST_MAPPING_TEXT_DRAFT = "message-client/{jobId}/{modelId}/draft/{snsPostDraftId}/text";
        public static final String REQUEST_MAPPING_TEXT_DRAFT_EDIT = "message-client/{jobId}/{modelId}/draft/{snsPostDraftId}/text/edit";
        public static final String REQUEST_MAPPING_NOTE_DRAFT = "message-client/{jobId}/{modelId}/draft/{snsPostDraftId}/note";
        public static final String REQUEST_MAPPING_NOTE_DRAFT_EDIT = "message-client/{jobId}/{modelId}/draft/{snsPostDraftId}/note/edit";
        public static final String REQUEST_MAPPING_REPLY_DRAFT = "message-client/{jobId}/{modelId}/draft/{snsPostDraftId}/reply";
        public static final String REQUEST_MAPPING_REPORT_DETAIL = "message-client/{jobId}/{modelId}/report/report-detail/{snsPostReportId}";
        public static final String REQUEST_MAPPING_CREATE_REPORT = "message-client/{jobId}/{modelId}/report/create-report/{snsPostReportId}";
        public static final String REQUEST_MAPPING_CREATE_INSIGHT = "message-client/{jobId}/{modelId}/insight/create-insight/{snsPostReportId}";
        public static final String REQUEST_MAPPING_MESSAGE_OFFER = "message-offer";
        public static final String REQUEST_MAPPING_REGISTER_CAST = "regist";
        public static final String REQUEST_MAPPING_REGISTER_CLIENT = "client-regist";
        public static final String REQUEST_MAPPING_CLIENT_OFFER = "client-offer";
        public static final String REQUEST_MAPPING_SETTING = "setting";
        public static final String REQUEST_MAPPING_REGIST_PAGE_CAST = "regist-page-cast";
        public static final String REQUEST_MAPPING_REGIST_PAGE_CLIENT = "regist-page-client";
        public static final String REQUEST_MAPPING_CANCEL_POLICY = "cancel-policy";
        public static final String REQUEST_MAPPING_PAYMENT_STATEMENT = "payment-statement";

        public static final String LINK_BASE = "/enterprise";
        public static final String LINK_TO_HOME = LINK_BASE + "/" + REQUEST_MAPPING_HOME;
        public static final String LINK_TO_INFO = LINK_BASE + "/" + REQUEST_MAPPING_INFO;
        public static final String LINK_TO_UPDATE = LINK_BASE + "/" + REQUEST_MAPPING_UPDATE;
        public static final String LINK_TO_CREATE_OFFER = LINK_BASE + "/" + REQUEST_MAPPING_CREATE_OFFER;
        public static final String LINK_TO_OFFER_RECRUIT = LINK_BASE + "/" + REQUEST_MAPPING_OFFER_RECRUIT;
        public static final String LINK_TO_CAST_LIST = LINK_BASE + "/" + REQUEST_MAPPING_CAST_LIST;
        public static final String LINK_TO_CAST_TAG = LINK_BASE + "/" + REQUEST_MAPPING_CAST_TAG;
        public static final String LINK_TO_CAST_CSV = LINK_BASE + "/" + REQUEST_MAPPING_CAST_CSV;
        public static final String LINK_TO_ENTRY = LINK_BASE + "/" + REQUEST_MAPPING_ENTRY;
        public static final String LINK_TO_ENTRY_OFFER = LINK_BASE + "/" + REQUEST_MAPPING_ENTRY_OFFER;
        public static final String LINK_TO_ENTRY_SUGGESTION = LINK_BASE + "/" + REQUEST_MAPPING_ENTRY_SUGGESTION;
        public static final String LINK_TO_ENTRY_SUBSCRIBE = LINK_BASE + "/" + REQUEST_MAPPING_ENTRY_SUBSCRIBE;
        public static final String LINK_TO_ENTRY_NOMINATE = LINK_BASE + "/" + REQUEST_MAPPING_ENTRY_NOMINATE;
        public static final String LINK_TO_OFFER_HISTORY = LINK_BASE + "/" + REQUEST_MAPPING_OFFER_HISTORY;
        public static final String LINK_TO_MESSAGE_CAST = LINK_BASE + "/" + REQUEST_MAPPING_MESSAGE_CAST;
        public static final String LINK_TO_MESSAGE_CLIENT = LINK_BASE + "/" + REQUEST_MAPPING_MESSAGE_CLIENT;
        public static final String LINK_TO_MESSAGE_OFFER = LINK_BASE + "/" + REQUEST_MAPPING_MESSAGE_OFFER;
        public static final String LINK_TO_REGISTER_CAST = LINK_BASE + "/" + REQUEST_MAPPING_REGISTER_CAST;
        public static final String LINK_TO_REGISTER_CLIENT = LINK_BASE + "/" + REQUEST_MAPPING_REGISTER_CLIENT;
        public static final String LINK_TO_CLIENT_OFFER = LINK_BASE + "/" + REQUEST_MAPPING_CLIENT_OFFER;
        public static final String LINK_TO_SETTING = LINK_BASE + "/" + REQUEST_MAPPING_SETTING;
        public static final String LINK_TO_REGIST_PAGE_CAST = LINK_BASE + "/" + REQUEST_MAPPING_REGIST_PAGE_CAST;
        public static final String LINK_TO_REGIST_PAGE_CLIENT = LINK_BASE + "/" + REQUEST_MAPPING_REGIST_PAGE_CLIENT;
        public static final String LINK_TO_CANCEL_POLICY = LINK_BASE + "/" + REQUEST_MAPPING_CANCEL_POLICY;

    }

    /**
     * 更新情報
     */
    public static class UpdateInformation {
        public static final byte JOB_SETTLEMENT_COMPLETED = 1;
        public static final byte CLIENT_MESSAGE_RECEIVED = 2;
        public static final byte CAST_OFFERED = 3;
        public static final byte JOB_APPROVED = 4;
        public static final byte CAST_MESSAGE_RECEIVED = 5;
    }


    /**
     * 描画関連
     */
    public static class View {

        // アカウント編集のメールリンク
        public static final String LINK_TO_UPDATE_CAST =
                "mailto:" +
                        "prod-support@cloudcasting.jp" +
                        "?subject=【アカウント情報変更申請】" +
                        "&body=CLOUDUCASTING 運営事務局 御中%0D%0A" +
                        "%0D%0A" +
                        "登録アカウント内容を以下に変更をお願いします。%0D%0A" +
                        "----------------%0D%0A" +
                        "＜変更理由＞%0D%0A" +
                        "＊アカウント情報変更の理由をご記入ください。%0D%0A" +
                        "%0D%0A" +
                        "----------------%0D%0A" +
                        "アカウント名：%0D%0A" +
                        "アカウント名（カナ）：%0D%0A" +
                        "メールアドレス：%0D%0A" +
                        "担当者名：%0D%0A" +
                        "担当者名（カナ）：%0D%0A" +
                        "電話番号：%0D%0A" +
                        "郵便番号：%0D%0A" +
                        "都道府県：%0D%0A" +
                        "住所：%0D%0A" +
                        "----------------%0D%0A";

        // homeのお知らせ表示件数
        public static final int SIZE_OF_NOTIFICATION_ON_HOME = 3;

        // homeの更新表示件数
        public static final int SIZE_OF_UPDATE_ON_HOME = 3;

        // 1ページの表示件数
        public static final int SIZE_PER_PAGE = 20;

        // 1ページの最小表示件数
        public static final int MINIMUN_SIZE_PER_PAGE = 3;

        // デフォルトのページ番号
        public static final int DEFAULT_START_PAGE_NUMBER = 1;

        // ページネーションのリンク数
        public static final int PAGE_LINK_MAX_NUM = 5;

        public static final int NOTICE_PAGE_SIZE =10;
    }

    /**
     * スキル関連
     */
    public static class Skill {
        public static final List<Integer> SKILL_INDEXES = new ArrayList<Integer>() {
            {
                add(0);
                add(1);
                add(2);
                add(3);
                add(4);
                add(5);
                add(6);
                add(7);
            }
        };
    }

    public static class Agency {
        public static final byte AUTHORITY_LOW = 1;
        public static final byte AUTHORITY_HIGH = 2;
    }

    /**
     * キャスト関連
     */
    public static class Cast {

        /**
         * キャスト管理のソートデフォルト
         */
        public static final int SORT_DEFAULT = 0;

        /**
         * 並び替えの要素
         */
        public static final List<Map<String, String>> SORT = new ArrayList<Map<String, String>>() {
            {
                add(new HashMap<String, String>() {
                    {
                        put("column", "u.created");
                        put("order", "DESC");
                        put("label", "新着順");
                    }
                });
                add(new HashMap<String, String>() {
                    {
                        put("column", "m.instagram_follower_count");
                        put("order", "DESC");
                        put("label", "Instagram");
                    }
                });
                add(new HashMap<String, String>() {
                    {
                        put("column", "m.twitter_follower_count");
                        put("order", "DESC");
                        put("label", "Twitter");
                    }
                });
                add(new HashMap<String, String>() {
                    {
                        put("column", "sns.youtube_channel_registered_count");
                        put("order", "DESC");
                        put("label", "YouTube");
                    }
                });
                add(new HashMap<String, String>() {
                    {
                        put("column", "sns.tiktok_follower_count");
                        put("order", "DESC");
                        put("label", "TikTok");
                    }
                });
                add(new HashMap<String, String>() {
                    {
                        put("column", "m.average_evaluation");
                        put("order", "DESC");
                        put("label", "評価");
                    }
                });
            }
        };

        /**
         * radio buttonの表示に使用するアイテム
         */
        public static Map<String, String> GENDERS =
                Collections.unmodifiableMap(new LinkedHashMap<String, String>() {
                    {
                        put("female", "女性");
                        put("male", "男性");
                        put("extra", "その他");
                        put(null, "---");
                    }
                });

        /**
         * 結婚
         */
        public static Map<String, Boolean> MARRIAGE_TYPES =
                Collections.unmodifiableMap(new LinkedHashMap<String, Boolean>() {
                    {
                        put("未婚", false);
                        put("既婚", true);
                        put("---", null);
                    }
                });

        public static Map<String, Boolean> HAS_CHILDREN =
                Collections.unmodifiableMap(new LinkedHashMap<String, Boolean>() {
                    {
                        put("なし", false);
                        put("あり", true);
                        put("---", null);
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


    }

    /**
     * エンタープライズ用メッセージのアップロードディレクトリ
     */
    public static class Messages {
        public static final String MESSAGE_UPLOAD_DIRECTORY = "/uploaded/common-message/";
    }


    /**
     * タグ関連
     */
    public static class EnterpriseTags {

        public static final String TAG_UPLOADED_FILE_LABEL = "image";
        public static final String TAG_UPLOAD_DIRECTORY = "enterprise_tag";

        public static final String SORT_SELECTED = "created_at";

        /**
         * 並び替えの要素
         */
        public static final List<Map<String, String>> SORT_ITEMS = new ArrayList<Map<String, String>>() {
            {
                add(new HashMap<String, String>() {
                    {
                        put("value", "created_at");
                        put("label", "新着順");
                    }
                });
                add(new HashMap<String, String>() {
                    {
                        put("value", "models");
                        put("label", "登録人数順");
                    }
                });
                add(new HashMap<String, String>() {
                    {
                        put("value", "label");
                        put("label", "あいうえお順");
                    }
                });
            }
        };


    }


}

