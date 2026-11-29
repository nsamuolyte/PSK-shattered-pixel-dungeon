package com.shatteredpixel.shatteredpixeldungeon;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;

public class BonesTest {

    private static void setBones(int depth, int branch) throws Exception {
        Field d = Bones.class.getDeclaredField("depth");
        Field b = Bones.class.getDeclaredField("branch");
        d.setAccessible(true);
        b.setAccessible(true);
        d.setInt(null, depth);
        b.setInt(null, branch);
    }

    @After
    public void tearDown() throws Exception {
        Dungeon.daily = false;
        setBones(-1, -1);
    }

    @Test
    public void dailyRunGetsEmptyListInsteadOfNull() {
        Dungeon.daily = true;
        ArrayList<Item> items = Bones.get();
        assertNotNull(items);
        assertTrue(items.isEmpty());
    }

    @Test
    public void otherDepthGetsEmptyListInsteadOfNull() throws Exception {
        Dungeon.depth = 5;
        Dungeon.branch = 0;
        setBones(3, 0);
        ArrayList<Item> items = Bones.get();
        assertNotNull(items);
        assertTrue(items.isEmpty());
    }

    @Test
    public void otherBranchGetsEmptyListInsteadOfNull() throws Exception {
        Dungeon.depth = 5;
        Dungeon.branch = 0;
        setBones(5, 1);
        ArrayList<Item> items = Bones.get();
        assertNotNull(items);
        assertTrue(items.isEmpty());
    }
}