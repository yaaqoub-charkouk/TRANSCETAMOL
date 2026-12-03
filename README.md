*This project has been created as part of the 42 curriculum by ycharkou, akharkho, mtahalla, aamddah.*

# Transcetamol

## Description

Transcetamol is a healthcare portal that connects patients with their care team. A patient can open their medical folder, read a consultation and download its report. Doctors use the medical service to record care. Ask AI can use records the signed-in user is authorized to see and return references alongside its answer.

The project also covers a distinction that matters in a healthcare app. A patient can add a doctor as a friend and see when they are online. Access to the medical folder depends on a clinical relationship. Removing a friendship preserves an existing care assignment.

## Instructions

From the repository root, use Docker with Compose v2 and a running Docker engine. The containers build the Java services with Maven and JDK 21 and the frontend with Node.js 22 and pnpm.

1. Place the team’s development `.env` beside `docker-compose.yml`. The [environment example](.env.example) documents local ports and selected settings. The complete file also supplies database credentials, Keycloak settings, email configuration and the Groq key and model for Ask AI.
2. Validate the configuration, build the images and start the services.

   ```sh
   docker compose config --quiet
   docker compose up -d --build
   docker compose ps
   ```

3. Open the [patient portal](http://localhost:5173) and register or sign in. The local setup uses [Keycloak](http://localhost:9090) for login and the gateway on port `8080` for API calls. With a populated test patient, open **Medical Folder**, select a consultation and view its report. The [demo dataset guide](scripts/seed-ai/README.md) describes the fictional records available for testing.

To follow a chat request, run `docker compose logs -f gateway communication-service ai-service`. To stop the stack and keep database volumes, run `docker compose down`.

## Features and individual contributions

| Team member | Role | Contributions |
| --- | --- | --- |
| Yaaqoub Charkouk (`ycharkou`) | Product Owner, Project Manager, Technical Lead and backend developer | Defined the use cases, designed the architecture and assigned work. Built the medical record and Ask AI services, added record references to AI answers, and connected HTTP and WebSocket traffic through the gateway. |
| Adnane Kharkhour (`akharkho`) | Frontend developer | Built the React patient interface, account settings and authentication screens. Connected the medical folder, consultation details and report downloads to the backend. |
| Mohammed Tahalla (`mtahalla`) | Backend developer | Built user and doctor profiles, file handling, doctor verification and chat. Added friendship and presence while preserving clinical permissions. A doctor with two open sessions stays online until the last one disconnects. |
| Adnane Amddah (`aamddah`, Adnino) | Backend developer | Integrated registration, email verification, password changes and two-factor authentication with Keycloak. Built the appointment scheduling, attendance and queue APIs. |

The team divides work by service and screen. Yaaqoub documents API contracts and page mockups so the frontend and backend developers can work against the same fields and flows. Changes are integrated through GitHub branches. [Architecture and frontend handoffs](docs/04-Architecture/)

## Technical stack and data model

The frontend uses React, TypeScript and Tailwind CSS. TanStack Query loads server data for screens such as the medical folder. Spring Boot services own separate domains, and Spring Cloud Gateway gives the browser one entry point for REST and WebSocket traffic. Keycloak issues the tokens used for role and identity checks.

- **Users and care teams.** Keycloak’s user UUID identifies the account across services. User Service keeps patient and doctor profiles and one `doctor_patients` row per doctor–patient pair. Separate clinical and friendship statuses let each relationship change independently.
- **Medical records and files.** A medical folder has a UUID and a patient UUID. Consultations belong to a folder and record the treating doctor and consultation times. Prescriptions belong to consultations, and reports link to uploaded files. PostgreSQL supports these relationships and transactional updates. File Service keeps upload metadata in its database and file contents in mounted storage.
- **Chat and Ask AI.** Communication Service stores conversations, participants and messages. Each message has a UUID, conversation UUID, sender type, content and timestamp. The browser sends messages over STOMP at `/ws`. For Ask AI, Communication forwards the patient’s token to AI Service, relays streamed chunks and saves the completed reply for chat history. [Chat workflow](docs/04-Architecture/communication_service/chat_workflow.png)

## Modules

The current evaluation focus is **Standard user management and authentication** and **Allow users to interact with other users**. Each is a major module worth two points. Together they cover editable profiles, avatars, friendship, presence and two-way messaging. The team counts points after demonstrating the requirements with signed-in users. [Module status and remaining work](TODO.md)

## Resources

- [System architecture](docs/transcendence_architecture.pdf) and [use cases](docs/trancendence_usecase.pdf)
- [Postman collection](docs/transcetamol.postman_collection.json) and [frontend development guide](frontend/README.md)
- [Docker Compose documentation](https://docs.docker.com/compose/), [Keycloak documentation](https://www.keycloak.org/documentation) and [Spring STOMP reference](https://docs.spring.io/spring-framework/reference/web/websocket/stomp.html)

**AI use during development.** The team used AI assistance to compare API contracts with the code, draft frontend handoffs and mockups, and exercise integration flows. For example, a gateway test signed in a disposable patient, collected the streamed Ask AI answer and checked that the saved message matched it exactly.
