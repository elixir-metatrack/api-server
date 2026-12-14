# Metatrack Server

Metatrack Server is a Quarkus-based REST API for the Metatrack platform—a comprehensive sample and assay tracking system
for biological and genomic data. It provides robust management of projects, samples, assays, and associated files.

## Tech Stack

- **Language:** Java 25
- **Framework:** [Quarkus](https://quarkus.io/) (with virtual threads enabled)
- **Database:** PostgreSQL
- **ORM:** Hibernate ORM with Panache (Active Record pattern)
- **Migrations:** Flyway
- **Authentication:** OIDC / Keycloak (Service type)
- **Object Storage:** S3-compatible storage such as Garage, Silo, or AWS S3 (presigned URLs and upload reconciliation)
- **Bulk Transfers:** Pinned SFTPGo Open Source with per-batch SSH-key accounts and S3-backed staging
- **Containerization:** Jib (Docker)
- **Build Tool:** Maven (via `./mvnw` wrapper)

## Requirements

- **Java:** JDK 25+
- **Docker:** Docker Engine or Docker Desktop with Docker Compose v2 and `curl` for local Keycloak/SFTPGo readiness checks
- **Database:** PostgreSQL 18 for the checked-in local stack; external environments may use another supported PostgreSQL version
- **Storage and auth:** The local development stack provides Silo and Keycloak; the taxonomy API remains external

## Environment Variables

Local values for these application settings are provided in `.env.example`. For an external environment, configure
the corresponding values explicitly (the remote-development workflow is documented in
[`docs/development.md`](docs/development.md)):

| Variable | Description |
|---|---|
| `DB_USERNAME`, `DB_PASSWORD`, `JDBC_STRING` | PostgreSQL credentials and JDBC URL |
| `KEYCLOAK_URL`, `KEYCLOAK_BASE_URL`, `KEYCLOAK_REALM` | OIDC issuer, Keycloak Admin API base URL, and realm name |
| `KEYCLOAK_ADMIN_CLIENT_ID`, `KEYCLOAK_ADMIN_CLIENT_SECRET` | Confidential client credentials for Keycloak user lookups |
| `S3_ENDPOINT`, `S3_REGION`, `S3_ACCESS_KEY`, `S3_SECRET_KEY` | S3 API endpoint and signing credentials |
| `S3_BUCKET_NAME` | API-managed object bucket; defaults to `metatrack` |
| `S3_PATH_STYLE_ACCESS` | Use path-style addressing; defaults to `true` |
| `ADMIN_STALLED_UPLOAD_THRESHOLD` | Age before an active upload batch is reported as stalled; defaults to `PT2H` |
| `FILE_RECONCILIATION_INTERVAL` | Pending-upload polling interval; defaults to `10s` |
| `SFTPGO_ENABLED`, `SFTPGO_API_URL`, `SFTPGO_ADMIN_USERNAME`, `SFTPGO_ADMIN_PASSWORD` | Enable the private SFTPGo management API integration |
| `SFTPGO_SFTP_HOST`, `SFTPGO_SFTP_PORT`, `SFTPGO_SFTP_HOST_PORT`, `SFTPGO_HTTP_HOST_PORT` | SFTP endpoint returned to users and local Compose host ports |
| `SFTPGO_S3_ENDPOINT`, `SFTPGO_S3_REGION`, `SFTPGO_S3_BUCKET_NAME`, `SFTPGO_S3_ACCESS_KEY`, `SFTPGO_S3_SECRET_KEY` | SFTPGo staging storage credentials; use a separate staging-only S3 identity |
| `SFTPGO_HOOK_URL`, `SFTPGO_HOOK_SECRET` | Private synchronous admission hook and its machine credential |
| `SFTPGO_RESUME_MAX_SIZE_BYTES` | Maximum SFTPGo S3 object size allowed to resume; default is 50 GiB |
| `UPLOAD_BATCH_MAX_FILES`, `UPLOAD_BATCH_MAX_FILE_SIZE_BYTES`, `UPLOAD_BATCH_MAX_TRANSFERS_PER_BATCH`, `UPLOAD_BATCH_MAX_TOTAL_TRANSFERS`, `UPLOAD_BATCH_MAX_INGESTION_WORKERS` | Batch, file, transfer, and worker limits; hard ceilings are 100 files and 50 GiB per file |
| `UPLOAD_BATCH_STAGING_BUDGET_BYTES` | Required global staging reservation budget; local example is 1 TiB |
| `UPLOAD_BATCH_UPLOAD_WINDOW`, `UPLOAD_BATCH_FAILED_STAGING_RETENTION`, `UPLOAD_BATCH_MULTIPART_COPY_PART_SIZE_BYTES` | Upload expiry, unsuccessful-data retention, and S3 multipart-copy part size |
| `TAXON_API_URL` | External taxonomy API base URL; defaults to `http://localhost:8080` |
| `ROR_API_URL` | Research Organization Registry API base URL; defaults to `https://api.ror.org` |

## Setup and Running

### Running in Development Mode

Start the reproducible local dependencies and run the API in dev mode with live coding enabled:

```shell
cp .env.example .env
./dev/dev.sh api
```

The command starts PostgreSQL, Keycloak, Silo, and pinned SFTPGo OSS in Docker, creates the local S3 bucket, then
starts the API on the host. The API listens on port `1234`; the Quarkus Dev UI is at `http://localhost:1234/q/dev/`.
Local SFTPGo listens on `12022` for SFTP and exposes its admin API on loopback port `18082`. See
[`docs/development.md`](docs/development.md) for seeded login credentials, service ports, stack lifecycle, and the
explicit remote-development workflow. See [`docs/upload-batches-runbook.md`](docs/upload-batches-runbook.md) for the
manifest, SSH transfer/resume, finalize, status, cancellation, and production runbook.

To start only the services, run `./dev/dev.sh up`; stop them with `./dev/dev.sh down` (data is preserved). To delete
the stack's persistent development data, run `./dev/dev.sh reset` and confirm the prompt.

The API can also be explicitly pointed at remote services using a separate ignored environment file:

```shell
cp .env.remote.example .env.remote
# Edit .env.remote with trusted endpoints and credentials.
./dev/dev.sh api --remote .env.remote
```

Remote mode does not start Compose and disables Flyway startup migrations. It does **not** make API operations
read-only; requests can still modify remote data.

### Packaging and Running

To package the application into a runnable JAR:

```shell
./mvnw package
```

The output `quarkus-run.jar` and its dependencies will be in `target/quarkus-app/`. Run it with:

```shell
java -jar target/quarkus-app/quarkus-run.jar
```

To build an **über-jar**:

```shell
./mvnw package -Dquarkus.package.jar.type=uber-jar
java -jar target/*-runner.jar
```

### Native Executable

Build a native executable (requires GraalVM or Docker):

```shell
./mvnw package -Dnative
# Or using a container for the build
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

Run the native executable: `./target/server-1.0-SNAPSHOT-runner`

## Scripts and Commands

- `./mvnw compile` - Compile the project.
- `./mvnw test` - Run unit and integration tests.
- `./dev/dev.sh api` - Start local dependencies and the API in development mode.
- `./dev/dev.sh up|down|reset` - Manage the local dependency stack.
- `./mvnw package` - Build the application.
- `./mvnw clean` - Remove build artifacts.

## Project Structure

```text
src/main/java/no/metatrack/server/
├── auth/       # OIDC authentication and user management
├── project/    # Project lifecycle, memberships, and roles
├── invitation/ # Immediate invitation email delivery and resend coordination
├── notification/ # Persistent recipient inbox and post-login invitation claiming
├── sample/     # Sample management and CSV/TSV import
├── assay/      # Assay grouping and sample associations
├── file/       # File metadata, generic S3 URLs, and upload reconciliation
├── upload/     # Manifest-based SFTP batches, admission hooks, promotion, and cleanup
├── stats/      # Platform-wide statistics
└── health/     # Service health status endpoints

src/main/resources/
├── application.yml    # Configuration (ports, DB, OIDC, S3)
└── db/migration/      # Flyway SQL migration scripts
```

## API Documentation

When the application is running, the OpenAPI UI (scalar) is available at:
`http://localhost:1234/scalar`.

### Public Sample Catalog

`GET /api/public/samples?page=0` is available without authentication and returns samples across all projects in
zero-based pages of 100. The response contains `items`, `page`, `size`, `totalElements`, and `totalPages`; each item
contains only the sample UUID (`id`), `taxId`, taxonomy-derived `scientificName`, `dataOwningOrganization` from the
sample's owning project, `hostTaxId`, taxonomy-derived `hostScientificName`, `collectionYear`, and `isolationSource`.
The collection year is derived from the collection date; the full date is not exposed. Missing metadata returns `null`.
A missing tax ID, unknown taxon, or taxonomy service failure returns a `null` scientific name for the sample or host
without omitting the sample. Samples are ordered by UUID, and subproject visibility links do not create duplicate items.

`GET /api/public/samples/species` returns a sorted array of unique sample `taxId` values (not host tax IDs), and
`GET /api/public/samples/organizations` returns a sorted array of unique non-blank data-owning organization values
from projects with samples. Both endpoints are available without authentication and return empty arrays when no
matching values exist.

### Organization Search (ROR)

`GET /api/organizations/search?q=<text>` requires authentication and returns up to 20 active organizations from the
[Research Organization Registry](https://ror.org) as `rorId`, `name`, `acronyms`, `city`, and `country`. Every word of
the query is matched as a prefix of an organization name, alias, or acronym. Results are cached for one hour; the
endpoint returns `502` when ROR cannot be reached.

Projects keep `dataOwningOrganization` as free text and store the optional `dataOwningOrganizationRorId`
(`https://ror.org/...`) next to it. The ROR ID is only checked for its format. On update, an empty string removes it,
and changing the organization name without sending a ROR ID removes it as well. A sub-project created without an
organization inherits both values from its parent.

## Email Invitations and Notifications

Project `ADMIN` and `OWNER` members can invite an email address with `VIEWER`, `EDITOR`, or `ADMIN` access,
never above their own authority. Invitations cannot grant `OWNER`. Both registered and unregistered recipients
receive email naming the inviter and project. No account is created and no membership is granted until acceptance.
Existing direct-membership and user-initiated join-request APIs remain separate and compatible.

### SPA API Contract

Every route requires the SPA's normal bearer access token. Project administration routes also require project
administrator authority. Request and response schemas are published in OpenAPI at `/q/openapi`.

| Method and path | Behavior |
|---|---|
| `POST /api/projects/{projectId}/invitations` | Send `{ "email": "person@example.org", "role": "VIEWER" }`; returns `201` with the saved invitation and delivery outcome, even if SMTP fails |
| `GET /api/projects/{projectId}/invitations?page=0&size=20` | Paginated administrative invitation list, including delivery outcomes |
| `POST /api/projects/{projectId}/invitations/{id}/resend` | Explicit delivery attempt for a pending invitation; rechecks registration without extending expiry |
| `DELETE /api/projects/{projectId}/invitations/{id}` | Revoke a pending invitation |
| `POST /api/invitations/{id}/accept` | Recipient-only acceptance; creates membership transactionally |
| `POST /api/invitations/{id}/decline` | Recipient-only decline; does not create membership |
| `POST /api/notifications/sync` | Materialize eligible invitations using verified token identity; no email input |
| `GET /api/notifications?page=0&size=20&unread=true` | Private paginated inbox, including total unread count and invitation actionability |
| `PATCH /api/notifications/{id}` | Send `{ "read": true }` or `{ "read": false }`; changes only the caller's read state |

Pagination uses zero-based pages and sizes from 1 to 100. Omit `unread` for all notifications; `false` selects read
notifications. Treat display content as text, not HTML. Read state and invitation decisions are independent.

After each successful sign-in, call synchronization, then load the inbox. A new recipient must complete registration,
verify their email, and obtain a fresh access token containing verified email claims before synchronization can claim
an invitation. Registration alone does not join a project. Synchronization is idempotent and never accepts an email
address from the browser. Existing-account invitations are bound to the original Keycloak subject and cannot be
claimed by a different account with the same email. Acceptance and decline also require a verified matching email.

Use the returned invitation status/actionability to render actions, then refresh the inbox and project memberships
after a decision. Server-side authorization remains decisive if state changes after listing. Repeating the same
terminal decision succeeds; switching decisions fails. Existing membership roles are never replaced by acceptance.
An inviter who loses sufficient authority can no longer grant access through an outstanding invitation.

Invitation states are `PENDING`, `ACCEPTED`, `DECLINED`, `REVOKED`, and `EXPIRED`. Expiry is enforced on requests,
without a scheduled worker. Self-invitations, existing members, and duplicate active project/email invitations are
rejected. A fresh invitation can be created after expiry, decline, or revocation. Email matching trims whitespace and
normalizes case without provider-specific alias rewriting. Responses do not reveal whether the recipient is registered.

Errors: `400` invalid input/role/pagination; `401` unauthenticated; `403` insufficient authority or missing verified-email
context; `404` inaccessible recipient resources; `409` duplicate, expired, or conflicting decision; `429` resend cooldown.
Keycloak lookup failures use the existing upstream-error mapping and are never interpreted as an unregistered user.

### Delivery and Resend UX

Invitations and existing-account notifications commit before SMTP is attempted. Delivery is immediate, outside the
database transaction, with no queue, automatic retries, or real-time push. Preserve the invitation ID after `201`:
do not repeat creation to recover from mail failure; offer an explicit resend action instead.

Responses include `deliveryStatus`, `deliveryAttemptedOn`, `deliveryCompletedOn`, and `deliveryRetryAfter`:

- `NOT_ATTEMPTED`: no delivery attempt has been claimed.
- `SENDING`: an attempt is in progress.
- `SENT`: SMTP accepted the message; this does not confirm inbox delivery.
- `FAILED`: a known pre-send failure prevented delivery.
- `UNKNOWN`: delivery could not be confirmed, including SMTP errors/timeouts or an abandoned attempt.

Respect `deliveryRetryAfter` before offering resend. Unresolved attempts become uncertain after the sending timeout;
late results cannot overwrite newer attempts. Explicitly retrying uncertain delivery may send a duplicate email:
SMTP cannot provide exactly-once delivery. Resend checks registration again, so a newly registered user receives the
sign-in variant. Neither delivery failure nor resend extends the original invitation expiry.

### Keycloak and SPA Prerequisites

- Enable realm self-registration and email verification; configure Keycloak's own verification-email transport.
- Enforce unique email addresses in the realm. Ambiguous exact-email search results are rejected, not guessed.
- Include `email` and boolean `email_verified` claims in API access tokens, and retain the stable UUID `sub` claim.
- Grant the existing confidential admin client's service account only the realm user-search/read permissions needed
  for exact email, ID lookup, and directory search (for example the applicable `query-users`/`view-users` permissions
  or fine-grained equivalent); do not grant user-creation or realm-administration privileges solely for these features.
- Configure approved SPA redirect URIs and normal authorization-code flow with PKCE and OIDC state validation.
- Provide trusted SPA `/login` and `/register` entry routes. The registration route initiates Keycloak registration
  through the SPA's OIDC library and returns to the inbox after authentication. Do not use a static Keycloak
  authorization URL missing state/PKCE. No bearer invitation token or client-supplied redirect is used.

### SMTP and Invitation Configuration

Production requires the following environment-backed settings in `application.yml`:

| Variable | Meaning / default |
|---|---|
| `SMTP_FROM` | Sender email address |
| `SMTP_HOST` | SMTP server hostname |
| `SMTP_PORT` | SMTP submission port; `587` |
| `SMTP_USERNAME` | SMTP authentication user |
| `SMTP_PASSWORD` | SMTP secret; inject through deployment secret management |
| `INVITATION_LOGIN_URL` | Absolute HTTPS SPA sign-in entry URL |
| `INVITATION_REGISTRATION_URL` | Absolute HTTPS SPA registration entry URL |
| `INVITATION_EXPIRY` | Invitation lifetime; `P7D` |
| `INVITATION_RESEND_COOLDOWN` | Cooldown after completed attempts; `PT60S` |
| `INVITATION_SENDING_TIMEOUT` | Unresolved-attempt timeout; `PT5M`, at least the positive cooldown |

Entry URLs must not contain credentials, query strings, or fragments. Production requires authenticated STARTTLS,
certificate/hostname verification, and disables mock delivery; mailer timeout is 30 seconds. Development and tests
mock mail, with SPA entry defaults `http://localhost:3000/login` and `http://localhost:3000/register`.
Do not log raw recipient emails, SMTP credentials, access tokens, or Keycloak response bodies. Apply Flyway migrations
before serving the new endpoints; project deletion cascades to invitation-linked notifications.

## Realm User Search

Authenticated clients can use `GET /api/users/search?q=ada` to populate user pickers. Search is realm-wide and
available to any authenticated caller, including discovery of the caller's own account; it does not grant project
membership or project access. Results expose user IDs, names, display names, and email addresses, so deployments
should treat the endpoint as directory data and grant the Keycloak service account only the user-query/read permissions
required for the deployed Keycloak version.

Keycloak's general search may match names, usernames, and email. Matching and ordering remain Keycloak-defined; this
API does not promise custom fuzzy matching. The trimmed query must contain 2–256 characters; its case and internal
whitespace are preserved. Blank, too-short, oversized, wildcard (`*`), or quoted queries return `400` without
contacting Keycloak. The endpoint returns up to 20 upstream-ordered users plus `hasMore`; it does not paginate.
Unauthenticated calls return `401`, and Keycloak failures return a sanitized `502`. Responses include
`Cache-Control: no-store` for downstream clients and intermediaries. Search requests are excluded from HTTP access logs
to avoid recording search terms.

Successful results are cached per API instance; replicas do not share cache entries. Profile edits, new accounts, and
external Keycloak changes can remain invisible until the cache entry expires, and profile writes do not invalidate
search results. Directory results are only for selection and display, never proof of eligibility for a later operation.

| Variable | Meaning / default |
|---|---|
| `KEYCLOAK_USER_SEARCH_CACHE_TTL` | Local search-result cache lifetime; `5M` |
| `KEYCLOAK_USER_SEARCH_CACHE_MAX_SIZE` | Maximum cached query entries per API instance; `1000` |

## Self-Service Profile

Authenticated clients use `GET /api/whoami` to read their current profile and `PATCH /api/whoami`
(`Content-Type: application/json`) to edit it. The target is always the validated access-token subject;
there is no user-ID input. No extra application role or verified email is required for these self-profile operations.

```json
{"firstName":"Ada","lastName":"Lovelace","country":"NO","institution":"Example University","orcid":"https://orcid.org/0000-0002-1825-0097"}
```

Only these five fields are editable. Omitted fields remain unchanged; `null`, empty strings, and whitespace-only
strings clear a field, subject to deployed Keycloak realm policy. `{}` reads the current profile without issuing a write.
Unknown/protected fields (including IDs, username, email, roles, passwords, and arbitrary attributes) and values other
than strings or null are rejected. Text is trimmed. Names are limited to 255 characters and institution to 512.
Country must be a valid **uppercase ISO 3166-1 alpha-2** code (for example `NO`). ORCID accepts a checksum-valid
hyphenated identifier or canonical `https://orcid.org/` URL and stores the hyphenated identifier; ownership is not verified.

Both methods return `200` with the existing `userId`, `username`, `roles`, `country`, `institution`, and `orcid`
fields plus nullable `firstName` and `lastName`. Username is read-only. Profile fields now come from an **uncached live
Keycloak read**, not stale access-token claims; roles still come from the validated token. Successful updates return
a post-write read to reflect Keycloak normalization. Existing identity caches and project authorization are unchanged.

Errors: `400` malformed/invalid patch or realm profile-validation rejection with sanitized feedback; `401` missing
authentication; `404` current subject no longer exists; `409` upstream edit conflict; `502` transport, service-account
authorization, malformed upstream response, or unexpected Keycloak failure. Reads now require Keycloak availability:
there is no silent fallback to token claims. Saved edits do not rewrite existing access tokens; other token consumers
need normal token refresh to receive changed claims.

### Profile Deployment Prerequisites

- Reuse the configured `keycloak-admin` confidential client and existing environment-backed credentials in
  `application.yml`; no new secrets or database migrations are needed.
- In addition to invitation/search read permissions, grant the minimum supported user-update permission: on realms
  using built-in roles this is typically `realm-management/manage-users`, or prefer a supported fine-grained equivalent
  restricted to required user/profile operations. Do not grant `realm-admin`. The built-in role is broader than this API's
  five-field contract, so protect the service-account credentials and verify effective permissions for the deployed version.
- Configure the realm user-profile schema to expose and permit admin-service reads/writes of `country`, `institution`,
  and `orcid`; align name/custom-attribute validation and clearing rules. Required realm fields cannot be cleared by this
  API. Realm configuration is outside this repository and must be aligned before deployment.
- Writes preserve unrelated and multivalued attributes from the read snapshot and send only changed names and the
  merged attributes when necessary. Read-merge-write cannot prevent concurrent edits in Keycloak pages from being
  overwritten: last-writer-wins remains a limitation without supported conditional updates in the deployed Keycloak.
- A write timeout or failed post-write read can leave the save outcome uncertain. **Re-read with `GET /api/whoami`
  before deciding whether to retry**; do not automatically replay writes. No automatic write retry is implemented.
  Do not log tokens, submitted profile values, or upstream response bodies.

## Sample Controlled Vocabularies

Projects can optionally restrict values accepted by eligible sample text fields. A project vocabulary applies to one
canonical field key and is enforced by the API for direct sample creates and updates, bulk patches, and CSV/TSV
imports. Eligible fields without a configured vocabulary remain unrestricted.

### Discovering Eligible Fields

Authenticated project viewers can load all eligible built-in fields and active custom metadata fields of type `TEXT`:

```http
GET /api/projects/{projectId}/sample-vocabularies
```

```json
[
  {
    "id": "0d51436d-6a5e-4ad9-8212-e4f98986f15d",
    "fieldKey": "host_sex",
    "label": "Host sex",
    "custom": false,
    "terms": ["female", "male", "unknown"],
    "createdOn": "2026-08-11T09:00:00Z",
    "modifiedOn": "2026-08-11T09:30:00Z"
  },
  {
    "id": null,
    "fieldKey": "sample_status",
    "label": "Sample status",
    "custom": true,
    "terms": [],
    "createdOn": null,
    "modifiedOn": null
  }
]
```

Use `fieldKey` as the stable key in sample payloads and table/editor state; `label` is for display. `custom` distinguishes
custom metadata from built-in sample attributes. A null `id` means that the field is eligible but currently
unrestricted. The list should therefore drive client controls instead of maintaining a duplicate list of eligible
built-in fields.

A viewer can fetch one vocabulary with
`GET /api/projects/{projectId}/sample-vocabularies/{fieldKey}`. If none is configured, the response still has the
same shape, with `id: null` and `terms: []`; use the collection endpoint when the UI also needs all eligible fields.

### Managing a Vocabulary

Only project admins and owners can configure project vocabularies. Built-in sample and assay vocabularies are global and can be configured only by users with the `system-admin` role. `PUT` creates a vocabulary or atomically replaces its complete term
set:

```http
PUT /api/projects/{projectId}/sample-vocabularies/host_sex
Content-Type: application/json

{
  "terms": ["female", "male", "unknown"]
}
```

At least one term is required. Terms are trimmed by the server and must be nonblank and unique after trimming. To
remove a restriction rather than replace its values, use:

```http
DELETE /api/projects/{projectId}/sample-vocabularies/{fieldKey}
```

Deletion returns `204` and does not modify existing samples. Removing an individual term also preserves historical
values, but that value is rejected if submitted again later. Deleting the vocabulary makes the field unrestricted.

### Editor Behavior and Validation

- Render a select/autocomplete control when `id` is non-null, using `terms` as the allowed values. Keep an empty option
  when the underlying field is optional.
- Matching is exact and case-sensitive after surrounding whitespace is trimmed. For example, `" female "` matches
  `"female"`, while `"Female"` does not.
- Empty and whitespace-only strings are allowed so editors can clear a controlled field.
- Only active custom `TEXT` fields are eligible. Sample identifiers, sample names, numeric, boolean, date, timestamp,
  and derived fields are not controlled by this feature.
- Refresh the vocabulary list after an admin changes custom-field definitions or vocabulary configuration. Always let
  the API remain the source of truth, because another client can change the terms between loading and saving.

An out-of-vocabulary write returns HTTP `400` with a JSON array of structured violations:

```json
[
  {
    "sample": "sample-42",
    "fieldKey": "host_sex",
    "rejectedValue": "Female",
    "message": "Value is not in the configured vocabulary"
  }
]
```

Map each violation by `sample` and `fieldKey` to the corresponding editor cell or form control, and display `message`
to the user. `rejectedValue` is the original submitted value, before trimming. A direct create or update containing a
violation does not write the offending sample data.

Bulk patches and sample-sheet imports collect multiple violations in the same response. Invalid samples/rows are
skipped, while valid samples/rows are still processed even though the overall response is HTTP `400`; clients should
not interpret that status as a rollback of the entire bulk operation. CSV/TSV errors use canonical field keys even
when an accepted column alias was present in the uploaded file, and `sample` contains the sample name when available
(or row context when it is not).

## Excel Table Imports and Exports

Sample and experiment uploads accept `.xlsx` and `.xls` as well as the existing CSV/TSV formats.
They use the same multipart `file` parameter and standard endpoints:

- `POST /api/projects/{projectId}/samples/samplesheet`
- `POST /api/projects/{projectId}/assays/{assayId}/experiments`

To explicitly overwrite existing populated values, submit the same sheet to the corresponding overwrite endpoint:

- `POST /api/projects/{projectId}/samples/samplesheet/overwrite`
- `POST /api/projects/{projectId}/assays/{assayId}/experiments/overwrite`

Standard imports continue to accept new values for empty fields, but reject attempts to replace populated values.
Overwrite imports preserve blank cells, process rows independently, and run the same parsing and vocabulary validation;
they do not bypass sample/assay ownership or file upload lifecycle checks. Row errors include a `code` of
`OVERWRITE_CONFLICT` when an existing value can be replaced through an overwrite import, or `VALIDATION_ERROR` for
other validation failures. Clients can use the conflict code to ask the user whether to retry with the overwrite route.

The server detects Excel files from their contents. Downloadable XLSX templates and the worksheet format
are described in [Excel template version 1](docs/excel-template-v1.md).

Project viewers can export sample data or experiment data in an assay as XLSX:

- `POST /api/projects/{projectId}/samples/export`
- `POST /api/projects/{projectId}/assays/{assayId}/experiments/export`

Send JSON `{"sampleNames":["sample-1","sample-2"]}` (1–10,000 distinct sample names).
The webapp's **XLS** button downloads an XLSX file with selected rows, or filtered rows across all pages when
nothing is selected. Exports include all importable fields, active custom sample metadata and custom
text vocabularies. Sample exports include `project_accession`, `study_accession`, `sample_accession`,
and `secondary_accession`. See the format document for reimport requirements and size limits.

## System Administration

The `system-admin` role can oversee all projects and has project-owner-equivalent access to project data and
operations, including private samples, assays, and files. System-admins can use existing project routes even when
they are not project members. This role does not provide user deletion or Keycloak offboarding operations.

The system-admin API is under `/api/admin` and is restricted to that role:

- `GET /api/admin/projects?page=0&size=50` lists project metadata and flags projects whose designated owner does not
  have an `OWNER` membership. Pages are limited to 100 projects.
- `GET /api/admin/projects/ownership-risks` lists those ownership-risk projects.
- `POST /api/admin/projects/{projectId}/members/{memberId}` adds an existing Keycloak user immediately with a
  requested non-owner role. Missing Keycloak users are rejected.
- `POST /api/admin/projects/{projectId}/ownership` transfers ownership, adding or promoting the replacement to
  `OWNER` and setting the previous designated owner's role to `ADMIN`, `EDITOR`, or `VIEWER` as requested. Other
  project co-owners are unchanged.
- `GET /api/admin/overview` returns user/project/sample/assay/file totals, ownership risks, failed or stalled upload
  batches, and `available`/`unavailable` integration status for PostgreSQL, Keycloak, and object storage. Counts are
  `null` when the backing service cannot provide them; the response includes up to 100 failed or stalled batches.
  Upload stalls use `ADMIN_STALLED_UPLOAD_THRESHOLD` (default `PT2H`).
- `GET /api/admin/audit?page=0&size=50` returns paged audit events for mutating requests by system-admins.

Audit events store actor ID, HTTP method, request path, response status, and timestamp; request/response bodies and
justifications are not recorded. Ownership recovery uses the project lock and validates replacement users against
Keycloak before committing membership changes.

## Tests

Run the test suite with Docker available:

```shell
./mvnw test
```

The sub-project regression tests start a disposable PostgreSQL 16 container and apply the real Flyway migrations.
They use test configuration and mock identity/object-storage services; no application credentials or existing database
are needed. To run only this database-backed suite, use `./mvnw -Dtest=SubProjectScopeTest test`.

Integration tests can be run with:

```shell
./mvnw verify
```

Invitation/notification PostgreSQL tests are opt-in. Point them only at a disposable test database using
`INVITATION_TEST_JDBC_URL`, `INVITATION_TEST_DB_USER`, and `INVITATION_TEST_DB_PASSWORD`, then run `./mvnw test`.
These tests exercise Flyway, transactional acceptance, concurrent decisions/delivery claims, notification deduplication,
rollback, and deletion cleanup with mocked Keycloak and SMTP; without the variables the database tests are skipped.
Never point this test configuration at production data.

## Sub-project Access

Sub-projects expose only their linked samples and the assays and files associated with those samples. Editors may
update visible data, but adding or removing sample links requires `ADMIN` or `OWNER` membership in the parent project.
Physical sample deletion and assay creation/deletion must use the parent project. Removing a visible sample from an
assay affects only that sample's relationship and file metadata; hidden samples remain intact.

Samples created individually or through CSV in a sub-project belong to the root project and are automatically linked
into that sub-project. Metadata fields and vocabulary rules are inherited from the root; their definitions must be
managed there. File upload/download paths use the root project ID while access is checked against the requested scope.
Per-sample assay lists and project storage statistics also respect the linked sample scope.

## Sub-project migration and manual rollback

`V1.0.13__add_sub_projects.sql` follows main's unchanged `V1.0.12__add_file_read_role.sql`.
The branch migration was not previously deployed; no database-history repair is needed for this renumbering.
Flyway applies forward migrations only. Scripts in `src/main/resources/db/rollback/` are explicit,
destructive manual operations, **not automatic Flyway undo**.

Before rolling back an applied migration:

1. Take and verify a restorable database backup. Export sub-project memberships, links, invitations,
   and notifications if they must be retained. Sub-projects inherit metadata and vocabulary definitions
   from the root; they must not own definitions themselves.
2. Stop all application instances, import workers, and other database writers. Confirm the database and
   schema/search path explicitly. Revert later migrations in reverse dependency order first; the script
   refuses to proceed unless the exact successful sub-project migration is the latest history entry.
3. Prepare a compatible pre-sub-project application (main through 1.0.12, including read-role support).
   Do not restart the sub-project application against the rolled-back schema or allow startup migration
   to silently reapply 1.0.13. Keep writers stopped throughout verification and history reconciliation.
4. Run with explicitly selected connection parameters (no production defaults):

   ```shell
   psql -X -v ON_ERROR_STOP=1 "$ROLLBACK_DATABASE_URL" -f src/main/resources/db/rollback/V1.0.13__rollback_sub_projects.sql
   ```

   This transaction removes visibility links and membership/join rows before deleting sub-projects.
   Foreign-key cascades remove their invitations and dependent notifications. Root projects, samples,
   assays, files, metadata fields and values, vocabularies and terms, and `file.read_role` remain.
   Unexpected child-owned samples, assays, metadata fields, or vocabularies cause an abort rather than
   destructive data deletion, including unused definitions and definitions with values on root samples.
   Resolve any such out-of-band ownership inconsistencies before retrying.
   Any SQL/lock failure rolls back the entire operation; investigate before retrying.
5. Verify the committed result against the backup: root data counts/identifiers and read roles are unchanged,
   `project_sample` and `project.parent_project_id` are absent, and main's successful 1.0.12 history entry remains.
   Only after successful rollback and these checks, reconcile the exact history entry:

   ```shell
   psql -X -v ON_ERROR_STOP=1 "$ROLLBACK_DATABASE_URL" -f src/main/resources/db/rollback/V1.0.13__reconcile_sub_projects_history.sql
   ```

   The guarded transaction deletes only the latest successful SQL entry for version `1.0.13` and script
   `V1.0.13__add_sub_projects.sql`. Never delete main's `1.0.12` entry or use a generic history deletion/repair.
   Validate Flyway with the compatible main migration set before restarting the compatible application.
6. To re-enable the feature, stop writers, deploy the sub-project application, migrate and validate normally.
   Reapplication creates an empty sub-project structure; it does **not** recover deleted sub-project data.

Disposable PostgreSQL lifecycle coverage (fresh install, main upgrade, failure atomicity, rollback and reapplication):
`./mvnw clean test -Dtest=SubProjectMigrationTest` (Docker required).

## Releases

Releases are automated from Conventional Commits pushed to `main`. Use these commit types to control the next version:

- `fix`: patch release, for example `0.1.0` to `0.1.1`.
- `feat`: minor release, for example `0.1.0` to `0.2.0`.
- A `BREAKING CHANGE:` footer or `!` after the type: major release, for example `0.1.0` to `1.0.0`.
- Other configured types, such as `docs`, `refactor`, `test`, `build`, `ci`, and `chore`, are included in the
  changelog but do not trigger a release by themselves.

Release Please maintains a release pull request that updates `pom.xml` and `CHANGELOG.md`. Merging that pull request
creates the matching Git tag and GitHub Release, then publishes the Quarkus image to
`ghcr.io/elixir-metatrack/api-server:<version>`. Release tags are unprefixed semantic versions, such as `0.2.0`,
consistent with the existing `0.1.0` tag. Ordinary pushes to `main` continue to publish branch, commit SHA, and
`latest` image tags.

Repository maintainers must enable **Settings > Actions > General > Workflow permissions > Allow GitHub Actions to
create and approve pull requests**. Branch protection for `main` must also allow the generated Release Please pull
request to follow the repository's normal merge process.

## License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

---
*This project was generated using Quarkus.*
