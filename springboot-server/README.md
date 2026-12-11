# RAG setup

The RAG endpoints use a local Ollama instance. Start Ollama and download the
configured models:

```powershell
ollama pull nomic-embed-text
ollama pull llama3.2
```

Set the database password and a base64-encoded JWT signing key in the
environment before starting Spring Boot:

```powershell
$env:DB_PASSWORD = "your-postgres-password"
$env:JWT_SECRET = "your-base64-encoded-secret"
mvn spring-boot:run
```

`JWT_SECRET` must decode to at least 32 bytes for HS256. Configure `DATABASE_URL`,
`DB_USERNAME`, `RAG_OLLAMA_URL`, `RAG_EMBEDDING_MODEL`, and `RAG_CHAT_MODEL` when
using non-default values.

The API is `POST /api/rag/index` to index the current car listings and rental
policies, and `POST /api/rag/query` with a JSON body such as
`{"question":"Which electric cars are available?"}` to retrieve an answer and
its source references. The query endpoint is public and the indexing endpoint
requires authentication.
