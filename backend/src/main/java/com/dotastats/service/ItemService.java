package com.dotastats.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ItemService {

    private static final Logger logger = LoggerFactory.getLogger(ItemService.class);
    private static final String CDN_BASE = "https://cdn.cloudflare.steamstatic.com";

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private RateLimiter rateLimiter;

    @Value("${opendota.base-url}")
    private String baseUrl;

    private volatile Map<Integer, String> itemIdToImg = null;
    private volatile long lastFetched = 0;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ItemData {
        @JsonProperty("id")
        private Integer id;
        @JsonProperty("img")
        private String img;

        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        public String getImg() { return img; }
        public void setImg(String img) { this.img = img; }
    }

    public Map<Integer, String> getItemMap() {
        if (itemIdToImg != null && System.currentTimeMillis() - lastFetched < 24 * 60 * 60 * 1000) {
            return itemIdToImg;
        }
        try {
            rateLimiter.acquire();
            String url = baseUrl + "/constants/items";
            logger.info("Fetching item constants from OpenDota");
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            ObjectMapper mapper = new ObjectMapper();
            Map<String, ItemData> items = mapper.readValue(response.getBody(),
                    new TypeReference<Map<String, ItemData>>() {});

            Map<Integer, String> map = new ConcurrentHashMap<>();
            for (Map.Entry<String, ItemData> entry : items.entrySet()) {
                ItemData item = entry.getValue();
                if (item.getId() != null && item.getImg() != null) {
                    map.put(item.getId(), CDN_BASE + item.getImg().split("\\?")[0]);
                }
            }
            itemIdToImg = map;
            lastFetched = System.currentTimeMillis();
            logger.info("Cached {} item images", map.size());
            return map;
        } catch (Exception e) {
            logger.warn("Failed to fetch item constants: {}", e.getMessage());
            return itemIdToImg != null ? itemIdToImg : Collections.emptyMap();
        }
    }

    public String getItemImageUrl(int itemId) {
        if (itemId <= 0) return null;
        Map<Integer, String> map = getItemMap();
        return map.get(itemId);
    }
}
