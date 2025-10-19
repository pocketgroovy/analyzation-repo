package jp.cloudcasting.bijin.common.exception;

/**
 * Entity が見つからなかった場合の例外
 */
public class GCSEntityNotFoundException extends GCSException {
    public GCSEntityNotFoundException(String message) {
        super(message);
    }
}
