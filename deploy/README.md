# Deploying the portfolio to AWS

One EC2 server runs the whole site with Docker Compose:

```
Internet ──▶ caddy (HTTPS, free Let's Encrypt certificates, ports 80/443)
               └─▶ web (Nginx: Angular app, /api proxy)
                     └─▶ api (Spring Boot)
                           └─▶ postgres (data in a Docker volume + daily backups)
```

Only Caddy is reachable from the internet. Total time: about an hour the first time.

**Cost (check current AWS pricing):** a 2 GB server (`t4g.small`) is roughly $12–15/month after any new-account
credits, plus ~$1/month for storage and the domain (~$10–15/year).

---

## 1. Buy a domain

Any registrar works: **Cloudflare Registrar** (sells at cost), **Namecheap**, or **AWS Route 53**.
Pick something like `dipakhiwarkar.dev`. You'll point it at the server in step 4.

## 2. Create and secure the AWS account

1. Sign up at <https://aws.amazon.com> (card and phone verification).
2. **Turn on MFA for the root user**: account menu → *Security credentials* → *Assign MFA device*.
3. **Create a budget alert** so you're never surprised: *Billing and Cost Management* → *Budgets* →
   *Create budget* → *Monthly cost budget* → e.g. $15, alert to your email.
4. Choose the region closest to your visitors (top-right menu), e.g. **Asia Pacific (Mumbai) ap-south-1**.

## 3. Launch the server (EC2)

*EC2* → *Launch instance*:

| Setting | Value |
|---|---|
| Name | `portfolio` |
| AMI | **Ubuntu Server 24.04 LTS**, architecture **64-bit (Arm)** |
| Instance type | **t4g.small** (2 GB RAM; Java + PostgreSQL need more than the 1 GB "micro" sizes) |
| Key pair | *Create new key pair* → `portfolio-key`, type ED25519, `.pem` → keep the file safe |
| Network settings → *Edit* | Create security group `portfolio-sg` with these inbound rules: |
| | **SSH (22)** – Source: **My IP** (never "Anywhere") |
| | **HTTP (80)** – Source: Anywhere (needed for certificates and the HTTPS redirect) |
| | **HTTPS (443)** – Source: Anywhere |
| | **Custom UDP 443** – Source: Anywhere (HTTP/3, optional) |
| Storage | **20 GiB gp3** |

Then give it a fixed address: *EC2* → *Elastic IPs* → *Allocate Elastic IP address* → select it →
*Actions* → *Associate* → choose the `portfolio` instance. Note the IP (e.g. `13.233.10.5`).

> An Elastic IP is free while attached to a running instance; release it if you delete the server.

## 4. Point the domain at the server

At your registrar's DNS settings, add:

| Type | Name | Value |
|---|---|---|
| A | `@` (the domain itself) | your Elastic IP |
| A | `www` | your Elastic IP |

Check it from your Mac (can take a few minutes):

```bash
dig +short yourdomain.dev
```

It must print your Elastic IP before continuing; Caddy needs it to get the HTTPS certificate.

## 5. Prepare the server

From your Mac (replace the IP):

```bash
chmod 400 ~/Downloads/portfolio-key.pem
ssh -i ~/Downloads/portfolio-key.pem ubuntu@13.233.10.5
```

On the server:

```bash
# 2 GB swap: building the Java and Angular images needs extra memory on a small server
sudo fallocate -l 2G /swapfile && sudo chmod 600 /swapfile && sudo mkswap /swapfile && sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab

# Automatic security updates
sudo apt-get update && sudo apt-get install -y unattended-upgrades

# Docker, from Docker's official repository
sudo apt-get install -y ca-certificates curl git
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo "$VERSION_CODENAME") stable" \
  | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null
sudo apt-get update && sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
sudo usermod -aG docker ubuntu
exit
```

Log in again (so the `docker` group applies), then get the code:

```bash
git clone https://github.com/java-by-dipak-patil/developer-portfolio.git
cd developer-portfolio/deploy
```

## 6. Configure secrets

