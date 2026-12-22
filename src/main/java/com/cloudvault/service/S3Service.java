package com.cloudvault.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class S3Service {

    private final S3Client s3;
    private final S3Presigner presigner;
    private final String bucketName;
    private volatile String lastError = null;

    public S3Service(@Value("${aws.accessKeyId}") String accessKeyId,
                     @Value("${aws.secretAccessKey}") String secretAccessKey,
                     @Value("${aws.region}") String region,
                     @Value("${aws.s3.bucketName}") String bucketName) {
        this.bucketName = bucketName.trim();
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKeyId.trim(), secretAccessKey.trim());
        Region awsRegion = Region.of(region.trim());
        this.s3 = S3Client.builder()
                .region(awsRegion)
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();
        this.presigner = S3Presigner.builder()
                .region(awsRegion)
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();
    }

    public void uploadFile(String key, byte[] content, String contentType) {
        lastError = null;
        try {
            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType)
                    .build();
            s3.putObject(putRequest, software.amazon.awssdk.core.sync.RequestBody.fromBytes(content));
        } catch (Exception ex) {
            lastError = ex.getMessage();
            ex.printStackTrace();
            throw new RuntimeException(ex);
        }
    }

    public List<S3FileInfo> listFiles() {
        lastError = null;
        try {
            List<S3FileInfo> files = new ArrayList<>();
            ListObjectsV2Request listRequest = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .build();
            ListObjectsV2Response response = s3.listObjectsV2(listRequest);
            for (S3Object obj : response.contents()) {
                files.add(new S3FileInfo(
                        obj.key(),
                        obj.size(),
                        obj.lastModified()
                ));
            }
            return files;
        } catch (Exception ex) {
            lastError = ex.getMessage();
            ex.printStackTrace();
            return java.util.List.of();
        }
    }

    public URL generatePresignedUrl(String key) {
        lastError = null;
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .getObjectRequest(getObjectRequest)
                    .signatureDuration(Duration.ofMinutes(5))
                    .build();
            return presigner.presignGetObject(presignRequest).url();
        } catch (Exception ex) {
            lastError = ex.getMessage();
            ex.printStackTrace();
            throw new RuntimeException(ex);
        }
    }

    public void deleteFile(String key) {
        lastError = null;
        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            s3.deleteObject(deleteRequest);
        } catch (Exception ex) {
            lastError = ex.getMessage();
            ex.printStackTrace();
            throw new RuntimeException(ex);
        }
    }

    public String getLastError() {
        return lastError;
    }

    public record S3FileInfo(String key, long size, java.time.Instant lastModified) {
    }

    public void close() {
        s3.close();
        presigner.close();
    }
}
