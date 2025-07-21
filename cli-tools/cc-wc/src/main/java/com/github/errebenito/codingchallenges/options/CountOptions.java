package com.github.errebenito.codingchallenges.options;

import com.github.errebenito.codingchallenges.counters.Counter;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class CountOptions {
    private final Map<String, Counter> counterMap = new HashMap<>();

    public void addCounter(String flag, Counter counter) {
        counterMap.put(flag, counter);
    }

    public Collection<Counter> getCounters() {
        return counterMap.values();
    }

    public boolean hasOption(String option) {
        return counterMap.containsKey(option);
    }

    public Counter getOptionCounter(String option) {
        return counterMap.get(option);
    }
}
