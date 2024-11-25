// package com.mct.dms.AdminServices;

// import com.mct.dms.dto.ValidEmailDomain;
// import jakarta.validation.ConstraintValidator;
// import jakarta.validation.ConstraintValidatorContext;
// import org.springframework.stereotype.Component;

// @Component
// public class EmailDomainValidator  implements ConstraintValidator<ValidEmailDomain,String>{

//     @Override
//     public boolean isValid(String email, ConstraintValidatorContext constraintValidatorContext) {
//         if (email == null || email.isEmpty()) {
//             return true; // Accept null or empty emails if that's desired
//         }
//         return email.endsWith("@gmail.com");
//     }



// }
