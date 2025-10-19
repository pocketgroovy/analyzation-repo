package jp.cloudcasting.bijin.portal.util;

import jp.cloudcasting.bijin.portal.service.FileService;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.FileNameMap;
import java.net.URLConnection;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class ZipIO {
    private static final String BASE_PATH = System.getProperty("user.dir") + "/src/main/resources/static/uploaded/";
    private static final int EOF =-1;
    private ZipFile zip;
    private byte[] buf;
    private String path =null;
    private static final String JPEG_MIME_FORMAT = "image/jpeg";
    private static final String PNG_MIME_FORMAT = "image/png";
    private static final String GIF_MIME_FORMAT = "image/gif";
    private static final FileNameMap MIMETYPES = URLConnection.getFileNameMap();
    
    private ZipIO(){
        buf=new byte[8092];
    }
    
    /**
     * Zip内のファイル一覧を取得するメソッド
     * 
     * @param f zipファイル
     * @return 圧縮ファイルのリスト
     */
    public static List<String> getList(File f){
        ZipIO z=new ZipIO();
        return z.listZip(f);
    }
    
    /**
     * Zipファイルを解凍するメソッド
     * 
     * @param dirName   解凍先のディレクトリ
     * @param zip   解凍するZipファイル
     * @return      解凍の正否
     */
    public static boolean meltZip(String dirName,File zip,HashMap<String, String> hashmap,List<String> keys){
        ZipIO z=new ZipIO();
        File dirFile = new File(BASE_PATH);
        dirFile.mkdir();
        z.path=dirFile.getAbsolutePath();
        if(z.meltZip(zip)){
            for(String key : keys){
                File oldDirName = new File(BASE_PATH+dirName+"/"+key);
                File newDirName = new File(BASE_PATH+dirName+"/"+hashmap.get(key));
                oldDirName.renameTo(newDirName);
            }
            File mainDir = new File(BASE_PATH);
            File macDir = new File(BASE_PATH+"/__MACOSX");
            delete(mainDir);
            deleteAll(macDir);
        }
        return true;
    }
    
    /**
    * Zipファイルを解凍するメソッド
    * @param dirName      解凍先のディレクトリ
    * @param type         タイプ
    * @param zip          解凍するZipファイル
    * @param hashmap      Hashmap<画像フォルダ名, userId>
    * @param keys         List<画像フォルダ名>
    * @return             解凍の正否
    */
    public static boolean meltZip(String dirName, String type, File zip,
        HashMap<String, String> hashmap, List<String> keys, String bucketName,
        FileService fileService) throws IOException {

        String dateDirName = getDateDirName(BASE_PATH + dirName);
        ZipIO z = new ZipIO();
        String targetDir = BASE_PATH + dirName + dateDirName + "/";
        File dirFile = new File(targetDir);
        z.path=dirFile.getAbsolutePath();

        if(z.meltZip(zip)){
            for(String key : keys){
                File oldDirName = new File(targetDir + type + "/" + key);
                File newDirName = new File(BASE_PATH + type + "/" + hashmap.get(key));
                oldDirName.renameTo(newDirName);
                File[] filesList = newDirName.listFiles();
                createPathIfNonExistent(newDirName.getAbsolutePath() + "/smallImage/");
                for(File file : filesList) {
                    if (isImageFormat(file)){
                        ImageResizer.resize(file.getAbsolutePath(), BASE_PATH + type + "/" + hashmap.get(key) + "/smallImage/" + file.getName(), 240);
                        fileService.uploadFileFormatFileToS3(bucketName, file, type + "/" + hashmap.get(key) + "/"+ file.getName());
                        String smallFilePath = BASE_PATH + type + "/" + hashmap.get(key) + "/smallImage/" + file.getName();
                        fileService.uploadFileFormatFileToS3(bucketName, new File(smallFilePath), type + "/" + hashmap.get(key) + "/smallImage/" + file.getName());
                    }
                }
                deleteAll(newDirName);
            }
            File mainDir = new File(targetDir);
            deleteAll(mainDir);
        }
        return true;
    }

    /**
     * ファイルをチェックするメソッドは画像のフォーマット
     * @param file
     * @return 画像フォーマット成否
     */
    public static boolean isImageFormat(File file) {
        try {
            String mimeType = Files.probeContentType(file.toPath());
            if (JPEG_MIME_FORMAT.equals(mimeType) || PNG_MIME_FORMAT.equals(mimeType) || GIF_MIME_FORMAT.equals(mimeType)){
                return true;
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    private static void createPathIfNonExistent(String path) {
        final String dirpath = path.substring(0, path.lastIndexOf("/"));
        File dir = new File(dirpath);

        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * 日付(yyyyMMddHHmmssSSSS)ディレクトリ名取得
     * @param path
     * @return
     */
    public static String getDateDirName(String path) {
        String dateDirName = "";
        while(true) {
            dateDirName = new SimpleDateFormat("yyyyMMddHHmmssSSSS").format(new Date());
            File dirFile = new File(path + dateDirName  + "/");
            if(!dirFile.exists()) {
                dirFile.mkdirs();
                break;
            }
        }
        return dateDirName;
    }

    /**
     * Zipファイルを作成するメソッド
     * 
     * @param zip       作成するZipファイル名
     * @param basepath  圧縮ファイルの基準ディレクトリ
     * @param files     圧縮するファイル・ディレクトリの配列
     * @return          圧縮の正否
     */
    public static boolean createZip(File zip,File basepath,File[] files){
        ZipIO z=new ZipIO();
        z.path=basepath.getAbsolutePath()+File.separator;
        return z.freezeeZip(zip,files);
    }
    
    private boolean freezeeZip(File zip,File[] entry){
        try{
            ZipOutputStream zos=
                    new ZipOutputStream(new FileOutputStream(zip));
            for(int i=0;i<entry.length;i++){
                freezeFile(zos,entry[i]);
            }
            zos.close();
            return true;
        }catch(IOException e){
            e.printStackTrace();
            return false;
        }
    }
    
    private void freezeFile(ZipOutputStream zos, File file){
        if(file.isDirectory()){
            File[] ff=file.listFiles();
            for(int i=0;i<ff.length;i++){
                freezeFile(zos,ff[i]);
            }
        }else{
            System.out.println("ファイルを圧縮中....");
            long num=addEntryFile(zos, file);
            long v=Math.round((double)num/(double)file.length()*100.0);
            System.out.println(
                    "ファイルを圧縮中完了("+ v +"%)");
        }
    }
    
    private long addEntryFile(ZipOutputStream zos, File file) {
        CRC32 crc=new CRC32();
        try{
            FileInputStream fis = new FileInputStream(file);
            BufferedInputStream bis=new BufferedInputStream(fis);
            String tmp=file.getAbsolutePath();
            tmp=tmp.replace(path, "");
            ZipEntry entry=new ZipEntry(tmp);
            int size;
            byte[] bb=getFileBytes(file);
            crc.update(bb,0,(int)file.length());
            entry.setSize(file.length());
            entry.setCrc(crc.getValue());
            zos.putNextEntry(entry);
            while((size=bis.read(buf,0,1024))!=EOF) {
                zos.write(buf,0,size);
            }
            bis.close();
            zos.closeEntry();
            fis.close();
            return entry.getCompressedSize();
        } catch (Exception e){
            e.printStackTrace();
            return -1;
        }
    }
    
    private static byte[] getFileBytes(File file) {
         FileInputStream fis = null;
         BufferedInputStream bis = null;
         try {
             int len = (int)file.length();
             fis = new FileInputStream(file);
             bis = new BufferedInputStream(fis, len);
             byte[] buf = new byte[len];
             bis.read(buf, 0, len);
             bis.close();
             fis.close();
             return buf;
         } catch (IOException e) {
            e.printStackTrace();
         } finally {
            bis=null;
         }
         return null;
     }
    
    private boolean meltZip(File f){
        try{
            zip=new ZipFile(f.getAbsolutePath());
            Enumeration<? extends ZipEntry> enu=zip.entries();
            while(enu.hasMoreElements()){
                extractFile(enu.nextElement());
            }
            return true;
        }catch(IOException e){
            e.printStackTrace();
            return false;
        }
    }
    
    private List<String> listZip(File f){
        try{
            zip=new ZipFile(f.getAbsolutePath());
            Enumeration<? extends ZipEntry> enu=zip.entries();
            List<String> ret=new ArrayList<String>();
            while(enu.hasMoreElements()){
                ret.addAll(listFile(enu.nextElement()));
            }
            return ret;
        }catch(IOException e){
            e.printStackTrace();
            return null;
        }
    }
    
    private void extractFile(ZipEntry entry) throws IOException{
        String name=entry.getName();
        if(name.endsWith("/")){
            name=path+File.separator+name;
            File dir=new File(name);
            if(!dir.exists()){
                dir.mkdirs();
            }
        }else{
            if(name.contains("/")){
                String[] dir=name.split("/");
                String tmp=path+File.separator;
                for(int i=0;i<dir.length-1;i++){
                    File d=new File(tmp+dir[i]);
                    if(!d.exists())d.mkdir();
                    tmp=tmp+dir[i]+File.separator;
                }
                name=path+File.separator+name;
                write(name,entry);
            }else if(name.contains("\\")){
                String[] dir=name.split("\\\\");
                String tmp=path+File.separator;
                for(int i=0;i<dir.length-1;i++){
                    File d=new File(tmp+dir[i]);
                    if(!d.exists())d.mkdir();
                    tmp=tmp+dir[i]+File.separator;
                }
                name=path+File.separator+name;
                write(name,entry);
            }else{
                name=path+File.separator+name;
                write(name,entry);
            }
        }
    }
    
    private void write(String name,ZipEntry entry) throws IOException{
        FileOutputStream fs=new FileOutputStream(name);
        InputStream is=zip.getInputStream(entry);
        File ff=new File(name);
        System.out.println(ff.getAbsolutePath());
        int n;
        while((n=is.read(buf))>0){
            fs.write(buf,0,n);
        }
        is.close();
        fs.close();
    }
    
    private List<String> listFile(ZipEntry entry) throws IOException{
        List<String> ret=new ArrayList<String>();
        String name=entry.getName();
        if(entry.isDirectory()){
            ret.add("Dir :"+name);
        }else{
            ret.add("File:"+name);
        }
        return ret;
    }
    
    /*
     * ファイルおよびディレクトリを削除する
     */
    private static void delete(File f){
        
        String v = "^[0-9]+$";
        Pattern p = Pattern.compile(v);
        
        /*
         * ファイルまたはディレクトリが存在しない場合は何もしない
         */
        if(f.exists() == false) {
            return;
        }

        if(f.isFile()) {
            /*
             * ファイルの場合は削除する
             */
            System.out.println("delete:"+f.getName());
            f.delete();

        } else if(f.isDirectory()){
            /*
             * ディレクトリの場合は、すべてのファイルを削除する
             */

            /*
             * 対象ディレクトリ内のファイルおよびディレクトリの一覧を取得
             */
            File[] files = f.listFiles();

            /*
             * ファイルおよびディレクトリをすべて削除
             */
            for(int i=0; i<files.length; i++) {
                /*
                 * 自身をコールし、再帰的に削除する
                 */
                Matcher m = p.matcher(files[i].getName());
                System.out.println(files[i].getName());
                if(files[i].getName().equals("model") || (f.getName().equals("model") && !m.find())){
                    delete( files[i] );
                }
            }
            /*
             * 自ディレクトリを削除する
             */
            Matcher m = p.matcher(f.getName());
            if(!m.find() && !f.getName().equals("model") && !f.getName().equals("client") && !f.getName().equals("job") && !f.getName().equals("message") && !f.getName().equals("notice") && !f.getName().equals("offer") && !f.getName().equals("subscriber") && !f.getName().equals("talent") && !f.getName().equals("uploaded")){
                System.out.println("delete:"+f.getName());
                f.delete();
            }
        }
    }
    
    /*
     * ファイルおよびディレクトリを削除する
     */
    private static void deleteAll(File f){
        
        
        /*
         * ファイルまたはディレクトリが存在しない場合は何もしない
         */
        if(f.exists() == false) {
            return;
        }

        if(f.isFile()) {
            /*
             * ファイルの場合は削除する
             */
            System.out.println("delete:"+f.getName());
            f.delete();

        } else if(f.isDirectory()){
            /*
             * ディレクトリの場合は、すべてのファイルを削除する
             */

            /*
             * 対象ディレクトリ内のファイルおよびディレクトリの一覧を取得
             */
            File[] files = f.listFiles();

            /*
             * ファイルおよびディレクトリをすべて削除
             */
            for(int i=0; i<files.length; i++) {
                /*
                 * 自身をコールし、再帰的に削除する
                 */
                System.out.println(files[i].getName());
                deleteAll( files[i] );
            }
            /*
             * 自ディレクトリを削除する
             */
            System.out.println("delete:"+f.getName());
            f.delete();
        }
    }
}