package com.buy01.media.dto;

import com.buy01.media.model.Image;

public record ImageResponse(String id, String url) {

    public static ImageResponse from(Image image) {
        return new ImageResponse(image.id(), "/media/images/" + image.id());
    }
}
