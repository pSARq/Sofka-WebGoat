/*
 * SPDX-FileCopyrightText: Copyright © 2026 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.container.tracks;

import static org.mockito.Mockito.mock;

import java.util.List;
import org.owasp.webgoat.container.WebSecurityConfig;
import org.owasp.webgoat.container.events.ShellEvents;
import org.owasp.webgoat.container.session.Course;
import org.owasp.webgoat.container.users.UserService;
import org.owasp.webgoat.lessons.sqlinjection.introduction.SqlInjection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Configuration(proxyBeanMethods = false)
@EnableWebMvc
@Import(WebSecurityConfig.class)
class TrackAdminControllerNegativeTestConfig {

  @Bean
  Course course() {
    return new Course(List.of(new SqlInjection()));
  }

  @Bean
  Tracks tracks(Course course) {
    return new Tracks(course);
  }

  @Bean
  TrackAdminController trackAdminController(Course course, Tracks tracks) {
    return new TrackAdminController(course, tracks);
  }

  @Bean
  UserService userService() {
    return mock(UserService.class);
  }

  @Bean
  ShellEvents shellEvents() {
    return mock(ShellEvents.class);
  }

  @Bean
  ClientRegistrationRepository clientRegistrationRepository() {
    return mock(ClientRegistrationRepository.class);
  }
}
