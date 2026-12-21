package com.axonivy.connector.keycloak.mail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.keycloak.www.client.AdminrealmsCredentials;
import org.keycloak.www.client.UserRepresentation;

import com.axonivy.connector.keycloak.enums.KeycloakVariable;

import ch.ivyteam.ivy.bpm.exec.client.IvyProcessTest;
import ch.ivyteam.ivy.environment.AppFixture;

@IvyProcessTest
class ApprovalMailTest {

  @Test
  void keepsPersonalizedContentAsPlainText(AppFixture fixture) {
    fixture.var(KeycloakVariable.APP_MAIL.getVariablePath(), "accounts@example.com");
    var credential = new AdminrealmsCredentials();
    credential.setValue("A'{2}<&>${username}");
    var request = new UserRepresentation();
    request.setFirstName("Zoë <QA>");
    request.setEmail("zoe@example.com");
    request.setUsername("zoe@example.com");
    request.setCredentials(List.of(credential));

    var message = new MailService().approvalMail(request);

    assertEquals(List.of("zoe@example.com"), message.to());
    assertEquals("accounts@example.com", message.from());
    assertEquals("text/plain", message.contentType().split(";", 2)[0]);
    assertTrue(message.content().contains("Dear Zoë <QA>,"));
    assertTrue(message.content().contains("Username: zoe@example.com"));
    assertTrue(message.content().contains("Initial Password: A'{2}<&>${username}"));
  }
}
