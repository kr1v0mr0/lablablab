## PostgreSQL HA Cluster

This project now ships with a PostgreSQL cluster on top of the **официального** образа `postgres:16.4`, который мы дополнили собственными init-скриптами и конфигами, чтобы обеспечить кворумную синхронную репликацию (zero data loss) и pgbouncer для пулинга подключений.

### Topology

- `pg-primary`: read/write лидер (`postgres:16.4`) с init-скриптами `docker/postgres/init/primary/00-create-db.sh` (гарантирует создание `${POSTGRES_DB}` ещё до запуска остальных SQL) и `01-bootstrap.sh` (создаёт роли, replication slots и применяет кастомный `postgresql.conf`).
- `pg-node1|2|3`: синхронные реплики (`postgres:16.4`) настраиваются через `docker/postgres/scripts/standby-entrypoint.sh`, который делает `pg_basebackup`, прописывает `standby.signal` и `primary_conninfo`.
- `pgbouncer`: connection pooler (`pgbouncer/pgbouncer:latest`). Клиенты подключаются через него к primary. **Примечание**: pgbouncer не делает автоматический failover - он пулит соединения только к primary. Для failover при отказе primary нужно вручную обновить конфигурацию или использовать балансировщик на уровне приложения.

Primary `postgresql.conf` is configured with:

```
synchronous_commit = remote_apply
synchronous_standby_names = 'ANY 2 (node1,node2,node3)'
```

Every commit waits for *any two* of the three standbys, so a single node loss cannot drop confirmed data.

### Environment variables

Override в `.env` либо прямо в `docker compose`:

| Variable | Default | Purpose |
|----------|---------|---------|
| `DB_NAME` | `pointsdb` | Application database name |
| `DB_USER` | `points_app` | Application role created on bootstrap |
| `DB_PASSWORD` | `points_pass` | Password for `DB_USER` |
| `POSTGRES_SUPER_PASSWORD` | `postgres_super` | Superuser password (`postgres`) |
| `REPL_USER` | `repl_user` | Streaming replication role |
| `REPL_PASSWORD` | `repl_pass` | Replication password |

### Перед запуском

1. Если раньше поднимались bitnami-контейнеры, удалите старые тома (данные несовместимы):
   ```bash
   docker compose down -v
   ```
2. Убедитесь, что скрипты отмечены как исполняемые (если работаем на Windows git):
   ```bash
   git add --chmod=+x docker/postgres/init/primary/00-create-db.sh docker/postgres/init/primary/01-bootstrap.sh docker/postgres/scripts/standby-entrypoint.sh
   ```
   (достаточно один раз в репо).
3. При необходимости поправьте `docker/postgres/conf/*.conf` под свои лимиты.

### Bootstrapping the cluster

```bash
docker compose up -d pg-primary pg-node1 pg-node2 pg-node3 pgbouncer
docker compose logs -f pgbouncer
```

Wait until all PostgreSQL nodes are up and pgbouncer is ready.

### Connecting from the application

Always point the datasource to pgbouncer (default forward exposed on host port `5432`). The JNDI datasource in `wildfly-ds.xml` now uses:

```
jdbc:postgresql://${env.PGPOOL_HOST:localhost}:${env.PGPOOL_PORT:5432}/${env.DB_NAME:pointsdb}
```

So the application can run locally (connecting to `localhost`) or inside Docker (`PGPOOL_HOST=pgbouncer`). **Примечание**: переменная окружения называется `PGPOOL_HOST` для обратной совместимости, но на самом деле указывает на pgbouncer.

### Verifying synchronous replication & quorum commit

1. Войти в primary через pgbouncer и открыть psql:
   ```bash
   docker compose exec pgbouncer psql -h localhost -U ${DB_USER:-points_app} -d ${DB_NAME:-pointsdb}
   ```
   Или напрямую в primary:
   ```bash
   docker compose exec pg-primary psql -U ${DB_USER:-points_app} -d ${DB_NAME:-pointsdb}
   ```
2. Check cluster metadata:
   ```sql
   SHOW synchronous_standby_names;
   SELECT client_addr, sync_state FROM pg_stat_replication;
   ```
   You should see `ANY 2 (node1,node2,node3)` and `sync_state = sync` for at least two standbys.

### Zero data-loss failover drill

1. Create a scratch table (skip if you already have application data):
   ```sql
   CREATE TABLE IF NOT EXISTS ha_check(id serial PRIMARY KEY, note text, created_at timestamptz default now());
   ```
2. Insert a marker row through pgbouncer (или напрямую в primary):
   ```sql
   INSERT INTO ha_check(note) VALUES ('node failure test');
   ```
3. Stop one synchronous standby:
   ```bash
   docker compose stop pg-node1
   ```
4. Re-check `pg_stat_replication`. The remaining two nodes stay `sync`, `pg-node1` disappears, but transactions still commit because quorum (2) is satisfied.
5. Query `ha_check` again to verify the row is present. No data was lost because commits waited for two standbys before acknowledging the client.
6. Restart the node and allow it to catch up:
   ```bash
   docker compose start pg-node1
   ```

To simulate a primary failure, manually promote a synchronous standby and update pgbouncer configuration to point to the new primary (или используйте балансировщик на уровне приложения с несколькими хостами).

### Tear-down

Destroy everything (including volumes) when done:

```bash
docker compose down -v
```

