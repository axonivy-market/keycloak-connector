package com.axonivy.connector.keycloak.mail;

import java.util.List;

import org.keycloak.www.client.UserRepresentation;

import com.axonivy.connector.keycloak.enums.KeycloakVariable;
import com.axonivy.connector.keycloak.utils.VariableUtils;

import ch.ivyteam.ivy.environment.Ivy;
import ch.ivyteam.ivy.mail.MailClient;
import ch.ivyteam.ivy.mail.MailMessage;

public class MailService {

  public void sendApprovalMail(UserRepresentation request) throws Exception {
    try (var client = MailClient.create()) {
      client.send(approvalMail(request));
    }
  }

  MailMessage approvalMail(UserRepresentation request) {
    var cms = Ivy.cms();
    String body = cms.co("/Mails/Body",
        List.of(request.getFirstName(), request.getUsername(), request.getCredentials().getFirst().getValue()));
    return MailMessage.create()
        .from(VariableUtils.getVariable(KeycloakVariable.APP_MAIL))
        .to(request.getEmail())
        .subject(cms.co("/Mails/Subject"))
        .textContent(body)
        .toMailMessage();
  }
}