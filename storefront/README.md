# Souqna storefront

Run `npm ci` and `npm start` from this directory. The Angular dev server forwards
`/products` and `/auth/**` to the Gateway on port 8080. Restart it after editing
`src/proxy.conf.json`. Use `npm run build` for a production bundle.

## Where code goes

Start with the feature that owns the change. Keep related files together.

```text
src/app/
  app.config.ts      Application providers
  app.routes.ts      URLs and lazy page imports
  core/session/      Session lifetime shared across features
  features/
    auth/
      components/    Shared auth layout and credential fields
      data-access/   AuthService and request/response types
      pages/login/   Form, template and BEM styles
      pages/register/ Account creation and role selection
    catalog/
      data-access/   CatalogService
      pages/catalog/ Product list states and navigation
```

Pages own user interaction, validation, loading states and navigation. Feature
services own HTTP calls and response handling. Keep API types next to the service
that uses them. Components use separate TypeScript, HTML and CSS files.
Use Tailwind utilities inside BEM selectors and keep global defaults in `src/styles.css`.

Features can use core services. Core should never import a feature. When two
features need the same presentation component, move it into `shared/ui/` and
pass data through inputs and outputs.

## Example change

The `/register` page calls `AuthService.register()` and redirects to `/login`
with the registered email. Only sign-in starts a session.

For seller tools, create a separate `features/seller/` using the same pattern.
Keep guards and the bearer interceptor in core when protected routes are added.
The Gateway and backend enforce permissions.
