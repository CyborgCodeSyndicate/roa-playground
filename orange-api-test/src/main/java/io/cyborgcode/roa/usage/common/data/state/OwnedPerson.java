package io.cyborgcode.roa.usage.common.data.state;

/** Identity and deletion state recovered for an auxiliary employee. */
public record OwnedPerson(int employee, int account, boolean accountActive) {
}
