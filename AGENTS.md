# AGENTS.md - AI Agent Instructions

This document provides instructions for AI coding agents working in this repository.
Always reference these instructions first before searching or exploring the codebase.

## Project Overview

Full-stack monorepo with React 19 frontend and Spring Boot 3.5.6 backend (Java 21, Kotlin 2.1.0).
Feature-based modular architecture with strict visibility rules enforced by ArchUnit.

## Development Process

### Atomic Changes with Review
When implementing features from a plan:
1. **Announce**: Before each atomic change, describe what you will implement
2. **Implement**: Make the smallest possible change (single test, single class, single method)
3. **Present**: Show the results and wait for review approval
4. **Commit**: After approval, create a commit with a clear, descriptive message
5. **Repeat**: Move to the next atomic task

### Test-Driven Development (TDD)
- Write tests FIRST before implementation
- Each test should fail initially (Red)
- Implement minimal code to make test pass (Green)
- Refactor if needed while keeping tests green
- Commit after each Red-Green-Refactor cycle

### SPEC & PLAN Synchronization (CRITICAL)
Every new feature or change MUST be reflected in both `spec/SPEC.md` and `spec/PLAN.md`:
1. **New feature requested** → Add requirements to SPEC.md, add implementation steps to PLAN.md
2. **Phase/sub-phase completed** → Mark as `✅ DONE` in PLAN.md (append to heading)
3. **Before committing** → Update docs so the commit includes both code and doc changes

## Build, Test, and Lint Commands

### Frontend (`/frontend` directory)

| Command | Description |
|---------|-------------|
| `npm run dev` | Start Vite dev server |
| `npm run test` | Run Vitest unit tests (watch mode) |
| `npm run test -- --run` | Run tests once without watch |
| `npm run test -- src/App.test.tsx` | Run a single test file |
| `npm run build` | TypeScript compile + Vite production build |
| `npm run lint` | Run ESLint |
| `npm run format` | Run Prettier |
| `npm run generate-types` | Generate TypeScript types from OpenAPI spec |
| `npx playwright test` | Run Playwright e2e tests |
| `npx playwright test e2e/app.spec.ts` | Run a single e2e test file |

### Backend (root or `/backend` directory)

| Command | Description |
|---------|-------------|
| `./gradlew build` | Build entire project (backend + frontend) |
| `./gradlew test` | Run all JUnit tests |
| `./gradlew :backend:test` | Run backend tests only |
| `./gradlew :backend:test --tests "*.MedicationControllerTest"` | Run a single test class |
| `./gradlew :backend:test --tests "*.MedicationTest.should initialize with stock"` | Run single test method |
| `./gradlew :run` | Run Spring Boot application |

### Pre-commit Hooks

Husky runs lint-staged on commit: formats with Prettier, then lints with ESLint.

## Code Style Guidelines

### Frontend (TypeScript/React)

#### Function Style
- **Named functions over arrow functions**: Use `function App()` not `const App = () =>`
- **Default export on components**: `export default function ComponentName()`
- Internal/helper components can be regular named functions without export

#### Import Ordering
```typescript
import { useState } from "react";                              // 1. React core
import reactLogo from "./assets/react.svg";                    // 2. Assets
import { useMutation, useQuery } from "@tanstack/react-query"; // 3. External libraries
import wretch from "wretch";                                   // 4. External libraries
import type { MedicationResponse } from "./api-types.ts";        // 5. Local imports (types last)
```

#### Naming Conventions
- **Components**: PascalCase (`MedicationList`, `App`)
- **Files**: PascalCase for components (`App.tsx`, `MedicationList.tsx`)
- **Variables/functions**: camelCase (`medicationsQuery`, `handleTake`)
- **Types/Interfaces**: PascalCase (`MedicationResponse`, `CreateMedicationRequest`)

#### Type Annotations
- Use `type` imports: `import type { Foo } from "./types"`
- Inline object types for simple props: `{ data }: { data: Response[] }`
- API types are generated - regenerate with `npm run generate-types`

#### React Patterns
- **Avoid `useEffect`** whenever possible
- **Use React Query** with optimistic updates for server state
- Use `wretch` for HTTP requests (configured with Vite proxy)
- Prefer `userEvent` over `fireEvent` in tests

#### Styling
- Use Tailwind CSS
- Support dark mode
- Keep UI professional and coherent

