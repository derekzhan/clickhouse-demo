CREATE DATABASE IF NOT EXISTS video;

CREATE TABLE IF NOT EXISTS video.video_records
(
    eventTime   DateTime          CODEC(LZ4),
    recordDate  Date              CODEC(LZ4),
    recordHour  DateTime          CODEC(LZ4),
    deviceId    String            CODEC(LZ4),
    eventType   LowCardinality(String) CODEC(LZ4),
    floor       LowCardinality(String) CODEC(LZ4),
    region      LowCardinality(String) CODEC(LZ4),
    cameraType  LowCardinality(String) CODEC(LZ4),
    objectType  LowCardinality(String) CODEC(LZ4),
    extraJson   String            CODEC(ZSTD)
)
ENGINE = MergeTree
PARTITION BY toYYYYMM(recordDate)
ORDER BY (recordDate, deviceId, eventTime)
SETTINGS index_granularity = 8192;

CREATE TABLE IF NOT EXISTS video.video_hour_stats
(
    recordHour  DateTime,
    deviceId    String,
    eventType   LowCardinality(String),
    floor       LowCardinality(String),
    region      LowCardinality(String),
    cameraType  LowCardinality(String),
    objectType  LowCardinality(String),
    cnt         UInt64
)
ENGINE = SummingMergeTree
PARTITION BY toYYYYMM(recordHour)
ORDER BY (recordHour, deviceId, eventType, floor, region, cameraType, objectType)
SETTINGS index_granularity = 8192;

DROP VIEW IF EXISTS video.mv_hour_stats;
CREATE MATERIALIZED VIEW video.mv_hour_stats
TO video.video_hour_stats
AS
SELECT
    toStartOfHour(eventTime) AS recordHour,
    deviceId,
    eventType,
    floor,
    region,
    cameraType,
    objectType,
    count() AS cnt
FROM video.video_records
GROUP BY recordHour, deviceId, eventType, floor, region, cameraType, objectType;
