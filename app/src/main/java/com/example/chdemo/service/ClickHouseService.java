package com.example.chdemo.service;

import com.example.chdemo.dto.EventRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ClickHouseService {
    private final JdbcTemplate jdbc;

    public ClickHouseService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int insertEvent(EventRequest e) {
        LocalDateTime ts = Optional.ofNullable(e.getEventTime()).orElse(LocalDateTime.now());
        LocalDate date = ts.toLocalDate();

        String sql = "INSERT INTO video.video_records (" +
                "eventTime, recordDate, recordHour, deviceId, eventType, floor, region, cameraType, objectType, extraJson" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        return jdbc.update(sql,
                Timestamp.valueOf(ts),
                java.sql.Date.valueOf(date),
                Timestamp.valueOf(truncateToHour(ts)),
                n(e.getDeviceId()),
                n(e.getEventType()),
                n(e.getFloor()),
                n(e.getRegion()),
                n(e.getCameraType()),
                n(e.getObjectType()),
                Optional.ofNullable(e.getExtraJson()).orElse("{}")
        );
    }

    public int bulkInsert(List<EventRequest> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        String sql = "INSERT INTO video.video_records (" +
                "eventTime, recordDate, recordHour, deviceId, eventType, floor, region, cameraType, objectType, extraJson" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        int[][] results = jdbc.batchUpdate(sql, list, 10_000, (ps, e) -> {
            LocalDateTime ts = Optional.ofNullable(e.getEventTime()).orElse(LocalDateTime.now());
            LocalDate date = ts.toLocalDate();
            ps.setTimestamp(1, Timestamp.valueOf(ts));
            ps.setDate(2, java.sql.Date.valueOf(date));
            ps.setTimestamp(3, Timestamp.valueOf(truncateToHour(ts)));
            ps.setString(4, n(e.getDeviceId()));
            ps.setString(5, n(e.getEventType()));
            ps.setString(6, n(e.getFloor()));
            ps.setString(7, n(e.getRegion()));
            ps.setString(8, n(e.getCameraType()));
            ps.setString(9, n(e.getObjectType()));
            ps.setString(10, Optional.ofNullable(e.getExtraJson()).orElse("{}"));
        });

        return sumUpdateCounts(results);
    }

    public List<Map<String, Object>> hourStats(LocalDateTime from, LocalDateTime to,
                                               String eventType, String deviceId) {
        StringBuilder sb = new StringBuilder(
            "SELECT recordHour, deviceId, eventType, floor, region, cameraType, objectType, sum(cnt) AS total " +
            "FROM video.video_hour_stats WHERE recordHour >= ? AND recordHour < ?"
        );
        List<Object> args = new ArrayList<>();
        args.add(Timestamp.valueOf(from));
        args.add(Timestamp.valueOf(to));

        if (eventType != null && !eventType.isBlank()) {
            sb.append(" AND eventType = ?");
            args.add(eventType);
        }
        if (deviceId != null && !deviceId.isBlank()) {
            sb.append(" AND deviceId = ?");
            args.add(deviceId);
        }
        sb.append(" GROUP BY recordHour, deviceId, eventType, floor, region, cameraType, objectType " +
                  "ORDER BY recordHour ASC");

        return jdbc.queryForList(sb.toString(), args.toArray());
    }

    public List<Map<String, Object>> topDevicesByDay(LocalDate day, int limit, String eventType) {
        StringBuilder sb = new StringBuilder(
            "SELECT deviceId, sum(cnt) AS total " +
            "FROM video.video_hour_stats " +
            "WHERE toDate(recordHour) = ?"
        );
        List<Object> args = new ArrayList<>();
        args.add(java.sql.Date.valueOf(day));

        if (eventType != null && !eventType.isBlank()) {
            sb.append(" AND eventType = ?");
            args.add(eventType);
        }
        sb.append(" GROUP BY deviceId ORDER BY total DESC LIMIT ?");
        args.add(limit);

        return jdbc.queryForList(sb.toString(), args.toArray());
    }

    private String n(String s) { return s == null ? "" : s; }

    private LocalDateTime truncateToHour(LocalDateTime ts) {
        return ts.truncatedTo(ChronoUnit.HOURS);
    }

    private int sumUpdateCounts(int[][] counts) {
        int total = 0;
        for (int[] batch : counts) {
            for (int value : batch) {
                if (value == Statement.SUCCESS_NO_INFO) {
                    total += 1;
                } else if (value > 0) {
                    total += value;
                }
            }
        }
        return total;
    }
}
