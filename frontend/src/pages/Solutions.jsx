import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api } from "../lib/api";
import { Badge } from "../components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/card";
import { Separator } from "../components/ui/separator";

function optionLabel(idx) {
  return `${String.fromCharCode(65 + idx)}.`;
}

export default function Solutions() {
  const { quizSessionId } = useParams();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let mounted = true;
    async function load() {
      setError("");
      setLoading(true);
      try {
        const res = await api.get(`/api/quiz/${quizSessionId}/solutions`);
        if (mounted) setData(res);
      } catch (err) {
        if (mounted) setError(err.message || "Failed to load solutions");
      } finally {
        if (mounted) setLoading(false);
      }
    }
    load();
    return () => {
      mounted = false;
    };
  }, [quizSessionId]);

  if (loading) return <div className="text-sm text-muted-foreground">Loading...</div>;
  if (error) return <div className="text-sm text-destructive">{error}</div>;
  if (!data) return null;

  const questions = data.questions || [];

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Solutions</h1>
          <p className="text-sm text-muted-foreground">
            Score: {data.score}/{data.totalQuestions}
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Link className="text-sm underline" to="/history">
            History
          </Link>
          <Link className="text-sm underline" to="/generate">
            Generate
          </Link>
        </div>
      </div>

      <div className="space-y-4">
        {questions.map((q, idx) => (
          <Card key={q.id}>
            <CardHeader>
              <CardTitle className="text-base">
                {idx + 1}. {q.questionText}
              </CardTitle>
              {q.topic ? <p className="text-sm text-muted-foreground">{q.topic}</p> : null}
            </CardHeader>
            <CardContent className="space-y-3">
              <div className="grid gap-2">
                {(q.options || []).map((o) => {
                  const isCorrect = o.idx === q.correctIndex;
                  const selectedIndex = q.selectedIndex;
                  const isSelected = selectedIndex != null && o.idx === selectedIndex;

                  return (
                    <div
                      key={o.idx}
                      className={[
                        "rounded-md border px-3 py-2 text-sm",
                        isCorrect ? "border-emerald-500 bg-emerald-500/5" : "",
                        !isCorrect && isSelected ? "border-amber-500 bg-amber-500/5" : "",
                      ].join(" ")}
                    >
                      <div className="flex items-center justify-between">
                        <div>
                          <span className="font-mono mr-2">{optionLabel(o.idx)}</span>
                          {o.text}
                        </div>
                        <div className="flex items-center gap-2">
                          {isCorrect ? <Badge variant="secondary">Correct</Badge> : null}
                          {!isCorrect && isSelected ? <Badge variant="outline">Your choice</Badge> : null}
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>
              <Separator />
              <div className="text-sm">
                <div className="font-medium">Explanation</div>
                <div className="text-muted-foreground">{q.explanation || "-"}</div>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  );
}

