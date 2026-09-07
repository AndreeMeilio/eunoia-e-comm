package com.andreemeilioc.eunoia_e_comm.core.requests;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface PageParam {
    int defaultPage() default 0;
    int defaultSize() default 10;
    String defaultSortBy() default "id";
    String defaultSortOrder() default "asc";
    String defaultSearch() default "";
}
