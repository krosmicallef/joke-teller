package com.christophermicallef.joketeller.services.service;

import com.christophermicallef.joketeller.services.to.VerificationCodeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EmailSenderService {
    private static final Logger logger = LoggerFactory.getLogger(EmailSenderService.class);
    private final KafkaTemplate<String, VerificationCodeMessage> kafkaTemplate;
    private final boolean mockCodeSender;
    private final String topic;

    public EmailSenderService(
            KafkaTemplate<String, VerificationCodeMessage> kafkaTemplate,
            @Value("${mockCodeSender:true}") boolean mockCodeSender,
            @Value("${verification-code.kafka.topic:joke-subscriber-codes}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.mockCodeSender = mockCodeSender;
        this.topic = topic;
    }

    public void sendVerificationCode(String email, String code) {
        if (mockCodeSender) {
            logger.info("Mock verification email sent to {} with code {}", email, code);
            return;
        }
        logger.debug("Verification email sent to {} with code {}", email, code);
        kafkaTemplate.send(topic, email, new VerificationCodeMessage(email, code));
    }
}
