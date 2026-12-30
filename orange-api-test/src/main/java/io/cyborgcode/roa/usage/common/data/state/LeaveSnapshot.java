package io.cyborgcode.roa.usage.common.data.state;

import java.util.List;
import java.util.Map;

/** Captured database rows for one owned leave scenario. */
public record LeaveSnapshot(List<Map<String, Object>> requests, List<Map<String, Object>> days,
                            List<Map<String, Object>> allocations, List<Map<String, Object>> entitlements) {
}
