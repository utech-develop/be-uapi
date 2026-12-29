# Deploy develop to a VPS

The `develop` branch deploys with GitHub Actions, GHCR, SSH, and Docker Compose. The GitHub-hosted runner builds and verifies the app; the VPS only pulls and runs the image.

## One-time VPS setup

1. Install Docker Engine and the Docker Compose plugin.
2. Create a deploy user with permission to run Docker Compose. Enable SSH password authentication for that account.
3. Create a GitHub personal access token with `read:packages` for the account that owns the GHCR image, then log in on the VPS as the deploy user:

   ```sh
   echo 'TOKEN' | docker login ghcr.io -u GITHUB_USERNAME --password-stdin
   ```

   Docker Compose uses this saved login to pull the private image.

4. In repository **Settings → Secrets and variables → Actions**, add these repository secrets:

   - `VPS_HOST`: VPS IP address or hostname
   - `VPS_USER`: deploy username
   - `VPS_PASSWORD`: password for the deploy user
   - `VPS_KNOWN_HOSTS`: verified SSH host-key line for the VPS

   `VPS_KNOWN_HOSTS` should be collected and verified by the server administrator, not blindly trusted from a first connection. Use a strong unique password and restrict SSH access to the deploy user.

## Deploy behavior

- A push to `develop` (including a merge into `develop`) runs `./mvnw clean verify`.
- If verification succeeds, Actions builds the Docker image from `src/` and pushes `develop` and commit-SHA tags to `ghcr.io/utech-develop/be-uapi`.
- Actions copies `src/docker-compose.deploy.yml` to `~/be-uapi` on the VPS, pulls the new image, and recreates the app container.
- The deploy Compose file runs only the app. The app's `dev` profile reads the DB and R2 configuration packaged from `application-dev.yml`; PostgreSQL is hosted by Neon.

The API is published on port `8080` by default. Set `SERVER_PORT` on the VPS if another host port is needed. Configure a reverse proxy and HTTPS separately when a domain is available.

## Credentials

The deploy account password stays in GitHub Actions Secrets. The GHCR pull token stays in Docker's credential store for the VPS deploy user. DB and R2 values are currently read directly from `application-dev.yml` as requested; anyone able to read the repository or image can access those values.

## Environment variables for Redis and social login

| Variable | Required | Value |
|---|---|---|
| `REDIS_URL` | prod | `rediss://default:<token>@<host>.upstash.io:6379` (Upstash, TLS) |
| `GOOGLE_CLIENT_IDS` | to enable Google login | Comma-separated OAuth client IDs (web, Android, iOS) from Google Cloud Console → APIs & Services → Credentials. No client secret is needed: the backend only verifies ID tokens. |
| `FACEBOOK_APP_ID` | to enable Facebook login | App ID from Meta for Developers |
| `FACEBOOK_APP_SECRET` | to enable Facebook login | App secret; keep it out of the repository |
| `FACEBOOK_GRAPH_VERSION` | no | Graph API version, default `v23.0` |

When a provider is not configured, its login returns `422 "Chưa cấu hình đăng nhập …"`; the rest of the app keeps working.

## Environment variables for email and OTP

| Variable | Required | Value |
|---|---|---|
| `SPRING_MAIL_HOST` | to send email | SMTP host, e.g. `smtp.gmail.com`. Unset: the `dev` profile only logs emails; other profiles mark them failed and retry |
| `SPRING_MAIL_PORT` | with SMTP | Usually `587` (STARTTLS) |
| `SPRING_MAIL_USERNAME` / `SPRING_MAIL_PASSWORD` | with SMTP | SMTP login; for Gmail use an App Password. Keep the password out of the repository |
| `EMAIL_FROM` | no | Sender address; defaults to `SPRING_MAIL_USERNAME` |
| `EMAIL_FROM_NAME` | no | Sender display name, default `Unou` |
| `MAIL_SMTP_STARTTLS` / `MAIL_SMTP_AUTH` | no | Default `true` |
| `AUTH_OTP_CHANNELS_CUSTOMER` | no | OTP channels for guest login/registration: `SMS`, `EMAIL` or `SMS,EMAIL` (default `SMS,EMAIL`) |
| `AUTH_OTP_CHANNELS_ADMIN` | no | OTP channels for admin portal login (default `SMS,EMAIL`) |
| `AUTH_OTP_CHANNELS_BUSINESS_SIGNUP` | no | Where business/individual signup codes go (default `EMAIL`) |
| `AUTH_OTP_TTL_SECONDS` | no | OTP lifetime, default `300` |

Email templates (subject and HTML body) live in `sys_notification_template` with `channel = 'EMAIL'`; edit them in the database without redeploying. Sent, retried and failed emails are recorded in `sys_notification` (`channel = 'EMAIL'`, columns `status`, `attempts`, `error`).

## Real-time notifications (SignalR hub)

The backend serves a SignalR hub at `/hubs/notifications` (WebSockets only).

| Variable | Required | Value |
|---|---|---|
| `SIGNALR_BACKPLANE` | when running more than one instance | `local` (default) or `redis`. `redis` fans out through Redis pub/sub on `REDIS_URL` so every instance reaches its own connections. |
| `SIGNALR_ALLOWED_ORIGINS` | no | Comma-separated origin patterns allowed to open the WebSocket, default `*` |

A reverse proxy in front of the app must forward WebSocket upgrades for `/hubs/` and keep idle connections open longer than 30 seconds. For nginx: `proxy_http_version 1.1; proxy_set_header Upgrade $http_upgrade; proxy_set_header Connection "upgrade"; proxy_read_timeout 120s;`.
