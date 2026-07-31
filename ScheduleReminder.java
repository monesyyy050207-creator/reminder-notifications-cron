// Schedule reminder notifications via Infrai cron.
// Plain HTTPS + one Bearer key. Run (JDK 17+): INFRAI_API_KEY=... java ScheduleReminder.java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ScheduleReminder {
    static final String BASE = "https://api.infrai.cc";

    static String apiKey() {
        return System.getenv("INFRAI_API_KEY");
    }

    static String webhook() {
        String u = System.getenv("WEBHOOK_URL");
        return (u == null || u.isBlank()) ? "https://example.com/cron/reminder" : u;
    }

    // POST a JSON body to an Infrai endpoint; returns the raw { ok, data, error, metadata } envelope.
    static String post(String path, String json) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
            .uri(URI.create(BASE + path))
            .header("Authorization", "Bearer " + apiKey())
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();
        HttpResponse<String> resp = HttpClient.newHttpClient()
            .send(req, HttpResponse.BodyHandlers.ofString());
        return resp.body();
    }

    // Namespaced idiom: a tiny client so call sites read infrai.cron.create(...).
    static final class Infrai {
        final Cron cron = new Cron();
        static final class Cron {
            String create(String json) throws Exception {
                return post("/v1/cron/create", json);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Infrai infrai = new Infrai();

        // Every weekday at 18:00, Infrai POSTs your webhook (the cron's task URL) to fan out reminders.
        String json = """
            {"name":"study-reminder",
             "cron_expr":"0 18 * * 1-5",
             "timezone":"UTC",
             "task":"%s",
             "payload":{"kind":"daily-study-reminder"}}""".formatted(webhook());

        // Envelope: { ok, data, error, metadata }; data.job_id identifies the schedule.
        System.out.println(infrai.cron.create(json));
    }
}
