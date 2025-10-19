package jp.cloudcasting.bijin.portal.parser.csv;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BccCSVParserException extends RuntimeException {

    private String error;

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
