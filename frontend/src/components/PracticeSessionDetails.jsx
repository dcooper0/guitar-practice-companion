export default function PracticeSessionDetails({session}){

    return (
        <div>
            <h2>Notes for {session.date}: {session.track.artist} - {session.track.name} ({session.durationMinutes} min):</h2>
            <p>{session.notes}</p>
        </div>
    )
}