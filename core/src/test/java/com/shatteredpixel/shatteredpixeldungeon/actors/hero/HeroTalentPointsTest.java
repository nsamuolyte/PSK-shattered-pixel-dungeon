package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import static org.junit.Assert.assertEquals;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.HeroicLeap;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class HeroTalentPointsTest {

    private Hero hero;

    @Before
    public void setUp() {
        hero = new Hero();
        Talent.initClassTalents(hero);
    }

    @After
    public void tearDown() {
        Actor.clear();
    }

    private void inspire(int tier) {
        Buff.affect(hero, PotionOfDivineInspiration.DivineInspirationTracker.class).setBoosted(tier);
    }

    @Test
    public void tierLockedWhenLevelBelowThreshold() {
        hero.lvl = 5;
        assertEquals(0, hero.talentPointsAvailable(2));
    }

    @Test
    public void tier3LockedWithoutSubclass() {
        hero.lvl = 20;
        hero.subClass = HeroSubClass.NONE;
        assertEquals(0, hero.talentPointsAvailable(3));
    }

    @Test
    public void tier4LockedWithoutArmorAbility() {
        hero.lvl = 25;
        hero.subClass = HeroSubClass.BERSERKER;
        hero.armorAbility = null;
        assertEquals(0, hero.talentPointsAvailable(4));
    }

    @Test
    public void tier1AtLevel1HasNoPointsYet() {
        hero.lvl = 1;
        assertEquals(0, hero.talentPointsAvailable(1));
    }

    @Test
    public void tier1InProgressGivesOnePointPerLevel() {
        hero.lvl = 4;
        assertEquals(3, hero.talentPointsAvailable(1));
    }

    @Test
    public void tier1FullWhenNextTierReached() {
        hero.lvl = 7;
        assertEquals(5, hero.talentPointsAvailable(1));
    }

    @Test
    public void tier3WithSubclassInProgress() {
        hero.lvl = 20;
        hero.subClass = HeroSubClass.BERSERKER;
        assertEquals(8, hero.talentPointsAvailable(3));
    }

    @Test
    public void tier4WithArmorAbilityInProgress() {
        hero.lvl = 25;
        hero.subClass = HeroSubClass.BERSERKER;
        hero.armorAbility = new HeroicLeap();
        assertEquals(5, hero.talentPointsAvailable(4));
    }

    @Test
    public void spentPointsAreSubtracted() {
        hero.lvl = 7;
        hero.talents.get(0).put(Talent.HEARTY_MEAL, 2);
        hero.talents.get(0).put(Talent.IRON_WILL, 1);
        assertEquals(2, hero.talentPointsAvailable(1));
    }

    @Test
    public void spentPointsAreSubtractedWhileTierInProgress() {
        hero.lvl = 4;
        hero.talents.get(0).put(Talent.HEARTY_MEAL, 1);
        assertEquals(2, hero.talentPointsAvailable(1));
    }

    @Test
    public void noBonusWithoutDivineInspiration() {
        hero.lvl = 7;
        assertEquals(0, hero.bonusTalentPoints(1));
    }

    @Test
    public void divineInspirationGivesTwoBonusPoints() {
        hero.lvl = 7;
        inspire(1);
        assertEquals(2, hero.bonusTalentPoints(1));
        assertEquals(7, hero.talentPointsAvailable(1));
    }

    @Test
    public void divineInspirationForOtherTierGivesNoBonus() {
        hero.lvl = 7;
        inspire(2);
        assertEquals(0, hero.bonusTalentPoints(1));
    }

    @Test
    public void noBonusWhenTierLocked() {
        hero.lvl = 20;
        hero.subClass = HeroSubClass.NONE;
        inspire(3);
        assertEquals(0, hero.bonusTalentPoints(3));
        assertEquals(0, hero.talentPointsAvailable(3));
    }

    @Test
    public void noBonusWhenLevelTooLow() {
        hero.lvl = 3;
        inspire(2);
        assertEquals(0, hero.bonusTalentPoints(2));
    }

    @Test
    public void noBonusForTier4WithoutArmorAbility() {
        hero.lvl = 25;
        hero.subClass = HeroSubClass.BERSERKER;
        inspire(4);
        assertEquals(0, hero.bonusTalentPoints(4));
    }

    @Test
    public void bonusAddedWhileTierInProgress() {
        hero.lvl = 4;
        inspire(1);
        assertEquals(5, hero.talentPointsAvailable(1));
    }
}