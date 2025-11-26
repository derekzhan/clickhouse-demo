package com.example.chdemo.controller;

import com.example.chdemo.dto.BulkRequest;
import com.example.chdemo.dto.EventRequest;
import com.example.chdemo.service.ClickHouseService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/events")
public class EventController {
    private static final int BULK_CHUNK_SIZE = 10_000;
    private static final String[] EVENT_TYPES = {"motion", "face", "other"};
    private static final String[] FLOORS = {"F1", "F2", "F3"};
    private static final String[] REGIONS = {"R-A", "R-B", "R-C"};
    private static final String[] CAMERA_TYPES = {"Dome", "PTZ", "Bullet"};
    private static final String[] OBJECT_TYPES = {"person", "car", "unknown"};

    private final ClickHouseService service;
    private final Random random = new Random();

    public EventController(ClickHouseService service) {
        this.service = service;
    }

    @PostMapping
    public String insert(@RequestBody EventRequest req) {
        int r = service.insertEvent(req);
        return "inserted=" + r;
    }

    @PostMapping("/bulk")
    public String bulk(@RequestBody(required = false) BulkRequest br) {
        if (br == null) br = new BulkRequest();
        int totalCount = Math.max(br.getCount(), 0);
        if (totalCount == 0) {
            return "bulk_inserted=0";
        }

        LocalDateTime now = LocalDateTime.now();
        List<EventRequest> batch = new ArrayList<>(Math.min(BULK_CHUNK_SIZE, totalCount));
        int inserted = 0;

        for (int i = 0; i < totalCount; i++) {
            batch.add(randomEvent(now, br));
            if (batch.size() == BULK_CHUNK_SIZE) {
                inserted += service.bulkInsert(batch);
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            inserted += service.bulkInsert(batch);
        }
        return "bulk_inserted=" + inserted;
    }

    private EventRequest randomEvent(LocalDateTime anchor, BulkRequest br) {
        EventRequest e = new EventRequest();
        e.setEventTime(anchor.minusMinutes(random.nextInt(48 * 60)));
        int deviceRange = Math.max(1, br.getDeviceRange());
        e.setDeviceId(br.getDeviceIdPrefix() + (random.nextInt(deviceRange) + 1));
        e.setEventType(EVENT_TYPES[random.nextInt(EVENT_TYPES.length)]);
        e.setFloor(FLOORS[random.nextInt(FLOORS.length)]);
        e.setRegion(REGIONS[random.nextInt(REGIONS.length)]);
        e.setCameraType(CAMERA_TYPES[random.nextInt(CAMERA_TYPES.length)]);
        e.setObjectType(OBJECT_TYPES[random.nextInt(OBJECT_TYPES.length)]);
        e.setExtraJson("{\"k\":\"v\"}");
        return e;
    }
}
