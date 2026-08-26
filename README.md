# Prism — Cafe POS — Scala restaurant monitoring dashboard reference implementation

**Prism — Cafe POS** is Apache-2.0-licensed and fully open-source: a restaurant monitoring dashboard written in Scala that you can run, modify, and ship commercially without restrictions. A web-based point-of-sale application for a cafe, built with Play (Scala). Grab Prism — Cafe POS from this repo and self-host it, or [remix it on cenius.ai](https://cenius.ai/marketplace/p/prism-cafe-pos?ref=gh&utm_campaign=prism-cafe-pos-scala) — the platform grants full rebrand rights on every change.


[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE) ![Stack](https://img.shields.io/badge/Stack-Scala-3b82f6) [![Built with cenius.ai](https://img.shields.io/badge/Built%20with-cenius.ai-8b5cf6)](https://cenius.ai)

[![Open in cenius.ai](https://img.shields.io/badge/▶%20Open%20%26%20edit%20in-cenius.ai-8b5cf6?style=for-the-badge)](https://cenius.ai/marketplace/p/prism-cafe-pos?ref=gh&utm_campaign=prism-cafe-pos-scala)

> **▶ [Open & edit in cenius.ai](https://cenius.ai/marketplace/p/prism-cafe-pos?ref=gh&utm_campaign=prism-cafe-pos-scala)** — one click to an editable workspace: describe changes in plain English, get an instant preview, one-click deploy and host. Modifications made on the platform come with full rebrand & relicense rights.

_Local clone? See [Quick start](#quick-start) below. cenius.ai is the zero-setup path._

## Demo

![Prism — Cafe POS — restaurant monitoring dashboard](.github/media/poster.png)

![Prism — Cafe POS demo — restaurant monitoring dashboard built with Scala](.github/media/hero_flagship.gif)

▶ **[Video walkthrough](https://cenius.ai/marketplace/p/prism-cafe-pos?ref=gh&utm_campaign=prism-cafe-pos-scala)** — see the app in action on the cenius.ai project page · [MP4 file](.github/media/demo.mp4)

## Screenshots

<img src=".github/media/shot-1.png" width="32%" alt="Prism — Cafe POS monitoring dashboard screenshot 1"/> <img src=".github/media/shot-2.png" width="32%" alt="Prism — Cafe POS monitoring dashboard screenshot 2"/> <img src=".github/media/shot-3.png" width="32%" alt="Prism — Cafe POS monitoring dashboard screenshot 3"/>

## Features

- Place Order
- Kitchen Display
- Order Management
- Menu Management
- User Authentication & Roles
- Responsive UI with Theme Toggle
- Seeded Demo Data
- Real-time Kitchen Updates
- Daily Sales Reporting

## Architecture

No external services required: the entire restaurant monitoring dashboard runs from this Scala repo (113 files). Top-level layout: `app/`, `conf/`, `data/`, `project/`, `public/`. Run `./install.sh` once to install packages and populate demo data — the app is ready to use immediately after. See [`INSTALL.md`](INSTALL.md) for complete setup instructions.

## Quick start

```bash
./install.sh   # installs dependencies + seeds demo data
```

See [`INSTALL.md`](INSTALL.md) for full setup and usage instructions.

## Usage guide

Once the application is running (`sbt run`), open a browser to `http://localhost:9000`. The following describes the main sections of the application.

### Authentication

The login page is available at `/login`. Use a valid staff account (check seeded data or create one via the admin interface if available).

### Cashier Dashboard

Path: `/cashier`

- Select a table from the list.
- Browse menu items by category and add them to the order.
- Review the order and submit it. The order then appears on the kitchen display.

### Kitchen Display

Path: `/kitchen`

- Shows all active orders as tickets.
- Tickets update automatically via WebSocket (`/kitchen/ws`) when new orders are submitted or items are marked as prepared.
- Mark items or entire orders as done.

### Menu Administration

Path: `/admin/menu`

- Manage menu categories (add, edit, delete).
- Manage menu items (name, price, category, availability).

### User Administration

Path: `/admin/users`

- Create, edit, and manage staff accounts.
- Assign roles (e.g., cashier, kitchen, admin).

### Sales Reports

Path: `/reports`

- View aggregated sales reports (example filters may include date range).

### Theme Toggle

A light/dark theme switch is available on all pages. The preference is saved locally via JavaScript (`public/js/theme-toggle.js`).

### RESTful Endpoints (for developers)

While the UI is the primary interface, the following endpoints are used internally and can be called directly for integration:

_Full guide: [`USAGE.md`](USAGE.md)_

## FAQ

### Can I deploy Prism — Cafe POS on my own infrastructure?

It runs entirely on your own machine. Clone, run `./install.sh`, and follow [`INSTALL.md`](INSTALL.md) — the whole stack is in this repo, no external dependencies required.

### What is Prism — Cafe POS built with?

Scala. The full source in this repository is exactly what the app runs. Highlights include responsive UI with Theme Toggle.

### Can non-developers customise Prism — Cafe POS?

Open it on [cenius.ai](https://cenius.ai/marketplace/p/prism-cafe-pos?ref=gh&utm_campaign=prism-cafe-pos-scala) and describe the changes you want in plain English — the platform modifies the app and gives you a new, downloadable build.

### How do I customise Prism — Cafe POS's branding?

Yes. The MIT license lets you remove the original branding and ship under your own name. For a guided approach, [remix it on cenius.ai](https://cenius.ai/marketplace/p/prism-cafe-pos?ref=gh&utm_campaign=prism-cafe-pos-scala): you get a fresh build with full rebrand and relicense rights.

### Does the Prism — Cafe POS license allow commercial use?

Yes. The code is Apache-2.0-licensed — use it, modify it, and ship it commercially. See [LICENSE](LICENSE).

## License & rebranding

Released under the [Apache License 2.0](LICENSE) (© 2026 Cenius AI) — free for personal and commercial use. The Cenius name/logo are trademarks (see NOTICE).

**Need a customized version?** [Remix this app on cenius.ai](https://cenius.ai/marketplace/p/prism-cafe-pos?ref=gh&utm_campaign=prism-cafe-pos-scala) — modifications made on the platform come with **full rebrand & relicense rights** over your derivative.

## Built with cenius.ai

This entire application — code, design, seeded demo data — was generated on **[cenius.ai](https://cenius.ai)** from a plain-English description.

- 🚀 [Build your own app on cenius.ai](https://cenius.ai)
- 🎛️ [Remix Prism — Cafe POS on the marketplace](https://cenius.ai/marketplace/p/prism-cafe-pos?ref=gh&utm_campaign=prism-cafe-pos-scala) — open it in a workspace, prompt for changes, and ship your own version.

More open-source apps: [the Cenius-ai catalog](https://github.com/Cenius-ai) · [showcase index](https://github.com/Cenius-ai/showcase)
