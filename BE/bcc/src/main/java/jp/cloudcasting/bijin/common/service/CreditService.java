package jp.cloudcasting.bijin.common.service;

import jp.cloudcasting.bijin.common.dto.*;

/**
 * クレジットカード決済サービス
 */
public interface CreditService {
    /**
     * 指定したカードが利用可能かをチェックする
     * @param cardDto カード情報
     */
    void check(CreditCardCheckDto cardDto);

    /**
     * 与信取得
     * @param cardDto カード情報
     */
    void auth(CreditCardAuthDto cardDto);

    /**
     * 売上確定処理
     * @param cardDto カード情報
     */
    void capture(CreditCardCaptureDto cardDto);

    /**
     * 取引取消
     * @param cardDto カード情報
     */
    void delete(CreditCardDeleteDto cardDto);

    /**
     * transaction change
     * @param cardDto カード情報
     */
    void change(CreditCardChangeDto cardDto);

    /**
     * transaction delete for CCI
     * @param cardDto カード情報
     */
    void deleteCCI(CreditCardDeleteDto cardDto);
}