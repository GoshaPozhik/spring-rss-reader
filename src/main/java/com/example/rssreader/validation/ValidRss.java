package com.example.rssreader.validation;

import com.example.rssreader.validation.impl.RssValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RssValidator.class)
public @interface ValidRss {

    String message() default "Не удалось прочитать RSS-ленту по указанному адресу.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
