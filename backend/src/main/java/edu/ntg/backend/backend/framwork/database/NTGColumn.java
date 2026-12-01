package edu.ntg.backend.backend.framwork.database;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface NTGColumn {

    String name() default "";
}
