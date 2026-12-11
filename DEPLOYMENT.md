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
