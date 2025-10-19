package jp.cloudcasting.bijin.portal;

/**
 *  Message constants
 */
public class MessageConstants {
    public static final String UPDATE_STATUS_FROM_SYSTEM = "ステータスが【%s】に変更されました。";
    public static final String UPDATE_STATUS_MESSAGE_FROM_ADMIN = "ステータスを【%s】に変更しました。\n"; // %s is 【合格】, 【検討中】 or 【不合格】
    public static final String UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_PASS = UPDATE_STATUS_FROM_SYSTEM + "\n" +
            "\n" +
            "『オファー管理』から決済に進みオファーを確定させてください。\n";
    public static final String UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_REVIEW = UPDATE_STATUS_FROM_SYSTEM + "\n" +
            "\n" +
            "オファー条件の確認はメッセージ上で行ってください。\n";
    public static final String UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_FAIL_OFFER = UPDATE_STATUS_FROM_SYSTEM + "\n" +
            "\n" +
            "このキャストを起用したい場合は改めて指名オファーを作成、申請してください。\n\n" +
            "[link]https://%scloudcasting.jp/client/cast-offer?casts=%s[/link]";
    public static final String UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CLIENT_FAIL_SUBSCRIBER = UPDATE_STATUS_FROM_SYSTEM + "\n" +
            "\n" +
            "このキャストを起用したい場合は改めて指名オファーを作成、申請してください。\n\n" +
            "[link]https://%scloudcasting.jp/client/cast-offer?casts=%s[/link]";
    public static final String UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_PASS = UPDATE_STATUS_FROM_SYSTEM + "\n" +
            "\n" +
            "クライアントの決済をお待ちください。\n";
    public static final String UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_REVIEW = UPDATE_STATUS_FROM_SYSTEM + "\n" +
            "\n" +
            "オファー条件の確認はメッセージ上で行ってください。\n";
    public static final String UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_FAIL_OFFER = UPDATE_STATUS_FROM_SYSTEM + "\n";
    public static final String UPDATE_STATUS_MESSAGE_FROM_SYSTEM_TO_CAST_FAIL_SUBSCRIBER = UPDATE_STATUS_FROM_SYSTEM + "\n";

    public static final String CAST_REGISTER_DRAFT = "[事務局からのお知らせ]\n" +
            "投稿の下書きの申請がございました。クライアントは確認してください。\n";

    public static final String PAYMENT_SUCCESSFUL_MESSAGE = "[事務局からのお知らせ]\n" +
            "本案件は投稿の下書きの提出が必須となっております。\n";

    public static final String CLIENT_FEEDBACK_AND_DRAFT_STATUS_CHANGED_MESSAGE = "[事務局からのお知らせ]\n" +
            "投稿の下書きの回答がございました。キャストは確認してください。\n" +
            "※投稿日はオファー内容またはメッセージ内容を確認してください。\n";

    public static final String REPORT_SENT_FROM_CAST_MESSAGE = "[事務局からのお知らせ]\n" +
            "投稿の報告がございました。\n" +
            "クライアントは確認してください。\n";

    public static final String REPORT_RESENT_FROM_CAST_MESSAGE = "[事務局からのお知らせ]\n" +
            "投稿の再報告がございました。\n" +
            "クライアントは確認してください。\n";

    public static final String REPORT_INSIGHT_SENT_FROM_CAST_MESSAGE = "[事務局からのお知らせ]\n" +
            "インサイトの報告がございました。\n" +
            "クライアントは確認してください。\n";

    public static final String REPORT_INSIGHT_RESENT_FROM_CAST_MESSAGE = "[事務局からのお知らせ]\n" +
            "インサイトの再報告がございました。\n" +
            "クライアントは確認してください。\n";
}
