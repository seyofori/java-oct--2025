package com.dexwin.notes_api.repositories;

import com.dexwin.notes_api.models.dtos.Note;
import com.dexwin.notes_api.models.dtos.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    @Query("SELECT n FROM Note n WHERE n.user = :user AND n.deletedAt IS NULL AND (n.title LIKE %:search% OR n.content LIKE %:search%)")
    Page<Note> findByUserAndSearch(User user, String search, Pageable pageable);

    @Query("SELECT n FROM Note n WHERE n.user = :user AND n.deletedAt IS NULL AND :tag MEMBER OF n.tags")
    Page<Note> findByUserAndTag(User user, String tag, Pageable pageable);

    @Query("SELECT n FROM Note n WHERE n.id = :id AND n.user = :user AND n.deletedAt IS NULL")
    Optional<Note> findByIdAndUserAndDeletedAtIsNull(Long id, User user);

    @Query("SELECT n FROM Note n WHERE n.id = :id AND n.user = :user AND n.deletedAt IS NOT NULL")
    Optional<Note> findByIdAndUserAndDeletedAtIsNotNull(Long id, User user);
}
