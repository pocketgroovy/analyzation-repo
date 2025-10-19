package jp.cloudcasting.bijin.portal.helper.enterprise;

import jp.cloudcasting.bijin.portal.Constants;
import org.springframework.stereotype.Component;
import jp.cloudcasting.bijin.portal.EnterpriseConstants;

@Component
public class EnterpriseUpdateInformationHelper {

    // 所属コードをもつキャストが新たに起用確定した場合（決済完了）（募集）
    public static final String COMPLETE_SETTLEMENT_SUBSCRIBER_SQL =
                "SELECT " +
                    "j.id AS object_id, " +
                    "1 AS type, " +
                    "u.name AS user_name, " +
                    "j.job_name AS job_name, " +
                    "m.agency_code AS agency_code, " +
                    "so.register_datetime AS created_at " +
                "FROM " +
                    "model m " +
                "INNER JOIN user u ON u.id = m.user_id " +
                "INNER JOIN subscriber s ON u.id = s.model_id " +
                "INNER JOIN job j ON s.job_id = j.id " +
                "INNER JOIN settlement_order so ON j.id = so.job_id " +
                "WHERE " +
                    "m.organizer_id IN (:productionIds) " +
                    "AND so.register_datetime >= :criteriaDate " +
                    "AND u.user_status = 1 " +
                    "AND (so.status = 1 OR so.status = 2)" +
                    "AND s.subscriber_status = 2 " +
                    "AND (s.settlement_status = 1 OR s.settlement_status = 2)" +
                    "AND j.approval_status = 2 ";

    // 所属コードをもつキャストが新たに起用確定した場合（決済完了）（指名）
    public static final String COMPLETE_SETTLEMENT_OFFER_SQL =
            "SELECT " +
                    "j.id AS object_id, " +
                    "1 AS type, " +
                    "u.name AS user_name, " +
                    "j.job_name AS job_name, " +
                    "m.agency_code AS agency_code, " +
                    "so.register_datetime AS created_at " +
                    "FROM model m " +
                    "INNER JOIN user u ON u.id = m.user_id " +
                    "INNER JOIN offer o ON u.id = o.receiver_id " +
                    "INNER JOIN job j ON o.job_id = j.id " +
                    "INNER JOIN settlement_order so ON j.id = so.job_id " +
                    "WHERE " +
                    "m.organizer_id IN (:productionIds) " +
                    "AND so.register_datetime >= :criteriaDate " +
                    "AND u.user_status = 1 " +
                    "AND o.status = 10 " +
                    "AND (so.status = 1 OR so.status = 2)";


    // 所属コードをもつキャストにメッセージが届いた場合（募集）
    public static final String HAS_MESSAGE_SUBSCRIBER =
            "SELECT " +
                    "j.id AS object_id, " +
                    "2 AS type, " +
                    "u.name AS user_name, " +
                    "j.job_name AS job_name, " +
                    "m.agency_code AS agency_code, " +
                    "ms.sender_datetime AS created_at " +
                    "FROM message ms " +
                    "INNER JOIN subscriber s ON ms.subscriber_id = s.id " +
                    "INNER JOIN job j ON s.job_id = j.id " +
                    "INNER JOIN user u ON u.id = ms.receiver_id " +
                    "INNER JOIN model m ON m.user_id = u.id " +
                    "WHERE " +
                    "m.organizer_id IN (:productionIds) " +
                    "AND ms.sender_datetime >= :criteriaDate " +
                    "AND u.user_status = 1 " +
                    "AND ms.sender_id <> m.organizer_id ";

    // 所属コードをもつキャストにメッセージが届いた場合（指名）
    public static final String HAS_MESSAGE_OFFER =
            "SELECT " +
                    "j.id AS object_id, " +
                    "2 AS type, " +
                    "u.name AS user_name, " +
                    "j.job_name AS job_name, " +
                    "m.agency_code AS agency_code, " +
                    "ms.sender_datetime AS created_at " +
                    "FROM message ms " +
                    "INNER JOIN offer o ON ms.offer_id = o.id " +
                    "INNER JOIN job j ON o.job_id = j.id " +
                    "INNER JOIN user u ON u.id = ms.receiver_id " +
                    "INNER JOIN model m ON m.user_id = u.id " +
                    "WHERE " +
                    "m.organizer_id IN (:productionIds) " +
                    "AND ms.sender_datetime >= :criteriaDate " +
                    "AND u.user_status = 1 " +
                    "AND ms.sender_id <> m.organizer_id ";

