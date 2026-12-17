-- Initial schema. Every per-player table references players(uuid), so a
-- repository must ensure the player row exists before writing a child row.

CREATE TABLE players (
    uuid   uuid PRIMARY KEY,
    name   text,
    rank   text    NOT NULL DEFAULT 'MEMBER',
    coins  integer NOT NULL DEFAULT 0,
    crates integer NOT NULL DEFAULT 0,
    level  integer NOT NULL DEFAULT 0,
    exp    integer NOT NULL DEFAULT 0
);
CREATE INDEX players_name_idx ON players (name);

CREATE TABLE player_previous_names (
    id     bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    player uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    name   text NOT NULL
);
CREATE INDEX player_previous_names_player_idx ON player_previous_names (player);

CREATE TABLE player_time_stats (
    player uuid   PRIMARY KEY REFERENCES players (uuid) ON DELETE CASCADE,
    online bigint NOT NULL DEFAULT 0,
    last   bigint NOT NULL DEFAULT 0
);

CREATE TABLE player_reward_stats (
    player     uuid   PRIMARY KEY REFERENCES players (uuid) ON DELETE CASCADE,
    next_daily bigint  NOT NULL DEFAULT 0,
    last_daily bigint  NOT NULL DEFAULT 0,
    streak     integer NOT NULL DEFAULT 0
);

CREATE TABLE player_game_stats (
    player uuid    NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    game   text    NOT NULL,
    played integer NOT NULL DEFAULT 0,
    won    integer NOT NULL DEFAULT 0,
    PRIMARY KEY (player, game)
);

-- seq keeps the order kits were bought in, which the kit menu relies on.
CREATE TABLE player_kits (
    seq    bigint GENERATED ALWAYS AS IDENTITY UNIQUE,
    player uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    game   text NOT NULL,
    kit    text NOT NULL,
    PRIMARY KEY (player, game, kit)
);

CREATE TABLE player_default_kits (
    player uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    game   text NOT NULL,
    kit    text NOT NULL,
    PRIMARY KEY (player, game)
);

CREATE TABLE player_cosmetics (
    seq    bigint GENERATED ALWAYS AS IDENTITY UNIQUE,
    player uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    type   text NOT NULL,
    name   text NOT NULL,
    PRIMARY KEY (player, type, name)
);

CREATE TABLE player_active_cosmetics (
    player uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    type   text NOT NULL,
    name   text NOT NULL,
    PRIMARY KEY (player, type)
);

CREATE TABLE friend_requests (
    sender uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    target uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    PRIMARY KEY (sender, target),
    CHECK (sender <> target)
);
CREATE INDEX friend_requests_target_idx ON friend_requests (target);

-- One row per pair. player_a is always the smaller UUID in Postgres ordering.
CREATE TABLE friendships (
    player_a uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    player_b uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    PRIMARY KEY (player_a, player_b),
    CHECK (player_a < player_b)
);
CREATE INDEX friendships_player_b_idx ON friendships (player_b);

CREATE TABLE punishments (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    player      uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    type        text NOT NULL CHECK (type IN ('WARNING', 'KICK', 'MUTED', 'BAN')),
    issuer_uuid uuid,
    issuer_name text,
    reason      text,
    issued      timestamptz NOT NULL,
    expires     timestamptz
);
-- At most one active ban and one active mute per player.
CREATE UNIQUE INDEX punishments_one_ban_or_mute ON punishments (player, type)
    WHERE type IN ('BAN', 'MUTED');
CREATE INDEX punishments_player_idx ON punishments (player);

CREATE TABLE logs (
    id      bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    player  uuid NOT NULL REFERENCES players (uuid) ON DELETE CASCADE,
    date    timestamptz NOT NULL,
    message text NOT NULL,
    flags   text[] NOT NULL DEFAULT '{}'
);
CREATE INDEX logs_player_date_idx ON logs (player, date);

CREATE TABLE messages (
    id   bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type text NOT NULL,
    text text NOT NULL,
    UNIQUE (type, text)
);
