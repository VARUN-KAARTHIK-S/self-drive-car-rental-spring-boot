import { useState } from "react";
import Navbar from "../Components/Navbar";
import { askRag, indexRagDocuments } from "../services/api";
import "./RagChat.css";

function RagChat() {
    const [question, setQuestion] = useState("");
    const [messages, setMessages] = useState([]);
    const [loading, setLoading] = useState(false);

    const submitQuestion = async (event) => {
        event.preventDefault();
        const trimmedQuestion = question.trim();
        if (!trimmedQuestion) return;

        setLoading(true);
        setMessages((current) => [...current, { role: "user", text: trimmedQuestion }]);
        setQuestion("");

        try {
            const response = await askRag(trimmedQuestion);
            setMessages((current) => [
                ...current,
                {
                    role: "assistant",
                    text: response.data.answer,
                    sources: response.data.sources || []
                }
            ]);
        } catch (error) {
            const message = error.response?.data?.detail
                || error.response?.data?.message
                || "The RAG service is unavailable.";
            setMessages((current) => [...current, { role: "error", text: message }]);
        } finally {
            setLoading(false);
        }
    };

    const indexDocuments = async () => {
        setLoading(true);
        try {
            const response = await indexRagDocuments();
            setMessages((current) => [
                ...current,
                { role: "assistant", text: `Indexed ${response.data.indexed} RAG documents.` }
            ]);
        } catch (error) {
            setMessages((current) => [
                ...current,
                { role: "error", text: "Could not index documents. Start Ollama and retry." }
            ]);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="rag-chat-page">
            <Navbar role={localStorage.getItem("userRole")} />
            <main className="rag-chat-main">
                <header>
                    <h1>Ask about cars and rentals</h1>
                    <button type="button" onClick={indexDocuments} disabled={loading}>
                        Index documents
                    </button>
                </header>
                <section className="rag-messages" aria-live="polite">
                    {messages.map((message, index) => (
                        <article key={index} className={`rag-message ${message.role}`}>
                            <p>{message.text}</p>
                            {message.sources?.length > 0 && (
                                <div className="rag-sources">
                                    Sources: {message.sources.map((source) =>
                                        `${source.type} ${source.id}`
                                    ).join(", ")}
                                </div>
                            )}
                        </article>
                    ))}
                </section>
                <form className="rag-form" onSubmit={submitQuestion}>
                    <input
                        value={question}
                        onChange={(event) => setQuestion(event.target.value)}
                        placeholder="For example: Which electric cars are available?"
                        disabled={loading}
                    />
                    <button type="submit" disabled={loading || !question.trim()}>
                        {loading ? "Thinking..." : "Ask"}
                    </button>
                </form>
            </main>
        </div>
    );
}

export default RagChat;
