package org.junit.jupiter.api;

import java.lang.annotation.*;

/** Minimal stand-in for JUnit 5 @Test, used ONLY by scripts/verify-engine.sh when real JUnit is not installed. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Test {
}
