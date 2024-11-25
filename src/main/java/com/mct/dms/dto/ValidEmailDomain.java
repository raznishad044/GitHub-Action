// package com.mct.dms.dto;



// import java.lang.annotation.ElementType;
// import java.lang.annotation.Retention;
// import java.lang.annotation.RetentionPolicy;
// import java.lang.annotation.Target;

// import jakarta.validation.Payload;


// @Target({ElementType.METHOD, ElementType.FIELD, ElementType.ANNOTATION_TYPE,ElementType.PARAMETER})
// @Retention(RetentionPolicy.RUNTIME)
// public @interface ValidEmailDomain {
//     String message() default "Your email is not from a good domain. It must be @gmail.com"; // Default error message
//     Class<?>[] groups() default {};
//     Class<? extends Payload>[] payload() default {};

// }
