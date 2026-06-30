import { useEffect, useMemo, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { api } from "../lib/api";
import { Button } from "../components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/card";
import { Separator } from "../components/ui/separator";
import { Badge } from "../components/ui/badge";

function loadQuizFromSessionStorage(quizSessionId) {
  const raw = sessionStorage.getItem(`quiz:${quizSessionId}`);
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

function toSecondsLeft(startedAt, timeLimitSeconds) {
  if (!startedAt || !timeLimitSeconds) return null;
  const startedMs = new Date(startedAt).getTime();
  if (!Number.isFinite(startedMs)) return null;
  const deadlineMs = startedMs + Number(timeLimitSeconds) * 1000;
  return Math.max(0, Math.floor((deadlineMs - Date.now()) / 1000));
}

export default function Attempt() {
  const { quizSessionId } = useParams();
  const navigate = useNavigate();

  const quiz = useMemo(() => loadQuizFromSessionStorage(quizSessionId), [quizSessionId]);
  const questions = quiz?.questions || [];
  const startedAt = quiz?.startedAt || quiz?.createdAt;
  const timeLimitSeconds =
    quiz?.timeLimitSeconds ?? quiz?.tineLimitSeconds ?? quiz?.TineLimitSeconds ?? null;

  const [answers, setAnswers] = useState(() => ({}));
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  const [secondsLeft, setSecondsLeft] = useState(() => toSecondsLeft(startedAt, timeLimitSeconds));
  const autoSubmitOnce = useRef(false);

  useEffect(() => {
    const initial = toSecondsLeft(startedAt, timeLimitSeconds);
    setSecondsLeft(initial);
  }, [startedAt, timeLimitSeconds]);

  useEffect(() => {
    if (secondsLeft == null) return;
    const id = setInterval(() => {
      setSecondsLeft(toSecondsLeft(startedAt, timeLimitSeconds));
    }, 250);
    return () => clearInterval(id);
  }, [secondsLeft, startedAt, timeLimitSeconds]);

  useEffect(() => {
    if (secondsLeft === 0 && !autoSubmitOnce.current) {
      autoSubmitOnce.current = true;
      onSubmit(true);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [secondsLeft]);

  function setAnswer(questionId, idx) {
    setAnswers((prev) => ({ ...prev, [questionId]: idx }));
  }

  async function onSubmit(isAuto = false) {
    if (submitting) return;
    setError("");
    setSubmitting(true);
    try {
      await api.post(`/api/quiz/${quizSessionId}/submit`, { answers });
      navigate(`/solutions/${quizSessionId}`, { replace: true, state: { auto: isAuto } });
    } catch (err) {
      setError(err.message || "Submit failed");
      autoSubmitOnce.current = false;
    } finally {
      setSubmitting(false);
    }
  }

  if (!quiz) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Quiz not found</CardTitle>
        </CardHeader>
        <CardContent className="space-y-3">
          <p className="text-sm text-muted-foreground">
            This page needs quiz data from generate. Please generate again.
          </p>
          <Button onClick={() => navigate("/generate")}>Go to Generate</Button>
        </CardContent>
      </Card>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Attempt Quiz</h1>
          <p className="text-sm text-muted-foreground">
            Session: <span className="font-mono">{quizSessionId}</span>
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Badge variant="outline">{quiz?.difficulty || "EASY"}</Badge>
          {secondsLeft != null ? (
            <Badge variant={secondsLeft <= 10 ? "destructive" : "secondary"}>
              Time left: {secondsLeft}s
            </Badge>
          ) : (
            <Badge variant="secondary">No time limit</Badge>
          )}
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
                  const selected = answers[q.id] === o.idx;
                  return (
                    <button
                      key={o.idx}
                      type="button"
                      onClick={() => setAnswer(q.id, o.idx)}
                      className={[
                        "rounded-md border px-3 py-2 text-left text-sm transition",
                        selected ? "border-primary bg-primary/5" : "hover:bg-muted",
                      ].join(" ")}
                    >
                      <span className="font-mono mr-2">{String.fromCharCode(65 + o.idx)}.</span>
                      {o.text}
                    </button>
                  );
                })}
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      <Separator />

      {error ? <div className="text-sm text-destructive">{error}</div> : null}
      <div className="flex flex-wrap items-center gap-2">
        <Button onClick={() => onSubmit(false)} disabled={submitting}>
          {submitting ? "Submitting..." : "Submit"}
        </Button>
        <Button variant="outline" onClick={() => navigate("/generate")} disabled={submitting}>
          Generate new quiz
        </Button>
      </div>
    </div>
  );
}