    // 所属コードをもつキャストに指名オファーが届いた場合
    public static final String HAS_OFFER =
            "SELECT " +
                    "j.id AS object_id, " +
                    "3 AS type, " +
                    "u.name AS user_name, " +
                    "j.job_name AS job_name, " +
                    "m.agency_code AS agency_code, " +
                    "o.register_datetime AS created_at " +
                    "FROM model m " +
                    "INNER JOIN user u ON u.id = m.user_id " +
                    "INNER JOIN offer o ON u.id = o.receiver_id " +
                    "INNER JOIN job j ON o.job_id = j.id " +
                    "WHERE " +
                    "m.organizer_id IN (:productionIds) " +
                    "AND j.recruitment_start_datetime >= :criteriaDate " +
                    "AND j.recruitment_start_datetime < :criteriaEndDate " +
                    "AND u.user_status = 1 " +
                    "AND j.approval_status = 2 " +
                    "AND o.status = 6 ";

    // 登録したオファーが承認された場合（募集）
    public static final String APPROVAL_SUBSCRIBER =
            "SELECT " +
                    "j.id AS object_id, " +
                    "4 AS type, " +
                    "NULL AS user_name, " +
                    "j.job_name AS job_name, " +
                    "m.agency_code AS agency_code, " +
                    "j.register_datetime AS created_at " +
                    "FROM model m " +
                    "INNER JOIN user u ON u.id = m.user_id " +
                    "INNER JOIN subscriber s ON u.id = s.model_id " +
                    "INNER JOIN job j ON s.job_id = j.id " +
                    "WHERE " +
                    "j.client_id IN (:clientIds) " +
                    "AND j.register_datetime >= :criteriaDate " +
                    "AND u.user_status = 1 " +
                    "AND j.job_type = 0 " +
                    "AND approval_status = 2 ";

    // 登録したオファーが承認された場合（指名）
    public static final String APPROVAL_OFFER =
            "SELECT " +
                    "j.id AS object_id, " +
                    "4 AS type, " +
                    "NULL AS user_name, " +
                    "j.job_name AS job_name, " +
                    "m.agency_code AS agency_code, " +
                    "o.register_datetime AS created_at " +
                    "FROM model m " +
                    "INNER JOIN user u ON u.id = m.user_id " +
                    "INNER JOIN offer o ON u.id = o.receiver_id " +
                    "INNER JOIN job j ON o.job_id = j.id " +
                    "WHERE " +
                    "j.client_id IN (:clientIds) " +
                    "AND o.register_datetime >= :criteriaDate " +
                    "AND u.user_status = 1 " +
                    "AND j.job_type = 1 " +
                    "AND approval_status = 2 " +
                    "AND o.status >= 6 ";

    // キャストとのメッセージのスレッドにメッセージが届いた場合
    public static final String HAS_CAST_MESSAGE =
            "SELECT " +
                    "null AS object_id, " +
                    "5 AS type, " +
                    "u.name AS user_name, " +
                    "null AS job_name, " +
                    "m.agency_code AS agency_code, " +
                    "cm.created_at AS created_at " +
                    "FROM common_messages cm " +
                    "INNER JOIN user u ON cm.sender_user_id = u.id " +
                    "INNER JOIN model m ON m.user_id = u.id " +
                    "WHERE " +
                    "m.agency_code IN (:agencyCodes) " +
                    "AND cm.created_at >= :criteriaDate " +
                    "AND u.user_status = 1 " +
                    "AND cm.has_read = 0 ";

    public static final String MESSAGE_FOOTER = System.lineSeparator() +
                    "──────────────────────────────" + System.lineSeparator() +
                    System.lineSeparator() +
                    "※本メールの送信メールアドレスは配信専用のため、" + System.lineSeparator() +
                    "  返信いただいても回答することができません。" + System.lineSeparator() +
                    "※ご質問等は、下記お問い合わせ先までお願いいたします。" + System.lineSeparator() +
                    System.lineSeparator() +
                    System.lineSeparator() +
                    System.lineSeparator() +
                    "----------------------------------------" + System.lineSeparator() +
                    "問い合わせ先" + System.lineSeparator() +
                    "----------------------------------------" + System.lineSeparator() +
                    System.lineSeparator() +
                    "クラウドキャスティング運営事務局" + System.lineSeparator() +
                    "MAIL　　：prod-support@cloudcasting.jp" + System.lineSeparator() +
                    "電話番号：" + Constants.Contact.CONTACT_PHONE_NUMBER_TYPE1 + "（平日10-18時）" + System.lineSeparator() +
                    System.lineSeparator() +
                    "運営元　BIJIN&Co.株式会社" + System.lineSeparator() +
                    System.lineSeparator() +
                    "----------------------------------------" + System.lineSeparator();


