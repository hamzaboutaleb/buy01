# Buy 01

Buy 01 runs its backend as four services: API Gateway, User Service, Product Service, and Discovery Service. Docker Compose keeps the services and MongoDB on a private network. Only the Gateway port is published to the host.

## Run the backend

Requirements: Docker Compose, Make, and OpenSSL. Java is not required on the host.

Create the development RSA key pair with fixed names under `secrets/`:

```bash
make keys
```

Build and start the stack. Compose uses the `secrets/` key files by default.

```bash
make up
```

The key command records the current host UID and GID in the ignored `.env` file. User Service uses those IDs to read the private key, which stays mounted read-only. The `.env` and `secrets/` files are excluded from Git and Docker build contexts.

The public catalog is available at `http://localhost:8080/products`. Register and login through the same Gateway at `http://localhost:8080/auth/register` and `http://localhost:8080/auth/login`.

Stop the services and preserve MongoDB data with:

```bash
make down
```

Only the Gateway is published. MongoDB, Discovery Service, User Service, and Product Service have no host ports and communicate over the internal Compose network. The Gateway listens on localhost by default. Set `GATEWAY_BIND_ADDRESS=0.0.0.0` when the Gateway must accept connections from outside the host.
