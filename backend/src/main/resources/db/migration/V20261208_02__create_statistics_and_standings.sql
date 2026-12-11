CREATE TABLE match_player_statistics (
    id UUID PRIMARY KEY,
    match_id UUID NOT NULL,
    team_id UUID NOT NULL,
    athlete_id UUID NOT NULL,

    goals_or_points INTEGER NOT NULL DEFAULT 0,
    assists INTEGER NOT NULL DEFAULT 0,
    fouls INTEGER NOT NULL DEFAULT 0,
    saves INTEGER NOT NULL DEFAULT 0,
    blocks INTEGER NOT NULL DEFAULT 0,
    tackles INTEGER NOT NULL DEFAULT 0,
    yellow_cards INTEGER NOT NULL DEFAULT 0,
    red_cards INTEGER NOT NULL DEFAULT 0,

    source VARCHAR(20) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_match_player_stats_match
        FOREIGN KEY (match_id) REFERENCES matches(id),

    CONSTRAINT fk_match_player_stats_team
        FOREIGN KEY (team_id) REFERENCES teams(id),

    CONSTRAINT fk_match_player_stats_athlete
        FOREIGN KEY (athlete_id) REFERENCES athletes(id),

    CONSTRAINT uk_match_player_stats
        UNIQUE (match_id, athlete_id),

    CONSTRAINT ck_match_player_stats_source
        CHECK (source IN ('AUTOMATICA', 'MANUAL')),

    CONSTRAINT ck_match_player_stats_values
        CHECK (
            goals_or_points >= 0 AND
            assists >= 0 AND
            fouls >= 0 AND
            saves >= 0 AND
            blocks >= 0 AND
            tackles >= 0 AND
            yellow_cards >= 0 AND
            red_cards >= 0
        )
);


CREATE TABLE standings (
    id UUID PRIMARY KEY,
    championship_id UUID NOT NULL,
    team_id UUID NOT NULL,
    group_name VARCHAR(10),

    points INTEGER NOT NULL DEFAULT 0,
    played INTEGER NOT NULL DEFAULT 0,
    wins INTEGER NOT NULL DEFAULT 0,
    draws INTEGER NOT NULL DEFAULT 0,
    losses INTEGER NOT NULL DEFAULT 0,
    scored INTEGER NOT NULL DEFAULT 0,
    conceded INTEGER NOT NULL DEFAULT 0,
    goal_difference INTEGER NOT NULL DEFAULT 0,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_standings_championship
        FOREIGN KEY (championship_id) REFERENCES championships(id),

    CONSTRAINT fk_standings_team
        FOREIGN KEY (team_id) REFERENCES teams(id),

    CONSTRAINT uk_standings_championship_team
        UNIQUE (championship_id, team_id),

    CONSTRAINT ck_standings_values
        CHECK (
            points >= 0 AND
            played >= 0 AND
            wins >= 0 AND
            draws >= 0 AND
            losses >= 0 AND
            scored >= 0 AND
            conceded >= 0
        )
);


CREATE INDEX ix_standings_ranking
    ON standings (
        championship_id,
        group_name,
        points DESC,
        wins DESC,
        goal_difference DESC,
        scored DESC
    );