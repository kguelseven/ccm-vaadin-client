# Project Agent Notes

## Project Overview
This repository is a Vaadin + Spring Boot UI client for the Customer Case Management (CCM) API. The UI focuses on `/api/cases` and nested resources (tasks, tags, notes, attachments). A simple login view stores HTTP Basic credentials in the Vaadin session and the client uses them for API calls.

## Stack
- Java 21
- Spring Boot 3.3.4
- Vaadin 24.6.0
- Maven build

## Key Files
- `pom.xml`: dependency versions and build plugins (Vaadin plugin version set to `${vaadin.version}`).
- `src/main/resources/application.properties`: API base URL (`ccm.api.base-url`) and Vaadin settings.
- `src/main/java/org/korhan/ccm/api/CcmApiClient.java`: REST client for `/api/cases` and nested endpoints.
- `src/main/java/org/korhan/ccm/view/LoginView.java`: login screen (stores credentials in session).
- `src/main/java/org/korhan/ccm/view/CasesView.java`: main UI, filters, CRUD, nested tabs (tasks, tags, notes, attachments).
- `src/main/java/org/korhan/ccm/view/MainLayout.java`: header/nav layout.
- `src/main/java/org/korhan/ccm/session/SessionUtils.java`: session credential storage.

## API Coverage (Cases + Nested)
- Cases list/filter, create, update, delete
- Case status change, case assignment
- Tasks list/create/update/delete, status change, assignment
- Tags list/add/remove
- Notes list/add/delete
- Attachments list/upload/download/delete

## Running / Building
- Maven is available at `/opt/maven/bin/mvn` in this environment.
- Build: `/opt/maven/bin/mvn clean compile`
- Run: `/opt/maven/bin/mvn spring-boot:run`

## Notes
- API auth is HTTP Basic; credentials are stored in Vaadin session.
- If the API base URL differs, update `ccm.api.base-url` in `src/main/resources/application.properties`.
- `CasesView` triggers a deprecation warning during compile; run with `-Xlint:deprecation` if you want to locate and fix it.
