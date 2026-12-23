package com.example.beyondmars;

import org.junit.Test;

import static org.junit.Assert.*;

public class ExampleUnitTest {

    @Test
    public void energyIsClampedToValidRange() {
        assertEquals(0, GameRules.clampEnergy(-10, 100));
        assertEquals(45, GameRules.clampEnergy(45, 100));
        assertEquals(100, GameRules.clampEnergy(150, 100));
        assertEquals(0, GameRules.clampEnergy(50, -1));
    }

    @Test
    public void resourceAdditionDoesNotOverflow() {
        assertEquals(15L, GameRules.saturatedAdd(10L, 5L));
        assertEquals(Long.MAX_VALUE, GameRules.saturatedAdd(Long.MAX_VALUE - 2, 10));
        assertEquals(10L, GameRules.saturatedAdd(10L, -5L));
    }

    @Test
    public void dailyMissionResetOccursOnlyWhenDayChanges() {
        assertFalse(GameRules.shouldResetDailyMissions("20261223", "20261223"));
        assertTrue(GameRules.shouldResetDailyMissions("20261222", "20261223"));
        assertTrue(GameRules.shouldResetDailyMissions("", "20261223"));
    }

    @Test
    public void missionProgressNeverExceedsGoalOrBecomesNegative() {
        Mission mission = new Mission(1, "Test", "Test mission", 10, 1, 1, 1);
        mission.addProgress(7);
        assertEquals(7, mission.getProgress());
        mission.addProgress(9);
        assertEquals(10, mission.getProgress());
        assertTrue(mission.isCompleted());
        mission.setProgress(-4);
        assertEquals(0, mission.getProgress());
        assertFalse(mission.isCompleted());
    }

    @Test
    public void missionClaimRequiresCompletion() {
        Mission mission = new Mission(1, "Test", "Test mission", 2, 1, 1, 1);
        mission.claimReward();
        assertFalse(mission.isClaimed());
        mission.setProgress(2);
        mission.claimReward();
        assertTrue(mission.isClaimed());
    }
}
