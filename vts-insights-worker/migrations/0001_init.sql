CREATE TABLE IF NOT EXISTS news_articles (
	id TEXT PRIMARY KEY,
	lang TEXT NOT NULL,
	title TEXT NOT NULL,
	summary TEXT NOT NULL,
	content TEXT NOT NULL,
	author TEXT NOT NULL,
	source_adapter TEXT NOT NULL,
	source_tier TEXT NOT NULL DEFAULT 'wire',
	published_at_utc TEXT NOT NULL,
	published_ts INTEGER NOT NULL,
	image_url TEXT,
	cover_variant TEXT NOT NULL DEFAULT 'forex',
	tags_json TEXT NOT NULL DEFAULT '[]',
	tag_codes_json TEXT NOT NULL DEFAULT '[]',
	sentiment TEXT NOT NULL DEFAULT 'neutral',
	sentiment_score REAL NOT NULL DEFAULT 0,
	ai_impact TEXT,
	ai_enriched INTEGER NOT NULL DEFAULT 0,
	breaking INTEGER NOT NULL DEFAULT 0,
	source_url TEXT,
	canonical_url TEXT,
	first_seen_at INTEGER NOT NULL,
	updated_at INTEGER NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_news_lang_pub ON news_articles (lang, published_ts DESC);
CREATE INDEX IF NOT EXISTS idx_news_tier_pub ON news_articles (source_tier, published_ts DESC);
CREATE INDEX IF NOT EXISTS idx_news_sentiment_pub ON news_articles (sentiment, published_ts DESC);
CREATE INDEX IF NOT EXISTS idx_news_canonical ON news_articles (canonical_url);

CREATE TABLE IF NOT EXISTS calendar_events (
	id TEXT NOT NULL,
	lang TEXT NOT NULL,
	event_id TEXT NOT NULL,
	name TEXT NOT NULL,
	period TEXT NOT NULL DEFAULT '',
	country_code TEXT NOT NULL,
	country_name TEXT NOT NULL,
	currency_code TEXT NOT NULL DEFAULT '',
	date_utc TEXT NOT NULL,
	timestamp INTEGER NOT NULL,
	impact INTEGER NOT NULL DEFAULT 1,
	event_type TEXT NOT NULL DEFAULT 'economic',
	actual TEXT,
	forecast TEXT,
	previous TEXT,
	actual_num REAL,
	forecast_num REAL,
	previous_num REAL,
	unit TEXT NOT NULL DEFAULT '',
	description TEXT,
	source TEXT,
	has_history INTEGER NOT NULL DEFAULT 1,
	source_adapter TEXT NOT NULL DEFAULT 'fxsstatic',
	revision_count INTEGER NOT NULL DEFAULT 0,
	first_seen_at INTEGER NOT NULL,
	updated_at INTEGER NOT NULL,
	PRIMARY KEY (id, lang)
);

CREATE INDEX IF NOT EXISTS idx_cal_lang_ts ON calendar_events (lang, timestamp ASC);
CREATE INDEX IF NOT EXISTS idx_cal_event_id ON calendar_events (event_id, lang);

CREATE TABLE IF NOT EXISTS calendar_revisions (
	revision_id INTEGER PRIMARY KEY AUTOINCREMENT,
	event_date_id TEXT NOT NULL,
	event_id TEXT NOT NULL,
	lang TEXT NOT NULL,
	event_name TEXT NOT NULL,
	country_code TEXT NOT NULL,
	field_name TEXT NOT NULL,
	old_value TEXT,
	new_value TEXT,
	detected_at INTEGER NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_cal_rev_detected ON calendar_revisions (detected_at DESC);
CREATE INDEX IF NOT EXISTS idx_cal_rev_event ON calendar_revisions (event_id, detected_at DESC);

CREATE TABLE IF NOT EXISTS ingest_runs (
	run_id TEXT PRIMARY KEY,
	module TEXT NOT NULL,
	trigger_type TEXT NOT NULL,
	status TEXT NOT NULL,
	inserted_count INTEGER NOT NULL DEFAULT 0,
	updated_count INTEGER NOT NULL DEFAULT 0,
	revisions_count INTEGER NOT NULL DEFAULT 0,
	sources_json TEXT,
	duration_ms INTEGER NOT NULL DEFAULT 0,
	error_msg TEXT,
	started_at INTEGER NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_ingest_runs_started ON ingest_runs (started_at DESC);
