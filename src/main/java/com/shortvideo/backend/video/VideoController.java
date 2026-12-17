package com.shortvideo.backend.video;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    public record CreateVideoRequest(
        @NotBlank String author,
        String description,
        @NotBlank String videoUrl
    ) {}

    public record LikeRequest(@NotBlank String email) {}

    public record CommentRequest(
        @NotBlank String author,
        @NotBlank @Size(max = 300) String text
    ) {}

    private final MongoTemplate mongo;

    public VideoController(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Video create(@Valid @RequestBody CreateVideoRequest request) {
        if (!request.videoUrl().startsWith("https://res.cloudinary.com/")) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Некорректная ссылка на видео"
            );
        }

        String description = request.description() == null ? "" : request.description();
        return mongo.save(new Video(request.author(), description, request.videoUrl()));
    }

    @GetMapping
    public List<Video> list() {
        Query query = Query.query(Criteria.where("author").exists(true))
            .with(Sort.by(Sort.Direction.DESC, "createdAt"));
        return mongo.find(query, Video.class);
    }

    @PostMapping("/{id}/like")
    public Video toggleLike(
        @PathVariable String id,
        @Valid @RequestBody LikeRequest request
    ) {
        Video video = findOrThrow(id);

        Update update = video.getLikedBy().contains(request.email())
            ? new Update().pull("likedBy", request.email())
            : new Update().addToSet("likedBy", request.email());

        return updateAndGet(id, update);
    }

    @PostMapping("/{id}/comments")
    public Video addComment(
        @PathVariable String id,
        @Valid @RequestBody CommentRequest request
    ) {
        findOrThrow(id);

        Comment comment = new Comment(
            request.author(), request.text().trim(), Instant.now()
        );
        return updateAndGet(id, new Update().push("comments", comment));
    }

    private Video findOrThrow(String id) {
        Video video = mongo.findById(id, Video.class);
        if (video == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Видео не найдено");
        }
        return video;
    }

    private Video updateAndGet(String id, Update update) {
        return mongo.findAndModify(
            Query.query(Criteria.where("id").is(id)),
            update,
            FindAndModifyOptions.options().returnNew(true),
            Video.class
        );
    }
}
