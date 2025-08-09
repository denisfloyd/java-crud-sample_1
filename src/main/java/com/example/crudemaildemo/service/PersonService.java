package com.example.crudemaildemo.service;

import com.example.crudemaildemo.model.Person;
import com.example.crudemaildemo.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PersonService {
    @Autowired
    private PersonRepository repository;

    @Autowired
    private JavaMailSender mailSender;

    public Person create(Person person) {
        Person saved = repository.save(person);
        sendEmail(saved);
        return saved;
    }

    public List<Person> findAll() {
        return repository.findAll();
    }

    public Optional<Person> findById(Long id) {
        return repository.findById(id);
    }

    public Person update(Long id, Person personDetails) {
        return repository.findById(id).map(person -> {
            person.setName(personDetails.getName());
            person.setEmail(personDetails.getEmail());
            return repository.save(person);
        }).orElseThrow(() -> new RuntimeException("Person not found"));
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    private void sendEmail(Person person) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
            helper.setFrom("hello@demomailtrap.co");
            helper.setTo(person.getEmail());
            helper.setSubject("Welcome!");
            String htmlContent = String.format("""
                <html>
                <body style='font-family: Arial, sans-serif; background: #f9f9f9; padding: 20px;'>
                    <div style='background: #fff; border-radius: 8px; box-shadow: 0 2px 8px #eee; padding: 24px; max-width: 500px; margin: auto;'>
                        <h2 style='color: #4CAF50;'>Welcome, %s!</h2>
                        <p>We're excited to have you join our system.</p>
                        <img src='https://www.mailtrap.io/wp-content/uploads/2021/04/mailtrap-new-logo.svg' alt='Logo' style='width:120px; margin: 16px 0;'>
                        <p style='color: #888;'>If you have any questions, just reply to this email.</p>
                    </div>
                </body>
                </html>
                """, person.getName());
            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
