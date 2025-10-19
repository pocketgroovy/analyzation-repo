package jp.cloudcasting.bijin.portal.exception;

public class JsoupHttpStatusException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public JsoupHttpStatusException(String msg) {
        super(msg);
    }
}
