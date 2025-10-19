package jp.cloudcasting.bijin.portal;

public final class ApiErrors {
	
    private static final String PREFIX = "errors.";

    public static final String INVALID_REQUEST = PREFIX + "INVALID_REQUEST";
    
    public static final String NOT_EMPTY = "は必須です。";
    public static final String BIG_LENGTH = "文字以内にする必要があります。";
    public static final String SMALL_LENGTH = "文字以上にする必要があります。";
    
    private ApiErrors() {
        throw new InstantiationError( "Must not instantiate this class" );
    }
}