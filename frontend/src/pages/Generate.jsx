import { useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../lib/api";
import { Badge } from "../components/ui/badge";
import { Button } from "../components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "../components/ui/card";
import { Input } from "../components/ui/input";
import { Label } from "../components/ui/label";
import { Separator } from "../components/ui/separator";

const DEFAULT_TOPICS = ["Arithmetic", "Algebra", "Geometry", "Number System"];
const DIFFICULTIES = ["EASY", "MEDIUM", "HARD"];

function saveQuizToSessionStorage(quiz) {
  if (!quiz?.quizSessionId) return;
  sessionStorage.setItem(`quiz:${quiz.quizSessionId}`, JSON.stringify(quiz));
}

export default function Generate() {
  const navigate = useNavigate();
  const [difficulty, setDifficulty] = useState("EASY");
  const [questionCount, setQuestionCount] = useState(10);
  const [timeLimitSeconds, setTimeLimitSeconds] = useState("");

  const [topicInput, setTopicInput] = useState("");
  const [topics, setTopics] = useState(["Arithmetic"]);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const normalizedTimeLimit = useMemo(() => {
    if (timeLimitSeconds === "" || timeLimitSeconds == null) return undefined;
    const n = Number(timeLimitSeconds);
    if (!Number.isFinite(n) || n <= 0) return undefined;
    return Math.floor(n);
  }, [timeLimitSeconds]);

  function addTopic(t) {
    const clean = (t || "").trim();
    if (!clean) return;
    setTopics((prev) => (prev.includes(clean) ? prev : [...prev, clean]));
    setTopicInput("");
  }

  function removeTopic(t) {
    setTopics((prev) => prev.filter((x) => x !== t));
  }

  async function onGenerate() {
    setError("");
    setLoading(true);
    try {
      const payload = {
        topics,
        difficulty,
        questionCount: Number(questionCount) || 1,
        ...(normalizedTimeLimit ? { timeLimitSeconds: normalizedTimeLimit } : {}),
      };
      const quiz = await api.post("/api/quiz/generate", payload);
      saveQuizToSessionStorage(quiz);
      navigate(`/attempt/${quiz.quizSessionId}`);
    } catch (err) {
      setError(err.message || "Generate failed");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Generate Quiz</h1>
        <p className="text-sm text-muted-foreground">
          Choose topics + difficulty. Quiz uses your JWT token automatically.
        </p>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Settings</CardTitle>
          <CardDescription>Free users have attempt limits; premium is unlimited.</CardDescription>
        </CardHeader>
        <CardContent className="space-y-6">
          <div className="grid gap-4 md:grid-cols-3">
            <div className="space-y-2">
              <Label>Difficulty</Label>
              <div className="flex gap-2">
                {DIFFICULTIES.map((d) => (
                  <Button
                    key={d}
                    type="button"
                    variant={difficulty === d ? "default" : "outline"}
                    onClick={() => setDifficulty(d)}
                  >
                    {d}
                  </Button>
                ))}
              </div>
            </div>
            <div className="space-y-2">
              <Label htmlFor="qc">Question count</Label>
              <Input
                id="qc"
                type="number"
                min={1}
                value={questionCount}
                onChange={(e) => setQuestionCount(e.target.value)}
              />
              <p className="text-xs text-muted-foreground">Free max 10, premium max 30.</p>
            </div>
            <div className="space-y-2">
              <Label htmlFor="tl">Time limit (seconds)</Label>
              <Input
                id="tl"
                type="number"
                min={1}
                value={timeLimitSeconds}
                onChange={(e) => setTimeLimitSeconds(e.target.value)}
                placeholder="Optional"
              />
              <p className="text-xs text-muted-foreground">If set, frontend will auto-submit on timeout.</p>
            </div>
          </div>

          <Separator />

          <div className="space-y-3">
            <Label>Topics</Label>
            <div className="flex flex-wrap gap-2">
              {topics.map((t) => (
                <button
                  key={t}
                  type="button"
                  onClick={() => removeTopic(t)}
                  className="focus:outline-none"
                  title="Remove topic"
                >
                  <Badge variant="secondary">{t} ✕</Badge>
                </button>
              ))}
              {topics.length === 0 ? <Badge variant="outline">No topics selected</Badge> : null}
            </div>

            <div className="flex gap-2">
              <Input
                value={topicInput}
                onChange={(e) => setTopicInput(e.target.value)}
                placeholder="Add custom topic (e.g., Profit & Loss)"
                onKeyDown={(e) => {
                  if (e.key === "Enter") {
                    e.preventDefault();
                    addTopic(topicInput);
                  }
                }}
              />
              <Button type="button" variant="outline" onClick={() => addTopic(topicInput)}>
                Add
              </Button>
            </div>

            <div className="flex flex-wrap gap-2">
              {DEFAULT_TOPICS.map((t) => (
                <Button key={t} type="button" variant="secondary" onClick={() => addTopic(t)}>
                  + {t}
                </Button>
              ))}
            </div>
          </div>

          {error ? <div className="text-sm text-destructive">{error}</div> : null}
          <Button onClick={onGenerate} disabled={loading}>
            {loading ? "Generating..." : "Generate quiz"}
          </Button>
        </CardContent>
      </Card>
    </div>
  );
}

