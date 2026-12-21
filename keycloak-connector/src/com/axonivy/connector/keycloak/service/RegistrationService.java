package com.axonivy.connector.keycloak.service;

import java.util.regex.Pattern;

import com.axonivy.connector.keycloak.enums.KeycloakVariable;
import com.axonivy.connector.keycloak.enums.RejectReason;
import com.axonivy.connector.keycloak.enums.UserStatus;
import com.axonivy.connector.keycloak.persistence.entities.Registration;
import com.axonivy.connector.keycloak.persistence.repo.RegistrationRepository;
import com.axonivy.connector.keycloak.utils.VariableUtils;

import ch.ivyteam.ivy.environment.Ivy;

public class RegistrationService {
  private static final Pattern EMAIL = Pattern.compile(
      "^[_A-Za-z0-9+\\-]+(\\.[_A-Za-z0-9\\-]+)*@([A-Za-z0-9]([A-Za-z0-9\\-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$");
  private static final Pattern NAME = Pattern.compile("(?=.*\\p{L})[\\p{L}\\p{M}\\p{Zs}\\p{Pd}'’.·.\\u200C\\u200D]+");
  private static final int MAX_NAME_LENGTH = 255;
  private static final int DEFAULT_RETRY_CYCLE_DURATION = 1000;
  private static final int DEFAULT_RETRY_COUNT = 5;
  private static final RegistrationRepository repo = RegistrationRepository.getInstance();

  public String submit(Registration registration) {
    var rejectReason = rejectionFor(registration);
    registration.setRejectReason(rejectReason);
    if (rejectReason != null) {
      return null;
    }
    registration.setUserStatus(UserStatus.REQUESTED);
    registration.setUserName(registration.getEmail());
    return save(registration);
  }

  private RejectReason rejectionFor(Registration registration) {
    if (!isValidName(registration.getFirstName()) || !isValidName(registration.getLastName())) {
      return RejectReason.INVALID_NAME;
    }
    String email = registration.getEmail();
    if (!isValidEmail(email)) {
      return RejectReason.INVALID_EMAIL;
    }
    if (repo.isEmailExisted(email)) {
      return RejectReason.EXISTED_REGISTRATION;
    }
    String realmName = VariableUtils.getVariable(KeycloakVariable.REALM_NAME);
    return new UserServices().isExistedUserEmail(email, realmName) ? RejectReason.EXISTED_USER : null;
  }

  public static boolean isValidEmail(String email) {
    return email != null && EMAIL.matcher(email).matches();
  }

  static boolean isValidName(String name) {
    return name != null && name.length() <= MAX_NAME_LENGTH && NAME.matcher(name).matches();
  }

  public String save(Registration registration) {
    return repo.save(registration);
  }

  public Registration findById(String id) {
    int attempt = 0;
    while (attempt <= DEFAULT_RETRY_COUNT) {
      Registration registration = repo.findById(id);
      if (registration != null) {
        return registration;
      }

      if (attempt < DEFAULT_RETRY_COUNT) {
        try {
          Thread.sleep(DEFAULT_RETRY_CYCLE_DURATION);
          attempt++;
          Ivy.log().warn("Retry quuery registration with id {0} - attemp {1}", id, attempt);
        } catch (InterruptedException e) {
          e.printStackTrace();
        }
      } else {
        return null;
      }
    }
    return null;
  }
}
