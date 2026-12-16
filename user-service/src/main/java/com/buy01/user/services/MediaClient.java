package com.buy01.user.services;

import com.buy01.user.dto.UploadedImage;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
class MediaClient {

    private final RestClient mediaRestClient;

    String uploadAvatar(String sellerId, MultipartFile avatar) {
        var form = avatarForm(avatar);
        try {
            var image = mediaRestClient.post().uri("/media/images")
                    .header("X-User-Id", sellerId)
                    .header("X-Role", "SELLER")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(form)
                    .retrieve()
                    .onStatus(status -> status.value() == 400, (request, response) -> {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid avatar image.");
                    })
                    .body(UploadedImage.class);
            if (image == null || image.url() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Missing avatar URL.");
            }
            return image.url();
        } catch (RestClientException | IllegalStateException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Media service unavailable.", error);
        }
    }

    private LinkedMultiValueMap<String, Object> avatarForm(MultipartFile avatar) {
        var type = avatar.getContentType();
        if (!"image/jpeg".equals(type) && !"image/png".equals(type)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a JPEG or PNG avatar.");
        }
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(type));
        var form = new LinkedMultiValueMap<String, Object>();
        form.add("file", new HttpEntity<>(avatar.getResource(), headers));
        return form;
    }
}
