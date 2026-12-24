package io.cyborgcode.roa.usage.common.data.state;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import java.util.Optional;

/** Stores the owned leave scenario in the Quest that runs it. */
public final class LeaveScenarioStorage {
    private enum Key {
        OWNED_LEAVE_SCENARIO
    }

    private LeaveScenarioStorage() {
    }

    /** Registers ownership before provisioning writes the first fixture. */
    public static LeaveScenario register(SuperQuest quest, LeaveFixture fixture, LeaveDates dates) {
        if (find(quest).isPresent()) {
            throw new IllegalStateException("The owned leave scenario is already registered");
        }
        LeaveScenario scenario = new LeaveScenario(fixture, dates);
        quest.getStorage().put(Key.OWNED_LEAVE_SCENARIO, scenario);
        return scenario;
    }

    /** Allows cleanup after a journey stopped before registering ownership. */
    public static Optional<LeaveScenario> find(SuperQuest quest) {
        return Optional.ofNullable(quest.getStorage().get(Key.OWNED_LEAVE_SCENARIO, LeaveScenario.class));
    }

    /** Resolves the scenario for an operation that requires the owning journey. */
    public static LeaveScenario require(SuperQuest quest) {
        return find(quest).orElseThrow(() -> new IllegalStateException("The owned leave scenario has not been prepared"));
    }
}
