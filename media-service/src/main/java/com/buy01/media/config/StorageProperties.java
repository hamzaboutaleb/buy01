package com.buy01.media.config;

import java.net.URI;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("storage")
public record StorageProperties(URI endpoint, String bucket, String accessKey, String secretKey) {
}
