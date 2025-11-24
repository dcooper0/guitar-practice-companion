import { useState } from "react";
import ErrorBanner from "./ErrorBanner";

export default function NewPracticeSessionForm({onAddSession, trackId, trackName, loading}){
    
    const [sessionDuration, setSessionDuration] = useState("");
    const [notes, setNotes] = useState("");
    const [difficulty, setDifficulty] = useState("");
    const [date, setDate] = useState("");
    const [saveSessionError, setSaveSessionError] = useState("");
    
    
    function handleSubmit(e){
        e.preventDefault();

        if (!trackId || !date || !difficulty || !sessionDuration || !notes){
        setSaveSessionError("All fields required");
        return;
        }        
        onAddSession(trackId, date, difficulty, sessionDuration, notes);
    }

    return (
        <div>
          <ErrorBanner message={saveSessionError}></ErrorBanner>
          
        <form onSubmit={handleSubmit}>
          <h3>Adding practice Session for {trackName}</h3>

          <input
          type="hidden"
          value={trackId}
          />

          Notes:
          <input
          type="text"
          placeholder="notes"
          value={notes}
          onChange={(e) => {setNotes(e.target.value); setSaveSessionError("") }}
          />
          <br/>

          Difficulty (1-10): <input
          type="number"
          placeholder="difficulty"
          value={difficulty}
          min={1}
          max={10}
          onChange={(e) => {setDifficulty(e.target.value); setSaveSessionError(""); }}
          />
          <br/>

          Session duration (mins):
          <input
          type="number"
          placeholder="Session duration (mins)"
          value={sessionDuration}
          min="1"
          onChange={(e) => {setSessionDuration(e.target.value); setSaveSessionError(""); }}
          />
          <br/>

          Date:
          <input
          type="date"
          value={date}
          onChange={(e) => {setDate(e.target.value); setSaveSessionError(""); }}
          />

          <button type="submit" disabled={loading}>
            {loading ? "Submitting.. " : "Submit"}
          </button>       

        </form>

        </div>
    )
}