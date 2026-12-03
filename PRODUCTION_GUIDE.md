# PillStack Production Deployment Guide

Step-by-step guide to deploy PillStack on Railway with PostgreSQL and SendGrid.

**Cost target**: $0/month (Railway free tier: $5 credit/month, SendGrid free: 100 emails/day)

## Prerequisites

- GitHub account (repository with PillStack code)
- Railway account (https://railway.app — sign up with GitHub)
- SendGrid account (https://sendgrid.com — free tier)

---

## 1. SendGrid Setup

### 1.1 Create a SendGrid Account

1. Go to https://signup.sendgrid.com/
2. Sign up for a free account (100 emails/day)
3. Complete email verification

### 1.2 Verify a Sender Identity

SendGrid requires sender verification before you can send emails.

**Single Sender Verification** (quickest for personal projects):

1. Go to **Settings → Sender Authentication → Single Sender Verification**
2. Click **Create a Sender**
3. Fill in:
   - **From Name**: `PillStack`
   - **From Email**: your personal email (e.g., `yourname@gmail.com`)
   - **Reply To**: same email
   - **Company Address**: your address (required by CAN-SPAM)
4. Click **Create**
5. Check your inbox and click the verification link

### 1.3 Create an API Key

1. Go to **Settings → API Keys**
2. Click **Create API Key**
3. Name it `pillstack-production`
4. Select **Restricted Access**:
   - **Mail Send → Mail Send**: Full Access
   - Everything else: No Access
5. Click **Create & View**
6. **Copy the API key immediately** — you won't be able to see it again
7. Save it securely (you'll need it for Railway env vars)

---

## 2. Generate VAPID Keys (Push Notifications)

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

## 3. Railway Setup

### 3.1 Create a Railway Project

1. Go to https://railway.app/new
2. Click **Deploy from GitHub Repo**
3. Select your PillStack repository
4. Railway will auto-detect the Dockerfile

### 3.2 Add PostgreSQL Database

1. In your Railway project, click **+ New**
2. Select **Database → PostgreSQL**
3. Railway provisions the database automatically
4. Click on the PostgreSQL service → **Variables** tab
5. Note the `DATABASE_URL` — Railway makes this available automatically

### 3.3 Configure Environment Variables

Click on your app service (not the database) → **Variables** tab.

Add the following variables:

| Variable | Value | Description |
|----------|-------|-------------|
| `DATABASE_URL` | `${{Postgres.DATABASE_URL}}` | Railway PostgreSQL URL, e.g. `postgresql://user:pass@host:5432/db` |
| `DATABASE_JDBC_URL` | _(optional)_ | Full JDBC URL override, e.g. `jdbc:postgresql://host:5432/db` |
| `DATABASE_USERNAME` | `${{Postgres.PGUSER}}` | Railway reference to PostgreSQL user |
| `DATABASE_PASSWORD` | `${{Postgres.PGPASSWORD}}` | Railway reference to PostgreSQL password |
| `PILLSTACK_BASE_URL` | `https://your-app.up.railway.app` | Your Railway public URL |
| `PILLSTACK_OWNER_EMAIL` | `yourname@gmail.com` | The only account allowed to log in; created automatically at startup |
| `PILLSTACK_REMEMBER_ME_KEY` | long random string | Secret used to sign the 30-day remember-me cookie; changing it logs everyone out |
| `PILLSTACK_COOKIES_SECURE` | `true` (prod) | Adds `Secure` to `JSESSIONID` and `remember-me`; set `false` only for local HTTP |
| `SENDGRID_API_KEY` | `SG.xxxxx...` | From SendGrid step 1.3 |
| `SENDGRID_FROM_EMAIL` | `yourname@gmail.com` | Verified sender email from step 1.2 |
| `VAPID_PUBLIC_KEY` | `BDd3_hVL9fZi...` | From step 2 |
| `VAPID_PRIVATE_KEY` | `3KzvKMwJF...` | From step 2 |

> **Note on DATABASE_URL**: Railway provides `postgresql://user:pass@host:port/dbname`.
> Spring Boot needs the JDBC form (`jdbc:postgresql://…`), so `application-prod.yaml` prepends
> `jdbc:` automatically: `${DATABASE_JDBC_URL:jdbc:${DATABASE_URL}}`. If your provider uses
> `postgres://…` (without `ql`) or you want to supply a complete JDBC URL, set the optional
> `DATABASE_JDBC_URL` variable – it takes precedence over `DATABASE_URL`.

### 3.4 Configure Build Command

Railway needs to build the fat JAR before Docker builds the image. In your Railway service settings:

**Option A — Nixpacks (Recommended)**:
Railway auto-detects Gradle. Set these in service **Settings**:

- **Build Command**: `./gradlew build -x test`
- **Start Command**: `java -jar build/libs/medicine-cabinet.jar`

With this approach, Railway builds natively without Docker. Make sure `SPRING_PROFILES_ACTIVE=prod` is in your env vars.

**Option B — Dockerfile**:
If using the Dockerfile, you need to pre-build the JAR. Update the Dockerfile to a multi-stage build, or use Railway's build command:

- **Build Command**: `./gradlew build -x test`

The existing Dockerfile uses `eclipse-temurin:25-jre`, copies `build/libs/medicine-cabinet.jar` and sets `SPRING_PROFILES_ACTIVE=prod`.

### 3.5 Generate a Domain

1. In your service settings → **Networking**
2. Click **Generate Domain** to get a `*.up.railway.app` URL
3. Copy this URL
4. Update the `PILLSTACK_BASE_URL` variable to match (e.g., `https://pillstack-production.up.railway.app`)

### 3.6 Deploy

Railway auto-deploys on every push to your main branch. You can also trigger a manual deploy from the Railway dashboard.

---

## 4. Frontend Configuration

The frontend needs the VAPID public key for push notification subscriptions.

In `frontend/.env.production` (or as a Railway build-time env var):

```
VITE_VAPID_PUBLIC_KEY=BDd3_hVL9fZi...
```

This must match the `VAPID_PUBLIC_KEY` you set on Railway.

---

## 5. Verify Deployment

### 5.1 Health Check

```bash
curl https://your-app.up.railway.app/actuator/health
```

Expected: `{"status":"UP"}`

### 5.2 Test Magic Link Login

1. Open `https://your-app.up.railway.app` in a browser
2. Enter the address from `PILLSTACK_OWNER_EMAIL`
3. Click login
4. Check your inbox for the PillStack login email
5. Click the "ZALOGUJ SIĘ" button
6. You should be authenticated and see the dashboard

> PillStack has exactly one account and no registration. Other addresses receive the same generic confirmation but no email. Changing `PILLSTACK_OWNER_EMAIL` renames the existing account instead of creating a new one, so all data is preserved.

### 5.3 Test Push Notifications

1. After logging in, allow push notification permission when prompted
2. Wait for the next scheduled reminder (08:00 or 20:00 `Europe/Warsaw`)
3. Or check the push subscription was saved via browser dev tools

---

## 6. Troubleshooting

### Emails not sending

1. Check Railway logs for SendGrid errors
2. Verify `SENDGRID_API_KEY` is correct (starts with `SG.`)
3. Verify `SENDGRID_FROM_EMAIL` matches a verified sender in SendGrid
4. Check SendGrid dashboard → **Activity** for delivery status
5. Check spam folder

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
3. Check that `/api/auth/login` and `/api/auth/verify` are accessible without auth

### Push notifications not working

1. Verify VAPID keys match between backend env vars and frontend config
2. Check browser console for service worker registration errors
3. Ensure the app is served over HTTPS (Railway provides this by default)

---

## 7. Cost Summary

| Service | Tier | Monthly Cost | Limits |
|---------|------|-------------|--------|
| Railway | Free (Trial) | $0 ($5 credit) | 500 hours execution, 512 MB RAM, 1 GB disk |
| PostgreSQL (Railway) | Included | $0 (from $5 credit) | Shared instance |
| SendGrid | Free | $0 | 100 emails/day |
| **Total** | | **$0/month** | |

> **Note**: Railway's free trial provides $5 of credit. A single small app with PostgreSQL
> typically uses ~$2-3/month, well within the free credit. After the trial, the Hobby plan
> is $5/month with $5 of included usage.

---

## 8. Environment Variables Reference

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | Yes | `prod` (set in Dockerfile) | Spring profile |
| `DATABASE_URL` | Yes | — | PostgreSQL JDBC URL |
| `DATABASE_USERNAME` | No | from URL | Database username |
| `DATABASE_PASSWORD` | No | from URL | Database password |
| `PILLSTACK_BASE_URL` | Yes | — | Public URL of the app |
| `PILLSTACK_OWNER_EMAIL` | Yes | `adam@example.com` (dev only) | The only account allowed to log in |
| `PILLSTACK_REMEMBER_ME_KEY` | Yes | `dev-only-key` (dev only) | Secret signing the 30-day remember-me cookie |
| `PILLSTACK_COOKIES_SECURE` | No | `true` in prod, `false` in dev | Adds `Secure` and `SameSite=Lax` to session and remember-me cookies |
| `SENDGRID_API_KEY` | Yes | — | SendGrid API key |
| `SENDGRID_FROM_EMAIL` | Yes | — | Verified sender email |
| `VAPID_PUBLIC_KEY` | No | — | Web push VAPID public key |
| `VAPID_PRIVATE_KEY` | No | — | Web push VAPID private key |
| `PORT` | No | `8080` | HTTP port (set by Railway) |