    public String makeMessage(String productionName, String castName, String jobName, byte type, boolean isOffer){
        String result = "";
        switch(type){
            case EnterpriseConstants.UpdateInformation.JOB_SETTLEMENT_COMPLETED:
                if(isOffer){
                    //指名オファー　文言
                    result = productionName + "さま" + System.lineSeparator() +
                    System.lineSeparator() +
                    "クラウドキャスティング運営事務局です。" + System.lineSeparator() +
                    System.lineSeparator() +
                    "所属キャストの起用が確定しました。" + System.lineSeparator() +
                    "以下よりログインの上、ご確認ください。" + System.lineSeparator() +
                    System.lineSeparator() +
                    "──────────────────────────────" + System.lineSeparator() +
                    "クラウドキャスティング for エンタープライズ" + System.lineSeparator() +
                    "──────────────────────────────" + System.lineSeparator() +
                    System.lineSeparator() +
                    "URL　　：https://cloudcasting.jp/enterprise/entry-subscribe" + System.lineSeparator() +
                    "タイトル：" + jobName + System.lineSeparator() +
                    "キャスト：" + castName + System.lineSeparator() +
                    System.lineSeparator() +
                    "1. 「起用確定」と表示されるオファーからご確認ください" + System.lineSeparator() +
                    "2. 必要に応じてメッセージのやりとりを行ってください" + System.lineSeparator() +
                    "3. お仕事の日程や条件を確認の上、当日の準備を行ってください" + System.lineSeparator();
                    result += MESSAGE_FOOTER;
                }else{
                    //募集オファー　文言
                    result = productionName + "さま" + System.lineSeparator() +
                    System.lineSeparator() +
                    "クラウドキャスティング運営事務局です。" + System.lineSeparator() +
                    System.lineSeparator() +
                    "所属キャストの起用が確定しました。" + System.lineSeparator() +
                    "以下よりログインの上、ご確認ください。" + System.lineSeparator() +
                    System.lineSeparator() +
                    "──────────────────────────────" + System.lineSeparator() +
                    "クラウドキャスティング for エンタープライズ" + System.lineSeparator() +
                    "──────────────────────────────" + System.lineSeparator() +
                    System.lineSeparator() +
                    "URL　　：https://cloudcasting.jp/enterprise/entry-subscribe" + System.lineSeparator() +
                    "タイトル：" + jobName + System.lineSeparator() +
                    "キャスト：" + castName + System.lineSeparator() +
                    System.lineSeparator() +
                    "1. 「起用確定」と表示されるオファーからご確認ください" + System.lineSeparator() +
                    "2. 必要に応じてメッセージのやりとりを行ってください" + System.lineSeparator() +
                    "3. お仕事の日程や条件を確認の上、当日の準備を行ってください" + System.lineSeparator();
                    result += MESSAGE_FOOTER;
                }
            break;

            case EnterpriseConstants.UpdateInformation.CLIENT_MESSAGE_RECEIVED:
                result = productionName + "さま" + System.lineSeparator() +
                System.lineSeparator() +
                "クラウドキャスティング運営事務局です。" + System.lineSeparator() +
                System.lineSeparator() +
                "所属キャストへのメッセージが届きました。" + System.lineSeparator() +
                "以下よりログインの上、ご確認ください。" + System.lineSeparator() +
                System.lineSeparator() +
                "──────────────────────────────" + System.lineSeparator() +
                "クラウドキャスティング for エンタープライズ" + System.lineSeparator() +
                "──────────────────────────────" + System.lineSeparator() +
                System.lineSeparator() +
                "URL　　：https://cloudcasting.jp/enterprise/message-client" + System.lineSeparator() +
                "タイトル：" + jobName + System.lineSeparator() +
                "キャスト：" + castName + System.lineSeparator() +
                System.lineSeparator() +
                "1. メッセージリストからご確認いただけます" + System.lineSeparator() +
                "2. 必要に応じてメッセージのやりとりを行ってください" + System.lineSeparator();
                result += MESSAGE_FOOTER;
            break;

            case EnterpriseConstants.UpdateInformation.CAST_OFFERED:
                result = productionName + "さま" + System.lineSeparator() +
                System.lineSeparator() +
                "クラウドキャスティング運営事務局です。" + System.lineSeparator() +
                System.lineSeparator() +
                "所属キャストへのオファーが届きました。" + System.lineSeparator() +
                "以下よりログインの上、「受ける / 受けない」の設定を行ってください。" + System.lineSeparator() +
                System.lineSeparator() +
                "──────────────────────────────" + System.lineSeparator() +
                "クラウドキャスティング for エンタープライズ" + System.lineSeparator() +
                "──────────────────────────────" + System.lineSeparator() +
                System.lineSeparator() +
                "URL　　：https://cloudcasting.jp/enterprise/entry-nominate" + System.lineSeparator() +
                "タイトル：" + jobName + System.lineSeparator() +
                "キャスト：" + castName + System.lineSeparator() +
                System.lineSeparator() +
                "1. オファー内容を確認の上、「受ける or 断る」の回答を行ってください" + System.lineSeparator() +
                "2. 追加確認の必要がある場合「メッセージで詳細を確認する」に設定の上、" + System.lineSeparator() +
                "　 メッセージでやり取りを行ってください" + System.lineSeparator() +
                "3. 全ての確認が完了次第、改めて「受ける or 断る」の回答を行ってください" + System.lineSeparator();
                result += MESSAGE_FOOTER;
            break;

            case EnterpriseConstants.UpdateInformation.JOB_APPROVED:
                result = productionName + "さま" + System.lineSeparator() +
                System.lineSeparator() +
                "クラウドキャスティング運営事務局です。" + System.lineSeparator() +
                System.lineSeparator() +
                "申請いただいたオファーが承認、公開されました。" + System.lineSeparator() +
                "以下よりログインの上、ご確認ください。" + System.lineSeparator() +
                System.lineSeparator() +
                "──────────────────────────────" + System.lineSeparator() +
                "クラウドキャスティング for エンタープライズ" + System.lineSeparator() +
                "──────────────────────────────" + System.lineSeparator() +
                System.lineSeparator() +
                "URL　　：https://cloudcasting.jp/enterprise/create-offer" + System.lineSeparator() +
                "タイトル：" + jobName + System.lineSeparator() +
                System.lineSeparator() +
                "1. オファー公開後、締切日までキャストからの反応があります" + System.lineSeparator() +
                "　 「候補者」から詳細やステータスを確認することができます" + System.lineSeparator() +
                "2. 候補者の判定を「検討中」または「合格」にすることで" + System.lineSeparator() +
                "　 メッセージの送信ができるようになります" + System.lineSeparator() +
                "　 「検討中」の場合は、キャストからの返答は定型文のみとなります" + System.lineSeparator() +
                "3. 候補者の中から起用するキャストが決まったら" + System.lineSeparator() +
                "　 リストから１名以上を「合格」に設定の上、「決済」に進んでください。" + System.lineSeparator();
                result += MESSAGE_FOOTER;
            break;

            case EnterpriseConstants.UpdateInformation.CAST_MESSAGE_RECEIVED:
                result = productionName + "さま" + System.lineSeparator() +
                System.lineSeparator() +
                "クラウドキャスティング運営事務局です。" + System.lineSeparator() +
                System.lineSeparator() +
                castName + "さんからのメッセージが届きました。" + System.lineSeparator() +
                "以下よりログインの上、ご確認ください。" + System.lineSeparator() +
                System.lineSeparator() +
                "──────────────────────────────" + System.lineSeparator() +
                "クラウドキャスティング for エンタープライズ" + System.lineSeparator() +
                "──────────────────────────────" + System.lineSeparator() +
                System.lineSeparator() +
                "URL　　：https://cloudcasting.jp/enterprise/message-cast" + System.lineSeparator() +
                "キャスト：" + castName + System.lineSeparator() +
                System.lineSeparator() +
                "1. メッセージリストからご確認いただけます" + System.lineSeparator() +
                "2. 必要に応じてメッセージのやりとりを行ってください" + System.lineSeparator();
                result += MESSAGE_FOOTER;
            break;

            default:
                result = "-";
            break;
        }
        return result;
    }

