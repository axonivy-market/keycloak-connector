package com.axonivy.connector.keycloak.validation;

import com.axonivy.connector.keycloak.service.RegistrationService;

import ch.ivyteam.ivy.environment.Ivy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

@FacesValidator(value = "registrationEmailValidator", managed = true)
@ApplicationScoped
public class RegistrationEmailValidator implements Validator<String> {

  @Override
  public void validate(FacesContext context, UIComponent component, String email) {
    if (!RegistrationService.isValidEmail(email)) {
      String message = Ivy.cms().co("/Dialogs/UserRegistration/InvalidEmailMessage");
      throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
    }
  }
}
