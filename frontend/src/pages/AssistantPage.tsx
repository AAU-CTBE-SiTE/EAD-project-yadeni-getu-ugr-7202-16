import { useEffect, useState } from "react";
import type { FormEvent, ReactNode } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client";

interface ToolCall {
    tool: string;
    arguments: string;
    success: boolean;
    durationMs: number;
}

interface AskResult {
    answer: string;
    toolCalls: ToolCall[];
    model: string;
    totalMillis: number;
}

interface Entry {
    question: string;
    result?: AskResult;
    error?: string;
}

const SUGGESTIONS = [
    "Which available foods cost less than 400 ETB?",
    "Show my latest orders and tell me which are paid.",
    "Which of my orders are still pending?",
];

function renderAnswer(text: string): ReactNode[] {
    return text.split(/(order\s+#?\d+)/gi).map((part, index) => {
        const match = part.match(/^order\s+#?(\d+)$/i);
        return match ? (
            <Link key={index} to={`/orders/${match[1]}`}>
                {part}
            </Link>
        ) : (
            <span key={index}>{part}</span>
        );
    });
}

export default function AssistantPage() {
    const [question, setQuestion] = useState("");
    const [history, setHistory] = useState<Entry[]>([]);
    const [loading, setLoading] = useState(false);
    const [model, setModel] = useState<string | null>(null);
    const [online, setOnline] = useState<boolean | null>(null);

    useEffect(() => {
        api<{ model: string }>("/api/ai/info")
            .then((info) => {
                setModel(info.model);
                setOnline(true);
            })
            .catch(() => setOnline(false));
    }, []);

    async function ask(text: string) {
        const trimmed = text.trim();
        if (!trimmed || loading) return;
        setLoading(true);
        setQuestion("");
        try {
            const result = await api<AskResult>("/api/ai/ask", {
                method: "POST",
                body: JSON.stringify({ question: trimmed }),
            });
            setHistory((h) => [...h, { question: trimmed, result }]);
        } catch (err) {
            setHistory((h) => [...h, { question: trimmed, error: err instanceof Error ? err.message : "Request failed" }]);
        } finally {
            setLoading(false);
        }
    }

    function handleSubmit(event: FormEvent) {
        event.preventDefault();
        ask(question);
    }

    const latest = [...history].reverse().find((e) => e.result)?.result;

    return (
        <div>
            <div className="row">
                <h1>AI Assistant</h1>
                {online === true && <span className="badge on">ai-service UP - {model}</span>}
                {online === false && <span className="badge off">ai-service unavailable</span>}
            </div>

            <div className="assistant">
                <div>
                    {history.length === 0 && <p className="muted">Ask about the menu or your orders.</p>}
                    {history.map((entry, i) => (
                        <div key={i} className="chat">
                            <div className="bubble user">{entry.question}</div>
                            {entry.error && <div className="bubble error-box">{entry.error}</div>}
                            {entry.result && <div className="bubble bot">{renderAnswer(entry.result.answer)}</div>}
                        </div>
                    ))}
                    {loading && <p className="muted">Thinking... the first answer can take up to a minute.</p>}

                    <div className="suggestions">
                        {SUGGESTIONS.map((s) => (
                            <button key={s} className="chip" disabled={loading} onClick={() => ask(s)}>
                                {s}
                            </button>
                        ))}
                    </div>

                    <form className="ask" onSubmit={handleSubmit}>
                        <input
                            placeholder="Ask about the menu or your orders..."
                            value={question}
                            maxLength={500}
                            onChange={(e) => setQuestion(e.target.value)}
                        />
                        <button type="submit" disabled={loading || !question.trim()}>
                            Send
                        </button>
                    </form>
                </div>

                <aside className="card">
                    <h3>How this answer was produced</h3>
                    {!latest && <p className="muted">Tool calls will appear here.</p>}
                    {latest && (
                        <>
                            {latest.toolCalls.length === 0 && <p className="muted">The model answered without calling a tool.</p>}
                            {latest.toolCalls.map((call, i) => (
                                <div key={i} className="tool">
                                    <strong>{call.tool}</strong>
                                    <div className="muted">{call.arguments}</div>
                                    <div>
                                        {call.success ? "OK" : "Failed"} - {call.durationMs} ms
                                    </div>
                                </div>
                            ))}
                            <p className="muted">
                                Model: {latest.model}
                                <br />
                                Total time: {(latest.totalMillis / 1000).toFixed(1)} s
                            </p>
                            <p className="muted">Tools run with your own login, so you only see data you are allowed to read.</p>
                        </>
                    )}
                </aside>
            </div>
        </div>
    );
}
