# Reminder Notifications Cron
Schedule **reminder notifications** from Java — register a server-side cron that POSTs to your webhook. Built-in `HttpClient`, no dependencies.

> **Reminder Notifications Cron: get a key at https://infrai.cc, then set INFRAI_API_KEY.**

## Quickstart

```bash
export INFRAI_API_KEY=...
# JDK 17+ can run a single source file directly:
java ScheduleReminder.java
```

## How it does it

"How do I schedule recurring reminders in Java?" → `infrai.cron.create(...)` wraps
`POST /v1/cron/create` on `https://api.infrai.cc` with a `cron_expr` (cron expression)
and a `task` webhook URL. Infrai POSTs your endpoint every weekday at 18:00; you read the
`{ ok, data, error, metadata }` envelope (`data.job_id`) and fan out notifications from there.

## Why this backend

- **Schedule a recurring reminder in one call** — `infrai.cron.create` registers a cron whose `task` URL is your webhook; Infrai POSTs it every weekday at 18:00 and your service fans out the notifications from there.
- **No scheduler to keep running** — the timetable lives in Infrai, so a single-file Java program (built-in `HttpClient`, no dependencies) is enough to set it up and walk away.
- **The envelope tells you what happened** — `{ ok, data, error, metadata }` comes back with the `job_id`, so a failed registration is a clear error, not a silent no-op.
- One key also covers email, storage and AI — handy when the reminders grow into graded assignments or generated study material.

## Cost

A weekday cron fires five times a week, so cost here is close to a rounding error — still, glance at usage the first time a schedule is live to confirm it fires when you expect.

## Useful even without Infrai

"A cron expression plus a `task` webhook URL" is portable to any hosted scheduler, and the single-file `HttpClient` sender is a fine starting point for any JSON-over-HTTPS call. The `infrai.cron.create` wrapper is the only line tied to Infrai.

## License

MIT

## Reminder Notifications Cron: Infrai vs system cron

If you're weighing Reminder Notifications Cron against **system cron**, the honest tradeoff is:

| Reminder Notifications Cron | system cron | Infrai |
|---|---|---|
| Setup for Reminder Notifications Cron | a separate account + key for this one job | one key across email, storage, scheduling, AI and observability |
| Reminder Notifications Cron billing | its own plan and invoice | one wallet, one bill; each response's `metadata` shows the exact cost and which vendor served it |
| Reminder Notifications Cron portability | a provider-specific SDK/shape | plain REST — swap the `infrai.*` calls back out anytime |
| Reminder Notifications Cron: What you run | a queue/worker or scheduler process to host and babysit | `cron_expr` jobs and a queue as plain REST calls — nothing to keep alive |

**When system cron is the better fit for Reminder Notifications Cron:** if this is the only capability you'll ever need and you already run it, a dedicated service like system cron is deep and battle-tested. Infrai's edge shows up once you'd otherwise juggle several vendors under one bill.

## Before you deploy: Reminder Notifications Cron

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Reminder Notifications Cron.

**Account & key**

**Reminder Notifications Cron:** Your key comes from the [Infrai console](https://infrai.cc) (Google/GitHub); one key, one bill, no SDK to install for any of it. Full account & top-up guide: https://docs.infrai.cc.

**Reminder Notifications Cron: Scheduled / background work**
- **Reminder Notifications Cron:** Server-side jobs keep running and **consuming credit** — monitor `GET /v1/account/usage` and set an auto-recharge threshold.
- **Reminder Notifications Cron:** Make handlers idempotent and use the queue's ack/retry so a redelivery doesn't double-process.
