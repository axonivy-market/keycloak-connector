package com.axonivy.connector.keycloak.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.axonivy.connector.keycloak.enums.RejectReason;
import com.axonivy.connector.keycloak.persistence.entities.Registration;

class RegistrationSubmissionTest {

  @Test
  void rejectsInvalidNamesOnSubmission() {
    assertRejected(RejectReason.INVALID_NAME, "A<3", "Doe", "jane@example.com");
    assertRejected(RejectReason.INVALID_NAME, "Jane", "Doe\nSmith", "jane@example.com");
    assertRejected(RejectReason.INVALID_NAME, null, "Doe", "jane@example.com");
    assertRejected(RejectReason.INVALID_NAME, "Jane", " ’ ", "jane@example.com");
    assertRejected(RejectReason.INVALID_NAME, "Jane", "A".repeat(256), "jane@example.com");
  }

  @Test
  void rejectsInvalidEmailOutsideTheForm() {
    assertRejected(RejectReason.INVALID_EMAIL, "Jane", "Doe", "not an email");
    assertRejected(RejectReason.INVALID_EMAIL, "Jane", "Doe", null);
    assertRejected(RejectReason.INVALID_EMAIL, "Jane", "Doe", "jane@-example.com");
    assertRejected(RejectReason.INVALID_EMAIL, "Jane", "Doe", "jane@example-.com");
  }

  @Test
  void acceptsUnicodeNamesAndCommonNamePunctuation() {
    for (String name : new String[] {"Élodie", "Andre\u0301", "李", "مریم", "A. J.", "D’Angelo-Smith", "O'Connor", "A".repeat(255)}) {
      assertTrue(RegistrationService.isValidName(name), name);
    }
    assertFalse(RegistrationService.isValidName("Jane\tDoe"));
  }

  @Test
  void acceptsHyphenatedDomainLabels() {
    for (String email : new String[] {"jane@mail.my-company.com", "jane@a.b-c.com", "jane@ex-ample.com"}) {
      assertTrue(RegistrationService.isValidEmail(email), email);
    }
  }

  private static void assertRejected(RejectReason reason, String firstName, String lastName, String email) {
    var registration = new Registration();
    registration.setFirstName(firstName);
    registration.setLastName(lastName);
    registration.setEmail(email);

    assertNull(new RegistrationService().submit(registration));
    assertEquals(reason, registration.getRejectReason());
  }
}
