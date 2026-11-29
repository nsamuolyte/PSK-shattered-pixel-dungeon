package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadEndLevel;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;

public class MobChooseEnemyTest {

    private static final int SIZE = 9;
    private static final int CENTER = cell(4, 4);
    private static final int ADJACENT = cell(5, 4);
    private static final int ADJACENT2 = cell(5, 3);
    private static final int NEAR = cell(6, 4);
    private static final int FAR = cell(4, 2);
    private static final int FARTHER = cell(2, 2);
    private static final int CORNER = cell(7, 1);

    private static int cell(int x, int y) {
        return y * SIZE + x;
    }

    private Rat mob;
    private Rat other;

    @Before
    public void setUp() {
        Actor.clear();
        DeadEndLevel level = new DeadEndLevel();
        level.setSize(SIZE, SIZE);
        Arrays.fill(level.passable, true);
        level.mobs = new HashSet<>();
        Dungeon.level = level;

        Dungeon.hero = new Hero();
        Dungeon.hero.pos = 0;
        Actor.add(Dungeon.hero);

        mob = new Rat();
        mob.pos = CENTER;
        mob.fieldOfView = new boolean[SIZE * SIZE];
        mob.alignment = Char.Alignment.ENEMY;

        other = new Rat();
        other.pos = ADJACENT;

        Actor.add(mob);
        Actor.add(other);
    }

    @After
    public void tearDown() {
        Actor.clear();
        Dungeon.level = null;
        Dungeon.hero = null;
    }

    private Rat visibleMob(Char.Alignment alignment, int pos) {
        Rat r = new Rat();
        r.alignment = alignment;
        r.pos = pos;
        Actor.add(r);
        Dungeon.level.mobs.add(r);
        mob.fieldOfView[pos] = true;
        return r;
    }

    private void heroVisibleAt(int pos) {
        Dungeon.hero.pos = pos;
        mob.fieldOfView[pos] = true;
    }

    private static Rat invulnerableRat() {
        Rat r = new Rat() {
            @Override
            public boolean isInvulnerable(Class effect) {
                return true;
            }
        };
        r.alignment = Char.Alignment.ENEMY;
        return r;
    }

    // 1. Baimės šaltinis

    @Test
    public void dreadSourceIsChosen() {
        Buff.affect(mob, Dread.class).object = other.id();
        assertSame(other, mob.chooseEnemy());
    }

    @Test
    public void terrorSourceIsChosen() {
        Buff.affect(mob, Terror.class, Terror.DURATION).object = other.id();
        assertSame(other, mob.chooseEnemy());
    }

    @Test
    public void dreadReplacesTerror() {
        Rat third = new Rat();
        Actor.add(third);
        Buff.affect(mob, Terror.class, Terror.DURATION).object = third.id();
        Buff.affect(mob, Dread.class).object = other.id();
        assertSame(other, mob.chooseEnemy());
    }

    @Test
    public void dreadWithMissingSourceIsIgnored() {
        Buff.affect(mob, Dread.class).object = 99999;
        mob.state = mob.HUNTING;
        mob.enemy = other;
        assertSame(other, mob.chooseEnemy());
    }

    @Test
    public void terrorWithMissingSourceIsIgnored() {
        Buff.affect(mob, Terror.class, Terror.DURATION).object = 99999;
        mob.state = mob.HUNTING;
        mob.enemy = other;
        assertSame(other, mob.chooseEnemy());
    }

    // 2. Agresijos taikinys

    @Test
    public void aggressionOnCurrentEnemyKeepsHunting() {
        mob.state = mob.WANDERING;
        mob.enemy = other;
        Buff.affect(other, StoneOfAggression.Aggression.class, 5f);
        assertSame(other, mob.chooseEnemy());
        assertSame(mob.HUNTING, mob.state);
    }

    @Test
    public void visibleAggressionTargetIsChosen() {
        mob.state = mob.WANDERING;
        Buff.affect(other, StoneOfAggression.Aggression.class, 5f);
        mob.fieldOfView[other.pos] = true;
        assertSame(other, mob.chooseEnemy());
        assertSame(mob.HUNTING, mob.state);
    }

