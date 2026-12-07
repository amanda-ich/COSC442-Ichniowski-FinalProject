package edu.towson.cosc442.halls7800.effect;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class EffectManagerTest {

    @Test
    void repeatedPoisonIntensifies() {
        EffectManager effects = new EffectManager();
        Assertions.assertTrue(((EffectManager) (effects)).isEmpty());
        effects.apply(EffectType.POISONED, 4, 1);
        effects.apply(EffectType.POISONED, 2, 1);

        int test1 = effects.magnitude(EffectType.POISONED);
        Assertions.assertEquals(2, ((int) (test1)));
        int test2 = effects.remaining(EffectType.POISONED);
        Assertions.assertEquals(4, ((int) (test2)));
        Assertions.assertFalse(((EffectManager) (effects)).isEmpty());
        Assertions.assertEquals(2, ((int) (test1)));
    }
}
