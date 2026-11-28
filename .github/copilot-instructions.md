Always reference these instructions first and fallback to search or bash commands only when you encounter unexpected
information that does not match the info here.

## General Rules

- Make sure to create a Dockerfile to run the app easily in a container.
- If the repository does not have a `SPEC.md` file in the `/spec` directory, create one.
- Always make sure to update the right specification file in the `/spec` directory when implementing new features or
  changing project assumptions or infrastructure decisions.
- Make sure the new code is aligned with existing code style and architecture decisions.

## SPEC & PLAN Synchronization (CRITICAL)

Every new feature or change MUST be reflected in both documentation files:

1. **When a new feature is requested:**
   - Add the feature requirements to `spec/SPEC.md` (functional requirements section)
   - Add the implementation phases/steps to `spec/PLAN.md` with status markers

2. **When a phase or sub-phase is completed:**
   - Mark it as `✅ DONE` in `spec/PLAN.md` (append to the heading)
   - Include commit hash if available

3. **Status markers in PLAN.md:**
   - `✅ DONE` — phase completed and committed
   - `🔧 IN PROGRESS` — currently being worked on
   - No marker — pending/not started

4. **Timing:** Update docs BEFORE committing the implementation code, so the commit includes both code and doc changes.

## Frontend Development Rules

- Always prefer **named functions** over `const` with arrow functions.
- Always prefer **default export on named function components**.
- Test coverage is a must, use provided `react-testing-library` and `vitest`.
- In tests, prefer **`userEvent` over `fireEvent`**.
- **Avoid `useEffect`** whenever possible.
- Use **React Query** with optimistic updates.
- Use vite proxy feature for local frontned development
- Make Tailwind UI look **professional, coherent, and support dark mode**.
- **Avoid unnecessary dependencies**.
- If dependencies are required, **prioritize favorites**:
    - `react-use`
    - `dayjs`
    - `tanstack router` (file-based routing)
    - `react-spring`
    - `tabler-icons`
    - `react-hook-form`
    - `zod`
- local user and password that you can use are: admin:password
- make sure to add e2e tests for new functionalities, run them via `npx playwright test`
- regenerate api-types.ts by running `npm run generate-types` in `/frontend` directory

## Backend Development Rules

- Use the **latest Java**.
- **Avoid modifying Gradle files**.
- When creating repositories, **split into two**: domain and actual DB.
- Prefer **`@Configuration`** over `@Component` and `@Service`.
- Use **configuration properties**.
- Use **SpringDoc OpenAPI**.
- **Layout projects by features** with exposed facades.
- **Limit package visibility** — only make public what’s necessary.
- Prefer **Records**.
- Prefer **Virtual Threads**.
- Test coverage is a must, use provided `junit` platform.
- When writing tests use the MockMvc approach, avoid WireMock.
- For local development use h2 in-memory database but for production I'll use different JDBC database.
- If functionality is needed, use existing spring-boot-starters, do not implement your own solutions
  (like spring-security)
- When using spring-session - scripts for most major database vendors are packaged as
  org/springframework/session/jdbc/schema-*.sql so i.e., to use mysql set
  `spring.session.jdbc.schema=classpath:org/springframework/session/jdbc/schema-mysql.sql`
- Update archiunit tests if new architecture pattern in code layout will is needed
- The former `issues` example package was removed; use the `info.adamdziedzic.pillstack` module structure as the reference for new features

## Kotlin Test Conciseness

- Keep tests under 10 lines whenever possible (exceptions allowed when necessary).
- Use Test Data Builders (Object Mother) with default parameters to reduce Given noise.
- Extract Given sections into helper methods; avoid comments in test bodies.
- Prefer helper factories and extension functions to keep tests self-documenting.

Example pattern:
```kotlin
private fun aMedication(
    userId: UserId = UserId.random(),
    name: String = "Aspirin",
    stock: Int = 100,
    schedule: Map<TimeSlot, Dosage> = mapOf(TimeSlot("Morning", 8) to Dosage(2))
) = Medication(MedicationId.random(), userId, name, stock, schedule)

private fun morningSlot() = TimeSlot("Morning", 8)
private fun eveningSlot() = TimeSlot("Evening", 20)
```
