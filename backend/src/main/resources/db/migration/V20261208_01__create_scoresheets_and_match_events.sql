CREATE TABLE scoresheets (
    id UUID PRIMARY KEY,
    match_id UUID NOT NULL,
    championship_id UUID NOT NULL,
    referee_id UUID NOT NULL,
    home_score SMALLINT NOT NULL DEFAULT 0,
    away_score SMALLINT NOT NULL DEFAULT 0,
    partials JSONB,
    notes TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'RASCUNHO',
    version BIGINT NOT NULL DEFAULT 0,
    closed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_scoresheets_match
        UNIQUE (match_id),

    CONSTRAINT fk_scoresheets_match
        FOREIGN KEY (match_id) REFERENCES matches(id),

    CONSTRAINT fk_scoresheets_championship
        FOREIGN KEY (championship_id) REFERENCES championships(id),

    CONSTRAINT fk_scoresheets_referee
        FOREIGN KEY (referee_id) REFERENCES users(id),

    CONSTRAINT ck_scoresheets_home_score
        CHECK (home_score >= 0),

    CONSTRAINT ck_scoresheets_away_score
        CHECK (away_score >= 0),

    CONSTRAINT ck_scoresheets_status
        CHECK (status IN ('RASCUNHO', 'ENCERRADA'))
);


CREATE TABLE match_events (
    id UUID PRIMARY KEY,
    scoresheet_id UUID NOT NULL,
    team_id UUID NOT NULL,
    athlete_id UUID,
    secondary_athlete_id UUID,
    event_type VARCHAR(30) NOT NULL,
    minute SMALLINT,
    period SMALLINT,
    value SMALLINT,
    description VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_match_events_scoresheet
        FOREIGN KEY (scoresheet_id) REFERENCES scoresheets(id),

    CONSTRAINT fk_match_events_team
        FOREIGN KEY (team_id) REFERENCES teams(id),

    CONSTRAINT fk_match_events_athlete
        FOREIGN KEY (athlete_id) REFERENCES athletes(id),

    CONSTRAINT fk_match_events_secondary_athlete
        FOREIGN KEY (secondary_athlete_id) REFERENCES athletes(id),

    CONSTRAINT ck_match_events_type
        CHECK (event_type IN (
            'GOL',
            'PONTO',
            'FALTA',
            'CARTAO_AMARELO',
            'CARTAO_VERMELHO',
            'SUBSTITUICAO',
            'DEFESA',
            'BLOQUEIO',
            'DESARME'
        ))
);