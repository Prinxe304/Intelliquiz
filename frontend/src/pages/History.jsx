import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../lib/api";
import { Badge } from "../components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/card";
import { Separator } from "../components/ui/separator";

function fmtDate(iso) {
  if (!iso) return "-";
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return d.toLocaleString();
}

export default function History() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let mounted = true;
    async function load() {
      setError("");
      setLoading(true);
      try {
        const res = await api.get("/api/quiz/history");
        if (mounted) setData(res);
      } catch (err) {
        if (mounted) setError(err.message || "Failed to load history");
      } finally {
        if (mounted) setLoading(false);
      }
    }
    load();
    return () => {
      mounted = false;
    };
  }, []);

  if (loading) return <div className="text-sm text-muted-foreground">Loading...</div>;
  if (error) return <div className="text-sm text-destructive">{error}</div>;

  const sessions = data?.sessions || [];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">History</h1>
          <p className="text-sm text-muted-foreground">Your previous quiz sessions.</p>
        </div>
        <Link className="text-sm underline" to="/generate">
          Generate
        </Link>
      </div>

      {sessions.length === 0 ? (
        <Card>
          <CardHeader>
            <CardTitle>No history</CardTitle>
          </CardHeader>
          <CardContent className="text-sm text-muted-foreground">
            Generate a quiz and submit it to see history.
          </CardContent>
        </Card>
      ) : (
        <div className="space-y-3">
          {sessions.map((s) => (
            <Card key={s.quizSessionId || s.id}>
              <CardHeader className="flex flex-row items-start justify-between gap-2">
                <div>
                  <CardTitle className="text-base">
                    Session <span className="font-mono">{s.quizSessionId || s.id}</span>
                  </CardTitle>
                  <div className="text-sm text-muted-foreground">{fmtDate(s.createdAt || s.startedAt)}</div>
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  {s.difficulty ? <Badge variant="outline">{s.difficulty}</Badge> : null}
                  {typeof s.durationSeconds === "number" ? (
                    <Badge variant="secondary">{s.durationSeconds}s</Badge>
                  ) : null}
                </div>
              </CardHeader>
              <CardContent className="space-y-2">
                <div className="text-sm">
                  Score:{" "}
                  <span className="font-medium">
                    {s.score ?? "-"} / {s.totalQuestions ?? s.questionCount ?? "-"}
                  </span>
                </div>
                <Separator />
                <div className="flex flex-wrap gap-2">
                  <Link className="text-sm underline" to={`/solutions/${s.quizSessionId || s.id}`}>
                    View solutions
                  </Link>
                </div>
              </CardContent>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}

