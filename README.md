# Authz Differ

A Burp Suite extension, written in Java with the Montoya API, that helps find
Broken Access Control vulnerabilities. It replays a captured request under a
different identity and compares the response with the original.

## What it does

- Replays a selected request as **Unauthenticated** (credentials stripped) or as any **saved named profile** (for example "Admin" or "Normal user")
- Compares the original and replayed responses and gives each replay a verdict:
  - `BLOCKED`: the server refused the replay (401/403)
  - `POSSIBLE_ISSUE`: the replay received the same content as the original
  - `NEEDS_REVIEW`: the responses differ, so a human should look
  - `SAME_IDENTITY`: the replay used the same credentials as the original, so the result proves nothing
  - `NO_RESPONSE`: no response came back
- Shows results in an "Authz Differ" tab with status codes, body lengths and a hint column for sensitive-looking JSON fields (such as `email` or `token`); click a row to see the replayed request and both responses
- Removes cache headers (`If-None-Match`, `If-Modified-Since`) before replaying, so a `304 Not Modified` response can't hide a real finding
- Skips static files (images, scripts, stylesheets) when replaying
- Has a **Clear results** button

## Usage

1. Build: `mvn package`
2. In Burp: Extensions → Installed → Add, then select `target/AuthzDiffer-1.0-SNAPSHOT.jar`
3. Browse the target through Burp's proxy as the first user
4. Browse as another user, right-click one of that user's requests, and choose **Authz Differ: save credentials as profile...** and give it a name
5. Right-click a request from the first user's session, open **Authz Differ: replay as**, and pick a profile or **Unauthenticated**
6. Review the verdicts in the Authz Differ tab

Profiles are held in memory only. They are never written to disk or logged, and they are cleared when the extension is reloaded.

## Example finding

Tested against OWASP Juice Shop in a local lab. Replaying one user's
`GET /rest/basket/{id}` request with a second user's session returned the full
basket, which confirms an IDOR (insecure direct object reference).

![Authz Differ results table](docs/screenshot1.png)

![Replayed response showing another user's basket](docs/screenshot2.png)

## Limitations

- A `POSSIBLE_ISSUE` verdict is not proof. Public pages look the same to every user, so findings need manual review.
- Response comparison is status and exact-body based. There is no JSON field-level diff yet.
- The sensitive-field column is a keyword hint only.

## Use responsibly

Only test applications you own or have written permission to test.

## Tech

Java 21, Maven, Burp Montoya API