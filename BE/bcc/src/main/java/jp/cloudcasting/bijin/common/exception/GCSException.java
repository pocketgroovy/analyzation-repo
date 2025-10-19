package jp.cloudcasting.bijin.common.exception;

/**
 * システム例外基底クラス
 */
public class GCSException extends RuntimeException {
    public GCSException(String message) {
        super(message);
    }
}