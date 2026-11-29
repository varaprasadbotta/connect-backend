package com.connect.media.controller;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.connect.common.auth.CurrentUser;
import com.connect.media.dto.MediaResponse;
import com.connect.media.service.MediaService;

import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/media")
public class MediaController {

    private final MediaService media;

    public MediaController(MediaService media) {
        this.media = media;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaResponse> upload(@CurrentUser long userId, @RequestParam MultipartFile file)
            throws IOException {
        MediaResponse response = media.upload(userId, file);
        return ResponseEntity.created(URI.create(response.url())).body(response);
    }

    @GetMapping("/{mediaId}")
    public ResponseEntity<byte[]> download(@PathVariable @Positive long mediaId) {
        var download = media.download(mediaId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(download.contentType()))
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
                .body(download.data());
    }
}
