# Origami Tutor Backend

Spring Boot REST API providing computational origami services for the [Origami Tutor](https://github.com/preyam2002/origami-tutor) frontend.

## Features

- **Crease pattern validation** — Kawasaki's theorem and Maekawa's theorem checks
- **Fold sequence generation** — compute step-by-step folding instructions from crease patterns
- **ORIPAC integration** — interface with ORIPAC origami computation engine

## Tech Stack

Java 17+, Spring Boot 3.x, Maven

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/validate` | Validate a crease pattern for flat-foldability |
| POST | `/api/steps` | Generate folding sequence from crease pattern |
| POST | `/api/oripac/analyze` | ORIPAC-based analysis |

## Quick Start

```bash
mvn spring-boot:run
```

Server starts on port 8080.

## License

MIT — Built by [Preyam](https://github.com/preyam2002)
