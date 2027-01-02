-- A row means the player has finished the course and had its prize.
CREATE TABLE parkour_completions (
    player       uuid        NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    course       text        NOT NULL,
    completed_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (player, course)
);
