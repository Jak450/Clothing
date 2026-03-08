package com.software.clothing_advisor.repository;

import com.software.clothing_advisor.model.entity.Photo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, Long> {
    void deleteByUserIdAndPhotoUrl(Long userId, String photoUrl);
    List<Photo> findByUserId(Long userId);
    Optional<Photo> findByUserIdAndPhotoUrl(Long userId, String photoUrl);
    List<Photo> findByUserIdAndIsLiked(Long userId, Boolean isLiked);
}