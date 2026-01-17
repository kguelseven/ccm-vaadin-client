# CCM UI Client

Small, focused Vaadin + Spring Boot UI for the Customer Case Management (CCM) API. It’s designed around `/api/cases` and its nested resources (tasks, tags, notes, attachments) to make day‑to‑day case work quick and pleasant.

# Origins

Originally generated with Codex from `api-docs.json`, which was produced via Claude Code in https://github.com/kguelseven/ralph-loop. This repository contains the generated baseline plus any subsequent edits.

# Overview

This project is a Vaadin + Spring Boot UI client for the Customer Case Management (CCM) API, focused on cases and nested resources. Stack: Java 21, Spring Boot 3.3.4, Vaadin 24.6.0, Maven.

# Features

- Cases list/filter, create, update, delete
- Case status change, case assignment
- Tasks list/create/update/delete, status change, assignment
- Tags list/add/remove
- Notes list/add/delete
- Attachments list/upload/download/delete

# Key Files

- `pom.xml`: dependency versions and build plugins
- `src/main/resources/application.properties`: API base URL (`ccm.api.base-url`) and Vaadin settings
- `src/main/java/com/opendex/ccm/api/CcmApiClient.java`: REST client for cases and nested endpoints
- `src/main/java/com/opendex/ccm/view/LoginView.java`: login screen and credential storage
- `src/main/java/com/opendex/ccm/view/CasesView.java`: main UI with filters and nested tabs
- `src/main/java/com/opendex/ccm/view/MainLayout.java`: header and navigation layout
- `src/main/java/com/opendex/ccm/session/SessionUtils.java`: session credential helpers

# Running

- Build: `/opt/maven/bin/mvn clean compile`
- Run: `/opt/maven/bin/mvn spring-boot:run`

# Configuration

- API auth is HTTP Basic; credentials are stored in the Vaadin session.
- Update the CCM API base URL in `src/main/resources/application.properties` via `ccm.api.base-url`.
