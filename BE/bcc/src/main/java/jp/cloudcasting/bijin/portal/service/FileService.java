package jp.cloudcasting.bijin.portal.service;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.model.ListObjectsV2Request;
import com.amazonaws.services.s3.model.ListObjectsV2Result;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.PutObjectRequest;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLConnection;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class FileService {
	private static final String BASE_PATH = System.getProperty("user.dir") + "/src/main/resources/static/uploaded/";
	
    @Autowired
    AwsSettings settings;

    @Autowired
		S3Manager s3Manager;

	/**
	 * Aws bucket name.
	 */
	@Value("${aws.s3.bucket-name}")
	private String awsBucketName;

	@Value("${cc.request.id}")
	private String requestId;

	public void createPathIfNonExistent(final String path) {
		final String dirpath = path.substring(0, path.lastIndexOf("/"));
		File dir = new File(dirpath);

		if (!dir.exists()) {
			dir.mkdirs();
		}
	}

	/**
	 * MultipartFileをFileに変換
	 *
	 * @param file 変換元のファイル
	 * @return 変換したファイル
	 */
	public File convert(MultipartFile file) throws IOException{
        File convFile = new File(file.getOriginalFilename());
        convFile.createNewFile(); 
        FileOutputStream fos = new FileOutputStream(convFile); 
        fos.write(file.getBytes());
        fos.close(); 
        return convFile;
    }

	public void createUploadedFile(final MultipartFile uploadedFile, String filepath) throws IOException {
		filepath = BASE_PATH + filepath;
		createPathIfNonExistent(filepath);
		File file = new File(filepath);
		uploadedFile.transferTo(file);
	}

	/**
	 * Upload file is MultipartFile format to amazon S3.
	 * @param bucketName
	 * @param filepath
	 * @param uploadFile
	 * @return Uploaded file.
	 */
	public boolean uploadFileToS3(String bucketName, final MultipartFile uploadFile, String filepath) {
		return s3Manager.uploadFile(bucketName, "uploaded/" + filepath, uploadFile);
	}

	/**
	 * Upload file is File format to amazon S3.
	 * @param bucketName
	 * @param filePath
	 * @param uploadFile
	 * @return Uploaded file.
	 */
	public boolean uploadFileFormatFileToS3(String bucketName, File uploadFile, String filePath){
		return s3Manager.uploadFileFormatFile(bucketName, "uploaded/" + filePath, uploadFile);
	}

	public InputStream getFileFromS3(String bucketName, String path){
		S3Object s3object = s3Manager.getFileByPath(bucketName, path);
		return (s3object != null) ? s3object.getObjectContent() : null;
	}

	/**
	 * Get file from S3 by byte array.
	 * @param bucketName
	 * @param filePath
	 * @return byte array.
	 */
	public byte[] getFileFromS3InByteArray(String bucketName, String filePath){
		return s3Manager.getFileFromS3InByteArray(bucketName, filePath);
	}

	/**
	 * Copy files between folders in bucket.
	 * @param sourcePath
	 * @param targetPath
	 * @return Copied file.
	 */
	public boolean copyFileSameBucket(String sourcePath, String targetPath){
		return s3Manager.copyFileSameBucket(awsBucketName, sourcePath, targetPath);
	}

	/**
	 * Delete object of specified path.
	 * @param bucket
	 * @param filePath
	 * @return deleted file.
	 */
	public boolean deleteFileInS3(String bucket, String filePath){
		boolean deleted = false;
		if (doesFileExist(bucket, filePath)){
			deleted = s3Manager.deleteFile(bucket, filePath);
		}
		return deleted;
	}

	/**
	 * Delete Object of specified path and children file
	 * @param bucket
	 * @param filePath
	 */
	public void deleteS3FilesWithChildren(String bucket, String filePath){
		if (doesFileExist(bucket, filePath)){
			s3Manager.deleteFile(bucket, filePath);
		}

		int index = filePath.lastIndexOf("/");
		if(index > 0){
			String childPath1 = String.format(filePath.substring(0, index) + "/%s/" + filePath.substring(index + 1), "100x100");
			String childPath2 = String.format(filePath.substring(0, index) + "/%s/" + filePath.substring(index + 1), "200x200");
			String childPath3 = String.format(filePath.substring(0, index) + "/%s/" + filePath.substring(index + 1), "300x300");
			String childPath4 = String.format(filePath.substring(0, index) + "/%s/" + filePath.substring(index + 1), "400x400");

			if (doesFileExist(bucket, childPath1)){
				s3Manager.deleteFile(bucket, childPath1);
			}
			if (doesFileExist(bucket, childPath2)){
				s3Manager.deleteFile(bucket, childPath2);
			}
			if (doesFileExist(bucket, childPath3)){
				s3Manager.deleteFile(bucket, childPath3);
			}
			if (doesFileExist(bucket, childPath4)){
				s3Manager.deleteFile(bucket, childPath4);
			}

		}


	}

	/**
	 * Deletes files on S3 that match a given regular expression.
	 *
	 * @param regex Regular expression used to match S3 object keys.
	 */
	public boolean deleteOldFileInS3(String bucketName, String folderPath) {
		try {
			int index = folderPath.lastIndexOf("/");
			Map<String,Long> files = s3Manager.getAllFileNameInPath(bucketName, "uploaded/" + folderPath.substring(0, index));
			String[] filename = folderPath.substring(index+1).split("\\.");
			for (String path : files.keySet()) {
				if (Pattern.matches(".*" + filename[0] + ".*\\..*", path)) {
					try {
						deleteFileInS3(bucketName, path);
						System.out.println("Deleted: " + path);
					} catch (AmazonServiceException e) {
						e.printStackTrace();
					} catch (SdkClientException e) {
						e.printStackTrace();
					}
				}
			}
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * Delete all file of folder.
	 * @param bucket
	 * @param folderPath
	 * @return deleted all file.
	 */
	public boolean deleteFolderInS3(String bucket, String folderPath) {
		return s3Manager.deleteFolderInS3(bucket, folderPath);
	}

	/**
	 * Check file is exist.
	 * @param bucket
	 * @param filePath
	 * @return Existed file.
	 */
	public boolean doesFileExist(String bucket, String filePath){
		return s3Manager.doesFileExist(bucket, filePath);
	}

	/**
	 * Get all object of specified path.
	 * @param bucketName
	 * @param path
	 * @return ObjectListing.
	 */
	public Map<String, Long> getAllFileInPath(String bucketName, String path){
		return s3Manager.getAllFileNameInPath(bucketName, path);
	}

	/**
	 * Generate signed url of file.
	 * @param bucketName
	 * @param filePath
	 * @return signed url of file.
	 */
	public String generatePresignedUrl(String bucketName, String filePath){
		return s3Manager.generatePresignedUrl(bucketName, filePath);
	}

	public static String getFileExtension(final MultipartFile file) {
		String extension = null;
		if (Objects.nonNull(file)) {
			final String filename = file.getOriginalFilename();
			int index = filename.lastIndexOf('.');

			if (index > 0) {
				extension = filename.substring(index + 1).toLowerCase();
			}
		}
		return extension;
	}

	public HashMap<String, MultipartFile> compileUploadListAndUpdateForm(final List<MultipartFile> files, final String[] itemNames, final Object form) {
		HashMap<String, MultipartFile> uploadList = new HashMap();
		if (files.size() < 4) {
			if (files.stream().anyMatch(o -> Objects.requireNonNull(o.getOriginalFilename()).contains("image4"))) {
				files.add(2, null);
			}
		}
		for (int i = 0; i < files.size(); i++) {
			MultipartFile file = files.get(i);
			final String itemName = itemNames[i];
			final String itemFileName = "fileName";
			String filename;
			String img;
			if(getFileExtension(file) == null){
				//TODO 整理しましょう
				file = null;
			}
			if (file != null) {
				img = itemName + "." + getFileExtension(file);
				if(!checkFileExtension(getFileExtension(file))){
					filename = file.getOriginalFilename();
					try {
						PropertyAccessorFactory.forDirectFieldAccess(form).setPropertyValue(itemFileName, filename);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
				uploadList.put(img, file);
				PropertyAccessorFactory.forDirectFieldAccess(form).setPropertyValue(itemName, img);
			}
		}
		return uploadList;
	}

	public boolean checkFileExtension(String fileExtension) {
		if (fileExtension.equals("jpg") || fileExtension.equals("png") || fileExtension.equals("jpeg") || fileExtension.equals("gif")) {
			return true;
		}

		return false;
	}

	public HashMap<String, MultipartFile> compileUploadListAndUpdateForm(final List<MultipartFile> files, final String[] itemNames, final String[] fileNames, final Object form) {
		HashMap<String, MultipartFile> uploadList = new HashMap();

		for (int i = 0; i < files.size(); i++) {
			MultipartFile file = files.get(i);
			final String itemName = itemNames[i];
			final String changedFileName = fileNames[i];
			final String itemFileName = "fileName";
			String filename;
			String img;
			if(getFileExtension(file) == null){
				//TODO 整理しましょう
				file = null;
			}
			if (file != null) {
				img = changedFileName + "." + getFileExtension(file);
				if (!checkFileExtension(getFileExtension(file))) {
					filename = file.getOriginalFilename();
					try {
						PropertyAccessorFactory.forDirectFieldAccess(form).setPropertyValue(itemFileName, filename);
					} catch (Exception ex) {
						ex.printStackTrace();
					}
				}
				uploadList.put(img, file);
				PropertyAccessorFactory.forDirectFieldAccess(form).setPropertyValue(itemName, img);
			}
		}
		return uploadList;
	}

	/**
	 * Delete folder
	 * @param object
	 */
	public void deleteDirectoryForced(File object) {

		// 存在チェック
		if (object.exists()) {

			// ファイルチェック
			if (object.isFile()) {
				//存在したら削除する
				if (object.delete()) {
					System.out.println("ファイル削除");
				}
				// 対象がディレクトリの場合
			} else if (object.isDirectory()) {

				// ディレクトリ内の一覧を取得
				File[] files = object.listFiles();

				// 存在するファイル数分ループして再帰的に削除
				for (int i = 0; i < files.length; i++) {
					deleteDirectoryForced(files[i]);
				}

				// ディレクトリを削除する
				if (object.delete()) {
					System.out.println("ディレクトリ削除成功");
				} else {
					System.out.println("ディレクトリ削除失敗");
				}
			}
		} else {
			System.out.println("ディレクトリが存在しない");
		}
	}

	/**
	 * Gets mime type.
	 *
	 * @param multipartFile the multipart file
	 * @return the mime type
	 * @throws IOException the io exception
	 */
	public static String getMimeType(final MultipartFile multipartFile)
			throws IOException {
		String mimeType = URLConnection.guessContentTypeFromStream(
				new BufferedInputStream(multipartFile.getInputStream()));
		if (mimeType == null) {
			mimeType = multipartFile.getContentType();
		}
		return mimeType;
	}

	public void resizeImageJobLambda(String url) {
		HttpHeaders headers = new HttpHeaders();
		headers.set("cc-request-id", requestId);
		RestTemplate restTemplate = new RestTemplate();
		try {
			callRequestResize(100L, new Date().getTime(), headers, restTemplate, url);
			callRequestResize(200L, new Date().getTime(), headers, restTemplate, url);
			callRequestResize(300L, new Date().getTime(), headers, restTemplate, url);
			callRequestResize(400L, new Date().getTime(), headers, restTemplate, url);
		} catch (Exception ignored) {

		}
	}

	public void callRequestResize(long d, long t, HttpHeaders headers, RestTemplate restTemplate, String url) {
		UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url)
				.queryParam("d", d);
		HttpEntity<String> entity = new HttpEntity<>(headers);
		restTemplate.exchange(
				builder.toUriString(), HttpMethod.GET, entity, String.class);
	}

	public String addTimeStampToImageName(String filename, Date date){

		if(StringUtils.isBlank(filename)){
			return filename;
		}

		int index = filename.lastIndexOf('.');

		if (index > 0) {
			return filename.substring(0, index) + "_" + date.getTime() + "." + filename.substring(index + 1).toLowerCase();
		}

		return filename;
	}
}
