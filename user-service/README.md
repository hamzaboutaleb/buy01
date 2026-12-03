# Run User Service locally

Start MongoDB from the project root with `docker compose up -d --wait mongodb`. In a separate terminal, start Discovery Service from the project root with `cd discovery-service && ./mvnw spring-boot:run`.

The following commands create an RSA key pair outside the checkout and start User Service with those keys.

```bash
key_dir=$(mktemp -d)
(umask 077; openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out "$key_dir/user-private.pem")
openssl pkey -in "$key_dir/user-private.pem" -pubout -out "$key_dir/user-public.pem"

cd user-service
JWT_PRIVATE_KEY_LOCATION="file:$key_dir/user-private.pem" \
JWT_PUBLIC_KEY_LOCATION="file:$key_dir/user-public.pem" \
./mvnw spring-boot:run
```

User Service signs tokens with the private key. Services that verify tokens need only the public key. Keep the private key out of source control and use a protected key source in deployed environments. Reuse the same development key pair across restarts if existing development tokens should remain valid.

Start the API Gateway with the same public key so it can validate access tokens before routing protected requests.

```bash
cd api-gateway
JWT_PUBLIC_KEY_LOCATION="file:$key_dir/user-public.pem" \
./mvnw spring-boot:run
```

For authenticated requests, the Gateway removes any incoming `X-User-Id` and `X-Role` headers and sets them from the validated token. Keep User Service and other downstream services on a private network so clients cannot bypass the Gateway and forge these headers.
