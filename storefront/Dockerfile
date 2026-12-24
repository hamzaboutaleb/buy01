# syntax=docker/dockerfile:1.7

FROM node:24-slim AS build

WORKDIR /workspace
COPY storefront/package.json storefront/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY storefront/ ./
RUN npm run build

FROM caddy:2-alpine

COPY storefront/Caddyfile /etc/caddy/Caddyfile
COPY --from=build /workspace/dist/storefront/browser /srv
