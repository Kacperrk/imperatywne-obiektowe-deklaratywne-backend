package com.library.mvc.circulation;

import com.library.mvc.catalog.BookCopy;
import com.library.mvc.user.AppUser;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reservation")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @SuppressWarnings("NullAway.Init")
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "reader_id")
  private AppUser reader;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "book_copy_id")
  private BookCopy bookCopy;

  @Enumerated(EnumType.STRING)
  private ReservationStatus status;

  private Instant createdAt;
  private Instant expiresAt;
  @Version private int version;

  public Reservation(AppUser reader, BookCopy bookCopy, Instant createdAt, Instant expiresAt) {
    this.reader = reader;
    this.bookCopy = bookCopy;
    this.status = ReservationStatus.ACTIVE;
    this.createdAt = createdAt;
    this.expiresAt = expiresAt;
  }
}