#### Preferred Dependencies
`react-use`, `dayjs`, `tanstack router`, `react-spring`, `tabler-icons`, `react-hook-form`, `zod`

### Backend (Java/Spring)

#### Package Structure (Feature-Based)
```
com.github.pigeon.{feature}/
  api/                    # Public domain interfaces and entities
  web/                    # REST controllers (package-private)
  {Feature}Configuration.java   # Bean definitions (package-private)
  {Feature}Queries.java         # Query facade (PUBLIC)
  {Feature}Commands.java        # Command facade (PUBLIC)
```

#### Visibility Rules (Enforced by ArchUnit)
- **PUBLIC only**: `*Queries`, `*Commands` facades, and `api/` package contents
- **Package-private**: Controllers, Configurations, Repository implementations, JPA entities
- Controllers must end with `Controller`, reside in `..web..`
- No `public` on Controllers: `class IssueController` not `public class IssueController`

#### Naming Conventions
- Classes: PascalCase
- Methods/variables: camelCase
- Constants: SCREAMING_SNAKE_CASE
- Packages: lowercase

#### Dependency Injection
- Use `@Configuration` over `@Component`/`@Service`
- Constructor injection only (no `@Autowired` on fields)
- Package-private constructors for internal classes

#### Data Classes
- **Prefer Records** for DTOs and value objects
- Use Jakarta Validation annotations (`@NotBlank`, `@Length`)

```java
public record IssueCreationRequest(
    @NotBlank @Length(min = 1, max = 300) String title
) {}
```

#### Repository Pattern
- Split into two layers: domain interface (`api/`) and DB implementation
- Domain repository is public, implementation is package-private

#### Testing
- Use MockMvc approach (avoid WireMock)
- Use `@WebMvcTest` for controller tests
- Use `@WithMockUser` for authenticated endpoints
- Update ArchUnit tests if adding new architectural patterns

##### Test Conciseness Guidelines (Kotlin)
- **Keep tests under 10 lines** whenever possible (excluding exceptional cases)
- **Use Test Data Builders** (Object Mother pattern) for fixture creation
- **Extract Given sections** into helper methods with default parameters
- **No comments in test body** - test should be self-explanatory through method names

**Test Data Builder Pattern Example:**
```kotlin
// Helper methods in test class
private fun aMedication(
    userId: UserId = UserId.random(),
    name: String = "Aspirin",
    stock: Int = 100,
    schedule: Map<TimeSlot, Dosage> = mapOf(TimeSlot("Morning", 8) to Dosage(2))
) = Medication(MedicationId.random(), userId, name, stock, schedule)

private fun morningSlot() = TimeSlot("Morning", 8)
private fun eveningSlot() = TimeSlot("Evening", 20)

// Concise test (7 lines)
@Test
fun `should save and load medication with full round-trip`() {
    val medication = aMedication(schedule = mapOf(morningSlot() to Dosage(2), eveningSlot() to Dosage(1)))
    
    val saved = medicationRepository.save(medication)
    val loaded = medicationRepository.findById(medication.id)
    
    assertThat(loaded).isEqualTo(medication)
}
```

**Additional Helper Patterns:**
```kotlin
// Extension function for common operations
private fun MedicationPersistenceAdapter.saveAndReload(medication: Medication): Medication? {
    save(medication)
    return findById(medication.id)
}

// Factory method for multiple related objects
private fun medications(vararg names: String, userId: UserId) = 
    names.map { aMedication(userId = userId, name = it) }
```

#### Database
- H2 in-memory for local development
- Production uses external JDBC database

## Error Handling

### Frontend
- React Query handles loading/error states
- Use optimistic updates with rollback on error

### Backend
- Use `@ExceptionHandler` in controllers
- Return structured error responses with field-level errors

## Project Conventions

### Local Development
- Credentials: `admin:password`
- Frontend runs via Vite proxy to backend
- Backend runs on default Spring Boot port

### API-First Development
- Backend exposes OpenAPI spec via SpringDoc
- Frontend generates types from spec: `npm run generate-types`

### Reference Module
The former `issues` template package was removed. Use the `info.adamdziedzic.pillstack` module (domain / application / infrastructure) as the reference structure for new features.

### Documentation
- Keep `SPEC.md` in `/spec` directory updated
- Update relevant specs when implementing features

### Architecture Tests
If adding new architectural patterns, update ArchUnit tests in backend.

### Containerization
Dockerfile exists at root for container deployment.
