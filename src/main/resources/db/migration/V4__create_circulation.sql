CREATE TABLE reservation
(
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    reader_id bigint NOT NULL REFERENCES app_user (id),
    book_copy_id bigint NOT NULL REFERENCES book_copy (id),
    status varchar(20) NOT NULL DEFAULT 'ACTIVE',

    created_at timestamptz NOT NULL DEFAULT now(),
    expires_at timestamptz NOT NULL,

    version integer NOT NULL DEFAULT 0,

    CONSTRAINT reservation_status_check
        CHECK (status IN ('ACTIVE', 'FULFILLED', 'CANCELLED', 'EXPIRED')),
    CONSTRAINT reservation_expires_after_created_check
        CHECK (expires_at > created_at),
    -- Target of loan_reservation_fk, which needs (id, reader, copy) to be unique together.
    CONSTRAINT reservation_id_reader_copy_uq
        UNIQUE (id, reader_id, book_copy_id)
);

CREATE UNIQUE INDEX reservation_active_book_copy_uq ON reservation (book_copy_id) WHERE status = 'ACTIVE';

CREATE TABLE loan
(
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    reader_id bigint NOT NULL REFERENCES app_user (id),
    book_copy_id bigint NOT NULL REFERENCES book_copy (id),
    reservation_id bigint UNIQUE,
    status varchar(20) NOT NULL DEFAULT 'ACTIVE',

    loaned_at timestamptz NOT NULL DEFAULT now(),
    due_at timestamptz NOT NULL,
    closed_at timestamptz,
    return_condition varchar(20),
    reminder_sent_at timestamptz,

    issued_by_id bigint NOT NULL REFERENCES app_user (id),
    -- NULL for a closed loan means the system closed it (automatic LOST).
    closed_by_id bigint REFERENCES app_user (id),

    version integer NOT NULL DEFAULT 0,

    -- A loan created from a reservation must belong to the same reader and copy.
    -- Not checked when reservation_id is NULL (loan taken straight from the shelf).
    CONSTRAINT loan_reservation_fk
        FOREIGN KEY (reservation_id, reader_id, book_copy_id)
            REFERENCES reservation (id, reader_id, book_copy_id),
    CONSTRAINT loan_status_check
        CHECK (status IN ('ACTIVE', 'RETURNED', 'LOST')),
    CONSTRAINT loan_due_after_loaned_check
        CHECK (due_at > loaned_at),
    CONSTRAINT loan_closed_at_matches_status_check
        CHECK ((status = 'ACTIVE') = (closed_at IS NULL)),
    CONSTRAINT loan_closed_after_loaned_check
        CHECK (closed_at >= loaned_at),
    CONSTRAINT loan_active_has_no_closer_check
        CHECK (status <> 'ACTIVE' OR closed_by_id IS NULL),
    CONSTRAINT loan_returned_has_closer_check
        CHECK (status <> 'RETURNED' OR closed_by_id IS NOT NULL),
    -- Staff must not serve their own reader account.
    CONSTRAINT loan_not_issued_to_self_check
        CHECK (issued_by_id <> reader_id),
    CONSTRAINT loan_not_closed_by_reader_check
        CHECK (closed_by_id <> reader_id),
    CONSTRAINT loan_return_condition_check
        CHECK (return_condition IN ('OK', 'DAMAGED')),
    CONSTRAINT loan_return_condition_matches_status_check
        CHECK ((status = 'RETURNED') = (return_condition IS NOT NULL))
);

CREATE UNIQUE INDEX loan_active_book_copy_uq ON loan (book_copy_id) WHERE status = 'ACTIVE';

CREATE TABLE fine
(
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    loan_id bigint NOT NULL REFERENCES loan (id),
    type varchar(20) NOT NULL,
    days_overdue integer,
    amount numeric(8, 2) NOT NULL,

    status varchar(20) NOT NULL DEFAULT 'UNPAID',
    created_at timestamptz NOT NULL DEFAULT now(),
    paid_at timestamptz,
    payment_method varchar(20),
    collected_by_id bigint REFERENCES app_user (id),

    version integer NOT NULL DEFAULT 0,

    CONSTRAINT fine_loan_type_uq UNIQUE (loan_id, type),
    CONSTRAINT fine_type_check
        CHECK (type IN ('OVERDUE', 'DAMAGE', 'LOSS')),
    CONSTRAINT fine_status_check
        CHECK (status IN ('UNPAID', 'PAID')),
    CONSTRAINT fine_amount_check
        CHECK (amount > 0),
    CONSTRAINT fine_overdue_requires_days_check
        CHECK (type <> 'OVERDUE' OR (days_overdue IS NOT NULL AND days_overdue > 0)),
    CONSTRAINT fine_days_overdue_only_for_overdue_check
        CHECK (type = 'OVERDUE' OR days_overdue IS NULL),
    CONSTRAINT fine_payment_method_check
        CHECK (payment_method IN ('AT_DESK', 'STRIPE')),
    CONSTRAINT fine_paid_fields_match_status_check
        CHECK ((status = 'PAID') = (paid_at IS NOT NULL)
            AND (status = 'PAID') = (payment_method IS NOT NULL)),
    CONSTRAINT fine_collector_matches_payment_method_check
        CHECK ((payment_method IS NOT DISTINCT FROM 'AT_DESK') = (collected_by_id IS NOT NULL)),
    CONSTRAINT fine_paid_after_created_check
        CHECK (paid_at >= created_at)
);
