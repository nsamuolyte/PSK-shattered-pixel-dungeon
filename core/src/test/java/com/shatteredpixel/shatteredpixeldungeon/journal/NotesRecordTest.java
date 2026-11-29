package com.shatteredpixel.shatteredpixeldungeon.journal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

public class NotesRecordTest {

    @Test
    public void landmarkEqualWhenSameLandmarkAndDepth() {
        assertEquals(new Notes.LandmarkRecord(Notes.Landmark.WELL_OF_HEALTH, 3),
                new Notes.LandmarkRecord(Notes.Landmark.WELL_OF_HEALTH, 3));
    }

    @Test
    public void landmarkNotEqualWhenDepthDiffers() {
        assertNotEquals(new Notes.LandmarkRecord(Notes.Landmark.WELL_OF_HEALTH, 3),
                new Notes.LandmarkRecord(Notes.Landmark.WELL_OF_HEALTH, 4));
    }

    @Test
    public void landmarkNotEqualWhenLandmarkDiffers() {
        assertNotEquals(new Notes.LandmarkRecord(Notes.Landmark.WELL_OF_HEALTH, 3),
                new Notes.LandmarkRecord(Notes.Landmark.ALCHEMY, 3));
    }

    @Test
    public void landmarkNotEqualToOtherType() {
        assertFalse(new Notes.LandmarkRecord(Notes.Landmark.ALCHEMY, 3).equals("ALCHEMY"));
    }

    @Test
    public void landmarkHashCodeConsistentWithEquals() {
        assertEquals(new Notes.LandmarkRecord(Notes.Landmark.WELL_OF_HEALTH, 3).hashCode(),
                new Notes.LandmarkRecord(Notes.Landmark.WELL_OF_HEALTH, 3).hashCode());
    }

    @Test
    public void landmarkWorksInHashSet() {
        Set<Notes.Record> set = new HashSet<>();
        set.add(new Notes.LandmarkRecord(Notes.Landmark.ALCHEMY, 2));
        assertTrue(set.contains(new Notes.LandmarkRecord(Notes.Landmark.ALCHEMY, 2)));
    }

    @Test
    public void keyEqualWhenSameTypeAndDepth() {
        assertEquals(new Notes.KeyRecord(new IronKey(5)), new Notes.KeyRecord(new IronKey(5)));
    }

    @Test
    public void keyNotEqualWhenDepthDiffers() {
        assertNotEquals(new Notes.KeyRecord(new IronKey(5)), new Notes.KeyRecord(new IronKey(6)));
    }

    @Test
    public void keyNotEqualWhenTypeDiffers() {
        assertNotEquals(new Notes.KeyRecord(new IronKey(5)), new Notes.KeyRecord(new GoldenKey(5)));
    }

    @Test
    public void keyHashCodeConsistentWithEquals() {
        assertEquals(new Notes.KeyRecord(new IronKey(5)).hashCode(),
                new Notes.KeyRecord(new IronKey(5)).hashCode());
    }

    @Test
    public void keyWorksInHashSet() {
        Set<Notes.Record> set = new HashSet<>();
        set.add(new Notes.KeyRecord(new GoldenKey(4)));
        assertTrue(set.contains(new Notes.KeyRecord(new GoldenKey(4))));
    }

    private static Notes.CustomRecord custom(int id, String title) {
        Notes.CustomRecord r = new Notes.CustomRecord(title, "body");
        r.ID = id;
        return r;
    }

    @Test
    public void customEqualWhenSameId() {
        assertEquals(custom(7, "a"), custom(7, "b"));
    }

    @Test
    public void customNotEqualWhenIdDiffers() {
        assertNotEquals(custom(7, "a"), custom(8, "a"));
    }

    @Test
    public void customHashCodeConsistentWithEquals() {
        assertEquals(custom(7, "a").hashCode(), custom(7, "b").hashCode());
    }

    @Test
    public void customWorksInHashSet() {
        Set<Notes.Record> set = new HashSet<>();
        set.add(custom(3, "x"));
        assertTrue(set.contains(custom(3, "y")));
    }
}