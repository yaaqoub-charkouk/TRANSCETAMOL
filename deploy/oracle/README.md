# Oracle deployment

App: https://transcetamol.akharkho.duckdns.org
Identity provider: https://auth.transcetamol.akharkho.duckdns.org

Every push to `main` builds eight ARM64 images on GitHub Actions and deploys them over SSH after all builds pass. The Deploy Oracle workflow can also be run manually on main. Builds consume the repository owner's GitHub Actions allowance. Deployment is serialized; the existing stack stays running during builds. Startup failure attempts to restore previous application images. Database schema changes are not automatically reversible; take a database backup before migrations.

The server uses `/home/ubuntu/transcetamol`. `.env` holds generated database and service credentials and the configured email provider; it is outside Git and releases. GitHub stores only a dedicated restricted deployment key and pinned server host key as `ORACLE_DEPLOY_KEY` and `ORACLE_KNOWN_HOSTS`. The supplied personal SSH key is never uploaded to GitHub. The restricted key can only invoke `bin/receive-deploy`; that script must be updated manually if changed here.

The production Compose override keeps all database and service ports off the host. Existing Caddy discovers the app through Docker labels on `caddy_caddy_net`. PostgreSQL volumes and uploaded files survive deployments. Realm import adapts URLs for a fresh installation; Keycloak does not overwrite an existing realm on restart, so subsequent realm changes require an explicit migration.

Only services enabled in the original Compose file are deployed. Unimplemented appointment/administration services are not enabled. Optional SMS and AI providers require separate configuration. The 1-CPU, 6-GB host is suitable for a small test deployment, not a high-traffic healthcare production service.

Inspect:

```sh
cd /home/ubuntu/transcetamol/current
export DEPLOY_SHA=$(cat /home/ubuntu/transcetamol/deployed-sha)
docker compose --env-file /home/ubuntu/transcetamol/.env -f docker-compose.yml -f deploy/oracle/compose.production.yml ps
docker compose --env-file /home/ubuntu/transcetamol/.env -f docker-compose.yml -f deploy/oracle/compose.production.yml logs --tail 100
```

Because `current` is a symlink, use absolute paths for the environment file in scripts (`/home/ubuntu/transcetamol/.env`). Do not run `docker compose down -v`: it deletes persistent data. Back up all `transcetamol_*` volumes before database migrations. The current and previous release and image tags are retained; older app releases are removed after a successful deployment. Other projects' images and volumes are untouched.