    public String makeLineMessage(String castName, String jobName, byte type) {
        String information;
        switch (type) {
            case EnterpriseConstants.UpdateInformation.JOB_SETTLEMENT_COMPLETED:
                information = "【起用確定】" + castName + "さんの起用が確定しました。 ｜ " + jobName + " ｜ https://cloudcasting.jp/enterprise/entry-nominate";
                break;
            case EnterpriseConstants.UpdateInformation.CLIENT_MESSAGE_RECEIVED:
                information = "【クライアントからメッセージ】" + castName + "さんへメッセージが届いています。 ｜ " + jobName + " ｜ https://cloudcasting.jp/enterprise/message-client";
                break;
            case EnterpriseConstants.UpdateInformation.CAST_OFFERED:
                information = "【指名オファー】" + castName + "さんへオファーが届きました。 ｜ " + jobName + " ｜ https://cloudcasting.jp/enterprise/entry-nominate";
                break;
            case EnterpriseConstants.UpdateInformation.JOB_APPROVED:
                information = "【オファー公開】オファーが承認・公開されました。 ｜ " + jobName + " ｜ https://cloudcasting.jp/enterprise/create-offer";
                break;
            case EnterpriseConstants.UpdateInformation.CAST_MESSAGE_RECEIVED:
                information = "【キャストからメッセージ】" + castName + "さんからメッセージが届いています。 ｜ https://cloudcasting.jp/enterprise/message-cast";
                break;
            default:
                information = "-";
        }
        return information;
    }

}
