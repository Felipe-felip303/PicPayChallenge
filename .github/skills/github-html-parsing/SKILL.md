---
name: github-html-parsing
description: Use when writing or modifying code that fetches or parses GitHub repository pages over HTTP (scraper/, parser/, scanner/ packages). The project is constrained to pure HTTP + regex parsing — no Jsoup, Selenium, or other scraping libraries, and no GitHub API.
---

# GitHub HTML Parsing (Regex-based)

## Constraints

- No GitHub API, no ZIP downloads, no scraping libraries (Jsoup, Selenium, etc.)
- Only a pure HTTP client (RestTemplate) + regex + Jackson are allowed for fetching and parsing.

## Guidance

- Treat regex-based HTML parsing as inherently fragile: GitHub's markup can change without notice, and a regex has no structural understanding of HTML. Isolate all parsing logic behind the `HtmlParser` interface so it can be patched or swapped without touching callers.
- Prefer narrow, well-anchored regex patterns over broad/greedy ones.
- Add tests that pin the parser against fixture files (saved GitHub HTML snippets), not live requests — so a GitHub markup change surfaces as a clear, isolated test failure instead of a silent wrong result in production.
- Log a `warn` (not just throw) when parsing yields an unexpected or empty result, so drift in GitHub's HTML gets caught early instead of failing silently downstream.
- Keep fetching (`HtmlFetcher`) and parsing (`HtmlParser`) strictly separate — don't let HTTP concerns leak into regex logic or vice versa.

## When to use

Invoke this skill when implementing or modifying `GithubHtmlFetcher`, `GithubHtmlParser`, `FileContentFetcher`, `FileScanner`, or anything under `scraper/`, `parser/`, or `scanner/`.
