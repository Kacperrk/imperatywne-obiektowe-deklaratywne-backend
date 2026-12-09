package com.library.mvc.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "book")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Book {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @SuppressWarnings("NullAway.Init")
  private Long id;

  @Setter private String title;
  @Setter private String authors;

  // The naming strategy inserts an underscore only before an uppercase letter, so the default
  // column name would be "isbn13".
  @Column(name = "isbn_13")
  private @Nullable String isbn13;

  @Setter private @Nullable Integer publicationYear;

  @Setter
  @Enumerated(EnumType.STRING)
  private @Nullable Genre genre;

  @Setter private @Nullable String description;
  // openLibraryId, coverPath: set later by the Open Library integration and cover upload.
  private @Nullable String openLibraryId;
  private @Nullable String coverPath;
  private Instant createdAt;
  @Version private int version;

  public Book(
      String title,
      String authors,
      @Nullable String isbn13,
      @Nullable Integer publicationYear,
      @Nullable Genre genre,
      @Nullable String description,
      Instant createdAt) {
    this.title = title;
    this.authors = authors;
    this.isbn13 = isbn13;
    this.publicationYear = publicationYear;
    this.genre = genre;
    this.description = description;
    this.createdAt = createdAt;
  }
}
