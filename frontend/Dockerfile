# Multi-stage: build Angular -> servir con nginx

# ---- Stage 1: build ----
FROM node:20-alpine AS build
WORKDIR /app
COPY package.json ./
RUN npm install --no-audit --no-fund
COPY . .
RUN npm run build:prod

# ---- Stage 2: runtime ----
FROM nginx:alpine
COPY --from=build /app/dist/sistema-leaflet-frontend /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]