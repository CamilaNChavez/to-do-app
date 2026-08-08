FROM node:22-alpine AS client-builder

WORKDIR /app

COPY package*.json ./

RUN npm ci

COPY . .

RUN npm run build

FROM nginx:1.28.0-alpine3.21

RUN rm -rf /usr/share/nginx/html/*

COPY --from=client-builder /app/build /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
