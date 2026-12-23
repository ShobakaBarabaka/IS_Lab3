package com.shobakaBarabaka.infSys3.storage;

import com.shobakaBarabaka.infSys3.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.BucketAlreadyExistsException;
import software.amazon.awssdk.services.s3.model.BucketAlreadyOwnedByYouException;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class S3FileStorage implements FileStorage {

    private static final String STAGING = "staging/";
    private static final String FILES = "files/";

    private final S3Client s3;
    private final String bucket;

    public S3FileStorage(S3Client s3, StorageProperties props) {
        this.s3 = s3;
        this.bucket = props.bucket();
    }

    @Override
    public void putStaged(long operationId, byte[] content) {
        try {
            try {
                put(stagingKey(operationId), content);
            } catch (NoSuchBucketException e) {
                createBucket();
                put(stagingKey(operationId), content);
            }
        } catch (SdkException e) {
            throw unavailable("не удалось сохранить файл операции " + operationId, e);
        }
    }

    @Override
    public void commit(long operationId) {
        String from = stagingKey(operationId);
        String to = finalKey(operationId);
        try {
            try {
                s3.copyObject(b -> b.sourceBucket(bucket).sourceKey(from)
                        .destinationBucket(bucket).destinationKey(to));
            } catch (S3Exception e) {
                if (e.statusCode() != 404) throw e;
                if (existsFinal(to)) return;
                throw new StorageUnavailableException(
                        "файл операции " + operationId + " отсутствует и в staging, и в files", e);
            }
            s3.deleteObject(b -> b.bucket(bucket).key(from));
        } catch (SdkException e) {
            throw unavailable("не удалось зафиксировать файл операции " + operationId, e);
        }
    }

    @Override
    public void abort(long operationId) {
        try {
            s3.deleteObject(b -> b.bucket(bucket).key(stagingKey(operationId)));
        } catch (SdkException e) {
            throw unavailable("не удалось удалить staging-файл операции " + operationId, e);
        }
    }

    @Override
    public byte[] readCommitted(long operationId) {
        try {
            return s3.getObjectAsBytes(b -> b.bucket(bucket).key(finalKey(operationId))).asByteArray();
        } catch (NoSuchKeyException e) {
            throw new NotFoundException("Файл операции " + operationId + " не найден в хранилище");
        } catch (SdkException e) {
            throw unavailable("не удалось прочитать файл операции " + operationId, e);
        }
    }

    @Override
    public List<StagedFile> listStaged() {
        List<StagedFile> result = new ArrayList<>();
        try {
            s3.listObjectsV2Paginator(b -> b.bucket(bucket).prefix(STAGING)).contents()
                    .forEach(o -> parse(o).ifPresent(result::add));
            return result;
        } catch (NoSuchBucketException e) {
            return List.of();
        } catch (SdkException e) {
            throw unavailable("не удалось получить список staging-файлов", e);
        }
    }

    private void put(String key, byte[] content) {
        s3.putObject(PutObjectRequest.builder()
                        .bucket(bucket).key(key).contentType("application/json").build(),
                RequestBody.fromBytes(content));
    }

    private void createBucket() {
        try {
            s3.createBucket(b -> b.bucket(bucket));
            log.info("Создан бакет {}", bucket);
        } catch (BucketAlreadyOwnedByYouException | BucketAlreadyExistsException ignored) {
        }
    }

    private boolean existsFinal(String key) {
        try {
            s3.headObject(b -> b.bucket(bucket).key(key));
            return true;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) return false;
            throw e;
        }
    }

    private static Optional<StagedFile> parse(S3Object o) {
        String key = o.key();
        if (!key.startsWith(STAGING) || !key.endsWith(".json")) return Optional.empty();
        String id = key.substring(STAGING.length(), key.length() - ".json".length());
        try {
            return Optional.of(new StagedFile(Long.parseLong(id), o.lastModified()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static String stagingKey(long id) {
        return STAGING + id + ".json";
    }

    private static String finalKey(long id) {
        return FILES + id + ".json";
    }

    private static StorageUnavailableException unavailable(String what, SdkException cause) {
        return new StorageUnavailableException("Файловое хранилище: " + what, cause);
    }
}