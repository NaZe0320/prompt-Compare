package com.example.boardPrompt.post.application;

import com.example.boardPrompt.post.domain.Post;
import com.example.boardPrompt.post.infrastructure.PostRepository;
import com.example.boardPrompt.post.presentation.CreatePostRequest;
import com.example.boardPrompt.post.presentation.CreatePostResponse;
import com.example.boardPrompt.post.presentation.PostListItemResponse;
import com.example.boardPrompt.post.presentation.UpdatePostRequest;
import com.example.boardPrompt.global.exception.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;

    public List<PostListItemResponse> findAll() {
        return postRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(this::toListItem)
                .collect(Collectors.toList());
    }

    public Optional<CreatePostResponse> findById(Long id) {
        return postRepository.findById(id)
                .map(p -> new CreatePostResponse(
                        p.getId(),
                        p.getTitle(),
                        p.getContent(),
                        p.getAuthorName(),
                        p.getCreatedAt()
                ));
    }

    private PostListItemResponse toListItem(Post post) {
        return new PostListItemResponse(
                post.getId(),
                post.getTitle(),
                post.getAuthorName(),
                post.getCreatedAt()
        );
    }

    @Transactional
    public CreatePostResponse create(CreatePostRequest request) {
        Post post = Post.create(
                request.getTitle(),
                request.getContent(),
                request.getAuthorName() != null ? request.getAuthorName() : ""
        );
        Post saved = postRepository.save(post);
        return new CreatePostResponse(
                saved.getId(),
                saved.getTitle(),
                saved.getContent(),
                saved.getAuthorName(),
                saved.getCreatedAt()
        );
    }

    @Transactional
    public Optional<CreatePostResponse> update(Long id, UpdatePostRequest request, String requestedBy) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return Optional.empty();
        }
        String authorName = post.getAuthorName() != null ? post.getAuthorName() : "";
        String requestedByNorm = requestedBy != null ? requestedBy.trim() : "";
        if (!Objects.equals(authorName, requestedByNorm)) {
            throw new ForbiddenException("작성자만 수정할 수 있습니다.");
        }
        post.update(
                request.getTitle(),
                request.getContent(),
                request.getAuthorName() != null ? request.getAuthorName() : ""
        );
        Post updated = postRepository.save(post);
        return Optional.of(new CreatePostResponse(
                updated.getId(),
                updated.getTitle(),
                updated.getContent(),
                updated.getAuthorName(),
                updated.getCreatedAt()
        ));
    }

    @Transactional
    public boolean deleteById(Long id) {
        return deleteById(id, null);
    }

    @Transactional
    public boolean deleteById(Long id, String requestedBy) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return false;
        }
        String authorName = post.getAuthorName() != null ? post.getAuthorName() : "";
        String requestedByNorm = requestedBy != null ? requestedBy.trim() : "";
        if (!Objects.equals(authorName, requestedByNorm)) {
            throw new ForbiddenException("작성자만 삭제할 수 있습니다.");
        }
        postRepository.deleteById(id);
        return true;
    }
}
