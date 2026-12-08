package com.tap.util;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/** Blocks password guessing: at most 5 failed sign-ins per client and email in 10 minutes. */
public final class LoginThrottle {
    private static final int MAX = 5;
    private static final long WINDOW_MS = 10 * 60 * 1000L;
    private static final ConcurrentHashMap<String, Deque<Long>> FAILS = new ConcurrentHashMap<>();

    private LoginThrottle() {}

    public static boolean blocked(String key) {
        Deque<Long> d = FAILS.get(key);
        if (d == null) return false;
        synchronized (d) { prune(d); return d.size() >= MAX; }
    }

    public static void fail(String key) {
        Deque<Long> d = FAILS.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (d) { prune(d); d.addLast(System.currentTimeMillis()); }
        if (FAILS.size() > 10_000) FAILS.entrySet().removeIf(e -> { synchronized (e.getValue()) { prune(e.getValue()); return e.getValue().isEmpty(); } });
    }

    public static void reset(String key) { FAILS.remove(key); }

    private static void prune(Deque<Long> d) {
        long cut = System.currentTimeMillis() - WINDOW_MS;
        while (!d.isEmpty() && d.peekFirst() < cut) d.pollFirst();
    }
}
