# Authz Differ

A Burp Suite extension, written in Java with the Montoya API, that helps find
Broken Access Control vulnerabilities. It replays a captured request under a
different identity and compares the response with the original.

## What it does

- Captures HTTP traffic passing through Burp
- Replays a selected request as **Unauthenticated** (credentials stripped) or as a saved **User B**
- Compares the original and replayed responses and gives each replay a verdict:
  - `BLOCKED`: the server refused the replay (401/403)
  - `POSSIBLE_ISSUE`: the replay received the same content as the original
  - `NEEDS_REVIEW`: the responses differ, so a human should look
- Shows results in an "Authz Differ" tab, with the replayed request and both responses viewable per row
- Removes cache headers (`If-None-Match`, `If-Modified-Since`) before replaying, so a `304 Not Modified` response can't hide a real finding

## Usage

1. Build: `mvn package`
2. In Burp: Extensions → Installed → Add, then select `target/AuthzDiffer-1.0-SNAPSHOT.jar`
3. Browse the target through Burp's proxy as the first user
4. Browse as a second user, right-click one of that user's requests, and choose **Authz Differ: save credentials as User B**
5. Right-click a request from the first user's session and choose **Replay as User B** or **Replay as Unauthenticated**
6. Review the verdicts in the Authz Differ tab

User B's credentials are held in memory only. They are never written to disk or logged.

## Tested against

OWASP Juice Shop (local lab): replaying another user's `GET /rest/basket/{id}` with a second
user's session returned the full basket, which confirms an IDOR (insecure direct object reference).

## Limitations

- A `POSSIBLE_ISSUE` verdict is not proof. Public pages look the same to every user, so findings need manual review.
- Only one saved second identity (User B) is supported so far.
- Response comparison is currently status and exact-body based. There is no JSON field-level diff yet.

## Tech

Java 21, Maven, Burp Montoya API