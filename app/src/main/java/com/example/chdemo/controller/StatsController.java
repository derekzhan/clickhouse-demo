package com.example.chdemo.controller;

import com.example.chdemo.service.ClickHouseService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stats")
public class StatsController {
    private final ClickHouseService service;

    public StatsController(ClickHouseService service) {
        this.service = service;
    }

    @GetMapping("/hour")
    public List<Map<String, Object>> hourStats(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(name = "eventType", required = false) String eventType,
            @RequestParam(name = "deviceId", required = false) String deviceId
    ) {
        return service.hourStats(from, to, eventType, deviceId);
    }

    @GetMapping("/day/top-devices")
    public List<Map<String, Object>> topByDay(
            @RequestParam("day") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day,
            @RequestParam(name = "limit", defaultValue = "10") int limit,
            @RequestParam(name = "eventType", required = false) String eventType
    ) {
        return service.topDevicesByDay(day, limit, eventType);
    }
}
