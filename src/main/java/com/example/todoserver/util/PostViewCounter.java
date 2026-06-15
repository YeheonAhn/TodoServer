package com.example.todoserver.util;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class PostViewCounter {

    private final ConcurrentHashMap<Long, AtomicInteger> counters = new ConcurrentHashMap<>();

    public void record(Long postId) {
        counters.computeIfAbsent(postId, key -> new AtomicInteger()).incrementAndGet();
    }

    public int getCount(Long postId) {
        AtomicInteger count = counters.get(postId);
        return count == null ? 0 : count.get();
    }

    public Map<Long, Integer> snapshot() {
        return counters.entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().get()));
    }
}
