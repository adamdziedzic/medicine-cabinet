# PillStack Production Deployment Guide

Step-by-step guide to deploy PillStack on Railway with PostgreSQL. Authentication uses a single owner password — no external email service is required.

**Cost target**: $0/month (Railway free tier: $5 credit/month)

## Prerequisites

- GitHub account (repository with PillStack code)
- Railway account (https://railway.app — sign up with GitHub)
- Railway CLI (`npm i -g @railway/cli`) if deploying from the command line

---

## 1. Generate VAPID Keys (Push Notifications)

VAPID keys are required for web push notifications.

```bash
npx web-push generate-vapid-keys
```

This outputs:
```
Public Key:  BDd3_hVL9fZi...
Private Key: 3KzvKMwJF...
```

Save both keys — set them as Railway variables (`VAPID_PUBLIC_KEY`, `VAPID_PRIVATE_KEY`). The frontend does **not** need an env var: it fetches the public key from `GET /api/push/vapid-key`, which returns JSON `{"publicKey":"..."}`. Keep the same key pair — changing it invalidates all existing push subscriptions.

> **iOS:** Web Push works in Safari 16.4+ only when PillStack is added to the home screen (`display: standalone`) and served over HTTPS. The user must tap **Włącz powiadomienia** while the app is open; the app then registers the subscription with the backend.

---

## 2. Railway Setup

### 2.1 Create a Railway Project

1. Go to https://railway.app/new
2. Click **Deploy from GitHub Repo**
3. Select your PillStack repository
4. Railway will auto-detect the Dockerfile

Or via CLI:
```bash
railway login
railway init --name pillstack
railway add -d postgres
railway add --repo adamdziedzic/medicine-cabinet --branch main
```

### 2.2 Add PostgreSQL Database

1. In your Railway project, click **+ New**
2. Select **Database → PostgreSQL**
3. Railway provisions the database automatically
4. Click on the PostgreSQL service → **Variables** tab
5. Note `DATABASE_URL`, `PGUSER` and `PGPASSWORD` — Railway exposes them as references

### 2.3 Configure Environment Variables

Click on your app service (not the database) → **Variables** tab.

| Variable | Value | Description |
|----------|-------|-------------|
| `DATABASE_URL` | `${{Postgres.DATABASE_URL}}` | Railway PostgreSQL URL, e.g. `postgresql://user:pass@host:5432/db` |
| `DATABASE_JDBC_URL` | _(optional)_ | Full JDBC URL override, e.g. `jdbc:postgresql://host:5432/db` |
| `DATABASE_USERNAME` | `${{Postgres.PGUSER}}` | Railway reference to PostgreSQL user |
| `DATABASE_PASSWORD` | `${{Postgres.PGPASSWORD}}` | Railway reference to PostgreSQL password |
| `SPRING_PROFILES_ACTIVE` | `prod` | Spring profile (also set in the Dockerfile) |
| `PILLSTACK_OWNER_EMAIL` | `yourname@gmail.com` | The only account; created automatically at startup |
| `PILLSTACK_OWNER_PASSWORD` | your passphrase | Password used by `POST /api/auth/login` (stored as BCrypt hash in memory) |
| `PILLSTACK_REMEMBER_ME_KEY` | long random string | Secret used to sign remember-me cookies; changing it logs everyone out |
| `PILLSTACK_COOKIES_SECURE` | `true` (prod) | Adds `Secure` to `JSESSIONID`, `remember-me` and the absolute-login cookie; set `false` only for local HTTP |
| `VAPID_PUBLIC_KEY` | `BDd3_hVL9fZi...` | From step 1 |
| `VAPID_PRIVATE_KEY` | `3KzvKMwJF...` | From step 1 |

> **Note on DATABASE_URL**: Railway provides `postgresql://user:pass@host:port/dbname`.
> Spring Boot needs the JDBC form (`jdbc:postgresql://…`), so `application-prod.yaml` prepends
> `jdbc:` automatically: `${DATABASE_JDBC_URL:jdbc:${DATABASE_URL}}`. If your provider uses
> `postgres://…` (without `ql`) or you want to supply a complete JDBC URL, set the optional
> `DATABASE_JDBC_URL` variable – it takes precedence over `DATABASE_URL`.
>
> **Railway note**: Railway's `${{Postgres.DATABASE_URL}}` embeds credentials in the authority
> (`postgresql://postgres:password@postgres.railway.internal:5432/railway`), which the PostgreSQL
> JDBC driver does not parse. On Railway set `DATABASE_JDBC_URL` to
> `jdbc:postgresql://postgres.railway.internal:5432/railway` and pass credentials separately via
> `DATABASE_USERNAME` / `DATABASE_PASSWORD`.

### 2.4 Build and Start

**Option A — Dockerfile (Recommended)**:
Railway auto-detects the Dockerfile. The multi-stage build compiles the fat JAR with `eclipse-temurin:21-jdk` and runs it on `eclipse-temurin:25-jre`, so no local build or Railway build command is needed. The image already sets `SPRING_PROFILES_ACTIVE=prod`.

**Option B — Nixpacks**:
If you prefer a native build, Railway auto-detects Gradle. In service **Settings** set:

- **Build Command**: `./gradlew build -x test`
- **Start Command**: `java -jar build/libs/medicine-cabinet.jar`

With this approach, Railway builds without Docker. Make sure `SPRING_PROFILES_ACTIVE=prod` is in your env vars.

### 2.5 Generate a Domain

1. In your service settings → **Networking**
2. Click **Generate Domain** to get a `*.up.railway.app` URL
3. Copy this URL (e.g. `https://medicine-cabinet-production.up.railway.app`)

Or via CLI: `railway domain -s <service>`

### 2.6 Deploy

Railway auto-deploys on every push to your main branch. You can also trigger a manual deploy from the Railway dashboard.

---

## 3. Frontend Configuration

No frontend environment variable or rebuild is needed. The frontend fetches the VAPID public key from `GET /api/push/vapid-key`, so just set `VAPID_PUBLIC_KEY` and `VAPID_PRIVATE_KEY` on the backend (step 2.3). Keep the same key pair — changing it invalidates all existing push subscriptions.

---

## 4. Verify Deployment

### 4.1 Health Check

```bash
curl https://your-app.up.railway.app/actuator/health
```

Expected: `{"status":"UP"}`

### 4.2 Test Password Login

1. Open `https://your-app.up.railway.app` in a browser
2. Enter the value of `PILLSTACK_OWNER_PASSWORD`
3. You should be authenticated and see the dashboard
4. A wrong password returns `401` with `{"error":"Nieprawidłowe hasło"}`

> PillStack has exactly one account and no registration. Changing `PILLSTACK_OWNER_EMAIL` renames the existing account instead of creating a new one, so all data is preserved. Changing `PILLSTACK_OWNER_PASSWORD` changes the login password without touching data.

### 4.3 Test Push Notifications

1. On iOS, install PillStack from Safari using **Add to Home Screen**, open it from its icon, and allow notifications. Push does not work for an ordinary Safari tab on iOS.
2. After logging in, enable push notifications. Check that the subscription was saved via browser dev tools if needed.
3. Wait for the next scheduled reminder (09:00 or 21:00 `Europe/Warsaw`). Tapping the notification body should open the matching slot screen.
4. If the OS displays **Weź** / **Pomiń**, test one action and verify the corresponding audit event and stock change. If the buttons are not displayed, that is an iOS/Safari capability limitation; the app cannot force them to appear.
5. Web Push `Urgency: high` requests timely delivery, not top placement in Notification Center. iOS controls notification ordering and may ignore persistent-display options.

---

## 5. Troubleshooting

### Database connection errors

1. Verify `DATABASE_URL` references the Railway PostgreSQL service correctly
2. Check that Flyway migrations ran successfully in logs (look for `Successfully applied X migration`)
3. You can connect directly: `railway connect postgres` (requires Railway CLI)

### Application won't start

1. Check Railway logs for stack traces
2. Common issues:
   - Missing env vars → check all required variables are set
   - Database not ready → Railway should handle ordering, but check PostgreSQL service is running
   - Port conflict → Railway sets `PORT` automatically, `application-prod.yaml` reads it

### Session/authentication issues

1. The `prod` profile uses session-based auth (not JWT)
2. Ensure `SPRING_PROFILES_ACTIVE=prod` is set (the Dockerfile sets this by default)
3. Check that `POST /api/auth/login` is accessible without auth
4. Remember-me cookies are signed with `PILLSTACK_REMEMBER_ME_KEY`; changing it invalidates existing sessions
5. Remember-me renews its 30-day inactivity window on authenticated requests and requires a fresh login after 180 days from the original login

### Push notifications not working

1. Verify VAPID keys are set on the backend
2. Check browser console for service worker registration errors
3. Ensure the app is served over HTTPS (Railway provides this by default)
4. On iOS, add the app to the home screen and enable notifications in the app
5. Inspect scheduled reminder diagnostics in Railway:
   ```sh
   railway logs --since 24h --lines 100 --filter "reminder dispatch totals"
   ```
   Each summary reports `users`, `subscriptions`, `sent`, `failed`, `usersWithoutSubscriptions`, and `failureTypes`; no push endpoints or user IDs are logged.

---

## 6. Cost Summary

| Service | Tier | Monthly Cost | Limits |
|---------|------|-------------|--------|
| Railway | Free (Trial) | $0 ($5 credit) | 500 hours execution, 512 MB RAM, 1 GB disk |
| PostgreSQL (Railway) | Included | $0 (from $5 credit) | Shared instance |
| **Total** | | **$0/month** | |

> **Note**: Railway's free trial provides $5 of credit. A single small app with PostgreSQL
> typically uses ~$2-3/month, well within the free credit. After the trial, the Hobby plan
> is $5/month with $5 of included usage.

---

## 7. Environment Variables Reference

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | Yes | `prod` (set in Dockerfile) | Spring profile |
| `DATABASE_URL` | Yes | — | PostgreSQL URL (auto-prefixed with `jdbc:`) |
| `DATABASE_USERNAME` | No | from URL | Database username |
| `DATABASE_PASSWORD` | No | from URL | Database password |
| `PILLSTACK_OWNER_EMAIL` | Yes | `adam@example.com` (dev only) | The only account allowed to log in |
| `PILLSTACK_OWNER_PASSWORD` | Yes | `dev-only-password` (dev only) | Owner login password |
| `PILLSTACK_REMEMBER_ME_KEY` | Yes | `dev-only-key` (dev only) | Secret signing remember-me and absolute-login cookies |
| `PILLSTACK_COOKIES_SECURE` | No | `true` in prod, `false` in dev | Adds `Secure` and `SameSite=Lax` to session, remember-me and absolute-login cookies |
| `VAPID_PUBLIC_KEY` | No (required for push) | — | Web push VAPID public key |
| `VAPID_PRIVATE_KEY` | No (required for push) | — | Web push VAPID private key |
| `PORT` | No | `8080` | HTTP port (set by Railway) |
