package com.connect.media.service;

import java.io.IOException;
import java.time.Clock;
import java.util.HashSet;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import com.connect.common.exception.ForbiddenException;
import com.connect.common.exception.RequestValidationException;
import com.connect.common.exception.ResourceNotFoundException;
import com.connect.media.dto.MediaResponse;
import com.connect.media.entity.Media;
import com.connect.media.repository.MediaContentRepository;
import com.connect.media.repository.MediaContentRepository.Download;
import com.connect.media.repository.MediaRepository;
import com.connect.user.repository.UserRepository;

@Service
public class MediaService {

    private final MediaRepository media;
    private final MediaContentRepository contents;
    private final UserRepository users;
    private final Clock clock;
    private final long maxUploadBytes;

    public MediaService(MediaRepository media, MediaContentRepository contents, UserRepository users, Clock clock,
            @Value("${spring.servlet.multipart.max-file-size}") String maxFileSize) {
        this.media = media;
        this.contents = contents;
        this.users = users;
        this.clock = clock;
        this.maxUploadBytes = DataSize.parse(maxFileSize).toBytes();
    }

    @Transactional
    public MediaResponse upload(long userId, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new RequestValidationException("file", "Choose an image to upload.");
        }
        if (file.getSize() > maxUploadBytes) {
            throw new MaxUploadSizeExceededException(maxUploadBytes);
        }
        byte[] data = file.getBytes();
        String contentType = ImageFormat.detect(data);
        Media image = media.save(new Media(users.getReferenceById(userId), contentType, clock.instant()));
        contents.save(image.getId(), data);
        return MediaResponse.from(image);
    }

    public Download download(long mediaId) {
        return contents.find(mediaId).orElseThrow(() -> new ResourceNotFoundException("Media not found."));
    }

    @Transactional(readOnly = true)
    public List<Media> attachments(long userId, List<Long> mediaIds) {
        if (mediaIds.isEmpty()) {
            return List.of();
        }
        if (new HashSet<>(mediaIds).size() != mediaIds.size()) {
            throw new RequestValidationException("mediaIds", "Each media ID may appear once.");
        }
        var byId = media.findAllById(mediaIds).stream().collect(Collectors.toMap(Media::getId, Function.identity()));
        if (byId.size() != mediaIds.size()) {
            throw new ResourceNotFoundException("Media not found.");
        }
        if (byId.values().stream().anyMatch(image -> image.getUploader().getId() != userId)) {
            throw new ForbiddenException("Only the uploader can attach this image.");
        }
        return mediaIds.stream().map(byId::get).toList();
    }
}
