# Deployment Guide

## Overview

This guide covers deploying the SeatBooking Frontend to various platforms.

## Prerequisites

- Node.js 18 or higher
- npm or yarn
- Git (for CI/CD)
- Build artifacts from `npm run build`

## Local Development

```bash
# Install dependencies
npm install

# Start dev server (http://localhost:5173)
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

## Building for Production

```bash
# Create optimized production build
npm run build

# Output
# dist/
# ├── index.html
# ├── assets/
# │   ├── index-[hash].js
# │   └── index-[hash].css
# └── ...
```

## Deployment Options

### Option 1: Static File Hosting (Recommended)

#### Netlify

```bash
# Install Netlify CLI
npm install -g netlify-cli

# Connect and deploy
netlify login
netlify init
netlify deploy --prod

# Or use GitHub integration
# 1. Push to GitHub
# 2. Connect repo in Netlify dashboard
# 3. Set build command: npm run build
# 4. Set publish directory: dist
```

#### Vercel

```bash
# Install Vercel CLI
npm install -g vercel

# Deploy
vercel

# For production
vercel --prod
```

#### GitHub Pages

```bash
# Add to package.json
"homepage": "https://yourusername.github.io/SeatBooking-Frontend"

# Build and deploy
npm run build
npm install --save-dev gh-pages

# Add to package.json scripts
"predeploy": "npm run build",
"deploy": "gh-pages -d dist"

# Deploy
npm run deploy
```

### Option 2: Docker Deployment

Create `Dockerfile`:

```dockerfile
# Build stage
FROM node:18-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

# Production stage
FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

Create `nginx.conf`:

```nginx
server {
  listen 80;
  location / {
    root /usr/share/nginx/html;
    index index.html index.htm;
    try_files $uri $uri/ /index.html;
  }
}
```

Build and run:

```bash
# Build image
docker build -t seatbooking-frontend .

# Run container
docker run -p 3000:80 seatbooking-frontend
```

### Option 3: Traditional Server Deployment

#### Apache

1. Build the project:

```bash
npm run build
```

2. Copy `dist` folder to web root:

```bash
cp -r dist /var/www/html/seatbooking
```

3. Create `.htaccess` in web root:

```apache
<IfModule mod_rewrite.c>
  RewriteEngine On
  RewriteBase /
  RewriteRule ^index\.html$ - [L]
  RewriteCond %{REQUEST_FILENAME} !-f
  RewriteCond %{REQUEST_FILENAME} !-d
  RewriteRule . /index.html [L]
</IfModule>
```

#### Nginx

1. Build the project
2. Place files in `/var/www/seatbooking`
3. Create nginx config:

```nginx
server {
  listen 80;
  server_name seatbooking.example.com;

  root /var/www/seatbooking;
  index index.html;

  location / {
    try_files $uri $uri/ /index.html;
  }
}
```

## Environment Configuration

Create `.env.production` for production:

```env
VITE_API_BASE_URL=https://api.yourdomain.com/api
```

Build references this automatically:

```bash
VITE_API_BASE_URL=https://api.production.com npm run build
```

## SSL/TLS Certificate

For HTTPS (recommended):

### Let's Encrypt (Free)

```bash
# Using Certbot
sudo certbot certonly --standalone -d yourdomain.com

# Auto-renewal
sudo systemctl enable certbot.timer
```

### nginx with SSL

```nginx
server {
  listen 443 ssl http2;
  server_name seatbooking.example.com;

  ssl_certificate /etc/letsencrypt/live/seatbooking.example.com/fullchain.pem;
  ssl_certificate_key /etc/letsencrypt/live/seatbooking.example.com/privkey.pem;

  root /var/www/seatbooking;
  index index.html;

  location / {
    try_files $uri $uri/ /index.html;
  }
}

# Redirect HTTP to HTTPS
server {
  listen 80;
  server_name seatbooking.example.com;
  return 301 https://$server_name$request_uri;
}
```

## CI/CD Pipeline

### GitHub Actions

Create `.github/workflows/deploy.yml`:

```yaml
name: Deploy

on:
  push:
    branches: [main]

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3

      - name: Setup Node.js
        uses: actions/setup-node@v3
        with:
          node-version: 18

      - name: Install dependencies
        run: npm install

      - name: Build
        run: npm run build

      - name: Deploy to Netlify
        uses: netlify/actions/cli@master
        with:
          args: deploy --prod --dir=dist
        env:
          NETLIFY_AUTH_TOKEN: ${{ secrets.NETLIFY_AUTH_TOKEN }}
          NETLIFY_SITE_ID: ${{ secrets.NETLIFY_SITE_ID }}
```

### GitLab CI

Create `.gitlab-ci.yml`:

```yaml
stages:
  - build
  - deploy

build:
  stage: build
  image: node:18
  script:
    - npm install
    - npm run build
  artifacts:
    paths:
      - dist

deploy:
  stage: deploy
  image: alpine
  script:
    - apk add --no-cache openssh-client
    - mkdir -p ~/.ssh
    - echo "$SSH_PRIVATE_KEY" > ~/.ssh/id_rsa
    - chmod 600 ~/.ssh/id_rsa
    - echo "$SSH_KNOWN_HOSTS" > ~/.ssh/known_hosts
    - scp -r dist/* $DEPLOY_USER@$DEPLOY_HOST:$DEPLOY_PATH
```

## Performance Optimization

### Caching Headers

```nginx
location /assets/ {
  expires 1y;
  add_header Cache-Control "public, immutable";
}

location /index.html {
  expires -1;
  add_header Cache-Control "no-cache, no-store, must-revalidate";
}
```

### Compression

```nginx
gzip on;
gzip_types text/plain text/css text/javascript application/json application/javascript;
gzip_min_length 1000;
```

### CDN Integration

Use Cloudflare, AWS CloudFront, or similar for content delivery.

## Monitoring & Logging

### Error Tracking

```javascript
// Add to App.jsx for production
if (import.meta.env.PROD) {
  // Setup error tracking (Sentry, Rollbar, etc.)
}
```

### Analytics

```javascript
// Add analytics tracking
window.gtag?.("config", "GA_ID");
```

## Rollback Plan

1. Keep previous builds tagged
2. Maintain database backups
3. Document rollback procedures
4. Test rollback process

## Security Checklist

- [ ] HTTPS enabled
- [ ] Secure headers configured
- [ ] CORS properly configured
- [ ] Content Security Policy set
- [ ] Dependencies updated
- [ ] Secrets in environment variables
- [ ] API key rotation
- [ ] Monitoring enabled
- [ ] Backup strategy in place
- [ ] Incident response plan

## Troubleshooting

### Build Fails

```bash
# Clear cache and reinstall
rm -rf node_modules dist
npm install
npm run build
```

### 404 on Route Change

Ensure SPA fallback is configured (server routes all requests to index.html)

### API Connection Issues

Check API URL in environment variables and CORS configuration

### Performance Issues

- Check bundle size: `npm run build -- --analyze`
- Use DevTools Lighthouse
- Review network waterfall
- Check for memory leaks

## Support & Escalation

- Check [Development Guide](./DEVELOPMENT.md)
- Review [README](./README.md)
- Check GitHub issues
- Contact support

---

For more information, see [README](./README.md) and [Development Guide](./DEVELOPMENT.md)
