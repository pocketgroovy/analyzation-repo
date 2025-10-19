package jp.cloudcasting.bijin.portal.util;

import java.io.FileInputStream;
import java.net.FileNameMap;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.io.IOException;

import jp.cloudcasting.bijin.common.exception.BCCException;
import jp.cloudcasting.bijin.portal.service.FileService;
import jp.cloudcasting.bijin.portal.util.ZipIO;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

final public class ZipResponseEntityCreator {

	private static final String CONTENT_TYPE = "application/zip; charset=UTF8";
	private static final FileNameMap MIMETYPES = URLConnection.getFileNameMap();

	private ZipResponseEntityCreator () {}


	public static ResponseEntity<byte[]> createDownload (
			final String basePath,
      final String filename,
      final Path csvFile,
      final FileService fileService,
      final String bucketName,
      final String s3Path) throws IOException {

      boolean result = false;
      String zipFilename = filename + ".zip";

      final HttpHeaders httpHeaders = new HttpHeaders();
      httpHeaders.add("Content-Type", CONTENT_TYPE);
      httpHeaders.setContentDispositionFormData("filename", zipFilename);

      //zipファイル作成
      File zipFile = new File(basePath, zipFilename);
      Path zipPath = zipFile.toPath();
	    try {
        result = ZipIO.createZip(zipFile, zipFile.getParentFile(), new File[]{csvFile.toFile()});
        return new ResponseEntity<>(Files.readAllBytes(zipPath), httpHeaders, HttpStatus.OK);
      }catch (Exception e){
	      throw new BCCException("Zip file failed!");
      }finally {
        if (result) {
          fileService.uploadFileFormatFileToS3(bucketName, zipFile, s3Path + zipFilename);
          csvFile.toFile().delete();
          zipFile.delete();
        }
      }
    }

    public static ResponseEntity<byte[]> download (
            final byte[] zipFile,
            final String zipFilename) {

        final HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("Content-Type", CONTENT_TYPE);
        httpHeaders.setContentDispositionFormData("filename", zipFilename);
        return new ResponseEntity<>(zipFile, httpHeaders, HttpStatus.OK);
    }
}