package com.library.mvc.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import com.library.mvc.TestcontainersConfiguration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class BookRepositoryTest {

  private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");

  @Autowired private BookRepository bookRepository;
  @Autowired private TestEntityManager entityManager;

  @Test
  void savesAndLoadsBookWithAllFields() {
    Book book =
        bookRepository.saveAndFlush(
            new Book(
                "The Hobbit",
                "J. R. R. Tolkien",
                "9780261103344",
                1937,
                Genre.FANTASY,
                "A hobbit sets out on an unexpected journey.",
                NOW));
    entityManager.clear();

    Book loaded = bookRepository.findById(book.getId()).orElseThrow();
    assertThat(loaded.getTitle()).isEqualTo("The Hobbit");
    assertThat(loaded.getAuthors()).isEqualTo("J. R. R. Tolkien");
    assertThat(loaded.getIsbn13()).isEqualTo("9780261103344");
    assertThat(loaded.getPublicationYear()).isEqualTo(1937);
    assertThat(loaded.getGenre()).isEqualTo(Genre.FANTASY);
    assertThat(loaded.getDescription()).isEqualTo("A hobbit sets out on an unexpected journey.");
    assertThat(loaded.getOpenLibraryId()).isNull();
    assertThat(loaded.getCoverPath()).isNull();
    assertThat(loaded.getCreatedAt()).isEqualTo(NOW);
    assertThat(loaded.getVersion()).isZero();
  }

  @Test
  void savesAndLoadsBookWithOnlyRequiredFields() {
    Book book =
        bookRepository.saveAndFlush(
            new Book("Untitled", "Unknown author", null, null, null, null, NOW));
    entityManager.clear();

    Book loaded = bookRepository.findById(book.getId()).orElseThrow();
    assertThat(loaded.getIsbn13()).isNull();
    assertThat(loaded.getPublicationYear()).isNull();
    assertThat(loaded.getGenre()).isNull();
    assertThat(loaded.getDescription()).isNull();
  }

  // Catches a mismatch between the enum constants and the values allowed by book_genre_check.
  @ParameterizedTest
  @EnumSource(Genre.class)
  void savesEveryGenre(Genre genre) {
    Book book =
        bookRepository.saveAndFlush(new Book("Title", "Author", null, null, genre, null, NOW));
    entityManager.clear();

    assertThat(bookRepository.findById(book.getId()).orElseThrow().getGenre()).isEqualTo(genre);
  }
}
