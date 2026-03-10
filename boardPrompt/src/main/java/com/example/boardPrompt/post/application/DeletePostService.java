package com.example.boardPrompt.post.application;

import com.example.boardPrompt.global.exception.ForbiddenException;
import com.example.boardPrompt.post.infrastructure.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeletePostService {

    private final PostRepository postRepository;

    public boolean delete(Long id, Long requestAuthorId) {
        return postRepository.findById(id)
                .map(post -> {
                    if (post.getAuthorId() == null || !post.getAuthorId().equals(requestAuthorId)) {
                        throw new ForbiddenException("작성자만 삭제할 수 있습니다.");
                    }
                    postRepository.delete(post);
                    return true;
                })
                .orElse(false);
    }
}
