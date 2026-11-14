package com.sahil.rag_doc_search.document.internal;

import com.sahil.rag_doc_search.common.config.MinioProperties;
import io.minio.*;
import io.minio.errors.*;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@AllArgsConstructor
public class StorageService{
    private final MinioClient minio;
    private final Map<String, String> allowed;

    @Autowired
    public StorageService(MinioClient minio, MinioProperties props) throws Exception{
        this.minio = minio;

        if(props.buckets() == null || props.buckets().isEmpty()){
            throw new IllegalStateException("mino should contain atleast one bucket");
        }

        Map<String, String> map = new LinkedHashMap<>();
        props.buckets().forEach((k,v) -> map.put(k.toLowerCase(), v));
        this.allowed = Collections.unmodifiableMap(map);

        //Fail Fast: predefined buckets must be there.
        for(String bucket: allowed.values()){
            if(!minio.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())){
                throw new IllegalStateException("Configured bucket does not exist in Minio: "+bucket);
            }
        }
    }

    public String resolveBucket(String logicalname){
        if(logicalname==null || logicalname.isBlank()){
            throw new IllegalArgumentException("Bucket is required, Allowed: "+allowed.keySet());
        }
        String real = allowed.get(logicalname.trim().toLowerCase());
        if(real==null)
            throw new IllegalArgumentException("Unknown bucket '"+logicalname+"'. Allowed: "+allowed.keySet());
        return real;
    }

    public boolean isAllowedBucket(String realBucket){
        return allowed.containsValue(realBucket);
    }

    public Collection<String> allBuckets(){ return allowed.values();}

    public InputStream download(String bucket, String objectKey) throws Exception{
        requireAllowed(bucket);
        return minio.getObject(
                GetObjectArgs.builder()
                .bucket(bucket)
                .object(objectKey)
                .build()
        );
    }

    private void requireAllowed(String bucket){
        if(!isAllowedBucket(bucket)) throw new IllegalArgumentException("Bucket not allowed: "+bucket);
    }

    public void upload(String bucket, String objectKey, InputStream in, long size, String contentType){
        try {
            minio.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .stream(in, size, -1)
                    .contentType(contentType)
                    .build()
            );
        } catch (ErrorResponseException e) {
            throw new RuntimeException(e);
        } catch (InsufficientDataException e) {
            throw new RuntimeException(e);
        } catch (InternalException e) {
            throw new RuntimeException(e);
        } catch (InvalidKeyException e) {
            throw new RuntimeException(e);
        } catch (InvalidResponseException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (ServerException e) {
            throw new RuntimeException(e);
        } catch (XmlParserException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteQuietly(String bucket, String objectKey){
        try {
            minio.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .build()
            );
        }catch (ErrorResponseException e) {
            throw new RuntimeException(e);
        } catch (InsufficientDataException e) {
            throw new RuntimeException(e);
        } catch (InternalException e) {
            throw new RuntimeException(e);
        } catch (InvalidKeyException e) {
            throw new RuntimeException(e);
        } catch (InvalidResponseException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (ServerException e) {
            throw new RuntimeException(e);
        } catch (XmlParserException e) {
            throw new RuntimeException(e);
        }
    }

    public MinioClient client(){ return minio; }
}
