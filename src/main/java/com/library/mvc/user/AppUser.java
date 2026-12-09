package com.library.mvc.user;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "app_user")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppUser {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @SuppressWarnings("NullAway.Init")
  private Long id;

  // Role numbers: an account holds a role exactly when that role's number is set.
  private @Nullable String readerRoleNumber;
  private @Nullable String librarianRoleNumber;
  private @Nullable String adminRoleNumber;
  // firstName, lastName, birthDate: null only for an anonymized account.
  private @Nullable String firstName;
  private @Nullable String lastName;
  private @Nullable LocalDate birthDate;
  private @Nullable String email;
  private boolean emailVerified;
  private boolean emailRemindersConsent;
  private @Nullable String passwordHash;
  private boolean mustChangePassword;
  private int failedLoginCount;
  private @Nullable Instant loginLockedUntil;
  private @Nullable Instant borrowingBlockedUntil;

  @Enumerated(EnumType.STRING)
  private AppUserStatus status;

  private Instant createdAt;
  @Version private int version;

  private AppUser(String firstName, String lastName, LocalDate birthDate, Instant createdAt) {
    this.firstName = firstName;
    this.lastName = lastName;
    this.birthDate = birthDate;
    this.status = AppUserStatus.ACTIVE;
    this.createdAt = createdAt;
  }

  private AppUser(
      String firstName,
      String lastName,
      LocalDate birthDate,
      String email,
      String passwordHash,
      Instant createdAt) {
    this(firstName, lastName, birthDate, createdAt);
    this.email = email;
    this.passwordHash = passwordHash;
    // Staff get a temporary password that must be changed at first login.
    this.mustChangePassword = true;
  }

  // Named factories instead of a public constructor: the database requires every account to hold
  // a role, so each factory creates the smallest valid account for one role. A builder would let
  // a required field be forgotten until the database rejects the row.

  // A reader starts without online access: no email and no password.
  public static AppUser newReader(
      String readerRoleNumber,
      String firstName,
      String lastName,
      LocalDate birthDate,
      Instant createdAt) {
    AppUser reader = new AppUser(firstName, lastName, birthDate, createdAt);
    reader.readerRoleNumber = readerRoleNumber;
    return reader;
  }

  public static AppUser newLibrarian(
      String librarianRoleNumber,
      String firstName,
      String lastName,
      LocalDate birthDate,
      String email,
      String passwordHash,
      Instant createdAt) {
    AppUser librarian = new AppUser(firstName, lastName, birthDate, email, passwordHash, createdAt);
    librarian.librarianRoleNumber = librarianRoleNumber;
    return librarian;
  }

  public static AppUser newAdmin(
      String adminRoleNumber,
      String firstName,
      String lastName,
      LocalDate birthDate,
      String email,
      String passwordHash,
      Instant createdAt) {
    AppUser admin = new AppUser(firstName, lastName, birthDate, email, passwordHash, createdAt);
    admin.adminRoleNumber = adminRoleNumber;
    return admin;
  }
}
