package com.connect.media.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

final class ImageFormat {

    private static final int RIFF_HEADER_BYTES = 12;
    private static final int CHUNK_HEADER_BYTES = 8;

    private ImageFormat() {
    }

    static String detect(byte[] data) {
        if (hasAscii(data, 0, "RIFF") && hasAscii(data, 8, "WEBP")) {
            if (hasWebpImage(data)) {
                return "image/webp";
            }
            throw new UnsupportedUploadException();
        }

        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(data))) {
            var readers = ImageIO.getImageReaders(input);
            if (readers.hasNext()) {
                var reader = readers.next();
                try {
                    String contentType = switch (reader.getFormatName()) {
                        case "JPEG" -> "image/jpeg";
                        case "png" -> "image/png";
                        default -> throw new UnsupportedUploadException();
                    };
                    reader.setInput(input);
                    if (reader.getWidth(0) > 0 && reader.getHeight(0) > 0) {
                        return contentType;
                    }
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException exception) {
            throw new UnsupportedUploadException();
        }
        throw new UnsupportedUploadException();
    }

    private static boolean hasWebpImage(byte[] data) {
        var bytes = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        if (Integer.toUnsignedLong(bytes.getInt(4)) != data.length - 8L) {
            return false;
        }
        return hasWebpImageChunk(data, bytes, RIFF_HEADER_BYTES, data.length, true);
    }

    private static boolean hasWebpImageChunk(byte[] data, ByteBuffer bytes, int start, int limit,
            boolean allowFrames) {
        boolean hasImage = false;
        int offset = start;
        while (offset <= limit - CHUNK_HEADER_BYTES) {
            int payload = offset + CHUNK_HEADER_BYTES;
            long length = Integer.toUnsignedLong(bytes.getInt(offset + 4));
            long end = payload + length + (length % 2);
            if (end > limit) {
                return false;
            }
            if (hasAscii(data, offset, "VP8 ")) {
                hasImage |= length >= 10 && data[payload + 3] == (byte) 0x9d
                        && data[payload + 4] == 1 && data[payload + 5] == 0x2a;
            } else if (hasAscii(data, offset, "VP8L")) {
                hasImage |= length >= 5 && data[payload] == 0x2f;
            } else if (allowFrames && hasAscii(data, offset, "ANMF") && length > 16) {
                // Animated WebP stores each encoded image after a 16-byte frame header.
                hasImage |= hasWebpImageChunk(data, bytes, payload + 16, (int) (payload + length), false);
            }
            offset = (int) end;
        }
        return hasImage && offset == limit;
    }

    private static boolean hasAscii(byte[] data, int offset, String value) {
        if (offset + value.length() > data.length) {
            return false;
        }
        for (int index = 0; index < value.length(); index++) {
            if (data[offset + index] != value.charAt(index)) {
                return false;
            }
        }
        return true;
    }
}
