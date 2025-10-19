package jp.cloudcasting.bijin.portal.util;

import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.*;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


final public class CsvResponseEntityCreator {
	private static final String DELIMITER = ",";
	private static final String NEW_LINE = "\n";
	private static final String CONTENT_TYPE = "text/csv; charset=MS932";
	private static final String CHAR_SET = "MS932";

	private CsvResponseEntityCreator () {}

	public static ResponseEntity<byte[]> create (final String resourceName, final List<List<Object>> rows) throws UnsupportedEncodingException {
		final String filename = resourceName.toUpperCase() + "_LIST_" + new SimpleDateFormat("YYYYMMdd").format(new Date()) + ".csv";
		final HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.add("Content-Type", CONTENT_TYPE);
		httpHeaders.setContentDispositionFormData("filename", filename);
		final List<String> rowsAsStrings = new ArrayList<>();

		for (List<Object> row : rows) {
			final List<String> valuesAsStrings = new ArrayList<>();

			for (Object value : row) {
				valuesAsStrings.add("\"" + String.valueOf(value).replaceAll("\"","\"\"") + "\"");
			}

			rowsAsStrings.add(String.join(DELIMITER, valuesAsStrings));
		}

		final String csv = String.join(NEW_LINE, rowsAsStrings);

		return new ResponseEntity<>(csv.getBytes(CHAR_SET), httpHeaders, HttpStatus.OK);
	}
}
