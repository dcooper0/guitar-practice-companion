import { useState} from "react";
import ErrorBanner from "./ErrorBanner";

export default function EditPracticeSessionEditForm({session, onUpdate, loading, onCancel}){
    const [date, setDate] = useState(session.date);
    const [difficulty, setDifficulty] = useState(session.difficulty);
    const [notes, setNotes] = useState(session.notes);
    const [duration, setDuration] = useState(session.durationMinutes);
    const [formError, setFormError] = useState("");

    function handleSubmit(e){
        e.preventDefault();

        if (!date || !difficulty || !notes || !duration){
            setFormError("All fields required");
            return;
        }
        setFormError("");
        onUpdate(session.id, {
            date,
            difficulty: Number(difficulty),
            notes,
            durationMinutes: Number(duration)   
        });
    }

    return (
        <div>
            <h3>Edit Session</h3>
            <ErrorBanner message={formError}></ErrorBanner>

            <form onSubmit={handleSubmit}>
                Date: <input type="date" value={date} onChange={(e) => setDate(e.target.value)}/>
                <br />
                Difficulty: <input type="number" value={difficulty} min="1" max="10" onChange={(e) => setDifficulty(e.target.value)}/>
                <br />
                Duration (mins): <input type="number" value={duration} min="1" onChange={(e) => setDuration(e.target.value)}/>
                <br />
                Notes: <input type="text" value={notes} onChange={(e) => setNotes(e.target.value)}/>
                <br />

                <button type="submit" disabled={loading}>
                    {loading ? "Updating..." : "Update"}
                </button>

                <button type="button" onClick={onCancel} disabled={loading}>Cancel</button>
            </form>
        </div>
    )



}