FROM node:22-alpine AS server-builder

WORKDIR /app

COPY package*.json .

# Installiere die Abhängigkeiten über das install-Skript im Root-Ordner
RUN npm install

# Kopiere den Quellcode der jeweiligen Apps
COPY . .

# Baue den Server
RUN npm run build


# Finales Image
FROM node:22-alpine

# Arbeitsverzeichnis im Container
WORKDIR /app

# Kopiere die gebauten Apps vom Server-Builder
COPY --from=server-builder app/build ./build

# Setze Umgebungsvariablen
ENV HOST=0.0.0.0

# Applikation lauscht auf Port 8081
EXPOSE 8081

# Startbefehl
CMD ["node", "build/start.js"]
