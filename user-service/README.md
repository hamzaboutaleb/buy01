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
