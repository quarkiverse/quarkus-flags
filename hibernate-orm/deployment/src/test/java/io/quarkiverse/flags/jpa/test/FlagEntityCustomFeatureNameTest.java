package io.quarkiverse.flags.jpa.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkiverse.flags.Flag;
import io.quarkiverse.flags.Flags;
import io.quarkus.test.QuarkusExtensionTest;
import io.quarkus.test.TestTransaction;

public class FlagEntityCustomFeatureNameTest {

    @RegisterExtension
    static final QuarkusExtensionTest config = new QuarkusExtensionTest()
            .withApplicationRoot(root -> root.addClasses(MyFlagCustomFeatureName.class));

    @Inject
    Flags flags;

    @TestTransaction
    @Test
    public void testFindByFeatureWhenFieldIsNotNamedFeature() {
        MyFlagCustomFeatureName alpha = new MyFlagCustomFeatureName();
        alpha.name = "alpha";
        alpha.value = "true";
        alpha.persistAndFlush();

        assertEquals(1, flags.findAllAndAwait().size());
        Flag alphaFlag = flags.findAndAwait("alpha").orElseThrow();
        assertEquals("alpha", alphaFlag.feature());
        assertTrue(alphaFlag.computeAndAwait().asBoolean());
        assertTrue(flags.findAndAwait("bravo").isEmpty());
    }

}
