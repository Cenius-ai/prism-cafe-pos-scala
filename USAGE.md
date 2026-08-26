# Prism — Usage Guide

Once the application is running (`sbt run`), open a browser to `http://localhost:9000`. The following describes the main sections of the application.

## Authentication

The login page is available at `/login`. Use a valid staff account (check seeded data or create one via the admin interface if available).

## Cashier Dashboard

Path: `/cashier`

- Select a table from the list.
- Browse menu items by category and add them to the order.
- Review the order and submit it. The order then appears on the kitchen display.

## Kitchen Display

Path: `/kitchen`

- Shows all active orders as tickets.
- Tickets update automatically via WebSocket (`/kitchen/ws`) when new orders are submitted or items are marked as prepared.
- Mark items or entire orders as done.

## Menu Administration

Path: `/admin/menu`

- Manage menu categories (add, edit, delete).
- Manage menu items (name, price, category, availability).

## User Administration

Path: `/admin/users`

- Create, edit, and manage staff accounts.
- Assign roles (e.g., cashier, kitchen, admin).

## Sales Reports

Path: `/reports`

- View aggregated sales reports (example filters may include date range).

## Theme Toggle

A light/dark theme switch is available on all pages. The preference is saved locally via JavaScript (`public/js/theme-toggle.js`).

## RESTful Endpoints (for developers)

While the UI is the primary interface, the following endpoints are used internally and can be called directly for integration:

- `POST /login` – authenticate and retrieve a session.
- `GET /kitchen/ws` – WebSocket endpoint for live kitchen updates.
- `POST /orders` – submit a new order.
- `GET /api/menu` – get menu data (used by cashier UI).

Refer to `conf/routes` for the complete list of routes.