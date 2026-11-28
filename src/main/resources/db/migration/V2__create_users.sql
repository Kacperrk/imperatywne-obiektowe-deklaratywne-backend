CREATE SEQUENCE reader_role_number_seq MAXVALUE 9999999;
CREATE SEQUENCE librarian_role_number_seq MAXVALUE 9999999;
CREATE SEQUENCE admin_role_number_seq MAXVALUE 9999999;

CREATE TABLE app_user
(
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- An account holds a role exactly when that role's number is assigned.
    reader_role_number varchar(9) UNIQUE,
    librarian_role_number varchar(9) UNIQUE,
    admin_role_number varchar(9) UNIQUE,

    first_name varchar(100),
    last_name varchar(100),
    birth_date date,

    email varchar(254),
    email_verified boolean NOT NULL DEFAULT false,
    email_reminders_consent boolean NOT NULL DEFAULT false,

    password_hash varchar(255),
    must_change_password boolean NOT NULL DEFAULT false,
    failed_login_count integer NOT NULL DEFAULT 0,
    login_locked_until timestamptz,

    borrowing_blocked_until timestamptz,

    status varchar(20) NOT NULL DEFAULT 'ACTIVE',
    created_at timestamptz NOT NULL DEFAULT now(),

    version integer NOT NULL DEFAULT 0,

    CONSTRAINT app_user_status_check
        CHECK (status IN ('ACTIVE', 'DISABLED', 'ANONYMIZED')),
    CONSTRAINT app_user_has_role_check
        CHECK (status = 'ANONYMIZED'
               OR reader_role_number IS NOT NULL
               OR librarian_role_number IS NOT NULL
               OR admin_role_number IS NOT NULL),
    CONSTRAINT app_user_reader_role_number_format_check
        CHECK (reader_role_number ~ '^R-[0-9]{7}$'),
    CONSTRAINT app_user_librarian_role_number_format_check
        CHECK (librarian_role_number ~ '^L-[0-9]{7}$'),
    CONSTRAINT app_user_admin_role_number_format_check
        CHECK (admin_role_number ~ '^A-[0-9]{7}$'),
    CONSTRAINT app_user_password_requires_email_check
        CHECK (password_hash IS NULL OR email IS NOT NULL),
    -- Staff work only through the system, so they must be able to log in.
    CONSTRAINT app_user_staff_requires_password_check
        CHECK ((librarian_role_number IS NULL AND admin_role_number IS NULL)
               OR password_hash IS NOT NULL),
    CONSTRAINT app_user_email_verified_requires_email_check
        CHECK (NOT email_verified OR email IS NOT NULL),
    CONSTRAINT app_user_reminders_require_email_check
        CHECK (NOT email_reminders_consent OR email IS NOT NULL),
    CONSTRAINT app_user_must_change_password_requires_password_check
        CHECK (NOT must_change_password OR password_hash IS NOT NULL),
    CONSTRAINT app_user_personal_data_check
        CHECK (status = 'ANONYMIZED'
               OR (first_name IS NOT NULL AND last_name IS NOT NULL AND birth_date IS NOT NULL)),
    CONSTRAINT app_user_anonymized_is_empty_check
        CHECK (status <> 'ANONYMIZED'
               OR (first_name IS NULL AND last_name IS NULL AND birth_date IS NULL
                   AND email IS NULL AND password_hash IS NULL
                   AND reader_role_number IS NULL
                   AND librarian_role_number IS NULL
                   AND admin_role_number IS NULL)),
    CONSTRAINT app_user_failed_login_count_check
        CHECK (failed_login_count >= 0)
);

CREATE UNIQUE INDEX app_user_email_uq ON app_user (lower(email));
