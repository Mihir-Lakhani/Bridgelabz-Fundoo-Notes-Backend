/*
 * Checks the main behavior of mail service impl.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests how the mail service handles missing SMTP and normal delivery. */
class MailServiceImplTest {
    @SuppressWarnings("unchecked")
    private final ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);

    @Test
    void throwsWhenSmtpIsMissing() {
        MailServiceImpl service = new MailServiceImpl(provider, "from@example.com", false);

        assertThrows(MailSendException.class,
                () -> service.send("to@example.com", "Hello", "Message"));
    }

    @Test
    void sendsMessageWithConfiguredSender() {
        JavaMailSender sender = mock(JavaMailSender.class);
        when(provider.getIfAvailable()).thenReturn(sender);
        MailServiceImpl service = new MailServiceImpl(provider, "from@example.com", false);

        service.send("to@example.com", "Hello", "Message");

        // Check that the result matches the expected behavior.
        verify(sender).send(argThat((SimpleMailMessage message) ->
                "from@example.com".equals(message.getFrom())
                        && "Hello".equals(message.getSubject())));
    }
}
