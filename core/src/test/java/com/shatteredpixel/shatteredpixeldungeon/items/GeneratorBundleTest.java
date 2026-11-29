package com.shatteredpixel.shatteredpixeldungeon.items;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.watabou.utils.Bundle;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Locale;

public class GeneratorBundleTest {

    private Locale originalLocale;

    @Before
    public void setUp() {
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        Generator.fullReset();
    }

    @After
    public void tearDown() {
        Locale.setDefault(originalLocale);
        Generator.fullReset();
    }

    private static float[] marker(int length) {
        float[] probs = new float[length];
        for (int i = 0; i < length; i++) {
            probs[i] = 100 + i;
        }
        return probs;
    }

    @Test
    public void categoryProbsSurviveRoundTrip() {
        Generator.Category.RING.probs = marker(Generator.Category.RING.defaultProbs.length);
        Bundle bundle = new Bundle();
        Generator.storeInBundle(bundle);
        Generator.fullReset();
        Generator.restoreFromBundle(bundle);
        assertArrayEquals(marker(Generator.Category.RING.defaultProbs.length),
                Generator.Category.RING.probs, 0f);
    }

    @Test
    public void bundleUsesLowerCaseKeys() {
        Bundle bundle = new Bundle();
        Generator.storeInBundle(bundle);
        assertTrue(bundle.contains("ring_probs"));
        assertTrue(bundle.contains("artifact_probs"));
        assertTrue(bundle.contains("potion_using_probs2"));
    }

    @Test
    public void seedAndDroppedSurviveRoundTrip() {
        Generator.Category.POTION.seed = 12345L;
        Generator.Category.POTION.dropped = 3;
        Bundle bundle = new Bundle();
        Generator.storeInBundle(bundle);
        Generator.fullReset();
        Generator.restoreFromBundle(bundle);
        assertEquals(Long.valueOf(12345L), Generator.Category.POTION.seed);
        assertEquals(3, Generator.Category.POTION.dropped);
    }

    @Test
    public void usingSecondProbsSurvivesRoundTrip() {
        boolean value = !Generator.Category.POTION.using2ndProbs;
        Generator.Category.POTION.using2ndProbs = value;
        Bundle bundle = new Bundle();
        Generator.storeInBundle(bundle);
        Generator.fullReset();
        Generator.restoreFromBundle(bundle);
        assertEquals(value, Generator.Category.POTION.using2ndProbs);
    }

    @Test
    public void saveFromTurkishLocaleLoadsInEnglishLocale() {
        Locale.setDefault(new Locale("tr", "TR"));
        Generator.Category.RING.probs = marker(Generator.Category.RING.defaultProbs.length);
        Bundle bundle = new Bundle();
        Generator.storeInBundle(bundle);
        Locale.setDefault(Locale.ENGLISH);
        Generator.fullReset();
        Generator.restoreFromBundle(bundle);
        assertArrayEquals(marker(Generator.Category.RING.defaultProbs.length),
                Generator.Category.RING.probs, 0f);
    }
}