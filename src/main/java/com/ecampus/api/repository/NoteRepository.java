package com.ecampus.api.repository;
import com.ecampus.api.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
public interface NoteRepository extends JpaRepository<Note,Integer> {}


