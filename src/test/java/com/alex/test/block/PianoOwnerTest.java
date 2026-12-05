package com.alex.test.block;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The two piano locks: the account id where the server checks accounts, the name where it does not. */
class PianoOwnerTest {
    private static final UUID ZALITH = UUID.fromString("da05228d-ec51-4add-af6a-3b3453e6e580");
    private static final UUID HERAGOGA = UUID.fromString("8771dc79-ffe9-4dc6-a8e6-af4793f04601");
    private static final UUID UR_EASY_KILL = UUID.fromString("51a1540b-fe5c-43c5-9a0b-f2a4e056dbe4");
    private static final UUID SOMEONE = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test
    void checkedAccountsGoByIdOnly() {
        assertTrue(PianoOwner.matches(ZALITH, "ZalithYT", true));
        assertTrue(PianoOwner.matches(ZALITH, "NewNameAfterRename", true));
        assertTrue(PianoOwner.matches(HERAGOGA, "Heragoga", true));
        assertFalse(PianoOwner.matches(SOMEONE, "ZalithYT", true), "a borrowed name is not enough");
    }

    @Test
    void uncheckedAccountsGoByNameInAnyCapitals() {
        assertTrue(PianoOwner.matches(SOMEONE, "ZalithYT", false));
        assertTrue(PianoOwner.matches(SOMEONE, "zalithyt", false));
        assertTrue(PianoOwner.matches(SOMEONE, "HERAGOGA", false));
        assertFalse(PianoOwner.matches(ZALITH, "Someone", false), "offline ids come from the name, so the id is not used");
    }

    @Test
    void urEasyKill76IsAnOwnerAgain() {
        assertTrue(PianoOwner.matches(UR_EASY_KILL, "UrEasyKill76", true));
        assertTrue(PianoOwner.matches(SOMEONE, "ureasykill76", false));
        assertFalse(PianoOwner.matches(SOMEONE, "UrEasyKill76", true), "a borrowed name is not enough");
    }

    @Test
    void missingIdOrNameIsNobody() {
        assertFalse(PianoOwner.matches(null, null, true));
        assertFalse(PianoOwner.matches(null, null, false));
    }
}
