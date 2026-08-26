package com.gamesUP.gamesUP.Repository;

import com.gamesUP.gamesUP.entities.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}
