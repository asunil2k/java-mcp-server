## Quick start (Docker Compose)

```bash
cp .env.example .env
docker-compose up --build
```

Server available at http://localhost:4000

## Build & Run locally

```bash
mvn clean package -DskipTests
java -jar target/mcp-server-0.1.0.jar
```

## RPC examples

Call API tool:

```bash
curl -X POST http://localhost:4000/rpc \
 -H "Authorization: Bearer demo-key-123" \
 -H "Content-Type: application/json" \
 -d '{"tool":"call_api","input":{"url":"https://api.github.com"}}'
```

Call db_query tool (SELECT only):

```bash

curl -X POST http://localhost:4000/rpc \
 -H "Authorization: Bearer demo-key-123" \
 -H "Content-Type: application/json" \
 -d '{"tool":"db_query","input":{"sql":"SELECT * FROM userinfo WHERE userid=?","params":[1]}}'
```