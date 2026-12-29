package com.mendly.ai;

import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import java.util.*;
import java.util.function.Supplier;

class RepairTools {
    record Call(String tool, String arguments, String service, String result, long ms) {}
    private static final Set<String> CLOSED = Set.of("COMPLETED", "REJECTED", "CANCELLED");

    final List<Call> calls = new ArrayList<>();
    final Map<Long, RepairClient.Repair> seen = new LinkedHashMap<>();
    private final RepairClient client;
    private final Long userId;
    private final boolean technician;

    RepairTools(RepairClient client, Long userId, boolean technician) {
        this.client = client;
        this.userId = userId;
        this.technician = technician;
    }

    @Tool(description = "List the signed-in user's repairs. Status ESTIMATE_SENT means an estimate awaits approval.")
    public List<RepairClient.Repair> getRepairs(@ToolParam(description = "ACTIVE, HISTORY or ALL") String scope) {
        var list = timed("getRepairs", "scope=" + scope, () -> technician ? client.technician(userId) : client.customer(userId));
        var result = list.stream().filter(r -> "ALL".equalsIgnoreCase(scope)
                || CLOSED.contains(r.status()) == "HISTORY".equalsIgnoreCase(scope)).toList();
        result.forEach(r -> seen.put(r.id(), r));
        return result;
    }

    @Tool(description = "Get the cost, days and description of the estimate for one repair ID")
    public Object getEstimate(Long repairId) {
        try {
            return timed("getEstimate", "repairId=" + repairId, () -> client.estimate(repairId));
        } catch (RuntimeException e) {
            return "No estimate is available for this repair.";
        }
    }

    private <T> T timed(String tool, String args, Supplier<T> action) {
        long start = System.currentTimeMillis();
        String result = "failed";
        try {
            T value = action.get();
            result = "200";
            return value;
        } finally {
            long ms = System.currentTimeMillis() - start;
            calls.add(new Call(tool, args, "repair-service", result, ms));
            LoggerFactory.getLogger(RepairTools.class).info("tool={} {} result={} ms={}", tool, args, result, ms);
        }
    }
}
