---
name: spec-compliance
description: Use before any task that adds/changes business logic, architecture, or overall design in the GitHub Repository Analyzer API. Reads especificacao.txt and documentacao_projeto.txt to verify the task aligns with the original challenge requirements and documented design decisions. Skip for trivial changes (typo fixes, renames, formatting) that don't touch conventions.
---

# Spec Compliance

## When to use

Invoke this skill when:
- Starting a task that adds or changes business logic or architecture.
- Uncertain whether a technical constraint applies (e.g. "can I introduce library X?", "can I call the GitHub API here?").
- Reviewing a change or evaluating whether it respects the original scope.

Do **not** invoke it for trivial tasks (variable rename, formatting, a single log message) unless they touch a documented convention or constraint.

## Steps

1. Read `especificacao.txt` — the original challenge requirements and hard constraints (no GitHub API, no ZIP downloads, no scraping libraries, must support thousands of concurrent requests, must handle timeouts gracefully).
2. Read `documentacao_projeto.txt` — architecture, flow, and design decisions already made for the project.
3. Compare the proposed change against both documents.
4. If there's a conflict between what's being asked and what's documented, flag it explicitly instead of silently deviating from the spec or silently ignoring the request.
5. Confirm the change preserves existing functionality unless removal was explicitly requested by the user.