```bash
cp .env.example .env
chmod 600 .env
openssl rand -base64 32   # run 2x: one for DB_PASSWORD, one for JWT_SECRET (or use rand -base64 48)
nano .env
```

Fill in `DOMAIN` (no `https://`, no `www`), `ACME_EMAIL`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_PASSWORD`
(12+ characters, **different from your laptop's**). Save with Ctrl+O, Enter, Ctrl+X.

## 7. Start the site

```bash
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
```

The first build takes ~10 minutes on a small server. Watch progress:

```bash
docker compose -f docker-compose.prod.yml --env-file .env ps
docker compose -f docker-compose.prod.yml --env-file .env logs -f caddy   # Ctrl+C to stop following
```

When `caddy` logs `certificate obtained successfully`, open **https://yourdomain.dev**. 🎉
Then **https://yourdomain.dev/admin** → log in with `admin` and your server `ADMIN_PASSWORD`.

## 8. Move your content to the server

Your real content lives in your laptop's database. Copy it over (the server's database is replaced):

```bash
# On your Mac: dump the local database
docker exec portfolio-postgres pg_dump -U portfolio_user --clean --if-exists portfolio_db | gzip > portfolio-local.sql.gz
scp -i ~/Downloads/portfolio-key.pem portfolio-local.sql.gz ubuntu@13.233.10.5:~/developer-portfolio/deploy/
```

```bash
# On the server, in ~/developer-portfolio/deploy
docker compose -f docker-compose.prod.yml --env-file .env stop api
gunzip -c portfolio-local.sql.gz | docker compose -f docker-compose.prod.yml --env-file .env exec -T postgres psql -q -U portfolio_user -d portfolio_db
docker compose -f docker-compose.prod.yml --env-file .env start api
rm portfolio-local.sql.gz
```

> This also copies your **laptop's admin account**, so on the server you then log in with your laptop's
> admin password. Alternatively skip this step and add content through the admin pages (or run the
> "My Portfolio Data" Postman collection with `baseUrl` = `https://yourdomain.dev`).

## 9. Daily backups

```bash
crontab -e
```

Add this line (backup every night at 03:00, keeps 14 days):

```
0 3 * * * /home/ubuntu/developer-portfolio/deploy/backup.sh >> /home/ubuntu/backup.log 2>&1
```

Backups stay on the server, so also copy one to your Mac now and then:

```bash
scp -i ~/Downloads/portfolio-key.pem "ubuntu@13.233.10.5:~/developer-portfolio/deploy/backups/*.sql.gz" ~/portfolio-backups/
```

**Restore** a backup (replaces the current data):

```bash
gunzip -c backups/portfolio-YYYY-MM-DD_HHMM.sql.gz | docker compose -f docker-compose.prod.yml --env-file .env exec -T postgres psql -q -U portfolio_user -d portfolio_db
```

## 10. Deploy updates

After merging changes into `main` on GitHub:

```bash
ssh -i ~/Downloads/portfolio-key.pem ubuntu@13.233.10.5
cd developer-portfolio/deploy && ./deploy.sh
```

Only changed images are rebuilt; the database and certificates are untouched.

---

## Troubleshooting

| Symptom | Check |
|---|---|
| Browser can't reach the site | Security group allows 80 and 443 from Anywhere; Elastic IP is associated |
| Caddy logs certificate errors | `dig +short yourdomain.dev` must show the Elastic IP; port 80 must be open; wait for DNS |
| Site shows "Couldn't load …" | `docker compose -f docker-compose.prod.yml --env-file .env logs api` |
| Build killed / out of memory | Swap is on (`free -h`); build one image at a time: `... build api`, then `... build web` |
| Can't SSH any more | Your home IP changed: update the SSH rule in `portfolio-sg` to *My IP* again |
| Forgot the server admin password | Changing `ADMIN_PASSWORD` doesn't update an existing account; ask for a reset procedure |

## Security checklist

- [ ] Root account has MFA; budget alert set
- [ ] SSH open to **My IP** only; key file kept private
- [ ] `.env` is `chmod 600` and never committed
- [ ] Server admin password differs from the laptop one
- [ ] Daily backup cron in place, and a recent backup copied off the server
