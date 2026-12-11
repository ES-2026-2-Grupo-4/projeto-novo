CREATE TABLE match_team_statistics (
    id UUID PRIMARY KEY,
    match_id UUID NOT NULL,
    team_id UUID NOT NULL,

    goals_or_points INTEGER NOT NULL DEFAULT 0,
    assists INTEGER NOT NULL DEFAULT 0,
    fouls INTEGER NOT NULL DEFAULT 0,
    saves INTEGER NOT NULL DEFAULT 0,
    blocks INTEGER NOT NULL DEFAULT 0,
    tackles INTEGER NOT NULL DEFAULT 0,
    yellow_cards INTEGER NOT NULL DEFAULT 0,
    red_cards INTEGER NOT NULL DEFAULT 0,

    possession INTEGER,
    shots INTEGER,
    shots_on_target INTEGER,
    corners INTEGER,
    offsides INTEGER,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_match_team_stats_match
        FOREIGN KEY (match_id) REFERENCES matches(id),

    CONSTRAINT fk_match_team_stats_team
        FOREIGN KEY (team_id) REFERENCES teams(id),

    CONSTRAINT uk_match_team_stats
        UNIQUE (match_id, team_id),

    CONSTRAINT ck_match_team_stats_possession
        CHECK (possession BETWEEN 0 AND 100),

    CONSTRAINT ck_match_team_stats_values
        CHECK (
            goals_or_points >= 0 AND
            assists >= 0 AND
            fouls >= 0 AND
            saves >= 0 AND
            blocks >= 0 AND
            tackles >= 0 AND
            yellow_cards >= 0 AND
            red_cards >= 0 AND
            shots >= 0 AND
            shots_on_target >= 0 AND
            corners >= 0 AND
            offsides >= 0
        ),

    CONSTRAINT ck_match_team_stats_shots
        CHECK (shots_on_target <= shots)
);