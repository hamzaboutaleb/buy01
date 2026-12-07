package com.buy01.media.services;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

import com.buy01.media.config.StorageProperties;
import com.buy01.media.model.Image;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.BucketAlreadyOwnedByYouException;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;

@Service
@RequiredArgsConstructor
class ImageStorage implements ApplicationRunner {

    private final S3Client client;
    private final StorageProperties storage;

    @Override
    public void run(ApplicationArguments args) {
        try {
            client.headBucket(request -> request.bucket(storage.bucket()));
        } catch (NoSuchBucketException missing) {
            createBucket();
        }
    }

    private void createBucket() {
        try {
            client.createBucket(request -> request.bucket(storage.bucket()));
        } catch (BucketAlreadyOwnedByYouException ignored) {
            // Another instance created the bucket during startup.
        }
    }

    void upload(Image image, byte[] bytes) {
        client.putObject(request -> request.bucket(storage.bucket())
                .key(image.id()).contentType(image.contentType()), RequestBody.fromBytes(bytes));
    }

    byte[] download(String id) {
        return client.getObjectAsBytes(request -> request.bucket(storage.bucket()).key(id)).asByteArray();
    }

    void delete(String id) {
        client.deleteObject(request -> request.bucket(storage.bucket()).key(id));
    }
}
