/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.container.tracks;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.aMapWithSize;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.context.WebApplicationContext;

@SpringJUnitConfig(TrackAdminControllerNegativeTestConfig.class)
@WebAppConfiguration
class TrackAdminControllerNegativeTest {

  private static final String ADMIN_AUTHORITY = "WEBGOAT_ADMIN";
  private static final String STUDENT_AUTHORITY = "WEBGOAT_USER";
  private static final String REQUESTED_WITH_HEADER = "X-Requested-With";
  private static final String AJAX_REQUEST_VALUE = "XMLHttpRequest";
  private static final String MISSING_TITLE_ERROR = "title";
  private static final String TOO_LONG_TITLE_ERROR = "too.long";
  private static final String UNKNOWN_LESSON_ERROR = "unknown.lessons";
  private static final String EXPORT_BODY_TEMPLATE =
      """
      {"title":"%s","lessons":["SqlInjection"]}
      """;
  private static final String VALID_EXPORT_BODY = EXPORT_BODY_TEMPLATE.formatted("Workshop");
  private static final String UNKNOWN_LESSON_BODY =
      """
      {"title":"Workshop","lessons":["NotALesson"]}
      """;

  @Autowired
  private WebApplicationContext applicationContext;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = webAppContextSetup(applicationContext).apply(springSecurity()).build();
  }


  /*En esta prueba envía la solicitud sin usuario autenticado y espera 401 Unauthorized.*/
  @Test
  void export_withoutAuthentication_returns401() throws Exception {
    mockMvc
        .perform(
            exportRequest(VALID_EXPORT_BODY)
                .header(REQUESTED_WITH_HEADER, AJAX_REQUEST_VALUE))
        .andExpect(status().isUnauthorized());
  }

  /*En esta prueba envía la solicitud con un usuario autenticado pero sin permisos de administrador y espera 403 Forbidden.*/
  @Test
  @WithMockUser(authorities = STUDENT_AUTHORITY)
  void export_withoutAdminAuthority_returns403() throws Exception {
    mockMvc.perform(exportRequest(VALID_EXPORT_BODY)).andExpect(status().isForbidden());
  }

  /*En esta prueba envía la solicitud con un título inválido y espera un error de validación.*/
  @ParameterizedTest
  @MethodSource("invalidTitles")
  @WithMockUser(authorities = ADMIN_AUTHORITY)
  void export_withInvalidTitle_returnsValidationError(String title, String error)
      throws Exception {
    mockMvc
        .perform(exportRequest(EXPORT_BODY_TEMPLATE.formatted(title)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error", is(error)));
  }

  /*En esta prueba envía la solicitud con una lección desconocida y espera un error estructurado.*/
  @Test
  @WithMockUser(authorities = ADMIN_AUTHORITY)
  void export_withUnknownLesson_returnsStructuredError() throws Exception {
    mockMvc
        .perform(exportRequest(UNKNOWN_LESSON_BODY))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$", aMapWithSize(1)))
        .andExpect(jsonPath("$.error", is(UNKNOWN_LESSON_ERROR)));
  }

  private static Stream<Arguments> invalidTitles() {
    return Stream.of(
        Arguments.of("", MISSING_TITLE_ERROR),
        Arguments.of("x".repeat(TrackFile.MAX_TITLE + 1), TOO_LONG_TITLE_ERROR));
  }

  private static MockHttpServletRequestBuilder exportRequest(String body) {
    return post(TrackAdminController.URL_EXPORT)
        .contentType(MediaType.APPLICATION_JSON)
        .content(body);
  }
}