    @Test
    public void invisibleAggressionTargetIsIgnored() {
        mob.state = mob.WANDERING;
        Buff.affect(other, StoneOfAggression.Aggression.class, 5f);
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void amokedAllyAlsoFollowsAggression() {
        mob.alignment = Char.Alignment.ALLY;
        Buff.affect(mob, Amok.class, 5f);
        Buff.affect(other, StoneOfAggression.Aggression.class, 5f);
        mob.fieldOfView[other.pos] = true;
        assertSame(other, mob.chooseEnemy());
    }

    @Test
    public void sleepingMobIgnoresAggression() {
        mob.state = mob.SLEEPING;
        mob.enemy = other;
        Buff.affect(other, StoneOfAggression.Aggression.class, 5f);
        mob.fieldOfView[other.pos] = true;
        assertSame(other, mob.chooseEnemy());
        assertSame(mob.SLEEPING, mob.state);
    }

    // 3. Ar reikia naujo priešo

    @Test
    public void keepsValidCurrentEnemy() {
        mob.state = mob.HUNTING;
        mob.enemy = other;
        assertSame(other, mob.chooseEnemy());
    }

    @Test
    public void noEnemyMeansSearch() {
        mob.state = mob.HUNTING;
        mob.enemy = null;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void deadEnemyMeansSearch() {
        mob.state = mob.HUNTING;
        mob.enemy = other;
        other.HP = 0;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void enemyNotInDungeonMeansSearch() {
        mob.state = mob.HUNTING;
        mob.enemy = other;
        Actor.remove(other);
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void wanderingMeansSearch() {
        mob.state = mob.WANDERING;
        mob.enemy = other;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void amokedMobDropsHeroAsEnemy() {
        Buff.affect(mob, Amok.class, 5f);
        mob.state = mob.HUNTING;
        mob.enemy = Dungeon.hero;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void amokedMobKeepsNonHeroEnemy() {
        Buff.affect(mob, Amok.class, 5f);
        mob.state = mob.HUNTING;
        mob.enemy = other;
        assertSame(other, mob.chooseEnemy());
    }

    @Test
    public void charmedMobDropsCharmer() {
        Buff.affect(mob, Charm.class, 5f).object = other.id();
        mob.state = mob.HUNTING;
        mob.enemy = other;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void charmedMobKeepsOtherEnemy() {
        Rat third = new Rat();
        Actor.add(third);
        Buff.affect(mob, Charm.class, 5f).object = third.id();
        mob.state = mob.HUNTING;
        mob.enemy = other;
        assertSame(other, mob.chooseEnemy());
    }

    @Test
    public void allyDropsAllyEnemy() {
        mob.alignment = Char.Alignment.ALLY;
        other.alignment = Char.Alignment.ALLY;
        mob.state = mob.HUNTING;
        mob.enemy = other;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void allyKeepsHostileEnemy() {
        mob.alignment = Char.Alignment.ALLY;
        other.alignment = Char.Alignment.ENEMY;
        mob.state = mob.HUNTING;
        mob.enemy = other;
        assertSame(other, mob.chooseEnemy());
    }

    @Test
    public void allyDropsInvulnerableEnemy() {
        mob.alignment = Char.Alignment.ALLY;
        Rat invulnerable = invulnerableRat();
        Actor.add(invulnerable);
        mob.state = mob.HUNTING;
        mob.enemy = invulnerable;
        assertNull(mob.chooseEnemy());
    }

    // 4. Galimų priešų paieška

    @Test
    public void enemyTargetsVisibleHero() {
        heroVisibleAt(NEAR);
        assertSame(Dungeon.hero, mob.chooseEnemy());
    }

    @Test
    public void enemyIgnoresInvisibleHero() {
        heroVisibleAt(NEAR);
        Dungeon.hero.invisible = 1;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void enemyTargetsVisibleAllyMob() {
        Rat ally = visibleMob(Char.Alignment.ALLY, NEAR);
        assertSame(ally, mob.chooseEnemy());
    }

    @Test
    public void enemyIgnoresOtherEnemyMobs() {
        visibleMob(Char.Alignment.ENEMY, NEAR);
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void enemyIgnoresInvisibleAllyMob() {
        visibleMob(Char.Alignment.ALLY, NEAR).invisible = 1;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void allyTargetsVisibleHostileMob() {
        mob.alignment = Char.Alignment.ALLY;
        Rat hostile = visibleMob(Char.Alignment.ENEMY, NEAR);
        hostile.state = hostile.HUNTING;
        heroVisibleAt(FAR);
        assertSame(hostile, mob.chooseEnemy());
    }

    @Test
    public void allyIgnoresPassiveMob() {
        mob.alignment = Char.Alignment.ALLY;
        Rat passive = visibleMob(Char.Alignment.ENEMY, NEAR);
        passive.state = passive.PASSIVE;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void allyIgnoresInvisibleMob() {
        mob.alignment = Char.Alignment.ALLY;
        Rat hidden = visibleMob(Char.Alignment.ENEMY, NEAR);
        hidden.state = hidden.HUNTING;
        hidden.invisible = 1;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void allyIgnoresInvulnerableMob() {
        mob.alignment = Char.Alignment.ALLY;
        Rat invulnerable = invulnerableRat();
        invulnerable.state = invulnerable.HUNTING;
        invulnerable.pos = NEAR;
        Actor.add(invulnerable);
        Dungeon.level.mobs.add(invulnerable);
        mob.fieldOfView[NEAR] = true;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void ordinaryAllyTargetsSleepingMob() {
        mob.alignment = Char.Alignment.ALLY;
        Rat sleeping = visibleMob(Char.Alignment.ENEMY, NEAR);
        sleeping.state = sleeping.SLEEPING;
        assertSame(sleeping, mob.chooseEnemy());
    }

    @Test
    public void intelligentAllyIgnoresSleepingAndWanderingMobs() {
        mob.alignment = Char.Alignment.ALLY;
        mob.intelligentAlly = true;
        Rat sleeping = visibleMob(Char.Alignment.ENEMY, NEAR);
        sleeping.state = sleeping.SLEEPING;
        Rat wandering = visibleMob(Char.Alignment.ENEMY, FAR);
        wandering.state = wandering.WANDERING;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void intelligentAllyTargetsHuntingMob() {
        mob.alignment = Char.Alignment.ALLY;
        mob.intelligentAlly = true;
        Rat hunting = visibleMob(Char.Alignment.ENEMY, NEAR);
        hunting.state = hunting.HUNTING;
        assertSame(hunting, mob.chooseEnemy());
    }

    @Test
    public void neutralMobChoosesNoEnemy() {
        mob.alignment = Char.Alignment.NEUTRAL;
        heroVisibleAt(NEAR);
        visibleMob(Char.Alignment.ALLY, FAR);
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void amokedMobPrefersEnemyMobs() {
        Buff.affect(mob, Amok.class, 5f);
        Rat enemyMob = visibleMob(Char.Alignment.ENEMY, NEAR);
        visibleMob(Char.Alignment.ALLY, FAR);
        heroVisibleAt(ADJACENT2);
        assertSame(enemyMob, mob.chooseEnemy());
    }

    @Test
    public void amokedMobTargetsAllyMobsSecond() {
        Buff.affect(mob, Amok.class, 5f);
        Rat allyMob = visibleMob(Char.Alignment.ALLY, NEAR);
        heroVisibleAt(ADJACENT2);
        assertSame(allyMob, mob.chooseEnemy());
    }

    @Test
    public void amokedMobTargetsHeroThird() {
        Buff.affect(mob, Amok.class, 5f);
        heroVisibleAt(NEAR);
        assertSame(Dungeon.hero, mob.chooseEnemy());
    }

    @Test
    public void amokedMobIgnoresInvisibleTargets() {
        Buff.affect(mob, Amok.class, 5f);
        visibleMob(Char.Alignment.ENEMY, NEAR).invisible = 1;
        visibleMob(Char.Alignment.ALLY, FAR).invisible = 1;
        heroVisibleAt(FARTHER);
        Dungeon.hero.invisible = 1;
        assertNull(mob.chooseEnemy());
    }

    @Test
    public void charmerIsSkippedWhenOtherTargetsExist() {
        Rat charmer = visibleMob(Char.Alignment.ALLY, ADJACENT2);
        Buff.affect(mob, Charm.class, 5f).object = charmer.id();
        heroVisibleAt(FAR);
        assertSame(Dungeon.hero, mob.chooseEnemy());
    }

    @Test
    public void charmerIsKeptWhenItIsTheOnlyTarget() {
        Rat charmer = visibleMob(Char.Alignment.ALLY, NEAR);
        Buff.affect(mob, Charm.class, 5f).object = charmer.id();
        assertSame(charmer, mob.chooseEnemy());
    }

    @Test
    public void missingCharmerIsIgnored() {
        Buff.affect(mob, Charm.class, 5f).object = 99999;
        heroVisibleAt(NEAR);
        assertSame(Dungeon.hero, mob.chooseEnemy());
    }

    // 5. Artimiausio taikinio pasirinkimas

    @Test
    public void attackableTargetPreferredOverDistantOne() {
        Rat adjacentAlly = visibleMob(Char.Alignment.ALLY, ADJACENT2);
        heroVisibleAt(NEAR);
        assertSame(adjacentAlly, mob.chooseEnemy());
    }

    @Test
    public void attackableHeroPreferredOverDistantAlly() {
        visibleMob(Char.Alignment.ALLY, CORNER);
        heroVisibleAt(ADJACENT2);
        assertSame(Dungeon.hero, mob.chooseEnemy());
    }

    @Test
    public void closerTargetPreferredWhenNoneAttackable() {
        visibleMob(Char.Alignment.ALLY, CORNER);
        heroVisibleAt(NEAR);
        assertSame(Dungeon.hero, mob.chooseEnemy());
    }

    @Test
    public void closerAllyPreferredOverDistantHero() {
        Rat ally = visibleMob(Char.Alignment.ALLY, NEAR);
        heroVisibleAt(CORNER);
        assertSame(ally, mob.chooseEnemy());
    }

    @Test
    public void afterImageReplacesHeroTarget() {
        heroVisibleAt(ADJACENT2);
        Feint.AfterImage image = new Feint.AfterImage();
        image.pos = CORNER;
        Actor.add(image);
        Dungeon.level.mobs.add(image);
        mob.fieldOfView[CORNER] = true;
        assertSame(image, mob.chooseEnemy());
    }
}