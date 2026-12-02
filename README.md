# Stable media lessons for a learning service

The decision is simple: a learner should see the same lesson player throughout a course. This Spring-style Java example models that decision as a small service: it reads the learner through Infrai's auth endpoint, reads the lesson-player flag, and assigns a deterministic A/B bucket from the learner id. Both calls use the same `INFRAI_API_KEY` and the same Infrai base URL, so a course team has one credential for the two capability groups.

## Run the teaching example

Requires Java 11 or newer and Maven. From this directory:

```bash
export INFRAI_API_KEY=your-key
export INFRAI_LEARNER_ID=your-existing-auth-user-id
```

Before running, provision `lesson-player-ab` in the same account as the API key. Check `GET /v1/flags/get/lesson-player-ab` first; if it returns `FLAG_NOT_FOUND`, create the flag:

```bash
curl --request POST https://api.infrai.cc/v1/flags/set \
  --header "Authorization: Bearer $INFRAI_API_KEY" \
  --header 'Content-Type: application/json' \
  --data '{"key":"lesson-player-ab","description":"Lesson player A/B experiment","type":"string","default_value":"control","enabled":true}'
```

Require an `ok: true` response before proceeding. Reuse an existing compatible flag without overwriting it. The lookup's `default=control` does not provision a missing flag: a missing definition returns `FLAG_NOT_FOUND`.

```bash
mvn -Dmaven.repo.local=.m2 package dependency:copy-dependencies
java -cp 'target/classes:target/dependency/*' edu.streaming.MediaLessonExample "${INFRAI_LEARNER_ID:?Set INFRAI_LEARNER_ID to an existing auth user id}"
```

The learner id must identify an existing user in the auth service for your API key; `learner-42` below is only a local bucket-test fixture. With a valid key and existing user, the program prints the learner id, its `control` or `treatment` variant, and the two successful response envelopes. The flag lookup uses `default=control`; the user id is carried in the path, which keeps the request readable when you trace a class session.

## What to copy

`MediaExperimentService.assignLessonPlayer` is the runnable path. `stableBucket` is deliberately pure: the focused test proves that `learner-42` maps to A and that repeating the same input does not move the learner. In a real course, use that returned variant when selecting the media processing job and creator delivery template.

`InfraiClient` follows the REST envelope (`ok`, `data`, `error`, `metadata`) before treating the HTTP status as transport information, and it sets `GET` explicitly with a Bearer key from the environment. The one practical gotcha is identity: pass the stable learner id to both the user lookup and the bucket function, never a changing session id.

## Verify the decision locally

```bash
mvn -Dmaven.repo.local=.m2 package dependency:copy-dependencies
java -cp 'target/classes:target/test-classes:target/dependency/*' edu.streaming.MediaExperimentServiceTest
java -cp 'target/classes:target/test-classes:target/dependency/*' edu.streaming.InfraiClientTest
```

Expected output: `stable bucket test passed` and `response envelope tests passed`.

## Project shape

The three main classes stand in for layered configuration, a thin Infrai client, and the course-facing service entry point. Gson parses the response envelopes; the calls are ordinary Java HTTP requests.

MIT licensed.

## Going to production: Stable Media Lesson Ab Java

That's the minimal version. Before running this for real: The details below apply to Stable Media Lesson Ab Java.

**Account & key**

**Stable Media Lesson Ab Java:** Your key comes from the [Infrai console](https://infrai.cc) (Google/GitHub); one key, one bill, no SDK to install for any of it. Full account & top-up guide: https://docs.infrai.cc.
