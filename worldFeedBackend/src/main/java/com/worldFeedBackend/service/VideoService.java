package com.worldFeedBackend.service;

import com.worldFeedBackend.model.ModerationStatus;
import com.worldFeedBackend.model.User;
import com.worldFeedBackend.model.Video;
import com.worldFeedBackend.model.VideoStatus;
import com.worldFeedBackend.repository.UserRepository;
import com.worldFeedBackend.repository.VideoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;
    private final GeometryFactory geometryFactory;

    @Transactional
    public Video createVideo(Map<String, Object> requestData) {
        Video video = new Video();

        video.setStorageKey("videos/mock/" + UUID.randomUUID() + ".mp4");
        video.setThumbnailKey("thumbnails/mock/" + UUID.randomUUID() + ".jpg");

        video.setStatus(VideoStatus.READY);
        video.setModerationStatus(ModerationStatus.APPROVED);

        if (requestData.containsKey("duration")) {
            video.setDuration(Double.parseDouble(requestData.get("duration").toString()));
        }

        if (requestData.containsKey("caption")) {
            video.setCaption(requestData.get("caption").toString());
        }

        Double lat = requestData.containsKey("latitude") ?
                Double.parseDouble(requestData.get("latitude").toString()) : 44.7866;
        Double lng = requestData.containsKey("longitude") ?
                Double.parseDouble(requestData.get("longitude").toString()) : 20.4489;

        Point point = geometryFactory.createPoint(new Coordinate(lng, lat));
        video.setLocation(point);

        User mockUser = new User();
        mockUser.setId(1L);
        video.setUser(mockUser);

        return videoRepository.save(video);
    }
}