package com.example.shopstack.file.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.net.URI;
import java.time.Duration;

@Service
public class FileService {
  private final String bucket;
  private final S3Client s3;
  private final S3Presigner presigner;

  public FileService(@Value("${app.minio.endpoint}") String endpoint,
                     @Value("${app.minio.accessKey}") String accessKey,
                     @Value("${app.minio.secretKey}") String secretKey,
                     @Value("${app.minio.bucket}") String bucket,
                     @Value("${app.minio.region}") String region){
    this.bucket = bucket;
    var creds = StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey));
    this.s3 = S3Client.builder().endpointOverride(URI.create(endpoint)).forcePathStyle(true).region(Region.of(region)).credentialsProvider(creds).build();
    this.presigner = S3Presigner.builder().endpointOverride(URI.create(endpoint)).region(Region.of(region)).credentialsProvider(creds).build();
    ensureBucket();
  }

  private void ensureBucket(){
    try { s3.headBucket(HeadBucketRequest.builder().bucket(bucket).build()); }
    catch (S3Exception ex){ if(ex.statusCode()==404){ s3.createBucket(CreateBucketRequest.builder().bucket(bucket).build()); } }
  }

  public void put(String key, byte[] bytes, String contentType){
    s3.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(contentType).build(),
      software.amazon.awssdk.core.sync.RequestBody.fromBytes(bytes));
  }
  public String presignGet(String key, int minutes){
    var get = GetObjectRequest.builder().bucket(bucket).key(key).build();
    PresignedGetObjectRequest pre = presigner.presignGetObject(GetObjectPresignRequest.builder().signatureDuration(Duration.ofMinutes(minutes)).getObjectRequest(get).build());
    return pre.url().toString();
  }
}
