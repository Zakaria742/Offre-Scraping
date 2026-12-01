# Offre-Scraping — Revised Project Plan (JDBC + SQLite + JavaFX, no REST, ML excluded)

## 1. Scope

- **You own:** scraping → text cleaning/taxonomy fix → persistence (SQLite) → JavaFX GUI (browse, filter, trigger scrape/clean actions, view stats).
- **Colleague owns:** reading jobs from the same DB, training/predicting, writing `predicted_categorie` back. You do not touch Weka code.
- **Integration contract (settle with your colleague before building anything else):** the SQLite schema below is the only coupling point between you two. Agree it in writing now — fixed and known, not evolving. Confirm whether they read/write the DB directly via JDBC (preferred, no handoff file) or need a CSV/ARFF export from you.

## 2. Database Schema (SQLite via JDBC)

```sql
CREATE TABLE jobs(
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  original_link TEXT UNIQUE NOT NULL,
  title TEXT,
  emplacement TEXT,
  date_publication TEXT,
  exigences TEXT,
  niveau_etude TEXT,
  description TEXT,
  publisher TEXT,
  type_contrat TEXT,
  categorie TEXT,              -- cleaned label, your taxonomy
  predicted_categorie TEXT,    -- written by colleague's ML step, nullable
  skills TEXT,
  experience_years INTEGER,
  salary TEXT,
  scraped_at TEXT
);
```

Keep it a single flat table. No FTS5, no stats table — a few indexes (`categorie`, `type_contrat`, `emplacement`) cover every GUI filter at this data volume.

## 3. Package Layout

```
com.offre_scraping
├── Job.java                 model (fix getDescription() bug here)
├── Main.java                 CLI entry: run scrapers -> repo.saveAll (headless, no GUI dependency)
├── db/
│   ├── Database.java         connection singleton, schema init (CREATE TABLE IF NOT EXISTS)
│   └── JobRepository.java    all SQL: insert/upsert, exists(link), findByFilters(), countByCategory(), etc.
├── scraper/
│   ├── Scraper.java           interface: siteName(), scrape()
│   └── jobPortal, mAnnonces, jobSquare, reKrute   implement Scraper, no static state
├── text/
│   ├── TextNormalizer, Stopwords, FieldExtractor, SkillExtractor, Taxonomy
├── gui/
│   ├── App.java               JavaFX entry point (extends Application)
│   ├── MainController.java    wires FXML to JobRepository calls
│   ├── MainView.fxml
│   └── StatsController.java   aggregate queries (GROUP BY), shown as table or BarChart
└── resources/
    ├── stopwords/fr.txt, ar.txt
    ├── skills.txt
    ├── taxonomy.csv
    └── gui/MainView.fxml
```

No `api/` package, no Javalin, no Jackson-for-REST. Remove those from `pom.xml`. No `ml/*` package — don't build stubs for it; just ensure `predicted_categorie` exists and is nullable.

## 4. Dependencies (`pom.xml`)

- `org.xerial:sqlite-jdbc`
- `org.slf4j:slf4j-api` + `ch.qos.logback:logback-classic`
- `org.openjfx:javafx-controls`, `javafx-fxml` (version pinned to your JDK — confirm JDK version before locking coordinates)
- `org.junit.jupiter:junit-jupiter`
- JavaFX run config: pick either `javafx-maven-plugin` or manual `--module-path`/`--add-modules` now, before the GUI is half-built — it changes how you run/debug from the IDE.

## 5. Phases

### Phase 0 — Repo hygiene
- Resolve merge-conflict markers in `.gitignore`, `Scraped Sites.txt`, `listings.arff`.
- Fix `Job.getDescription()` returning `OriginalLink`.
- `mvn -q compile` passes.

### Phase 1 — DB + scrapers wired
- `Database.java`: open connection, run `CREATE TABLE IF NOT EXISTS`.
- `JobRepository.java`: `insertIfAbsent(Job)` using `original_link` UNIQUE + `INSERT OR IGNORE`, `findAll()`, `findByFilters(Map<String,String>)`, `count()`, `countGroupBy(String column)`.
- Refactor all 4 scrapers to implement `Scraper`, remove static `ArrayList`s.
- `Main.java`: scrape all four → `repo.saveAll` → done. Drop ARFF export unless your colleague still needs it as a file handoff.
- **Verify:** run twice, row count unchanged on second run (dedup via UNIQUE constraint working).

### Phase 2 — Text processing / taxonomy cleanup
- Normalizer, stopwords, taxonomy fix separating `categorie` from `type_contrat`/`niveau_etude`.
- Strongest, most theme-relevant contribution — keep in scope regardless of GUI work.
- **Verify:** JUnit assertions that `categorie` never contains `CDD`/`CDI`/education strings after cleaning.

### Phase 3 — JavaFX GUI
- `App.java`: launches, loads `MainView.fxml`.
- Table view bound to `ObservableList<Job>` populated from `JobRepository.findAll()`.
- Filter controls (ComboBox for category/city/contract, TextField for free search) → rebuild query via `findByFilters()`.
- Action buttons:
  - "Scrape now" → runs scrape logic on a background `Task`/`Service` (never block the FX Application Thread), refresh table on completion.
  - "Clean/normalize" → runs Phase 2 pipeline over unprocessed rows.
  - "Stats" → second view with `GROUP BY categorie` counts, rendered via JavaFX's built-in `BarChart`.
- Show `predicted_categorie` as a read-only column if populated — never write to it from the GUI.
- **Verify:** launch GUI, filters narrow the table correctly, scrape button doesn't freeze the UI, stats view matches `SELECT categorie, COUNT(*) ... GROUP BY`.

### Phase 4 — Cross-cutting
- Logging via SLF4J, no `printStackTrace`.
- `config.properties`: DB path, page limits, CSS selectors per site.
- All JavaFX background work via `Task`/`Service`, not raw threads touching UI nodes directly — correctness requirement, JavaFX throws if the scene graph is touched off the FX thread.

## 6. Removed From Original Plan (and why)

| Removed | Reason |
|---|---|
| REST API / Javalin | Explicitly out of scope — desktop GUI uses JDBC directly |
| FTS5 full-text search | Only pays off behind a search API; `LIKE '%term%'` is adequate at this data volume |
| CV matcher / cosine similarity | Outside the three pillars now that ML isn't yours |
| Dashboard HTML + Chart.js | No server layer to serve it from; replaced by native JavaFX `BarChart` |
| `ml/*` package | Entirely your colleague's responsibility |

## 7. Open Items (settle before code generation)

- [ ] JDK version (affects JavaFX dependency coordinates and module setup)
- [ ] Build tool for running JavaFX: `javafx-maven-plugin` vs manual VM args
- [ ] Confirm with colleague: do they read/write SQLite directly via JDBC, or do you need to export a file for them?
