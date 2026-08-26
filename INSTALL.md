# Prism — Installation Guide

## 1. Prerequisites

- **JDK** 8 or later (the project is built with Scala and the Play Framework)
- **sbt** (Scala Build Tool) – download from [scala-sbt.org](https://www.scala-sbt.org/)

## 2. Get the Code

Clone the repository:

```bash
git clone <repository-url>
cd prism-cafe-pos
```

## 3. Install Dependencies

Compile the project to fetch all dependencies:

```bash
sbt compile
```

## 4. Database Setup

The application uses an H2 file‑based database stored in the `data/` directory. The database schema is managed by Play Evolutions and will be automatically applied the first time the application starts. No manual database setup is required.

## 5. Run the Development Server

Start the application in development mode:

```bash
sbt run
```

The server will be available at `http://localhost:9000`.

## 6. Production Build

A production build command is not specified in the project configuration. To create a deployable artifact, you may explore `sbt stage` or `sbt dist` after consulting the Play documentation for your version.

## 7. Troubleshooting

- **Port already in use:** Stop any other process on port 9000 or change the port in `conf/application.conf` (`play.server.http.port`).
- **sbt memory errors:** Increase the heap space by setting `export SBT_OPTS="-Xmx2G"`.
- **Database corruption:** Delete the files in `data/` to reset the database (all data will be lost).