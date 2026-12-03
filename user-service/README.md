# User Service

User Service stores accounts in MongoDB and signs access tokens using the RSA private key. The API Gateway verifies access tokens using the matching public key. For `GET /me`, User Service uses the `X-User-Id` header set by the Gateway.

For the full backend startup instructions and key setup, see the [project README](../README.md). Compose mounts the key files read-only and keeps User Service on the private backend network, where clients cannot send requests directly.
