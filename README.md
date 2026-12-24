# Buy 01

Buy 01 runs API Gateway, Discovery Service, User Service, Product Service, and Media Service behind an Angular storefront. Docker Compose keeps the services, MongoDB, and MinIO on a private network. Only the storefront and Gateway ports are published to the host.

## Run the application

Requirements: Docker Compose, Make, and OpenSSL. Java and Node.js are not required on the host.

Create the development RSA key pair with fixed names under `secrets/`:

```bash
make keys
```

Build and start the stack. Compose uses the `secrets/` key files by default.

```bash
make up
```

The key command records the current host UID and GID in the ignored `.env` file. User Service uses those IDs to read the private key, which stays mounted read-only. The `.env` and `secrets/` files are excluded from Git and Docker build contexts.

Open `https://localhost`. `http://localhost` redirects there. Caddy serves the storefront, encrypts the traffic, and forwards API calls to the Gateway.

The local certificate comes from Caddy's own authority, so the browser shows a warning on the first visit. Accept it, or save the authority's certificate and import it in the browser:

```bash
docker compose cp storefront:/data/caddy/pki/authorities/local/root.crt buy01-root.crt
```

For a public server, point the domain at it, open ports 80 and 443, and start the stack with the domain. Caddy then gets and renews a Let's Encrypt certificate:

```bash
SITE_ADDRESS=shop.example.com WEB_BIND_ADDRESS=0.0.0.0 make up
```

If port 80 or 443 is taken, set `HTTP_PORT` and `HTTPS_PORT`, then open `https://localhost:<HTTPS_PORT>`. The HTTP redirect works only with the default ports.

API tools can also use the Gateway directly over HTTP on this machine. The public catalog is available at `http://localhost:8080/products`. Register and login through the same Gateway at `http://localhost:8080/auth/register` and `http://localhost:8080/auth/login`.

Registration requires a name of up to 100 characters, an email, a password, and a role of `CLIENT` or `SELLER`:

```bash
curl -X POST -H 'Content-Type: application/json' \
  -d '{"name":"Amina Alaoui","email":"amina@example.com","password":"change-me-please","role":"SELLER"}' \
  http://localhost:8080/auth/register
```

Stop the services and preserve MongoDB and MinIO data with:

```bash
make down
```

Format new and changed Java files before committing (needs Java 21 or later on the host):

```bash
make format
```

The Gateway port uses plain HTTP and listens on localhost only. Keep it that way on a public server, so that passwords and tokens always travel over HTTPS.

Browsers may call the Gateway only from the websites listed in `CORS_ALLOWED_ORIGINS`, separated by commas. The default is the Angular development server, `http://localhost:4200`.

## Products

Anyone can read `GET /products/{id}` and `GET /products?page=0&size=20`. Pages start at zero and default to 20 items. The maximum size is 100. The response is an array ordered newest first, with product ID breaking ties. Check the `X-Has-Next` response header before requesting another page.

Use `GET /me/products` to list the signed-in seller's products with the same pagination and ordering. The gateway derives the seller ID from the bearer token. Missing or invalid credentials return `401`, client accounts receive `403`, and a seller with no products receives `200` with `[]`.

```bash
curl -i -H "Authorization: Bearer $SELLER_TOKEN" 'http://localhost:8080/me/products?page=0&size=20'
```

Sellers can create products with `POST /products`, replace them with `PUT /products/{id}` and delete them with `DELETE /products/{id}`. Send the seller's bearer token. Only the owner can edit or delete a product. Missing and unowned products return `404`.

```json
{"name":"Ceramic vase","description":"Hand painted in Safi","price":240.50,"quantity":5,"imageUrls":[]}
```

Prices are in MAD with up to two decimal places. `quantity` is the required stock count, zero or more. Products saved before stock tracking report `0`. Supply up to eight distinct relative URLs returned by Media Service for images owned by this seller. Omitting `imageUrls` on replacement clears the image list.

## Profile

Use the access token from login as `TOKEN`. Both roles can read their profile and change their name and email. A successful request returns `id`, `name`, `email`, `role`, and `avatarUrl`. The name is null for accounts created before names were collected. The avatar URL is null until the first upload.

```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/me

curl -X PUT -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Amina Alaoui","email":"new@example.com"}' http://localhost:8080/me
```

Send only the fields to change; the others keep their value. A blank name, an invalid email, or a request with neither returns `400`. An email used by another account returns `409`. Use the updated email for subsequent logins.

Sellers can replace their avatar with a separate multipart request. The User Service checks the account role and forwards the image to Media Service. Client accounts receive `403`. Replacing an avatar keeps the previous image available at its original URL until the owner deletes it.

```bash
curl -X PUT -H "Authorization: Bearer $TOKEN" \
  -F 'avatar=@photo.jpg;type=image/jpeg' http://localhost:8080/me
```

Sellers can remove their profile photo with `DELETE /me/avatar`. The response is `200` with the updated profile and a null `avatarUrl`, even if no photo was set. The image stays accessible at its original public URL so existing product references still work.

Both roles can delete their account with `DELETE /me`, which returns `204`. This cannot be undone. A seller's products and images are deleted first. If that fails, the response is `503`, the account is kept, and the request can be repeated. An access token issued before deletion stays valid until it expires, at most 15 minutes later.

## Images

`make up` creates `secrets/media-password` on first use. Media Service registers with Eureka on port 8083 and creates the private `buy01-images` bucket in MinIO. MongoDB stores the generated ID, seller ID, content type, and upload time. The local Compose setup shares MinIO administrator credentials with Media Service. For deployment, provision a dedicated bucket and limited credentials.

Set `SELLER_TOKEN` to the access token from a seller login. Upload one JPEG or PNG using the multipart field `file`. The service checks the filename, declared MIME type, file signature, and decoded image. The limits are 2 MiB (2,097,152 bytes) and 16 million pixels.

```bash
curl -i -H "Authorization: Bearer $SELLER_TOKEN" \
  -F 'file=@photo.jpg;type=image/jpeg' http://localhost:8080/media/images
```

The response is `201 Created` with an `id` and a relative `url`. Set `IMAGE_ID` to the returned ID for the following commands.

```bash
curl -o downloaded.jpg "http://localhost:8080/media/images/$IMAGE_ID"
curl -i -X DELETE -H "Authorization: Bearer $SELLER_TOKEN" \
  "http://localhost:8080/media/images/$IMAGE_ID"
```

Use `GET /me/images?page=0&size=20` to list the signed-in seller's images, newest first, including profile photos. Pagination works as in `GET /me/products`. Images uploaded before upload times were recorded come last.

Downloads are public and support ETag revalidation. Cached copies can remain visible for five minutes after deletion. Successful deletion returns `204`. An image still used by a product or as the profile photo returns `409` and is kept. If Product Service or User Service cannot be reached to check, deletion returns `503` and the image is kept. Invalid images return `400`, missing credentials on writes return `401`, and client writes return `403`. Missing images and attempts to delete another seller's image return `404`.
