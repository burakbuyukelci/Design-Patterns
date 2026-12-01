# AI Tool Usage Disclosure

In accordance with the CSE351 Term Project guidelines, this document discloses all AI tools used during planning, implementation, testing, and documentation of the **Restaurant Ordering & Kitchen Management System**.

## 1. Tools Used & Scope

| Tool | Purpose | Artifacts Influenced | Human Review & Ownership |
|---|---|---|---|
| **Claude** *(during planning phase, as noted in project plan)* | Assisted with structuring the 3-week milestone plan, task split across 3 team members (A, B, C), risk matrix, and initial pattern trade-off template | Project plan PDF (`Proje Planı ve Görev Dağılımı`) | Team reviewed scope, selected the 6 patterns (Decorator, Builder, Command, State, Strategy, Observer), and finalized CLI syntax |
| **Antigravity (Gemini)** | Assisted with scaffolding the Java 17 Maven codebase, implementing the 6 design patterns, writing JUnit 5 tests, drafting PlantUML diagrams, design documentation, README, and English presentation script | `src/main/java/restaurant/**`, `src/test/java/restaurant/**`, `docs/uml/*.puml`, `docs/*.md`, `README.md` | Every class, package boundary, state transition rule, and test assertion was verified against FR1–FR9 via Java compilation and end-to-end CLI verification |

## 2. Verification & Team Readiness

- **Unidirectional Dependency Check**: Verified manually that dependencies flow strictly downward (`cli -> kitchen -> order -> menu`, `order -> notification`) without cycles.
- **Runtime Verification**: Compiled all main classes targeting Java 17 (`javac --release 17`) and executed both the full interactive CLI demo scenario and an assertion-based verification pass covering all 6 patterns and error cases.
- **Individual Explainability**: All three team members (Member A, Member B, Member C) can explain every class, pattern role, alternative, and trade-off across their owned packages as well as the shared `Order` core.
