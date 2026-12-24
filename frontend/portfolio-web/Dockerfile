# ---------- Stage 1: build the Angular app ----------
FROM node:lts-alpine AS build
WORKDIR /app

# Install dependencies first (cached until package-lock.json changes)
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund

COPY . .
RUN npx ng build

# ---------- Stage 2: serve it with Nginx ----------
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/portfolio-web/browser /usr/share/nginx/html
EXPOSE 80
