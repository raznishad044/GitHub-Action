// package com.mct.dms.services;


// import com.mct.dms.entities.AdminRegistration;
// import com.mct.dms.repositories.AdminRegistrationRepository;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.mail.MailSendException;
// import org.springframework.mail.SimpleMailMessage;
// import org.springframework.mail.javamail.JavaMailSender;
// import org.springframework.stereotype.Service;

// import java.time.LocalDateTime;
// import java.util.UUID;

// @Service
// public class EmailService1 {


// //    @Autowired
// //    private JavaMailSender javaMailSender;
// //    @Autowired
// //    AdminRegistrationRepository userRepository;
// //
// //    private boolean sendSetPasswordEmail(AdminRegistration user) {
// //
// //        //Generate token and set Expiration time
// //
// //        String token = UUID.randomUUID().toString();
// //        user.setSetPasswordToken(token);
// //        user.setTokenExpiryDate(LocalDateTime.now().plusDays(7));
// //
// //
// //
// //        String setPasswordLink = "http://localhost:8080/set-password?email=" + user.getEmail();
// //
// //        SimpleMailMessage message = new SimpleMailMessage();
// //        message.setTo(user.getEmail());
// //        message.setSubject("Set Your Password");
// //        message.setText("To set your password, please click the following link: " + setPasswordLink);
// //
// //
// //
// //        try {
// //            javaMailSender.send(message);
// //            return true; // Email sent successfully
// //        } catch (MailSendException e) {
// //            System.out.println("Failed to send email: " + e.getMessage());
// //            return false; // Email sending failed
// //        }
// //    }



// }
