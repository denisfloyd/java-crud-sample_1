package com.example.crudemaildemo;

import com.example.crudemaildemo.model.Person;
import com.example.crudemaildemo.repository.PersonRepository;
import com.example.crudemaildemo.service.PersonService;

import jakarta.mail.internet.MimeMessage; // Add this import at the top
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import java.util.List;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PersonServiceTest {
    @Mock
    private PersonRepository repository;
    @Mock
    private JavaMailSender mailSender;
    @InjectMocks
    private PersonService service;

    public PersonServiceTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreatePerson() throws Exception {
        Person p = new Person();
        p.setName("Test");
        p.setEmail("test@example.com");
        when(repository.save(any(Person.class))).thenReturn(p);

        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        Person saved = service.create(p);
        assertNotNull(saved);
        assertEquals("Test", saved.getName());
        verify(mailSender, times(1)).send(any(MimeMessage.class));
        // Verify that setTo was called with the correct email
        verify(mimeMessage).setRecipient(
          eq(jakarta.mail.Message.RecipientType.TO),
          argThat(address -> address != null && address.toString().equals(p.getEmail()))
        );
    }

    @Test
    void testGetAllPersons() {
        Person p1 = new Person();
        p1.setId(1L);
        p1.setName("Test 1");
        Person p2 = new Person();
        p2.setId(2L);
        p2.setName("Test 2");
        when(repository.findAll()).thenReturn(List.of(p1, p2));
        List<Person> persons = service.findAll();
        assertNotNull(persons);
        assertEquals(2, persons.size());
    }

    @Test
    void testFindById() {
        Person p = new Person();
        p.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        Optional<Person> found = service.findById(1L);
        assertTrue(found.isPresent());
        assertEquals(1L, found.get().getId());
    }

    @Test
    void testUpdatePerson() throws Exception {
        Person p = new Person();
        p.setId(1L);
        p.setName("Updated Name");
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        when(repository.save(any(Person.class))).thenReturn(p);
        Person updated = service.update(1L, p);
        assertNotNull(updated);
        assertEquals("Updated Name", updated.getName());
    }

    @Test
    void testDeleteById() {
        Person p = new Person();
        p.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        service.delete(1L);
        verify(repository, times(1)).deleteById(1L);
    }

}
