ARG DOCKER_REGISTRY=docker.io

FROM ${DOCKER_REGISTRY}/node:20-alpine

WORKDIR /app

COPY package*.json ./

RUN npm config set registry https://registry.npmmirror.com && \
    npm ci

COPY . .

RUN npm run build

FROM ${DOCKER_REGISTRY}/nginx:alpine

COPY --from=0 /app/dist /usr/share/nginx/html

COPY nginx.conf /etc/nginx/nginx.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]