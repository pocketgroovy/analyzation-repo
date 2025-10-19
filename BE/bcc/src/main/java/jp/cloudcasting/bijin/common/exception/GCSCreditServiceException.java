package jp.cloudcasting.bijin.common.exception;

/**
 * Credit連携エラー時の exception
 */
public class GCSCreditServiceException extends GCSException {
    public GCSCreditServiceException(String message) {
        super(message);
    }
}
