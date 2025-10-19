package jp.cloudcasting.bijin.common.service.escott;

import lombok.AllArgsConstructor;

/**
 * 処理区分
 */
@AllArgsConstructor
enum Operation {
    CHECK     ("1Check"),     // チェック
    AUTH      ("1Auth"),      // 与信
    CAPTURE   ("1Capture"),   // 売上計上
    DELETE    ("1Delete"),    // 取消
    GATHERING ("1Gathering"), // 与信売上計上
    CHANGE    ("1Change");

// 未使用
//    GATHERING ("1Gathering"), // 利用額変更
//    CHANGE    ("1Change"),    // 利用額変更
//    SEARCH    ("1Search"),    // 取引参照
//    RE_AUTH   ("1ReAuth");    // 再オーソリ

    private String id;

    public String getId() {
        return id;
    }
}
