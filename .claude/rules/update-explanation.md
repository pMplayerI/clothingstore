# Rule: Keep Explanation Docs Current

This repo may start with no app structure and no `docs/` directory. Do not assume folders such as `backend/`, `frontend/`, or `docs/explanations/` exist.

Explanation docs are optional until the project structure exists. Once an explanation file exists, keep it aligned with source changes so future Claude Code sessions can understand the repo quickly.

## Documentation mapping

Do not hard-code project folders in this rule.

When docs exist, infer the matching explanation file from the current repo structure and existing doc names:

- If a changed area already has an explanation doc, update that doc.
- If several docs could match, read nearby docs/index/planning context before choosing.
- If no matching doc exists, do not create one unless the user asked for docs or the task is establishing the initial documentation structure.
- If the repo has no app/docs structure yet, skip explanation docs and say so in the final response.

## When to update

Update explanation docs when docs already exist and a change affects future understanding of structure, behavior, operations, or integration.

Required updates, only when matching docs already exist or the task explicitly includes docs:

- Add/remove/rename important files or folders.
- Add/remove/change public APIs, routes, endpoints, CLI args, env vars, ports, or generated files.
- Change runtime behavior: startup, shutdown, cleanup, logs, process ownership, Docker resources, safety scope.
- Change business logic or cross-service flow.
- Add/remove dependencies in `pom.xml`, `package.json`, or `requirements.txt`.
- Change DB migrations, seed data, tables, indexes, or default accounts.
- Change auth/security, secrets handling, or credentials policy.
- Change AI model selection, model path fallback, detection flow, storage upload, alert flow, or worker threading.
- Add runner scripts or change how local tools are executed.

Bootstrap exception:

- If the repo has no app/docs structure yet, do not create `docs/explanations/` just because this rule exists.
- If creating the initial app structure, ask whether the user wants docs now unless the task/skill already requires docs.
- If no matching explanation file exists, state “docs not present; skipped by bootstrap rule” in the final response.

Usually skip updates for:

- Tiny bug fixes that do not change external behavior or future-session context.
- Pure formatting changes.
- Internal refactors with no name/signature/behavior/config/runtime change.
- Log text changes that do not alter operations.
- Test-only changes unless they document important behavior or setup.

When unsure, prefer a short doc update over stale docs.

## What to update inside an explanation file

### 1. Structure tree

If files/folders changed, update the ASCII tree.

Keep entries short:

```text
├── service.py          ← HTTP API: health/start/stop/status/stream
└── src/config.py       ← Runtime/model config
```

Do not list generated/local artifacts unless users must know they are created/ignored.

### 2. Behavior sections

Update the section that explains the changed behavior:

- Request/response flow.
- Runtime lifecycle.
- Worker/thread flow.
- Storage/DB/queue flow.
- Cleanup behavior.
- Env/config behavior.
- CLI usage.

Prefer concise source-derived descriptions. Do not invent future features.

### 3. Tables and examples

Update tables/code blocks when the source changes:

- Endpoint tables.
- CLI arguments.
- Env var tables.
- Dependency tables.
- Port/resource tables.
- Example commands.
- Payload examples.

Examples must match current source defaults.

### 4. Footer

Each explanation file ends with a phase/status footer, for example:

```markdown
*Tài liệu phản ánh trạng thái backend tại **Giai đoạn 6**. ...*
```

Update the footer when:

- The file content changes materially.
- The project phase changes.
- The footer describes outdated behavior.

Keep the existing language/style of the doc unless the user asks to translate it.

## Order of operations

For code/config behavior changes:

1. Implement the source change.
2. Verify the source change with the smallest relevant check.
3. If matching explanation docs exist or docs are requested, update matching explanation file(s).
4. If an explanation file was updated, check the updated section/footer.
5. Update `docs/plannings/planning.md` only if it exists and structure, phase, runtime behavior, ports, services, or explanation files changed.
6. Final response must mention docs/planning updates, or explicitly say they were skipped because docs are not present / not needed.

## Consistency rules

- Source of truth is current code/config, not older docs.
- Do not document behavior that is not implemented.
- Do not leave old filenames, old ports, old service names, or old cleanup behavior in docs.
- Do not create new documentation files unless a new major area needs one or the user asks.
- Keep docs explanatory, not a chronological changelog.
- Preserve project language/style in existing docs unless asked otherwise.
