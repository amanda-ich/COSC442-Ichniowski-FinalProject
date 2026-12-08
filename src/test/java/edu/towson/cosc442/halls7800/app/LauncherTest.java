package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import org.junit.jupiter.api.Test;

class LauncherTest {

    @Test
    void constructorIsPrivateUtilityConstructor() throws Exception {
        Constructor<Launcher> constructor = Launcher.class.getDeclaredConstructor();
        assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));
        constructor.setAccessible(true);
        assertTrue(constructor.newInstance() instanceof Launcher);
    }
}
