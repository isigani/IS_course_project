FROM node:22-alpine AS build
WORKDIR /src
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
RUN npm run build

FROM nginxinc/nginx-unprivileged:1.27-alpine
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /src/dist /usr/share/nginx/html
ENV CORE_UPSTREAM=http://core-tunnel:19080 \
    PAYMENT_UPSTREAM=http://payment:19081 \
    RATING_UPSTREAM=http://rating:19082 \
    NOTIFY_UPSTREAM=http://notify:19083
EXPOSE 8080
